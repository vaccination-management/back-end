/* =====================================================================
   DU LIEU MAU - QuanLyTiemChung (SQL Server)
   - Chay SAU KHI Hibernate da tao bang (chay app 1 lan voi ddl-auto=update)
   - Mat khau tat ca tai khoan: 123456  (BCrypt hash)
   - Chen theo thu tu khoa ngoai: bang cha truoc, bang con sau
   - Toan bo script chay trong 1 transaction: loi o dau thi huy het
   ===================================================================== */
USE QuanLyTiemChung;
GO

-- Bat buoc: Hibernate tao unique filtered index cho cot nullable (ma_tai_khoan, cmnd)
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
SET XACT_ABORT ON;
BEGIN TRANSACTION;

/* ---------- 1. vai_tro ---------- */
-- RoleDataInitializer da tao san 6 vai tro (ma ngau nhien) khi app khoi dong lan dau: xoa de chen lai voi ma co dinh.
-- Neu DB da co tai khoan thi lenh nay loi khoa ngoai va ca script bi huy (chi chay tren DB rong).
DELETE FROM vai_tro;
SET IDENTITY_INSERT vai_tro ON;
INSERT INTO vai_tro (ma_vai_tro, ten_vai_tro, mo_ta) VALUES
(1, N'ADMIN',        N'Quản trị hệ thống'),
(2, N'NV_Y_TE',      N'Nhân viên y tế: hồ sơ bệnh án, tiêm chủng, kê đơn'),
(3, N'NGUOI_DUNG',   N'Khách hàng đăng ký tiêm chủng'),
(4, N'NV_KHO',       N'Nhân viên quản lý kho vắc xin'),
(5, N'NV_TAI_CHINH', N'Nhân viên tài chính: giá vắc xin, giao dịch, thu chi'),
(6, N'NV_HO_TRO',    N'Nhân viên hỗ trợ khách hàng: tạo tài khoản, nhắc lịch, tư vấn');
SET IDENTITY_INSERT vai_tro OFF;

