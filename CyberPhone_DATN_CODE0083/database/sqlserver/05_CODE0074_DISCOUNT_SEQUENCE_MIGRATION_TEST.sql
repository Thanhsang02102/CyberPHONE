-- CODE0074: non-destructive TEST upgrade; run AFTER 04_CODE0072_SPRINT2_SEQUENCE_MIGRATION_DEV.sql.
-- Only for local Cyberphone_DATN_CODE0083_TEST database. BACK UP before migration. No DROP, no TRUNCATE.
USE [Cyberphone_DATN_CODE0083_TEST];
GO
SET XACT_ABORT ON;
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST' THROW 51274, 'Incorrect TEST database', 1;
IF OBJECT_ID(N'dbo.Discount',N'U') IS NULL THROW 51275, 'Discount table missing. Apply TEST setup first', 1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name=N'Seq_Discount_Id' AND schema_id=SCHEMA_ID('dbo'))
BEGIN
  DECLARE @next BIGINT = (SELECT ISNULL(MAX([id]),0)+1 FROM [dbo].[Discount]);
  DECLARE @command NVARCHAR(MAX) = N'CREATE SEQUENCE [dbo].[Seq_Discount_Id] AS BIGINT START WITH '
    + CAST(@next AS NVARCHAR(20)) + N' INCREMENT BY 1 NO CYCLE;';
  EXEC (@command);
END;
PRINT 'CODE0074 Discount ID sequence ready';
GO
