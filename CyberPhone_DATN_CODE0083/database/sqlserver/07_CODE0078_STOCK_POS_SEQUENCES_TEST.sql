-- CODE0078 additive ID sequences for existing TEST database. NOT RUN in assistant environment.
-- REQUIRE: Backup first, review schema / active sequence state, execute in SSMS with correct DB selected.
-- No DROP/DELETE/RESET. Existing sequence is never restarted or changed.
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST' THROW 51078, 'CODE0078 wrong target database', 1;
GO

IF OBJECT_ID(N'dbo.DeviceUnit',N'U') IS NULL THROW 51078,'Missing dbo.DeviceUnit table',1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE schema_id=SCHEMA_ID(N'dbo') AND name=N'Seq_DeviceUnit_Id')
BEGIN
    DECLARE @start_DeviceUnit BIGINT;
    SELECT @start_DeviceUnit=ISNULL(MAX(id),0)+1 FROM dbo.[DeviceUnit];
    EXEC(N'CREATE SEQUENCE dbo.Seq_DeviceUnit_Id AS BIGINT START WITH '
         +CONVERT(NVARCHAR(32),@start_DeviceUnit)+N' INCREMENT BY 1 NO CYCLE');
END;
GO

IF OBJECT_ID(N'dbo.StockReceiptDevice',N'U') IS NULL THROW 51078,'Missing dbo.StockReceiptDevice table',1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE schema_id=SCHEMA_ID(N'dbo') AND name=N'Seq_StockReceiptDevice_Id')
BEGIN
    DECLARE @start_StockReceiptDevice BIGINT;
    SELECT @start_StockReceiptDevice=ISNULL(MAX(id),0)+1 FROM dbo.[StockReceiptDevice];
    EXEC(N'CREATE SEQUENCE dbo.Seq_StockReceiptDevice_Id AS BIGINT START WITH '
         +CONVERT(NVARCHAR(32),@start_StockReceiptDevice)+N' INCREMENT BY 1 NO CYCLE');
END;
GO

IF OBJECT_ID(N'dbo.PaymentTransaction',N'U') IS NULL THROW 51078,'Missing dbo.PaymentTransaction table',1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE schema_id=SCHEMA_ID(N'dbo') AND name=N'Seq_PaymentTransaction_Id')
BEGIN
    DECLARE @start_PaymentTransaction BIGINT;
    SELECT @start_PaymentTransaction=ISNULL(MAX(id),0)+1 FROM dbo.[PaymentTransaction];
    EXEC(N'CREATE SEQUENCE dbo.Seq_PaymentTransaction_Id AS BIGINT START WITH '
         +CONVERT(NVARCHAR(32),@start_PaymentTransaction)+N' INCREMENT BY 1 NO CYCLE');
END;
GO
-- Verify manually: sequences exist and current next value will not collide with existing rows.
SELECT name, current_value, is_cached FROM sys.sequences
WHERE name IN (N'Seq_DeviceUnit_Id',N'Seq_StockReceiptDevice_Id',N'Seq_PaymentTransaction_Id');
GO