/* ---------- 2. tai_khoan ---------- */
SET IDENTITY_INSERT tai_khoan ON;
INSERT INTO tai_khoan (ma_tai_khoan, ma_vai_tro, ten_dang_nhap, email, mat_khau, trang_thai) VALUES
(1, 1, N'admin',      N'admin@example.com',     N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(2, 2, N'nv.lan',     N'nv.lan@example.com',    N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(3, 4, N'nv.minh',    N'nv.minh@example.com',   N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(4, 3, N'an.nguyen',  N'an.nguyen@example.com', N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(5, 3, N'binh.tran',  N'binh.tran@example.com', N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(6, 3, N'chi.le',     N'chi.le@example.com',    N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(7, 3, N'dung.pham',  N'dung.pham@example.com', N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'BI_KHOA'),
(8, 6, N'nv.hoa',     N'nv.hoa@example.com',    N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG'),
(9, 5, N'nv.tuan',    N'nv.tuan@example.com',   N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G', N'HOAT_DONG');
SET IDENTITY_INSERT tai_khoan OFF;

/* ---------- 3. nhan_vien ---------- */
SET IDENTITY_INSERT nhan_vien ON;
INSERT INTO nhan_vien (ma_nhan_vien, ma_tai_khoan, ho_ten, cmnd, dia_chi, mo_ta) VALUES
(1, 1, N'Nguyễn Văn Quản', N'079090000001', N'12 Lý Thường Kiệt, Q.10, TP.HCM',  N'Quản trị viên hệ thống'),
(2, 2, N'Trần Thị Lan',    N'079091000002', N'45 Nguyễn Trãi, Q.5, TP.HCM',       N'Điều dưỡng phụ trách tiêm chủng'),
(3, 3, N'Lê Văn Minh',     N'079092000003', N'88 Cách Mạng Tháng 8, Q.3, TP.HCM', N'Nhân viên quản lý kho vắc xin'),
(4, 8, N'Phạm Thị Hoa',    N'079093000004', N'17 Hoàng Văn Thụ, Tân Bình, TP.HCM', N'Nhân viên hỗ trợ khách hàng'),
(5, 9, N'Đỗ Minh Tuấn',    N'079094000005', N'52 Nguyễn Thị Minh Khai, Q.1, TP.HCM', N'Nhân viên tài chính - thu ngân');
SET IDENTITY_INSERT nhan_vien OFF;

/* ---------- 4. nguoi_dung ---------- */
SET IDENTITY_INSERT nguoi_dung ON;
INSERT INTO nguoi_dung (ma_nguoi_dung, ma_tai_khoan, ho_ten, ngay_sinh, gioi_tinh, dia_chi, so_dien_thoai, nguoi_giam_ho) VALUES
(1, 4, N'Nguyễn Văn An',  '1995-03-12', N'NAM', N'23 Lê Lợi, Q.1, TP.HCM',          N'0901234567', NULL),
(2, 5, N'Trần Thị Bình',  '1998-07-25', N'NU',  N'156 Võ Văn Tần, Q.3, TP.HCM',     N'0912345678', NULL),
(3, 6, N'Lê Minh Chi',    '2019-11-02', N'NU',  N'9 Phan Xích Long, Phú Nhuận, TP.HCM', N'0987654321', N'Lê Văn Hùng (cha)'),
(4, 7, N'Phạm Quốc Dũng', '1985-01-30', N'NAM', N'301 Điện Biên Phủ, Bình Thạnh, TP.HCM', N'0934567890', NULL);
SET IDENTITY_INSERT nguoi_dung OFF;

/* ---------- 5. nha_cung_cap ---------- */
SET IDENTITY_INSERT nha_cung_cap ON;
INSERT INTO nha_cung_cap (ma_nha_cung_cap, ten_nha_cung_cap, so_dien_thoai, email, dia_chi) VALUES
(1, N'Công ty CP Dược phẩm An Khang',      N'02838123456', N'lienhe@ankhangpharma.vn', N'KCN Tân Bình, TP.HCM'),
(2, N'Công ty TNHH Sinh phẩm Phương Nam',  N'02839876543', N'sales@phuongnambio.vn',   N'Q.7, TP.HCM'),
(3, N'Công ty CP Vật tư Y tế Hà Thành',    N'02437654321', N'info@hathanhmed.vn',      N'Cầu Giấy, Hà Nội');
SET IDENTITY_INSERT nha_cung_cap OFF;

/* ---------- 6. vac_xin ---------- */
SET IDENTITY_INSERT vac_xin ON;
INSERT INTO vac_xin (ma_vac_xin, ten_vac_xin, loai_vac_xin, phong_tri_benh, so_giay_phep, nuoc_san_xuat,
                     ham_luong, dieu_kien_bao_quan, do_tuoi_tiem_chung, gia_ban, don_vi_tinh) VALUES
(1, N'Vaxigrip Tetra', N'Vắc xin bất hoạt',   N'Cúm mùa (4 chủng)',           N'QLVX-1001-26', N'Pháp', N'0,5 ml/liều', N'2°C - 8°C, tránh ánh sáng', N'Từ 6 tháng tuổi',  356000.00,  N'Liều'),
(2, N'Gardasil 9',     N'Vắc xin tái tổ hợp', N'Ung thư cổ tử cung, HPV',     N'QLVX-1002-26', N'Mỹ',   N'0,5 ml/liều', N'2°C - 8°C, không đông băng', N'9 - 45 tuổi',     2950000.00, N'Liều'),
(3, N'Hexaxim',        N'Vắc xin phối hợp',   N'6 bệnh: bạch hầu, ho gà, uốn ván, bại liệt, Hib, viêm gan B', N'QLVX-1003-26', N'Pháp', N'0,5 ml/liều', N'2°C - 8°C', N'Từ 2 tháng tuổi', 1050000.00, N'Liều'),
(4, N'Engerix-B',      N'Vắc xin tái tổ hợp', N'Viêm gan B',                  N'QLVX-1004-26', N'Bỉ',   N'1 ml/liều',   N'2°C - 8°C', N'Mọi lứa tuổi',     220000.00,  N'Liều'),
(5, N'Varivax',        N'Vắc xin sống giảm độc lực', N'Thủy đậu',             N'QLVX-1005-26', N'Mỹ',   N'0,5 ml/liều', N'2°C - 8°C', N'Từ 12 tháng tuổi', 870000.00,  N'Liều');
SET IDENTITY_INSERT vac_xin OFF;

/* ---------- 7. kho_vac_xin ---------- */
SET IDENTITY_INSERT kho_vac_xin ON;
INSERT INTO kho_vac_xin (ma_lo_kho, ma_vac_xin, so_lo, ngay_nhan, han_su_dung, so_luong_ton) VALUES
(1, 1, N'VXG-2610A', '2026-10-05', '2027-06-30', 180),
(2, 2, N'GDS-2609B', '2026-09-20', '2028-01-31', 95),
(3, 3, N'HXM-2611C', '2026-11-12', '2027-09-30', 120),
(4, 4, N'EGB-2608D', '2026-08-15', '2027-12-31', 8),
(5, 5, N'VRV-2605E', '2026-05-10', '2027-03-31', 0);
SET IDENTITY_INSERT kho_vac_xin OFF;

/* ---------- 8. phieu_nhap_xuat_kho ---------- */
SET IDENTITY_INSERT phieu_nhap_xuat_kho ON;
INSERT INTO phieu_nhap_xuat_kho (ma_phieu_kho, ma_lo_kho, ma_nhan_vien, loai_phieu, ngay_thuc_hien, so_luong, don_gia_nhap) VALUES
(1, 1, 3, N'NHAP', '2026-10-05 09:00:00', 200, 280000.00),
(2, 2, 3, N'NHAP', '2026-09-20 10:30:00', 100, 2450000.00),
(3, 3, 3, N'NHAP', '2026-11-12 08:15:00', 120, 950000.00),
(4, 1, 3, N'XUAT', '2026-12-01 14:00:00', 20,  NULL);
SET IDENTITY_INSERT phieu_nhap_xuat_kho OFF;

/* ---------- 9. giao_dich_nha_cung_cap ---------- */
SET IDENTITY_INSERT giao_dich_nha_cung_cap ON;
INSERT INTO giao_dich_nha_cung_cap (ma_giao_dich_nha_cung_cap, ma_nha_cung_cap, ma_vac_xin, ma_nhan_vien,
                                    ma_hoa_don, ngay_giao_dich, so_luong, gia) VALUES
(1, 1, 1, 5, N'HDNCC-2026-0001', '2026-10-03 15:00:00', 200, 56000000.00),
(2, 2, 2, 5, N'HDNCC-2026-0002', '2026-09-18 11:00:00', 100, 245000000.00),
(3, 1, 3, 5, N'HDNCC-2026-0003', '2026-11-10 09:30:00', 120, 114000000.00);
SET IDENTITY_INSERT giao_dich_nha_cung_cap OFF;

/* ---------- 10. lich_tiem_chung ---------- */
SET IDENTITY_INSERT lich_tiem_chung ON;
INSERT INTO lich_tiem_chung (ma_lich_tiem, ma_vac_xin, ma_nhan_vien, thoi_gian_tiem, dia_diem,
                             so_luong_du_kien, do_tuoi_khuyen_nghi, ghi_chu) VALUES
(1, 1, 2, '2026-12-20 08:00:00', N'Trung tâm tiêm chủng Q.10, TP.HCM', 50, N'Từ 6 tháng tuổi',  N'Đợt tiêm cúm mùa đông'),
(2, 2, 2, '2026-12-22 13:30:00', N'Trung tâm tiêm chủng Q.10, TP.HCM', 30, N'9 - 45 tuổi',     N'Mũi 1 HPV'),
(3, 3, 2, '2027-01-05 08:00:00', N'Trạm y tế phường 4, Q.3, TP.HCM',   40, N'Từ 2 tháng tuổi', N'Tiêm cho trẻ nhỏ');
SET IDENTITY_INSERT lich_tiem_chung OFF;

/* ---------- 11. dang_ky_tiem ---------- */
SET IDENTITY_INSERT dang_ky_tiem ON;
INSERT INTO dang_ky_tiem (ma_dang_ky, ma_nguoi_dung, ma_lich_tiem, ma_vac_xin, ngay_dang_ky, so_luong, trang_thai) VALUES
(1, 1, 1, 1, '2026-12-10 09:12:00', 1, N'DA_XAC_NHAN'),
(2, 2, 2, 2, '2026-12-11 20:45:00', 1, N'CHO_XAC_NHAN'),
(3, 3, 3, 3, '2026-12-12 07:30:00', 1, N'CHO_XAC_NHAN'),
(4, 4, 1, 1, '2026-12-09 16:00:00', 1, N'DA_HUY');
SET IDENTITY_INSERT dang_ky_tiem OFF;

/* ---------- 12. ho_so_benh_an ---------- */
SET IDENTITY_INSERT ho_so_benh_an ON;
INSERT INTO ho_so_benh_an (ma_ho_so, ma_nguoi_dung, ma_nhan_vien, ngay_lap, ghi_chu) VALUES
(1, 1, 2, '2025-05-10', N'Không có tiền sử dị ứng'),
(2, 2, 2, '2025-08-21', N'Dị ứng nhẹ với penicillin'),
(3, 3, 2, '2020-01-15', N'Trẻ em, theo dõi lịch tiêm định kỳ'),
(4, 4, 2, '2026-02-03', N'Tăng huyết áp, đang dùng thuốc');
SET IDENTITY_INSERT ho_so_benh_an OFF;

/* ---------- 13. lich_su_tiem_ke_don ---------- */
SET IDENTITY_INSERT lich_su_tiem_ke_don ON;
INSERT INTO lich_su_tiem_ke_don (ma_chi_tiet, ma_ho_so, ma_nhan_vien, ma_vac_xin, loai_ban_ghi, thoi_gian_tiem,
                                 dia_diem, lieu_luong, phan_ung_sau_tiem, thoi_gian_tiem_tiep_theo) VALUES
(1, 1, 2, 4, N'TIEM', '2025-05-10 09:00:00', N'Trung tâm tiêm chủng Q.10, TP.HCM', N'1 ml',   N'Không có phản ứng',       '2025-06-10 09:00:00'),
(2, 1, 2, 4, N'TIEM', '2025-06-10 09:30:00', N'Trung tâm tiêm chủng Q.10, TP.HCM', N'1 ml',   N'Đau nhẹ chỗ tiêm',        '2025-11-10 09:00:00'),
(3, 3, 2, 3, N'TIEM', '2020-01-15 08:30:00', N'Trạm y tế phường 4, Q.3, TP.HCM',   N'0,5 ml', N'Sốt nhẹ 38°C trong 1 ngày', '2020-03-15 08:00:00'),
(4, 2, 2, 1, N'KE_DON', '2025-10-02 10:00:00', N'Trung tâm tiêm chủng Q.10, TP.HCM', N'0,5 ml', N'Kê đơn paracetamol nếu sốt', NULL);
SET IDENTITY_INSERT lich_su_tiem_ke_don OFF;

/* ---------- 14. thong_tin_dich_benh ---------- */
SET IDENTITY_INSERT thong_tin_dich_benh ON;
INSERT INTO thong_tin_dich_benh (ma_dich_benh, ma_vac_xin_phong, thoi_diem_khao_sat, dia_chi, loai_benh_dich,
                                 so_nguoi_bi_nhiem, duong_lay_nhiem, tac_hai_suc_khoe, ghi_chu) VALUES
(1, 1, '2026-11-30', N'TP.HCM',  N'Cúm A/H3N2', 1250, N'Giọt bắn đường hô hấp',  N'Sốt cao, viêm phổi ở người già và trẻ nhỏ', N'Gia tăng vào mùa lạnh'),
(2, 5, '2026-10-15', N'Hà Nội',  N'Thủy đậu',   340,  N'Tiếp xúc trực tiếp, hô hấp', N'Phát ban, nhiễm trùng da, viêm não (hiếm)', N'Bùng phát tại trường học'),
(3, 4, '2026-09-01', N'Toàn quốc', N'Viêm gan B', 8000, N'Máu, quan hệ tình dục, mẹ sang con', N'Xơ gan, ung thư gan', N'Bệnh mạn tính phổ biến');
SET IDENTITY_INSERT thong_tin_dich_benh OFF;

/* ---------- 15. giao_dich_khach_hang ---------- */
SET IDENTITY_INSERT giao_dich_khach_hang ON;
INSERT INTO giao_dich_khach_hang (ma_giao_dich_khach_hang, ma_nguoi_dung, ma_nhan_vien, ma_vac_xin,
                                  ma_hoa_don, ngay_giao_dich, so_luong, gia) VALUES
(1, 1, 5, 4, N'HDKH-2025-0101', '2025-05-10 08:50:00', 1, 220000.00),
(2, 1, 5, 4, N'HDKH-2025-0158', '2025-06-10 09:20:00', 1, 220000.00),
(3, 2, 5, 1, N'HDKH-2025-0342', '2025-10-02 09:45:00', 1, 356000.00);
SET IDENTITY_INSERT giao_dich_khach_hang OFF;

/* ---------- 16. phan_hoi_sau_tiem ---------- */
SET IDENTITY_INSERT phan_hoi_sau_tiem ON;
INSERT INTO phan_hoi_sau_tiem (ma_phan_hoi, ma_nguoi_dung, ma_vac_xin, thoi_gian_tiem, dia_diem_tiem,
                               nhan_vien_phu_trach, ket_qua_trieu_chung, ngay_gui) VALUES
(1, 1, 4, '2025-06-10 09:30:00', N'Trung tâm tiêm chủng Q.10, TP.HCM', N'Trần Thị Lan', N'Đau nhẹ chỗ tiêm, hết sau 1 ngày', '2025-06-11 20:00:00'),
(2, 3, 3, '2020-01-15 08:30:00', N'Trạm y tế phường 4, Q.3, TP.HCM',   N'Trần Thị Lan', N'Bé sốt nhẹ, quấy khóc buổi tối',  '2020-01-15 21:30:00');
SET IDENTITY_INSERT phan_hoi_sau_tiem OFF;

/* ---------- 17. nhac_lich_tiem ---------- */
SET IDENTITY_INSERT nhac_lich_tiem ON;
INSERT INTO nhac_lich_tiem (ma_nhac_lich, ma_nguoi_dung, ma_nhan_vien, email, thoi_gian_gui, trang_thai_gui) VALUES
(1, 1, 4, N'an.nguyen@example.com', '2026-12-18 08:00:00', N'CHO_GUI'),
(2, 2, 4, N'binh.tran@example.com', '2026-12-20 08:00:00', N'CHO_GUI'),
(3, 1, 4, N'an.nguyen@example.com', '2025-11-08 08:00:00', N'DA_GUI');
SET IDENTITY_INSERT nhac_lich_tiem OFF;

/* ---------- 18. loai_phan_hoi ---------- */
SET IDENTITY_INSERT loai_phan_hoi ON;
INSERT INTO loai_phan_hoi (ma_loai_phan_hoi, ten_phan_hoi) VALUES
(1, N'Góp ý dịch vụ'),
(2, N'Khiếu nại'),
(3, N'Báo lỗi hệ thống');
SET IDENTITY_INSERT loai_phan_hoi OFF;

/* ---------- 19. phan_hoi_cap_cao ---------- */
SET IDENTITY_INSERT phan_hoi_cap_cao ON;
INSERT INTO phan_hoi_cap_cao (ma_phan_hoi_cap_cao, ma_nguoi_dung, ma_loai_phan_hoi, noi_dung, ngay_gui) VALUES
(1, 2, 1, N'Nên có thêm khung giờ tiêm buổi tối cho người đi làm.',      '2026-11-20 21:10:00'),
(2, 4, 2, N'Tôi bị khoá tài khoản nhưng không nhận được thông báo lý do.', '2026-12-09 16:30:00');
SET IDENTITY_INSERT phan_hoi_cap_cao OFF;

/* ---------- 20. thac_mac_tu_van ---------- */
SET IDENTITY_INSERT thac_mac_tu_van ON;
INSERT INTO thac_mac_tu_van (ma_cau_hoi, ma_nguoi_dung, ma_nhan_vien, email, noi_dung_cau_hoi, noi_dung_tra_loi, ngay_tao, la_cau_hoi_thuong_gap) VALUES
(1, 2, 4,    N'binh.tran@example.com', N'Đang cho con bú có tiêm HPV được không?', N'Nên hoãn tiêm HPV đến khi ngừng cho con bú, vui lòng tham khảo bác sĩ.', '2026-12-01 10:00:00', 1),
(2, 3, 4,    N'chi.le@example.com',    N'Bé 7 tuổi đã tiêm thủy đậu 1 mũi, có cần tiêm nhắc không?', N'Có, nên tiêm mũi 2 cách mũi 1 ít nhất 3 tháng.', '2026-12-05 19:20:00', 1),
(3, NULL, NULL, N'khach.vanglai@example.com', N'Trung tâm có làm việc ngày Chủ nhật không?', NULL, '2026-12-14 08:45:00', 0);
SET IDENTITY_INSERT thac_mac_tu_van OFF;

COMMIT TRANSACTION;
GO
