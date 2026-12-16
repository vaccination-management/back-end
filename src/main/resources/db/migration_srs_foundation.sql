USE QuanLyTiemChung;
GO

SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @matKhau NVARCHAR(255) = N'$2a$10$2fnVuR9Qm5LCqS8sADSubOIwYm/D3fVAiiYLunVzW/tAIlD9gEW7G';
DECLARE @nvYTe BIGINT = (SELECT ma_vai_tro FROM vai_tro WHERE ten_vai_tro = N'NV_Y_TE');
DECLARE @nvKho BIGINT = (SELECT ma_vai_tro FROM vai_tro WHERE ten_vai_tro = N'NV_KHO');
DECLARE @nvTaiChinh BIGINT = (SELECT ma_vai_tro FROM vai_tro WHERE ten_vai_tro = N'NV_TAI_CHINH');
DECLARE @nvHoTro BIGINT = (SELECT ma_vai_tro FROM vai_tro WHERE ten_vai_tro = N'NV_HO_TRO');

IF @nvYTe IS NULL OR @nvKho IS NULL OR @nvTaiChinh IS NULL OR @nvHoTro IS NULL
    THROW 50001, N'Chua co du 4 vai tro nhan vien moi. Hay chay ung dung 1 lan truoc khi chay script nay.', 1;

UPDATE tai_khoan SET ma_vai_tro = @nvKho
WHERE ten_dang_nhap = N'nv.minh'
  AND ma_vai_tro IN (SELECT ma_vai_tro FROM vai_tro WHERE ten_vai_tro = N'NHAN_VIEN');

UPDATE tai_khoan SET ma_vai_tro = @nvYTe
WHERE ma_vai_tro IN (SELECT ma_vai_tro FROM vai_tro WHERE ten_vai_tro = N'NHAN_VIEN');

UPDATE vai_tro SET thoi_gian_xoa = SYSDATETIME()
WHERE ten_vai_tro = N'NHAN_VIEN' AND thoi_gian_xoa IS NULL;

IF NOT EXISTS (SELECT 1 FROM tai_khoan WHERE ten_dang_nhap = N'nv.hoa')
BEGIN
    INSERT INTO tai_khoan (ma_vai_tro, ten_dang_nhap, email, mat_khau, trang_thai)
    VALUES (@nvHoTro, N'nv.hoa', N'nv.hoa@example.com', @matKhau, N'HOAT_DONG');
    INSERT INTO nhan_vien (ma_tai_khoan, ho_ten, cmnd, dia_chi, mo_ta)
    VALUES (SCOPE_IDENTITY(), N'Phạm Thị Hoa', N'079093000004', N'17 Hoàng Văn Thụ, Tân Bình, TP.HCM', N'Nhân viên hỗ trợ khách hàng');
END;

IF NOT EXISTS (SELECT 1 FROM tai_khoan WHERE ten_dang_nhap = N'nv.tuan')
BEGIN
    INSERT INTO tai_khoan (ma_vai_tro, ten_dang_nhap, email, mat_khau, trang_thai)
    VALUES (@nvTaiChinh, N'nv.tuan', N'nv.tuan@example.com', @matKhau, N'HOAT_DONG');
    INSERT INTO nhan_vien (ma_tai_khoan, ho_ten, cmnd, dia_chi, mo_ta)
    VALUES (SCOPE_IDENTITY(), N'Đỗ Minh Tuấn', N'079094000005', N'52 Nguyễn Thị Minh Khai, Q.1, TP.HCM', N'Nhân viên tài chính - thu ngân');
END;

IF COL_LENGTH('vac_xin', 'han_su_dung') IS NOT NULL
BEGIN
    EXEC (N'UPDATE k SET han_su_dung = v.han_su_dung
            FROM kho_vac_xin k JOIN vac_xin v ON v.ma_vac_xin = k.ma_vac_xin
            WHERE k.han_su_dung IS NULL');
    EXEC (N'ALTER TABLE vac_xin DROP COLUMN han_su_dung');
END;

IF COL_LENGTH('vac_xin', 'tinh_trang') IS NOT NULL
    EXEC (N'ALTER TABLE vac_xin DROP COLUMN tinh_trang');

UPDATE vac_xin SET gia_ban = 356000.00  WHERE so_giay_phep = N'QLVX-1001-26' AND gia_ban IS NULL;
UPDATE vac_xin SET gia_ban = 2950000.00 WHERE so_giay_phep = N'QLVX-1002-26' AND gia_ban IS NULL;
UPDATE vac_xin SET gia_ban = 1050000.00 WHERE so_giay_phep = N'QLVX-1003-26' AND gia_ban IS NULL;
UPDATE vac_xin SET gia_ban = 220000.00  WHERE so_giay_phep = N'QLVX-1004-26' AND gia_ban IS NULL;
UPDATE vac_xin SET gia_ban = 870000.00  WHERE so_giay_phep = N'QLVX-1005-26' AND gia_ban IS NULL;
UPDATE vac_xin SET don_vi_tinh = N'Liều' WHERE don_vi_tinh IS NULL;

UPDATE nguoi_dung SET nguoi_giam_ho = N'Lê Văn Hùng (cha)'
WHERE so_dien_thoai = N'0987654321' AND nguoi_giam_ho IS NULL;

UPDATE thac_mac_tu_van SET la_cau_hoi_thuong_gap = 1
WHERE noi_dung_tra_loi IS NOT NULL
  AND noi_dung_cau_hoi IN (N'Đang cho con bú có tiêm HPV được không?',
                           N'Bé 7 tuổi đã tiêm thủy đậu 1 mũi, có cần tiêm nhắc không?');

COMMIT TRANSACTION;
GO
