-- CODE0075 - candidate migration for EXISTING TEST database, after backup and migrations 04/05.
-- Not executed in this environment. No DROP, no data reset. Do not use on production.
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST' THROW 51075, 'Wrong target DB for CODE0075', 1;
GO

IF OBJECT_ID(N'dbo.Supplier',N'U') IS NULL THROW 51075, 'Missing dbo.Supplier', 1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name = N'Seq_Supplier_Id' AND schema_id=SCHEMA_ID(N'dbo'))
BEGIN
    DECLARE @start_Supplier BIGINT;
    SELECT @start_Supplier = ISNULL(MAX(id),0) + 1 FROM dbo.[Supplier];
    EXEC(N'CREATE SEQUENCE dbo.Seq_Supplier_Id AS BIGINT START WITH ' +
         CONVERT(NVARCHAR(32),@start_Supplier) + N' INCREMENT BY 1 NO CYCLE');
END;
GO

IF OBJECT_ID(N'dbo.StockReceipt',N'U') IS NULL THROW 51075, 'Missing dbo.StockReceipt', 1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name = N'Seq_StockReceipt_Id' AND schema_id=SCHEMA_ID(N'dbo'))
BEGIN
    DECLARE @start_StockReceipt BIGINT;
    SELECT @start_StockReceipt = ISNULL(MAX(id),0) + 1 FROM dbo.[StockReceipt];
    EXEC(N'CREATE SEQUENCE dbo.Seq_StockReceipt_Id AS BIGINT START WITH ' +
         CONVERT(NVARCHAR(32),@start_StockReceipt) + N' INCREMENT BY 1 NO CYCLE');
END;
GO

IF OBJECT_ID(N'dbo.StockReceiptItem',N'U') IS NULL THROW 51075, 'Missing dbo.StockReceiptItem', 1;
IF NOT EXISTS (SELECT 1 FROM sys.sequences WHERE name = N'Seq_StockReceiptItem_Id' AND schema_id=SCHEMA_ID(N'dbo'))
BEGIN
    DECLARE @start_StockReceiptItem BIGINT;
    SELECT @start_StockReceiptItem = ISNULL(MAX(id),0) + 1 FROM dbo.[StockReceiptItem];
    EXEC(N'CREATE SEQUENCE dbo.Seq_StockReceiptItem_Id AS BIGINT START WITH ' +
         CONVERT(NVARCHAR(32),@start_StockReceiptItem) + N' INCREMENT BY 1 NO CYCLE');
END;
GO
