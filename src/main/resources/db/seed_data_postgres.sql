/* =====================================================================
   DU LIEU MAU - QuanLyTiemChung (PostgreSQL, vd. Neon / Render Postgres)
   - Ban PostgreSQL cua seed_data.sql, cung du lieu
   - Chay SAU KHI Hibernate da tao bang (deploy/chay app 1 lan voi ddl-auto=update)
   - Chay tren DB rong: psql "$DATABASE_URL" -f seed_data_postgres.sql
     hoac dan toan bo vao SQL Editor cua Neon
   - Mat khau tat ca tai khoan: 123456  (BCrypt hash)
   - Toan bo script chay trong 1 transaction: loi o dau thi huy het
   ===================================================================== */
BEGIN;

/* ---------- 1. vai_tro ---------- */
-- RoleDataInitializer da tao san 6 vai tro (ma ngau nhien) khi app khoi dong lan dau: xoa de chen lai voi ma co dinh.
-- Neu DB da co tai khoan thi lenh nay loi khoa ngoai va ca script bi huy (chi chay tren DB rong).
DELETE FROM vai_tro;
INSERT INTO vai_tro (ma_vai_tro, ten_vai_tro, mo_ta) VALUES
(1, 'ADMIN',        'Quản trị hệ thống'),
(2, 'NV_Y_TE',      'Nhân viên y tế: hồ sơ bệnh án, tiêm chủng, kê đơn'),
(3, 'NGUOI_DUNG',   'Khách hàng đăng ký tiêm chủng'),
(4, 'NV_KHO',       'Nhân viên quản lý kho vắc xin'),
(5, 'NV_TAI_CHINH', 'Nhân viên tài chính: giá vắc xin, giao dịch, thu chi'),
(6, 'NV_HO_TRO',    'Nhân viên hỗ trợ khách hàng: tạo tài khoản, nhắc lịch, tư vấn');

