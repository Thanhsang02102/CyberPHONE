USE [CyberPhoneDB];
GO

IF OBJECT_ID('dbo.SePayWebhookTransaction', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.SePayWebhookTransaction (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        sepay_transaction_id BIGINT NOT NULL,
        order_id BIGINT NULL,
        gateway VARCHAR(80) NULL,
        account_number VARCHAR(80) NULL,
        transfer_type VARCHAR(10) NOT NULL,
        transfer_amount DECIMAL(18,2) NOT NULL,
        payment_code VARCHAR(100) NULL,
        content NVARCHAR(500) NULL,
        reference_code VARCHAR(120) NULL,
        processing_status VARCHAR(20) NOT NULL,
        processing_note NVARCHAR(300) NULL,
        raw_payload NVARCHAR(MAX) NOT NULL,
        created_at DATETIME2(0) NOT NULL,
        CONSTRAINT UQ_SePayWebhookTransaction_TransactionId UNIQUE (sepay_transaction_id)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_SePayWebhookTransaction_Order' AND object_id = OBJECT_ID('dbo.SePayWebhookTransaction'))
    CREATE INDEX IX_SePayWebhookTransaction_Order ON dbo.SePayWebhookTransaction(order_id, processing_status);
GO