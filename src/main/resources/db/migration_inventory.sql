USE QuanLyTiemChung;
GO

IF COL_LENGTH('kho_vac_xin', 'tinh_trang') IS NOT NULL
    ALTER TABLE kho_vac_xin DROP COLUMN tinh_trang;
GO