/* ---------- 2. tai_khoan ---------- */
INSERT INTO tai_khoan (ma_tai_khoan, ma_vai_tro, ten_dang_nhap, email, mat_khau, trang_thai) VALUES
(1, 1, 'admin',      'admin@example.com',     '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(2, 2, 'nv.lan',     'nv.lan@example.com',    '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(3, 4, 'nv.minh',    'nv.minh@example.com',   '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(4, 3, 'an.nguyen',  'an.nguyen@example.com', '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(5, 3, 'binh.tran',  'binh.tran@example.com', '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(6, 3, 'chi.le',     'chi.le@example.com',    '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(7, 3, 'dung.pham',  'dung.pham@example.com', '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'BI_KHOA'),
(8, 6, 'nv.hoa',     'nv.hoa@example.com',    '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG'),
(9, 5, 'nv.tuan',    'nv.tuan@example.com',   '$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', 'HOAT_DONG');

/* ---------- 3. nhan_vien ---------- */
INSERT INTO nhan_vien (ma_nhan_vien, ma_tai_khoan, ho_ten, cmnd, dia_chi, mo_ta) VALUES
(1, 1, 'Nguyễn Văn Quản', '079090000001', '12 Lý Thường Kiệt, Q.10, TP.HCM',  'Quản trị viên hệ thống'),
(2, 2, 'Trần Thị Lan',    '079091000002', '45 Nguyễn Trãi, Q.5, TP.HCM',       'Điều dưỡng phụ trách tiêm chủng'),
(3, 3, 'Lê Văn Minh',     '079092000003', '88 Cách Mạng Tháng 8, Q.3, TP.HCM', 'Nhân viên quản lý kho vắc xin'),
(4, 8, 'Phạm Thị Hoa',    '079093000004', '17 Hoàng Văn Thụ, Tân Bình, TP.HCM', 'Nhân viên hỗ trợ khách hàng'),
(5, 9, 'Đỗ Minh Tuấn',    '079094000005', '52 Nguyễn Thị Minh Khai, Q.1, TP.HCM', 'Nhân viên tài chính - thu ngân');

/* ---------- 4. nguoi_dung ---------- */
INSERT INTO nguoi_dung (ma_nguoi_dung, ma_tai_khoan, ho_ten, ngay_sinh, gioi_tinh, dia_chi, so_dien_thoai, nguoi_giam_ho) VALUES
(1, 4, 'Nguyễn Văn An',  '1995-03-12', 'NAM', '23 Lê Lợi, Q.1, TP.HCM',          '0901234567', NULL),
(2, 5, 'Trần Thị Bình',  '1998-07-25', 'NU',  '156 Võ Văn Tần, Q.3, TP.HCM',     '0912345678', NULL),
(3, 6, 'Lê Minh Chi',    '2019-11-02', 'NU',  '9 Phan Xích Long, Phú Nhuận, TP.HCM', '0987654321', 'Lê Văn Hùng (cha)'),
(4, 7, 'Phạm Quốc Dũng', '1985-01-30', 'NAM', '301 Điện Biên Phủ, Bình Thạnh, TP.HCM', '0934567890', NULL);

/* ---------- 5. nha_cung_cap ---------- */
INSERT INTO nha_cung_cap (ma_nha_cung_cap, ten_nha_cung_cap, so_dien_thoai, email, dia_chi) VALUES
(1, 'Công ty CP Dược phẩm An Khang',      '02838123456', 'lienhe@ankhangpharma.vn', 'KCN Tân Bình, TP.HCM'),
(2, 'Công ty TNHH Sinh phẩm Phương Nam',  '02839876543', 'sales@phuongnambio.vn',   'Q.7, TP.HCM'),
(3, 'Công ty CP Vật tư Y tế Hà Thành',    '02437654321', 'info@hathanhmed.vn',      'Cầu Giấy, Hà Nội');

/* ---------- 6. vac_xin ---------- */
INSERT INTO vac_xin (ma_vac_xin, ten_vac_xin, loai_vac_xin, phong_tri_benh, so_giay_phep, nuoc_san_xuat,
                     ham_luong, dieu_kien_bao_quan, do_tuoi_tiem_chung, gia_ban, don_vi_tinh) VALUES
(1, 'Vaxigrip Tetra', 'Vắc xin bất hoạt',   'Cúm mùa (4 chủng)',           'QLVX-1001-26', 'Pháp', '0,5 ml/liều', '2°C - 8°C, tránh ánh sáng', 'Từ 6 tháng tuổi',  356000.00,  'Liều'),
(2, 'Gardasil 9',     'Vắc xin tái tổ hợp', 'Ung thư cổ tử cung, HPV',     'QLVX-1002-26', 'Mỹ',   '0,5 ml/liều', '2°C - 8°C, không đông băng', '9 - 45 tuổi',     2950000.00, 'Liều'),
(3, 'Hexaxim',        'Vắc xin phối hợp',   '6 bệnh: bạch hầu, ho gà, uốn ván, bại liệt, Hib, viêm gan B', 'QLVX-1003-26', 'Pháp', '0,5 ml/liều', '2°C - 8°C', 'Từ 2 tháng tuổi', 1050000.00, 'Liều'),
(4, 'Engerix-B',      'Vắc xin tái tổ hợp', 'Viêm gan B',                  'QLVX-1004-26', 'Bỉ',   '1 ml/liều',   '2°C - 8°C', 'Mọi lứa tuổi',     220000.00,  'Liều'),
(5, 'Varivax',        'Vắc xin sống giảm độc lực', 'Thủy đậu',             'QLVX-1005-26', 'Mỹ',   '0,5 ml/liều', '2°C - 8°C', 'Từ 12 tháng tuổi', 870000.00,  'Liều');

/* ---------- 7. kho_vac_xin ---------- */
INSERT INTO kho_vac_xin (ma_lo_kho, ma_vac_xin, so_lo, ngay_nhan, han_su_dung, so_luong_ton) VALUES
(1, 1, 'VXG-2610A', '2026-10-05', '2027-06-30', 180),
(2, 2, 'GDS-2609B', '2026-09-20', '2028-01-31', 95),
(3, 3, 'HXM-2611C', '2026-11-12', '2027-09-30', 120),
(4, 4, 'EGB-2608D', '2026-08-15', '2027-12-31', 8),
(5, 5, 'VRV-2605E', '2026-05-10', '2027-03-31', 0);

/* ---------- 8. phieu_nhap_xuat_kho ---------- */
INSERT INTO phieu_nhap_xuat_kho (ma_phieu_kho, ma_lo_kho, ma_nhan_vien, loai_phieu, ngay_thuc_hien, so_luong, don_gia_nhap) VALUES
(1, 1, 3, 'NHAP', '2026-10-05 09:00:00', 200, 280000.00),
(2, 2, 3, 'NHAP', '2026-09-20 10:30:00', 100, 2450000.00),
(3, 3, 3, 'NHAP', '2026-11-12 08:15:00', 120, 950000.00),
(4, 1, 3, 'XUAT', '2026-12-01 14:00:00', 20,  NULL);

/* ---------- 9. giao_dich_nha_cung_cap ---------- */
INSERT INTO giao_dich_nha_cung_cap (ma_giao_dich_nha_cung_cap, ma_nha_cung_cap, ma_vac_xin, ma_nhan_vien,
                                    ma_hoa_don, ngay_giao_dich, so_luong, gia) VALUES
(1, 1, 1, 5, 'HDNCC-2026-0001', '2026-10-03 15:00:00', 200, 56000000.00),
(2, 2, 2, 5, 'HDNCC-2026-0002', '2026-09-18 11:00:00', 100, 245000000.00),
(3, 1, 3, 5, 'HDNCC-2026-0003', '2026-11-10 09:30:00', 120, 114000000.00);

/* ---------- 10. lich_tiem_chung ---------- */
INSERT INTO lich_tiem_chung (ma_lich_tiem, ma_vac_xin, ma_nhan_vien, thoi_gian_tiem, dia_diem,
                             so_luong_du_kien, do_tuoi_khuyen_nghi, ghi_chu) VALUES
(1, 1, 2, '2026-12-20 08:00:00', 'Trung tâm tiêm chủng Q.10, TP.HCM', 50, 'Từ 6 tháng tuổi',  'Đợt tiêm cúm mùa đông'),
(2, 2, 2, '2026-12-22 13:30:00', 'Trung tâm tiêm chủng Q.10, TP.HCM', 30, '9 - 45 tuổi',     'Mũi 1 HPV'),
(3, 3, 2, '2027-01-05 08:00:00', 'Trạm y tế phường 4, Q.3, TP.HCM',   40, 'Từ 2 tháng tuổi', 'Tiêm cho trẻ nhỏ');

/* ---------- 11. dang_ky_tiem ---------- */
INSERT INTO dang_ky_tiem (ma_dang_ky, ma_nguoi_dung, ma_lich_tiem, ma_vac_xin, ngay_dang_ky, so_luong, trang_thai) VALUES
(1, 1, 1, 1, '2026-12-10 09:12:00', 1, 'DA_XAC_NHAN'),
(2, 2, 2, 2, '2026-12-11 20:45:00', 1, 'CHO_XAC_NHAN'),
(3, 3, 3, 3, '2026-12-12 07:30:00', 1, 'CHO_XAC_NHAN'),
(4, 4, 1, 1, '2026-12-09 16:00:00', 1, 'DA_HUY');

/* ---------- 12. ho_so_benh_an ---------- */
INSERT INTO ho_so_benh_an (ma_ho_so, ma_nguoi_dung, ma_nhan_vien, ngay_lap, ghi_chu) VALUES
(1, 1, 2, '2025-05-10', 'Không có tiền sử dị ứng'),
(2, 2, 2, '2025-08-21', 'Dị ứng nhẹ với penicillin'),
(3, 3, 2, '2020-01-15', 'Trẻ em, theo dõi lịch tiêm định kỳ'),
(4, 4, 2, '2026-02-03', 'Tăng huyết áp, đang dùng thuốc');

/* ---------- 13. lich_su_tiem_ke_don ---------- */
INSERT INTO lich_su_tiem_ke_don (ma_chi_tiet, ma_ho_so, ma_nhan_vien, ma_vac_xin, loai_ban_ghi, thoi_gian_tiem,
                                 dia_diem, lieu_luong, phan_ung_sau_tiem, thoi_gian_tiem_tiep_theo) VALUES
(1, 1, 2, 4, 'TIEM', '2025-05-10 09:00:00', 'Trung tâm tiêm chủng Q.10, TP.HCM', '1 ml',   'Không có phản ứng',       '2025-06-10 09:00:00'),
(2, 1, 2, 4, 'TIEM', '2025-06-10 09:30:00', 'Trung tâm tiêm chủng Q.10, TP.HCM', '1 ml',   'Đau nhẹ chỗ tiêm',        '2025-11-10 09:00:00'),
(3, 3, 2, 3, 'TIEM', '2020-01-15 08:30:00', 'Trạm y tế phường 4, Q.3, TP.HCM',   '0,5 ml', 'Sốt nhẹ 38°C trong 1 ngày', '2020-03-15 08:00:00'),
(4, 2, 2, 1, 'KE_DON', '2025-10-02 10:00:00', 'Trung tâm tiêm chủng Q.10, TP.HCM', '0,5 ml', 'Kê đơn paracetamol nếu sốt', NULL);

/* ---------- 14. thong_tin_dich_benh ---------- */
INSERT INTO thong_tin_dich_benh (ma_dich_benh, ma_vac_xin_phong, thoi_diem_khao_sat, dia_chi, loai_benh_dich,
                                 so_nguoi_bi_nhiem, duong_lay_nhiem, tac_hai_suc_khoe, ghi_chu) VALUES
(1, 1, '2026-11-30', 'TP.HCM',  'Cúm A/H3N2', 1250, 'Giọt bắn đường hô hấp',  'Sốt cao, viêm phổi ở người già và trẻ nhỏ', 'Gia tăng vào mùa lạnh'),
(2, 5, '2026-10-15', 'Hà Nội',  'Thủy đậu',   340,  'Tiếp xúc trực tiếp, hô hấp', 'Phát ban, nhiễm trùng da, viêm não (hiếm)', 'Bùng phát tại trường học'),
(3, 4, '2026-09-01', 'Toàn quốc', 'Viêm gan B', 8000, 'Máu, quan hệ tình dục, mẹ sang con', 'Xơ gan, ung thư gan', 'Bệnh mạn tính phổ biến');

/* ---------- 15. giao_dich_khach_hang ---------- */
INSERT INTO giao_dich_khach_hang (ma_giao_dich_khach_hang, ma_nguoi_dung, ma_nhan_vien, ma_vac_xin,
                                  ma_hoa_don, ngay_giao_dich, so_luong, gia) VALUES
(1, 1, 5, 4, 'HDKH-2025-0101', '2025-05-10 08:50:00', 1, 220000.00),
(2, 1, 5, 4, 'HDKH-2025-0158', '2025-06-10 09:20:00', 1, 220000.00),
(3, 2, 5, 1, 'HDKH-2025-0342', '2025-10-02 09:45:00', 1, 356000.00);

/* ---------- 16. phan_hoi_sau_tiem ---------- */
INSERT INTO phan_hoi_sau_tiem (ma_phan_hoi, ma_nguoi_dung, ma_vac_xin, thoi_gian_tiem, dia_diem_tiem,
                               nhan_vien_phu_trach, ket_qua_trieu_chung, ngay_gui) VALUES
(1, 1, 4, '2025-06-10 09:30:00', 'Trung tâm tiêm chủng Q.10, TP.HCM', 'Trần Thị Lan', 'Đau nhẹ chỗ tiêm, hết sau 1 ngày', '2025-06-11 20:00:00'),
(2, 3, 3, '2020-01-15 08:30:00', 'Trạm y tế phường 4, Q.3, TP.HCM',   'Trần Thị Lan', 'Bé sốt nhẹ, quấy khóc buổi tối',  '2020-01-15 21:30:00');

/* ---------- 17. nhac_lich_tiem ---------- */
INSERT INTO nhac_lich_tiem (ma_nhac_lich, ma_nguoi_dung, ma_nhan_vien, email, thoi_gian_gui, trang_thai_gui) VALUES
(1, 1, 4, 'an.nguyen@example.com', '2026-12-18 08:00:00', 'CHO_GUI'),
(2, 2, 4, 'binh.tran@example.com', '2026-12-20 08:00:00', 'CHO_GUI'),
(3, 1, 4, 'an.nguyen@example.com', '2025-11-08 08:00:00', 'DA_GUI');

/* ---------- 18. loai_phan_hoi ---------- */
INSERT INTO loai_phan_hoi (ma_loai_phan_hoi, ten_phan_hoi) VALUES
(1, 'Góp ý dịch vụ'),
(2, 'Khiếu nại'),
(3, 'Báo lỗi hệ thống');

/* ---------- 19. phan_hoi_cap_cao ---------- */
INSERT INTO phan_hoi_cap_cao (ma_phan_hoi_cap_cao, ma_nguoi_dung, ma_loai_phan_hoi, noi_dung, ngay_gui) VALUES
(1, 2, 1, 'Nên có thêm khung giờ tiêm buổi tối cho người đi làm.',      '2026-11-20 21:10:00'),
(2, 4, 2, 'Tôi bị khoá tài khoản nhưng không nhận được thông báo lý do.', '2026-12-09 16:30:00');

/* ---------- 20. thac_mac_tu_van ---------- */
INSERT INTO thac_mac_tu_van (ma_cau_hoi, ma_nguoi_dung, ma_nhan_vien, email, noi_dung_cau_hoi, noi_dung_tra_loi, ngay_tao, la_cau_hoi_thuong_gap) VALUES
(1, 2, 4,    'binh.tran@example.com', 'Đang cho con bú có tiêm HPV được không?', 'Nên hoãn tiêm HPV đến khi ngừng cho con bú, vui lòng tham khảo bác sĩ.', '2026-12-01 10:00:00', true),
(2, 3, 4,    'chi.le@example.com',    'Bé 7 tuổi đã tiêm thủy đậu 1 mũi, có cần tiêm nhắc không?', 'Có, nên tiêm mũi 2 cách mũi 1 ít nhất 3 tháng.', '2026-12-05 19:20:00', true),
(3, NULL, NULL, 'khach.vanglai@example.com', 'Trung tâm có làm việc ngày Chủ nhật không?', NULL, '2026-12-14 08:45:00', false);

/* ---------- Dong bo bo dem IDENTITY sau khi chen ma co dinh ---------- */
SELECT setval(pg_get_serial_sequence('vai_tro', 'ma_vai_tro'), (SELECT MAX(ma_vai_tro) FROM vai_tro));
SELECT setval(pg_get_serial_sequence('tai_khoan', 'ma_tai_khoan'), (SELECT MAX(ma_tai_khoan) FROM tai_khoan));
SELECT setval(pg_get_serial_sequence('nhan_vien', 'ma_nhan_vien'), (SELECT MAX(ma_nhan_vien) FROM nhan_vien));
SELECT setval(pg_get_serial_sequence('nguoi_dung', 'ma_nguoi_dung'), (SELECT MAX(ma_nguoi_dung) FROM nguoi_dung));
SELECT setval(pg_get_serial_sequence('nha_cung_cap', 'ma_nha_cung_cap'), (SELECT MAX(ma_nha_cung_cap) FROM nha_cung_cap));
SELECT setval(pg_get_serial_sequence('vac_xin', 'ma_vac_xin'), (SELECT MAX(ma_vac_xin) FROM vac_xin));
SELECT setval(pg_get_serial_sequence('kho_vac_xin', 'ma_lo_kho'), (SELECT MAX(ma_lo_kho) FROM kho_vac_xin));
SELECT setval(pg_get_serial_sequence('phieu_nhap_xuat_kho', 'ma_phieu_kho'), (SELECT MAX(ma_phieu_kho) FROM phieu_nhap_xuat_kho));
SELECT setval(pg_get_serial_sequence('giao_dich_nha_cung_cap', 'ma_giao_dich_nha_cung_cap'), (SELECT MAX(ma_giao_dich_nha_cung_cap) FROM giao_dich_nha_cung_cap));
SELECT setval(pg_get_serial_sequence('lich_tiem_chung', 'ma_lich_tiem'), (SELECT MAX(ma_lich_tiem) FROM lich_tiem_chung));
SELECT setval(pg_get_serial_sequence('dang_ky_tiem', 'ma_dang_ky'), (SELECT MAX(ma_dang_ky) FROM dang_ky_tiem));
SELECT setval(pg_get_serial_sequence('ho_so_benh_an', 'ma_ho_so'), (SELECT MAX(ma_ho_so) FROM ho_so_benh_an));
SELECT setval(pg_get_serial_sequence('lich_su_tiem_ke_don', 'ma_chi_tiet'), (SELECT MAX(ma_chi_tiet) FROM lich_su_tiem_ke_don));
SELECT setval(pg_get_serial_sequence('thong_tin_dich_benh', 'ma_dich_benh'), (SELECT MAX(ma_dich_benh) FROM thong_tin_dich_benh));
SELECT setval(pg_get_serial_sequence('giao_dich_khach_hang', 'ma_giao_dich_khach_hang'), (SELECT MAX(ma_giao_dich_khach_hang) FROM giao_dich_khach_hang));
SELECT setval(pg_get_serial_sequence('phan_hoi_sau_tiem', 'ma_phan_hoi'), (SELECT MAX(ma_phan_hoi) FROM phan_hoi_sau_tiem));
SELECT setval(pg_get_serial_sequence('nhac_lich_tiem', 'ma_nhac_lich'), (SELECT MAX(ma_nhac_lich) FROM nhac_lich_tiem));
SELECT setval(pg_get_serial_sequence('loai_phan_hoi', 'ma_loai_phan_hoi'), (SELECT MAX(ma_loai_phan_hoi) FROM loai_phan_hoi));
SELECT setval(pg_get_serial_sequence('phan_hoi_cap_cao', 'ma_phan_hoi_cap_cao'), (SELECT MAX(ma_phan_hoi_cap_cao) FROM phan_hoi_cap_cao));
SELECT setval(pg_get_serial_sequence('thac_mac_tu_van', 'ma_cau_hoi'), (SELECT MAX(ma_cau_hoi) FROM thac_mac_tu_van));

COMMIT;
