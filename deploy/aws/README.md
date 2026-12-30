# Deploy backend lên AWS EC2

```
Vercel (Next.js) ──HTTPS──> EC2 t3.micro, Singapore: Caddy (HTTPS) ──> Spring Boot (Docker) ──> Neon PostgreSQL (Singapore)
```

- Một máy EC2 `t3.micro` (2 vCPU, 1 GB RAM + 2 GB swap) chạy Amazon Linux 2023 ở region `ap-southeast-1` (Singapore), cùng region với Neon.
- Docker Compose chạy 2 container: `backend` build từ repo này và `caddy` tự lấy và gia hạn chứng chỉ HTTPS Let's Encrypt cho tên miền của API.
- Máy không ngủ như Render free, khởi động khoảng 1 phút. AWS chỉ chặn cổng 25 nên gửi mail qua Gmail SMTP (cổng 587) chạy bình thường.
- Database vẫn là Neon. Pool đóng kết nối rảnh sau 60 giây và nhắc lịch gửi mỗi giờ để Neon được tắt khi không dùng (free 100 CU-giờ/tháng).

## Tạo máy lần đầu

1. **Security group** `vaccination-backend`: mở cổng 80 và 443 cho mọi nơi (Caddy cần cổng 80 để lấy chứng chỉ), cổng 22 chỉ cho IP của bạn.
2. **Key pair** để SSH, ví dụ `vaccination-aws` (lưu file `.pem`).
3. **EC2 instance**: AMI Amazon Linux 2023 (x86_64), loại `t3.micro`, ổ 20 GB gp3, key pair và security group ở trên. Ở **Advanced details → User data**, dán nội dung [user-data.sh](user-data.sh): script cài Docker, Docker Compose, tạo swap 2 GB và clone repo vào `/opt/vaccination/back-end`.
4. **Elastic IP**: cấp một Elastic IP và gắn vào máy để IP không đổi khi tắt/bật máy.
5. **DNS**: tạo bản ghi `A` cho tên miền API (ví dụ `api.tenmiencuaban.com`) trỏ tới Elastic IP.

## Cấu hình và chạy

SSH vào máy (`ssh -i vaccination-aws.pem ec2-user@<Elastic IP>`), rồi:

```bash
cd /opt/vaccination/back-end/deploy/aws
cp .env.example .env
nano .env            # điền DOMAIN, DB_*, JWT_SECRET, FRONTEND_URL, MAIL_*
docker compose up -d --build
docker compose logs -f backend   # chờ "Started ...Application", rồi Ctrl+C
```

| Biến | Giá trị |
| --- | --- |
| `DOMAIN` | Tên miền API đã trỏ về Elastic IP, ví dụ `api.tenmiencuaban.com` |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Kết nối Neon, `DB_URL` dạng `jdbc:postgresql://<host>/neondb?sslmode=require` |
| `JWT_SECRET` | Chuỗi base64 ngẫu nhiên 32 byte: `openssl rand -base64 32` |
| `FRONTEND_URL`, `CORS_ALLOWED_ORIGINS` | Địa chỉ frontend trên Vercel |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gmail và App Password của Gmail |

Kiểm tra `https://<DOMAIN>/api/v1/health` trả về `{"status":"UP"}`, rồi trên Vercel đặt `API_URL=https://<DOMAIN>/api/v1` và **Redeploy**.

## Cập nhật phiên bản mới

Sau khi merge vào `main`:

```bash
ssh -i vaccination-aws.pem ec2-user@<Elastic IP> 'bash /opt/vaccination/back-end/deploy/aws/update.sh'
```

[update.sh](update.sh) kéo code mới, build lại image và khởi động lại backend (gián đoạn khoảng 1 phút).

## Lệnh hay dùng (trong `/opt/vaccination/back-end/deploy/aws`)

| Lệnh | Việc làm |
| --- | --- |
| `docker compose ps` | Trạng thái các container |
| `docker compose logs -f backend` | Log backend (`caddy` cho log HTTPS) |
| `docker compose restart backend` | Khởi động lại backend, ví dụ sau khi sửa `.env` |
| `free -h`, `df -h` | RAM, swap và ổ đĩa còn trống |

## Chi phí

`t3.micro` khoảng 0,013 USD/giờ ở Singapore, cộng Elastic IP (IPv4 công khai, 0,005 USD/giờ) và ổ 20 GB gp3: khoảng 15 USD/tháng, trừ vào free tier hoặc credit nếu tài khoản còn. Tắt máy (Stop) thì không tính tiền máy nhưng vẫn tính ổ đĩa và Elastic IP.
