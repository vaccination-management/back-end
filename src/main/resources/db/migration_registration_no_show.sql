SET QUOTED_IDENTIFIER ON;
SET NOCOUNT ON;

DECLARE @constraint sysname;
DECLARE @definition nvarchar(max);

SELECT @constraint = cc.name, @definition = cc.definition
FROM sys.check_constraints cc
JOIN sys.columns c ON c.object_id = cc.parent_object_id AND c.column_id = cc.parent_column_id
WHERE cc.parent_object_id = OBJECT_ID('dang_ky_tiem') AND c.name = 'trang_thai';

IF @constraint IS NOT NULL AND @definition NOT LIKE '%VANG_MAT%'
BEGIN
    EXEC('ALTER TABLE dang_ky_tiem DROP CONSTRAINT ' + @constraint);
    SET @constraint = NULL;
END;

IF @constraint IS NULL
BEGIN
    ALTER TABLE dang_ky_tiem ADD CONSTRAINT ck_dang_ky_tiem_trang_thai
        CHECK (trang_thai IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'DA_TIEM', 'DA_HUY', 'VANG_MAT'));
END;
