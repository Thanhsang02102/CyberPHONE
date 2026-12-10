-- CODE0072 NON-DESTRUCTIVE SQL SERVER DEV UPGRADE; run on local Cyberphone_DATN_CODE0083 only.
-- BACK UP before running; do NOT run 00_SETUP_ALL_DEV.sql again on existing populated DB.
USE [Cyberphone_DATN_CODE0083];
GO
SET XACT_ABORT ON;
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083' THROW 51201,'Wrong database selected',1;
BEGIN TRANSACTION;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_AppUser_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_AppUser BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[AppUser]);
    DECLARE @sql_AppUser NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_AppUser_Id] AS BIGINT START WITH '+CAST(@start_AppUser AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_AppUser);
END;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_Customer_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_Customer BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[Customer]);
    DECLARE @sql_Customer NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_Customer_Id] AS BIGINT START WITH '+CAST(@start_Customer AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_Customer);
END;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_AuthSession_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_AuthSession BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[AuthSession]);
    DECLARE @sql_AuthSession NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_AuthSession_Id] AS BIGINT START WITH '+CAST(@start_AuthSession AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_AuthSession);
END;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_Category_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_Category BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[Category]);
    DECLARE @sql_Category NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_Category_Id] AS BIGINT START WITH '+CAST(@start_Category AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_Category);
END;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_Product_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_Product BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[Product]);
    DECLARE @sql_Product NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_Product_Id] AS BIGINT START WITH '+CAST(@start_Product AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_Product);
END;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_ProductVariant_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_ProductVariant BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[ProductVariant]);
    DECLARE @sql_ProductVariant NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_ProductVariant_Id] AS BIGINT START WITH '+CAST(@start_ProductVariant AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_ProductVariant);
END;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_ProductImage_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
    DECLARE @start_ProductImage BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[ProductImage]);
    DECLARE @sql_ProductImage NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_ProductImage_Id] AS BIGINT START WITH '+CAST(@start_ProductImage AS NVARCHAR(20))+N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@sql_ProductImage);
END;
-- Avoid overwriting any existing role, never create an ADMIN account by default.
IF NOT EXISTS (SELECT 1 FROM [dbo].[Role] WHERE [code] = 'CUSTOMER')
    INSERT INTO [dbo].[Role]([id],[code],[name]) SELECT ISNULL(MAX([id]),0)+1, 'CUSTOMER', N'Khách hàng' FROM [dbo].[Role];
IF NOT EXISTS (SELECT 1 FROM [dbo].[Role] WHERE [code] = 'ADMIN')
    INSERT INTO [dbo].[Role]([id],[code],[name]) SELECT ISNULL(MAX([id]),0)+1, 'ADMIN', N'Quản trị' FROM [dbo].[Role];
IF NOT EXISTS (SELECT 1 FROM [dbo].[Role] WHERE [code] = 'MANAGER')
    INSERT INTO [dbo].[Role]([id],[code],[name]) SELECT ISNULL(MAX([id]),0)+1, 'MANAGER', N'Quản lý' FROM [dbo].[Role];
IF NOT EXISTS (SELECT 1 FROM [dbo].[Role] WHERE [code] = 'SALES')
    INSERT INTO [dbo].[Role]([id],[code],[name]) SELECT ISNULL(MAX([id]),0)+1, 'SALES', N'Nhân viên bán hàng' FROM [dbo].[Role];
IF NOT EXISTS (SELECT 1 FROM [dbo].[Role] WHERE [code] = 'WAREHOUSE')
    INSERT INTO [dbo].[Role]([id],[code],[name]) SELECT ISNULL(MAX([id]),0)+1, 'WAREHOUSE', N'Nhân viên kho' FROM [dbo].[Role];
COMMIT TRANSACTION;
PRINT 'CODE0072 sequences and reference roles ready';
GO
