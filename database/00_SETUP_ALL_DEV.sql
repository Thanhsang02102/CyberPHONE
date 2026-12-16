USE [master];
GO
IF DB_ID(N'CyberPhoneDB') IS NULL
BEGIN
    EXEC (N'CREATE DATABASE [CyberPhoneDB]');
END;
GO
USE [CyberPhoneDB];
GO

IF OBJECT_ID(N'dbo.[User]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[User]
    (
        id               BIGINT IDENTITY(1,1) NOT NULL,
        username         NVARCHAR(100) NULL,
        full_name        NVARCHAR(150) NOT NULL,
        email            NVARCHAR(254) NULL,
        password_hash    NVARCHAR(255) NULL,
        phone            VARCHAR(20) NULL,
        date_of_birth    DATE NULL,
        gender           NVARCHAR(20) NULL,
        auth_provider    VARCHAR(30) NOT NULL
            CONSTRAINT DF_User_AuthProvider DEFAULT ('LOCAL'),
        is_active        BIT NOT NULL
            CONSTRAINT DF_User_IsActive DEFAULT (1),
        CONSTRAINT PK_User PRIMARY KEY CLUSTERED (id),
        CONSTRAINT CK_User_Username_NotBlank
            CHECK (username IS NULL OR LEN(LTRIM(RTRIM(username))) > 0),
        CONSTRAINT CK_User_FullName_NotBlank
            CHECK (LEN(LTRIM(RTRIM(full_name))) > 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.[Role]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[Role]
    (
        id           BIGINT IDENTITY(1,1) NOT NULL,
        role_name    NVARCHAR(100) NOT NULL,
        description  NVARCHAR(500) NULL,
        CONSTRAINT PK_Role PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_Role_RoleName UNIQUE (role_name)
    );
END;
GO

IF OBJECT_ID(N'dbo.[UserRole]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[UserRole]
    (
        id           BIGINT IDENTITY(1,1) NOT NULL,
        user_id      BIGINT NOT NULL,
        role_id      BIGINT NOT NULL,
        description  NVARCHAR(500) NULL,
        CONSTRAINT PK_UserRole PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_UserRole_User_Role UNIQUE (user_id, role_id),
        CONSTRAINT FK_UserRole_User FOREIGN KEY (user_id)
            REFERENCES dbo.[User](id),
        CONSTRAINT FK_UserRole_Role FOREIGN KEY (role_id)
            REFERENCES dbo.[Role](id)
    );
END;
GO

IF OBJECT_ID(N'dbo.[Customer]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[Customer]
    (
        id           BIGINT IDENTITY(1,1) NOT NULL,
        user_id      BIGINT NULL,
        full_name    NVARCHAR(150) NOT NULL,
        address      NVARCHAR(500) NULL,
        phone        VARCHAR(20) NOT NULL,
        CONSTRAINT PK_Customer PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_Customer_User FOREIGN KEY (user_id)
            REFERENCES dbo.[User](id),
        CONSTRAINT CK_Customer_Phone_NotBlank
            CHECK (LEN(LTRIM(RTRIM(phone))) > 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.[Category]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[Category]
    (
        id             BIGINT IDENTITY(1,1) NOT NULL,
        category_name  NVARCHAR(150) NOT NULL,
        description    NVARCHAR(MAX) NULL,
        CONSTRAINT PK_Category PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_Category_Name UNIQUE (category_name)
    );
END;
GO

IF OBJECT_ID(N'dbo.[Product]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[Product]
    (
        id           BIGINT IDENTITY(1,1) NOT NULL,
        category_id  BIGINT NOT NULL,
        name         NVARCHAR(200) NOT NULL,
        brand        NVARCHAR(100) NULL,
        description  NVARCHAR(MAX) NULL,
        is_active    BIT NOT NULL
            CONSTRAINT DF_Product_IsActive DEFAULT (1),
        CONSTRAINT PK_Product PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_Product_Category FOREIGN KEY (category_id)
            REFERENCES dbo.[Category](id)
    );
END;
GO

IF OBJECT_ID(N'dbo.[ProductVariant]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[ProductVariant]
    (
        id              BIGINT IDENTITY(1,1) NOT NULL,
        product_id      BIGINT NOT NULL,
        sku             VARCHAR(100) NOT NULL,
        color           NVARCHAR(100) NULL,
        storage         NVARCHAR(50) NULL,
        ram             NVARCHAR(50) NULL,
        price           DECIMAL(18,2) NOT NULL,
        stock_quantity  INT NOT NULL
            CONSTRAINT DF_ProductVariant_StockQuantity DEFAULT (0),
        img_url         NVARCHAR(1000) NULL,
        status          NVARCHAR(30) NOT NULL
            CONSTRAINT DF_ProductVariant_Status DEFAULT (N'ACTIVE'),
        CONSTRAINT PK_ProductVariant PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_ProductVariant_SKU UNIQUE (sku),
        CONSTRAINT FK_ProductVariant_Product FOREIGN KEY (product_id)
            REFERENCES dbo.[Product](id),
        CONSTRAINT CK_ProductVariant_Price CHECK (price >= 0),
        CONSTRAINT CK_ProductVariant_Stock CHECK (stock_quantity >= 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.[DeviceUnit]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[DeviceUnit]
    (
        id                  BIGINT IDENTITY(1,1) NOT NULL,
        product_variant_id  BIGINT NOT NULL,
        imei                VARCHAR(20) NULL,
        serial_number       VARCHAR(100) NULL,
        status              NVARCHAR(30) NOT NULL
            CONSTRAINT DF_DeviceUnit_Status DEFAULT (N'IN_STOCK'),
        created_at          DATETIME2(0) NOT NULL
            CONSTRAINT DF_DeviceUnit_CreatedAt DEFAULT (SYSUTCDATETIME()),
        CONSTRAINT PK_DeviceUnit PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_DeviceUnit_ProductVariant FOREIGN KEY (product_variant_id)
            REFERENCES dbo.[ProductVariant](id),
        CONSTRAINT CK_DeviceUnit_Identifier
            CHECK (imei IS NOT NULL OR serial_number IS NOT NULL)
    );
END;
GO

IF OBJECT_ID(N'dbo.[Supplier]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[Supplier]
    (
        id       BIGINT IDENTITY(1,1) NOT NULL,
        name     NVARCHAR(200) NOT NULL,
        phone    VARCHAR(20) NULL,
        address  NVARCHAR(500) NULL,
        email    NVARCHAR(254) NULL,
        CONSTRAINT PK_Supplier PRIMARY KEY CLUSTERED (id)
    );
END;
GO

IF OBJECT_ID(N'dbo.[StockReceipt]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[StockReceipt]
    (
        id                  BIGINT IDENTITY(1,1) NOT NULL,
        supplier_id         BIGINT NOT NULL,
        created_by_user_id  BIGINT NOT NULL,
        receipt_date        DATETIME2(0) NOT NULL
            CONSTRAINT DF_StockReceipt_Date DEFAULT (SYSUTCDATETIME()),
        total_amount        DECIMAL(18,2) NOT NULL
            CONSTRAINT DF_StockReceipt_Total DEFAULT (0),
        status              NVARCHAR(30) NOT NULL
            CONSTRAINT DF_StockReceipt_Status DEFAULT (N'DRAFT'),
        CONSTRAINT PK_StockReceipt PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_StockReceipt_Supplier FOREIGN KEY (supplier_id)
            REFERENCES dbo.[Supplier](id),
        CONSTRAINT FK_StockReceipt_CreatedBy FOREIGN KEY (created_by_user_id)
            REFERENCES dbo.[User](id),
        CONSTRAINT CK_StockReceipt_Total CHECK (total_amount >= 0),
        CONSTRAINT CK_StockReceipt_Status
            CHECK (status IN (N'DRAFT', N'CONFIRMED', N'CANCELLED'))
    );
END;
GO

IF OBJECT_ID(N'dbo.[StockReceiptDetail]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[StockReceiptDetail]
    (
        id                  BIGINT IDENTITY(1,1) NOT NULL,
        stock_receipt_id    BIGINT NOT NULL,
        product_variant_id  BIGINT NOT NULL,
        quantity            INT NOT NULL,
        unit_cost           DECIMAL(18,2) NOT NULL,
        line_total          AS CONVERT(DECIMAL(18,2), quantity * unit_cost) PERSISTED,
        CONSTRAINT PK_StockReceiptDetail PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_StockReceiptDetail_Receipt FOREIGN KEY (stock_receipt_id)
            REFERENCES dbo.[StockReceipt](id),
        CONSTRAINT FK_StockReceiptDetail_Variant FOREIGN KEY (product_variant_id)
            REFERENCES dbo.[ProductVariant](id),
        CONSTRAINT CK_StockReceiptDetail_Quantity CHECK (quantity > 0),
        CONSTRAINT CK_StockReceiptDetail_Cost CHECK (unit_cost >= 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.[Discount]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[Discount]
    (
        id                   BIGINT IDENTITY(1,1) NOT NULL,
        code                 VARCHAR(50) NOT NULL,
        name                 NVARCHAR(200) NOT NULL,
        scope                VARCHAR(30) NOT NULL,
        discount_type        VARCHAR(30) NOT NULL,
        discount_value       DECIMAL(18,2) NOT NULL,
        max_discount_amount  DECIMAL(18,2) NULL,
        start_date           DATETIME2(0) NOT NULL,
        end_date             DATETIME2(0) NOT NULL,
        CONSTRAINT PK_Discount PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_Discount_Code UNIQUE (code),
        CONSTRAINT CK_Discount_Scope
            CHECK (scope IN ('ORDER', 'VARIANT')),
        CONSTRAINT CK_Discount_Type
            CHECK (discount_type IN ('PERCENT', 'AMOUNT')),
        CONSTRAINT CK_Discount_Value CHECK (discount_value >= 0),
        CONSTRAINT CK_Discount_Percent
            CHECK (discount_type <> 'PERCENT' OR discount_value <= 100),
        CONSTRAINT CK_Discount_MaxAmount
            CHECK (max_discount_amount IS NULL OR max_discount_amount >= 0),
        CONSTRAINT CK_Discount_Dates CHECK (end_date >= start_date)
    );
END;
GO

IF OBJECT_ID(N'dbo.[DiscountVariant]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[DiscountVariant]
    (
        discount_id        BIGINT NOT NULL,
        product_variant_id BIGINT NOT NULL,
        CONSTRAINT PK_DiscountVariant PRIMARY KEY CLUSTERED
            (discount_id, product_variant_id),
        CONSTRAINT FK_DiscountVariant_Discount FOREIGN KEY (discount_id)
            REFERENCES dbo.[Discount](id),
        CONSTRAINT FK_DiscountVariant_Variant FOREIGN KEY (product_variant_id)
            REFERENCES dbo.[ProductVariant](id)
    );
END;
GO

IF OBJECT_ID(N'dbo.[SalesOrder]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[SalesOrder]
    (
        id                    BIGINT IDENTITY(1,1) NOT NULL,
        customer_id           BIGINT NOT NULL,
        created_by_user_id    BIGINT NULL,
        discount_id           BIGINT NULL,
        contact_phone         VARCHAR(20) NOT NULL,
        shipping_address      NVARCHAR(500) NULL,
        payment_method        NVARCHAR(50) NOT NULL,
        status                NVARCHAR(30) NOT NULL
            CONSTRAINT DF_SalesOrder_Status DEFAULT (N'PENDING'),
        subtotal              DECIMAL(18,2) NOT NULL
            CONSTRAINT DF_SalesOrder_Subtotal DEFAULT (0),
        order_discount_total  DECIMAL(18,2) NOT NULL
            CONSTRAINT DF_SalesOrder_Discount DEFAULT (0),
        total_amount          DECIMAL(18,2) NOT NULL
            CONSTRAINT DF_SalesOrder_Total DEFAULT (0),
        created_at            DATETIME2(0) NOT NULL
            CONSTRAINT DF_SalesOrder_CreatedAt DEFAULT (SYSUTCDATETIME()),
        CONSTRAINT PK_SalesOrder PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_SalesOrder_Customer FOREIGN KEY (customer_id)
            REFERENCES dbo.[Customer](id),
        CONSTRAINT FK_SalesOrder_CreatedBy FOREIGN KEY (created_by_user_id)
            REFERENCES dbo.[User](id),
        CONSTRAINT FK_SalesOrder_Discount FOREIGN KEY (discount_id)
            REFERENCES dbo.[Discount](id),
        CONSTRAINT CK_SalesOrder_Amounts
            CHECK (subtotal >= 0 AND order_discount_total >= 0
                   AND total_amount >= 0),
        CONSTRAINT CK_SalesOrder_DiscountLESubtotal
            CHECK (order_discount_total <= subtotal),
        CONSTRAINT CK_SalesOrder_Phone_NotBlank
            CHECK (LEN(LTRIM(RTRIM(contact_phone))) > 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.[OrderDetail]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[OrderDetail]
    (
        id                  BIGINT IDENTITY(1,1) NOT NULL,
        order_id            BIGINT NOT NULL,
        product_variant_id  BIGINT NOT NULL,
        unit_price          DECIMAL(18,2) NOT NULL,
        quantity            INT NOT NULL,
        line_total          AS CONVERT(DECIMAL(18,2), quantity * unit_price) PERSISTED,
        CONSTRAINT PK_OrderDetail PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_OrderDetail_Order FOREIGN KEY (order_id)
            REFERENCES dbo.[SalesOrder](id),
        CONSTRAINT FK_OrderDetail_Variant FOREIGN KEY (product_variant_id)
            REFERENCES dbo.[ProductVariant](id),
        CONSTRAINT CK_OrderDetail_Quantity CHECK (quantity > 0),
        CONSTRAINT CK_OrderDetail_UnitPrice CHECK (unit_price >= 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.[StockIssue]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[StockIssue]
    (
        id                  BIGINT IDENTITY(1,1) NOT NULL,
        order_id            BIGINT NULL,
        created_by_user_id  BIGINT NOT NULL,
        issue_date          DATETIME2(0) NOT NULL
            CONSTRAINT DF_StockIssue_Date DEFAULT (SYSUTCDATETIME()),
        total_cost          DECIMAL(18,2) NOT NULL
            CONSTRAINT DF_StockIssue_Total DEFAULT (0),
        status              NVARCHAR(30) NOT NULL
            CONSTRAINT DF_StockIssue_Status DEFAULT (N'DRAFT'),
        CONSTRAINT PK_StockIssue PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_StockIssue_Order FOREIGN KEY (order_id)
            REFERENCES dbo.[SalesOrder](id),
        CONSTRAINT FK_StockIssue_CreatedBy FOREIGN KEY (created_by_user_id)
            REFERENCES dbo.[User](id),
        CONSTRAINT CK_StockIssue_Cost CHECK (total_cost >= 0),
        CONSTRAINT CK_StockIssue_Status
            CHECK (status IN (N'DRAFT', N'CONFIRMED', N'CANCELLED'))
    );
END;
GO

IF OBJECT_ID(N'dbo.[StockIssueDetail]', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.[StockIssueDetail]
    (
        id                  BIGINT IDENTITY(1,1) NOT NULL,
        stock_issue_id      BIGINT NOT NULL,
        product_variant_id  BIGINT NOT NULL,
        quantity            INT NOT NULL,
        unit_cost           DECIMAL(18,2) NOT NULL,
        line_total          AS CONVERT(DECIMAL(18,2), quantity * unit_cost) PERSISTED,
        CONSTRAINT PK_StockIssueDetail PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_StockIssueDetail_Issue FOREIGN KEY (stock_issue_id)
            REFERENCES dbo.[StockIssue](id),
        CONSTRAINT FK_StockIssueDetail_Variant FOREIGN KEY (product_variant_id)
            REFERENCES dbo.[ProductVariant](id),
        CONSTRAINT CK_StockIssueDetail_Quantity CHECK (quantity > 0),
        CONSTRAINT CK_StockIssueDetail_Cost CHECK (unit_cost >= 0)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.[User]') AND name = N'UX_User_Username')
    CREATE UNIQUE INDEX UX_User_Username
    ON dbo.[User](username) WHERE username IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.[User]') AND name = N'UX_User_Email')
    CREATE UNIQUE INDEX UX_User_Email
    ON dbo.[User](email) WHERE email IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.[Customer]') AND name = N'UX_Customer_UserId')
    CREATE UNIQUE INDEX UX_Customer_UserId
    ON dbo.[Customer](user_id) WHERE user_id IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.[DeviceUnit]') AND name = N'UX_DeviceUnit_IMEI')
    CREATE UNIQUE INDEX UX_DeviceUnit_IMEI
    ON dbo.[DeviceUnit](imei) WHERE imei IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.[DeviceUnit]') AND name = N'UX_DeviceUnit_SerialNumber')
    CREATE UNIQUE INDEX UX_DeviceUnit_SerialNumber
    ON dbo.[DeviceUnit](serial_number) WHERE serial_number IS NOT NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[UserRole]') AND name = N'IX_UserRole_RoleId')
    CREATE INDEX IX_UserRole_RoleId ON dbo.[UserRole](role_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[Product]') AND name = N'IX_Product_CategoryId')
    CREATE INDEX IX_Product_CategoryId ON dbo.[Product](category_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[ProductVariant]') AND name = N'IX_ProductVariant_ProductId')
    CREATE INDEX IX_ProductVariant_ProductId ON dbo.[ProductVariant](product_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[DeviceUnit]') AND name = N'IX_DeviceUnit_Variant_Status')
    CREATE INDEX IX_DeviceUnit_Variant_Status ON dbo.[DeviceUnit](product_variant_id, status);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockReceipt]') AND name = N'IX_StockReceipt_Supplier_Date')
    CREATE INDEX IX_StockReceipt_Supplier_Date ON dbo.[StockReceipt](supplier_id, receipt_date DESC);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockReceipt]') AND name = N'IX_StockReceipt_UserId')
    CREATE INDEX IX_StockReceipt_UserId ON dbo.[StockReceipt](created_by_user_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockReceiptDetail]') AND name = N'IX_StockReceiptDetail_ReceiptId')
    CREATE INDEX IX_StockReceiptDetail_ReceiptId ON dbo.[StockReceiptDetail](stock_receipt_id, product_variant_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockReceiptDetail]') AND name = N'IX_StockReceiptDetail_VariantId')
    CREATE INDEX IX_StockReceiptDetail_VariantId ON dbo.[StockReceiptDetail](product_variant_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[DiscountVariant]') AND name = N'IX_DiscountVariant_VariantId')
    CREATE INDEX IX_DiscountVariant_VariantId ON dbo.[DiscountVariant](product_variant_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[SalesOrder]') AND name = N'IX_SalesOrder_Customer_Date')
    CREATE INDEX IX_SalesOrder_Customer_Date ON dbo.[SalesOrder](customer_id, created_at DESC);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[SalesOrder]') AND name = N'IX_SalesOrder_Status_Date')
    CREATE INDEX IX_SalesOrder_Status_Date ON dbo.[SalesOrder](status, created_at DESC);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[SalesOrder]') AND name = N'IX_SalesOrder_CreatedBy')
    CREATE INDEX IX_SalesOrder_CreatedBy ON dbo.[SalesOrder](created_by_user_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[SalesOrder]') AND name = N'IX_SalesOrder_DiscountId')
    CREATE INDEX IX_SalesOrder_DiscountId ON dbo.[SalesOrder](discount_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[OrderDetail]') AND name = N'IX_OrderDetail_OrderId')
    CREATE INDEX IX_OrderDetail_OrderId ON dbo.[OrderDetail](order_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[OrderDetail]') AND name = N'IX_OrderDetail_VariantId')
    CREATE INDEX IX_OrderDetail_VariantId ON dbo.[OrderDetail](product_variant_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockIssue]') AND name = N'IX_StockIssue_OrderId')
    CREATE INDEX IX_StockIssue_OrderId ON dbo.[StockIssue](order_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockIssue]') AND name = N'IX_StockIssue_User_Date')
    CREATE INDEX IX_StockIssue_User_Date ON dbo.[StockIssue](created_by_user_id, issue_date DESC);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockIssueDetail]') AND name = N'IX_StockIssueDetail_IssueId')
    CREATE INDEX IX_StockIssueDetail_IssueId ON dbo.[StockIssueDetail](stock_issue_id, product_variant_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.[StockIssueDetail]') AND name = N'IX_StockIssueDetail_VariantId')
    CREATE INDEX IX_StockIssueDetail_VariantId ON dbo.[StockIssueDetail](product_variant_id);
GO

CREATE OR ALTER PROCEDURE dbo.usp_ConfirmStockReceipt
    @StockReceiptId BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRY
        BEGIN TRANSACTION;

        DECLARE @status NVARCHAR(30);
        SELECT @status = status
        FROM dbo.[StockReceipt] WITH (UPDLOCK, HOLDLOCK)
        WHERE id = @StockReceiptId;

        IF @status IS NULL
            THROW 51001, 'StockReceipt does not exist.', 1;
        IF @status <> N'DRAFT'
            THROW 51002, 'Only DRAFT StockReceipt can be confirmed.', 1;

        DECLARE @incoming TABLE
        (
            product_variant_id BIGINT NOT NULL PRIMARY KEY,
            qty BIGINT NOT NULL
        );

        INSERT INTO @incoming (product_variant_id, qty)
        SELECT product_variant_id, SUM(CONVERT(BIGINT, quantity))
        FROM dbo.[StockReceiptDetail] WITH (UPDLOCK, HOLDLOCK)
        WHERE stock_receipt_id = @StockReceiptId
        GROUP BY product_variant_id;

        IF NOT EXISTS (SELECT 1 FROM @incoming)
            THROW 51003, 'StockReceipt has no detail lines.', 1;

        IF EXISTS
        (
            SELECT 1 FROM dbo.[ProductVariant] pv
            JOIN @incoming q ON q.product_variant_id = pv.id
            WHERE q.qty > CONVERT(BIGINT, 2147483647) - pv.stock_quantity
        )
            THROW 51004, 'Receipt would overflow stock_quantity.', 1;

        UPDATE pv
        SET stock_quantity = stock_quantity + CONVERT(INT, q.qty)
        FROM dbo.[ProductVariant] pv
        JOIN @incoming q ON q.product_variant_id = pv.id;

        DECLARE @receiptTotal DECIMAL(18,2);
        SELECT @receiptTotal = COALESCE(SUM(line_total), 0)
        FROM dbo.[StockReceiptDetail]
        WHERE stock_receipt_id = @StockReceiptId;

        UPDATE dbo.[StockReceipt]
        SET total_amount = @receiptTotal, status = N'CONFIRMED'
        WHERE id = @StockReceiptId;

        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
GO

CREATE OR ALTER PROCEDURE dbo.usp_ConfirmStockIssue
    @StockIssueId BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRY
        BEGIN TRANSACTION;

        DECLARE @status NVARCHAR(30);
        SELECT @status = status
        FROM dbo.[StockIssue] WITH (UPDLOCK, HOLDLOCK)
        WHERE id = @StockIssueId;

        IF @status IS NULL
            THROW 51011, 'StockIssue does not exist.', 1;
        IF @status <> N'DRAFT'
            THROW 51012, 'Only DRAFT StockIssue can be confirmed.', 1;

        DECLARE @outgoing TABLE
        (
            product_variant_id BIGINT NOT NULL PRIMARY KEY,
            qty BIGINT NOT NULL
        );

        INSERT INTO @outgoing (product_variant_id, qty)
        SELECT product_variant_id, SUM(CONVERT(BIGINT, quantity))
        FROM dbo.[StockIssueDetail] WITH (UPDLOCK, HOLDLOCK)
        WHERE stock_issue_id = @StockIssueId
        GROUP BY product_variant_id;

        IF NOT EXISTS (SELECT 1 FROM @outgoing)
            THROW 51013, 'StockIssue has no detail lines.', 1;

        DECLARE @requiredVariants INT;
        SELECT @requiredVariants = COUNT(*) FROM @outgoing;

        UPDATE pv
        SET stock_quantity = stock_quantity - CONVERT(INT, q.qty)
        FROM dbo.[ProductVariant] pv
        JOIN @outgoing q ON q.product_variant_id = pv.id
        WHERE CONVERT(BIGINT, pv.stock_quantity) >= q.qty;

        IF @@ROWCOUNT <> @requiredVariants
            THROW 51014, 'Insufficient stock for at least one variant.', 1;

        DECLARE @issueTotal DECIMAL(18,2);
        SELECT @issueTotal = COALESCE(SUM(line_total), 0)
        FROM dbo.[StockIssueDetail]
        WHERE stock_issue_id = @StockIssueId;

        UPDATE dbo.[StockIssue]
        SET total_cost = @issueTotal, status = N'CONFIRMED'
        WHERE id = @StockIssueId;

        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
GO

PRINT N'CyberPhoneDB schema is ready (17 original ERD tables).';
GO

USE [CyberPhoneDB];
GO
IF COL_LENGTH('dbo.Category', 'is_active') IS NULL
BEGIN
    ALTER TABLE dbo.[Category]
      ADD is_active BIT NOT NULL CONSTRAINT DF_Category_IsActive DEFAULT (1) WITH VALUES;
END;
GO

USE [CyberPhoneDB];
GO
SET XACT_ABORT ON;
GO
IF COL_LENGTH('dbo.ProductVariant', 'reserved_quantity') IS NULL
    ALTER TABLE dbo.ProductVariant ADD reserved_quantity INT NOT NULL CONSTRAINT DF_ProductVariant_Reserved DEFAULT (0);
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_ProductVariant_Reserved')
    ALTER TABLE dbo.ProductVariant ADD CONSTRAINT CK_ProductVariant_Reserved
        CHECK (reserved_quantity >= 0 AND reserved_quantity <= stock_quantity);
GO
IF COL_LENGTH('dbo.SalesOrder', 'contact_name') IS NULL
    ALTER TABLE dbo.SalesOrder ADD contact_name NVARCHAR(150) NULL;
IF COL_LENGTH('dbo.SalesOrder', 'fulfillment_method') IS NULL
    ALTER TABLE dbo.SalesOrder ADD fulfillment_method VARCHAR(20) NOT NULL
        CONSTRAINT DF_SalesOrder_Fulfillment DEFAULT ('DELIVERY');
IF COL_LENGTH('dbo.SalesOrder', 'guest_access_hash') IS NULL
    ALTER TABLE dbo.SalesOrder ADD guest_access_hash VARCHAR(64) NULL;
GO
IF COL_LENGTH('dbo.OrderDetail', 'snapshot_sku') IS NULL
    ALTER TABLE dbo.OrderDetail ADD snapshot_sku VARCHAR(100) NULL;
IF COL_LENGTH('dbo.OrderDetail', 'snapshot_product_name') IS NULL
    ALTER TABLE dbo.OrderDetail ADD snapshot_product_name NVARCHAR(200) NULL;
GO
IF OBJECT_ID('dbo.OrderStatusHistory','U') IS NULL
CREATE TABLE dbo.OrderStatusHistory (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES dbo.SalesOrder(id),
    from_status NVARCHAR(30) NULL,
    to_status NVARCHAR(30) NOT NULL,
    changed_by_user_id BIGINT NULL REFERENCES dbo.[User](id),
    note NVARCHAR(500) NULL,
    changed_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME()
);
GO
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE name='IX_OrderStatusHistory_Order' AND object_id=OBJECT_ID('dbo.OrderStatusHistory'))
    CREATE INDEX IX_OrderStatusHistory_Order ON dbo.OrderStatusHistory(order_id, changed_at DESC);
GO
IF OBJECT_ID('dbo.CheckoutIdempotency','U') IS NULL
CREATE TABLE dbo.CheckoutIdempotency (
    request_key VARCHAR(100) NOT NULL PRIMARY KEY,
    request_hash VARCHAR(64) NOT NULL,
    order_id BIGINT NOT NULL UNIQUE REFERENCES dbo.SalesOrder(id),
    created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME()
);
GO
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE name='UX_StockIssue_ActiveOrder' AND object_id=OBJECT_ID('dbo.StockIssue'))
    CREATE UNIQUE INDEX UX_StockIssue_ActiveOrder ON dbo.StockIssue(order_id)
    WHERE order_id IS NOT NULL AND status <> N'CANCELLED';
GO

CREATE OR ALTER PROCEDURE dbo.usp_ConfirmStockIssue @StockIssueId BIGINT AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        DECLARE @status NVARCHAR(30), @orderId BIGINT;
        SELECT @status=status, @orderId=order_id
        FROM dbo.StockIssue WITH (UPDLOCK,HOLDLOCK) WHERE id=@StockIssueId;
        IF @status IS NULL THROW 51011, 'StockIssue does not exist.', 1;
        IF @status <> N'DRAFT' THROW 51012, 'Only DRAFT StockIssue can be confirmed.', 1;
        DECLARE @outgoing TABLE (product_variant_id BIGINT PRIMARY KEY, qty BIGINT NOT NULL);
        INSERT @outgoing(product_variant_id,qty)
          SELECT product_variant_id,SUM(CONVERT(BIGINT,quantity))
          FROM dbo.StockIssueDetail WITH (UPDLOCK,HOLDLOCK)
          WHERE stock_issue_id=@StockIssueId GROUP BY product_variant_id;
        IF NOT EXISTS(SELECT 1 FROM @outgoing) THROW 51013, 'StockIssue has no detail lines.', 1;
        IF @orderId IS NOT NULL
        BEGIN
            IF NOT EXISTS (SELECT 1 FROM dbo.SalesOrder WITH (UPDLOCK,HOLDLOCK)
                           WHERE id=@orderId AND status=N'PREPARING')
                THROW 51015, 'Order must be PREPARING.', 1;
            IF EXISTS (
                 SELECT product_variant_id, SUM(CONVERT(BIGINT,quantity)) qty
                 FROM dbo.OrderDetail WHERE order_id=@orderId GROUP BY product_variant_id
                 EXCEPT SELECT product_variant_id,qty FROM @outgoing
            ) OR EXISTS (
                 SELECT product_variant_id,qty FROM @outgoing
                 EXCEPT SELECT product_variant_id,SUM(CONVERT(BIGINT,quantity)) qty
                        FROM dbo.OrderDetail WHERE order_id=@orderId GROUP BY product_variant_id
            ) THROW 51016, 'Issue items do not match the order.', 1;
        END;
        DECLARE @expected INT=(SELECT COUNT(*) FROM @outgoing);
        IF @orderId IS NULL
            UPDATE pv SET stock_quantity=pv.stock_quantity-CONVERT(INT,q.qty)
            FROM dbo.ProductVariant pv INNER JOIN @outgoing q ON pv.id=q.product_variant_id
            WHERE q.qty<=2147483647 AND CONVERT(BIGINT,pv.stock_quantity)-pv.reserved_quantity>=q.qty;
        ELSE
            UPDATE pv SET stock_quantity=pv.stock_quantity-CONVERT(INT,q.qty),
                          reserved_quantity=pv.reserved_quantity-CONVERT(INT,q.qty)
            FROM dbo.ProductVariant pv INNER JOIN @outgoing q ON pv.id=q.product_variant_id
            WHERE q.qty<=2147483647 AND pv.reserved_quantity>=q.qty AND pv.stock_quantity>=q.qty;
        IF @@ROWCOUNT<>@expected THROW 51014, 'Insufficient available or reserved stock.', 1;
        UPDATE dbo.StockIssue SET status=N'CONFIRMED',
          total_cost=COALESCE((SELECT SUM(line_total) FROM dbo.StockIssueDetail WHERE stock_issue_id=@StockIssueId),0)
        WHERE id=@StockIssueId;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END;
GO
PRINT N'V003 ready: orders, idempotency and stock reservation.';
GO

USE [CyberPhoneDB];
GO

INSERT dbo.[Role](role_name,description)
SELECT v.name, v.description FROM (VALUES
 (N'ADMIN',N'Quản trị'),(N'MANAGER',N'Quản lý'),
 (N'SALES',N'Nhân viên bán hàng'),(N'WAREHOUSE',N'Nhân viên kho'),
 (N'CUSTOMER',N'Khách hàng')) v(name,description)
WHERE NOT EXISTS(SELECT 1 FROM dbo.[Role] r WHERE r.role_name=v.name);
GO

USE [CyberPhoneDB];
GO
SET XACT_ABORT ON;
GO
IF OBJECT_ID('dbo.Permission','U') IS NULL
 CREATE TABLE dbo.Permission(id BIGINT IDENTITY(1,1) PRIMARY KEY,
  code VARCHAR(60) NOT NULL UNIQUE, name NVARCHAR(120) NOT NULL,
  module VARCHAR(40) NOT NULL);
GO
IF OBJECT_ID('dbo.RolePermission','U') IS NULL
 CREATE TABLE dbo.RolePermission(role_id BIGINT NOT NULL REFERENCES dbo.[Role](id),
  permission_id BIGINT NOT NULL REFERENCES dbo.Permission(id),
  CONSTRAINT PK_RolePermission PRIMARY KEY (role_id,permission_id));
GO
IF OBJECT_ID('dbo.PermissionAudit','U') IS NULL
 CREATE TABLE dbo.PermissionAudit(id BIGINT IDENTITY PRIMARY KEY,
  actor_user_id BIGINT NULL REFERENCES dbo.[User](id), role_id BIGINT NOT NULL REFERENCES dbo.[Role](id),
  permission_id BIGINT NOT NULL REFERENCES dbo.Permission(id),
  granted BIT NOT NULL, created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME());
GO
DECLARE @perms TABLE(code VARCHAR(60), name NVARCHAR(120), module VARCHAR(40));
INSERT @perms VALUES
('PRODUCT_VIEW',N'Xem sản phẩm', 'PRODUCT'),('PRODUCT_CREATE',N'Thêm sản phẩm','PRODUCT'),('PRODUCT_UPDATE',N'Sửa sản phẩm','PRODUCT'),
('CATEGORY_VIEW',N'Xem danh mục','CATEGORY'),('CATEGORY_CREATE',N'Thêm danh mục','CATEGORY'),('CATEGORY_UPDATE',N'Sửa danh mục','CATEGORY'),
('ORDER_VIEW',N'Xem đơn hàng','ORDER'),('ORDER_CONFIRM',N'Xác nhận đơn','ORDER'),('ORDER_PREPARE',N'Chuẩn bị đơn','ORDER'),('ORDER_FULFILL',N'Xuất đơn','ORDER'),('ORDER_COMPLETE',N'Hoàn tất đơn','ORDER'),('ORDER_CANCEL',N'Hủy đơn','ORDER'),
('WAREHOUSE_VIEW',N'Xem kho','WAREHOUSE'),('WAREHOUSE_CREATE',N'Tạo chứng từ','WAREHOUSE'),('WAREHOUSE_CONFIRM',N'Xác nhận chứng từ','WAREHOUSE'),
('DASHBOARD_VIEW',N'Xem báo cáo','DASHBOARD'),('PAYMENT_CONFIRM',N'Xác nhận chuyển khoản','PAYMENT'),
('REVIEW_MODERATE',N'Duyệt đánh giá','REVIEW'),('FAVORITE_STATS',N'Thống kê yêu thích','FAVORITE'),
('CHAT_SUPPORT',N'Hỗ trợ chat','CHAT'),('USER_MANAGE',N'Quản lý tài khoản','USER'),
('DISCOUNT_MANAGE',N'Quản lý mã giảm','DISCOUNT'),('IMAGE_MANAGE',N'Quản lý ảnh','PRODUCT'),
('DEVICE_MANAGE',N'Quản lý IMEI','WAREHOUSE'),('PERMISSION_MANAGE',N'Quản lý phân quyền','SECURITY');
INSERT dbo.Permission(code,name,module)
 SELECT x.code,x.name,x.module FROM @perms x WHERE NOT EXISTS(SELECT 1 FROM dbo.Permission p WHERE p.code=x.code);

IF NOT EXISTS(SELECT 1 FROM dbo.RolePermission)
BEGIN
 INSERT dbo.RolePermission(role_id,permission_id)
 SELECT r.id,p.id FROM dbo.[Role] r CROSS JOIN dbo.Permission p
 WHERE (r.role_name='ADMIN') OR (r.role_name='MANAGER' AND p.code NOT IN ('PERMISSION_MANAGE','USER_MANAGE'))
 OR (r.role_name='SALES' AND p.code IN ('PRODUCT_VIEW','CATEGORY_VIEW','ORDER_VIEW','ORDER_CONFIRM','ORDER_PREPARE','ORDER_COMPLETE','ORDER_CANCEL','CHAT_SUPPORT'))
 OR (r.role_name='WAREHOUSE' AND p.code IN ('PRODUCT_VIEW','ORDER_VIEW','ORDER_FULFILL','WAREHOUSE_VIEW','WAREHOUSE_CREATE','WAREHOUSE_CONFIRM','DEVICE_MANAGE'));
END;
GO
IF OBJECT_ID('dbo.ProductVariantImage','U') IS NULL
 CREATE TABLE dbo.ProductVariantImage(id BIGINT IDENTITY PRIMARY KEY,
  product_variant_id BIGINT NOT NULL REFERENCES dbo.ProductVariant(id),
  image_url NVARCHAR(1000) NOT NULL, is_primary BIT NOT NULL DEFAULT(0),
  sort_order INT NOT NULL DEFAULT(0));
GO
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE name='UX_VariantImage_Primary' AND object_id=OBJECT_ID('dbo.ProductVariantImage'))
 CREATE UNIQUE INDEX UX_VariantImage_Primary ON dbo.ProductVariantImage(product_variant_id) WHERE is_primary=1;
INSERT dbo.ProductVariantImage(product_variant_id,image_url,is_primary,sort_order)
 SELECT v.id,v.img_url,1,0 FROM dbo.ProductVariant v
 WHERE NULLIF(LTRIM(RTRIM(v.img_url)),N'') IS NOT NULL
 AND NOT EXISTS(SELECT 1 FROM dbo.ProductVariantImage i WHERE i.product_variant_id=v.id);
GO
IF OBJECT_ID('dbo.ProductReview','U') IS NULL
 CREATE TABLE dbo.ProductReview(id BIGINT IDENTITY PRIMARY KEY,
  product_id BIGINT NOT NULL REFERENCES dbo.Product(id), user_id BIGINT NOT NULL REFERENCES dbo.[User](id),
  rating INT NOT NULL CONSTRAINT CK_ProductReview_Rating CHECK(rating BETWEEN 1 AND 5),
  comment NVARCHAR(2000) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT('PENDING'),
  created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME(),updated_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME(),
  CONSTRAINT UQ_ProductReview_ProductUser UNIQUE(product_id,user_id),
  CONSTRAINT CK_ProductReview_Status CHECK(status IN ('PENDING','APPROVED','HIDDEN')));
GO
IF OBJECT_ID('dbo.ProductFavorite','U') IS NULL
 CREATE TABLE dbo.ProductFavorite(user_id BIGINT NOT NULL REFERENCES dbo.[User](id),
  product_id BIGINT NOT NULL REFERENCES dbo.Product(id),
  created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME(),
  CONSTRAINT PK_ProductFavorite PRIMARY KEY(user_id,product_id));
GO
IF OBJECT_ID('dbo.ChatConversation','U') IS NULL
 CREATE TABLE dbo.ChatConversation(id BIGINT IDENTITY PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES dbo.[User](id),
  status VARCHAR(20) NOT NULL DEFAULT('OPEN'),
  created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME(),
  CONSTRAINT CK_ChatConversation_Status CHECK(status IN ('OPEN','CLOSED')));
GO
IF OBJECT_ID('dbo.ChatMessage','U') IS NULL
 CREATE TABLE dbo.ChatMessage(id BIGINT IDENTITY PRIMARY KEY,
  conversation_id BIGINT NOT NULL REFERENCES dbo.ChatConversation(id),
  sender_user_id BIGINT NOT NULL REFERENCES dbo.[User](id),
  content NVARCHAR(2000) NOT NULL,
  created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME(),
  read_at DATETIME2(0) NULL);
GO
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE name='IX_ChatMessage_Conversation' AND object_id=OBJECT_ID('dbo.ChatMessage'))
 CREATE INDEX IX_ChatMessage_Conversation ON dbo.ChatMessage(conversation_id,id);
GO
IF OBJECT_ID('dbo.PasswordResetToken','U') IS NULL
 CREATE TABLE dbo.PasswordResetToken(id BIGINT IDENTITY PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES dbo.[User](id), token_hash VARCHAR(64) NOT NULL UNIQUE,
  expires_at DATETIME2(0) NOT NULL, consumed_at DATETIME2(0) NULL,
  created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME());
GO
IF COL_LENGTH('dbo.SalesOrder','payment_status') IS NULL
 ALTER TABLE dbo.SalesOrder ADD payment_status VARCHAR(25) NOT NULL
 CONSTRAINT DF_SalesOrder_PaymentStatus DEFAULT('UNPAID');
IF COL_LENGTH('dbo.SalesOrder','paid_at') IS NULL ALTER TABLE dbo.SalesOrder ADD paid_at DATETIME2(0) NULL;
IF COL_LENGTH('dbo.SalesOrder','payment_note') IS NULL ALTER TABLE dbo.SalesOrder ADD payment_note NVARCHAR(300) NULL;
IF COL_LENGTH('dbo.SalesOrder','shipping_fee') IS NULL ALTER TABLE dbo.SalesOrder ADD shipping_fee DECIMAL(18,2) NOT NULL
 CONSTRAINT DF_SalesOrder_ShippingFee DEFAULT(0);
GO
IF OBJECT_ID('dbo.PaymentHistory','U') IS NULL
 CREATE TABLE dbo.PaymentHistory(id BIGINT IDENTITY PRIMARY KEY,
  order_id BIGINT NOT NULL REFERENCES dbo.SalesOrder(id), actor_user_id BIGINT NULL REFERENCES dbo.[User](id),
  event VARCHAR(30) NOT NULL, note NVARCHAR(300) NULL,
  created_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME());
GO
IF OBJECT_ID('dbo.DeviceAssignment','U') IS NULL
 CREATE TABLE dbo.DeviceAssignment(device_unit_id BIGINT NOT NULL PRIMARY KEY REFERENCES dbo.DeviceUnit(id),
  order_detail_id BIGINT NOT NULL REFERENCES dbo.OrderDetail(id),
  assigned_at DATETIME2(0) NOT NULL DEFAULT SYSUTCDATETIME());
GO
PRINT N'V004 ready: permissions, review, favorites, chat, reset, payments, gallery, device assignment';
GO

USE [CyberPhoneDB];
GO
INSERT INTO dbo.[Role] (role_name, description)
SELECT s.role_name, s.description
FROM (VALUES (N'ADMIN',N'Quản trị'),(N'CUSTOMER',N'Khách hàng'),
             (N'MANAGER',N'Quản lý'),(N'SALES',N'Bán hàng'),
             (N'WAREHOUSE',N'Kho'),(N'CSKH_MARKETING',N'CSKH/Marketing')) s(role_name,description)
WHERE NOT EXISTS (SELECT 1 FROM dbo.[Role] r WHERE r.role_name=s.role_name);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.[Category] WHERE category_name=N'iPhone')
    INSERT INTO dbo.[Category] (category_name, description, is_active)
    VALUES (N'iPhone',N'Danh mục demo iPhone',1);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.[Product] WHERE name=N'iPhone 15 Demo')
    INSERT INTO dbo.[Product] (category_id,name,brand,description,is_active)
    SELECT TOP (1) id,N'iPhone 15 Demo',N'Apple',N'Sản phẩm thử nghiệm, giá minh họa không phải giá bán thực tế',1
    FROM dbo.[Category] WHERE category_name=N'iPhone';
GO
IF NOT EXISTS (SELECT 1 FROM dbo.[ProductVariant] WHERE sku='IP15-DEMO-128-BL')
    INSERT INTO dbo.[ProductVariant] (product_id,sku,color,storage,ram,price,img_url,status)
    SELECT TOP (1) id,'IP15-DEMO-128-BL',N'Blue',N'128GB',N'6GB',18990000,NULL,N'ACTIVE'
    FROM dbo.[Product] WHERE name=N'iPhone 15 Demo';
GO

USE [CyberPhoneDB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
GO

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.[Role] (role_name, description)
    SELECT v.role_name, v.description
    FROM (VALUES
        (N'ADMIN', N'Quản trị hệ thống'),
        (N'MANAGER', N'Quản lý'),
        (N'SALES', N'Nhân viên bán hàng'),
        (N'WAREHOUSE', N'Nhân viên kho'),
        (N'CUSTOMER', N'Khách hàng')
    ) v(role_name, description)
    WHERE NOT EXISTS (SELECT 1 FROM dbo.[Role] r WHERE r.role_name = v.role_name);

    DECLARE @Demo TABLE (
        username NVARCHAR(100) NOT NULL PRIMARY KEY,
        full_name NVARCHAR(150) NOT NULL,
        email NVARCHAR(254) NOT NULL,
        password_hash NVARCHAR(255) NOT NULL,
        role_name NVARCHAR(100) NOT NULL,
        phone VARCHAR(20) NOT NULL
    );

    INSERT INTO @Demo (username,full_name,email,password_hash,role_name,phone)
    VALUES
    (N'cyberadmin', N'CyberPhone Demo Admin', N'admin@cyberphone.local', '$2y$12$6ubNx6ihcp2DHP3g2OjrBej2UQdL0SecIyz5M6bLlS2ao7PVr5gFW', N'ADMIN', '0900000011'),
    (N'cybermanager', N'CyberPhone Demo Manager', N'manager@cyberphone.local', '$2y$12$FscOfp9Q1N.XXcZdaYpl1uxQbc8Sf34r7RcJBhkhlXxP6V5Ily5cu', N'MANAGER', '0900000012'),
    (N'cybersales', N'CyberPhone Demo Sales', N'sales@cyberphone.local', '$2y$12$c6QvlI/r/M/owCldE3fy1eMTBn/ZlQUDDudE31FYjtDZJAdgjjjNW', N'SALES', '0900000013'),
    (N'cyberwarehouse', N'CyberPhone Demo Warehouse', N'warehouse@cyberphone.local', '$2y$12$/ifsq7k1dfsiEHMtbp918eJBNBRsoWUDM21JvOP.PsINaRs6cXI2m', N'WAREHOUSE', '0900000014'),
    (N'cybercustomer', N'CyberPhone Demo Customer', N'customer@cyberphone.local', '$2y$12$JvjVE3AHMaoVNFW7XMt.YumHFOZlhRIvxiE0R.HDCYKHk652GM.Qa', N'CUSTOMER', '0900000015');

    IF EXISTS (
        SELECT 1 FROM @Demo d
        JOIN dbo.[User] u ON u.username = d.username
        WHERE u.email IS NULL OR u.email <> d.email
    ) OR EXISTS (
        SELECT 1 FROM @Demo d
        JOIN dbo.[User] u ON u.email = d.email
        WHERE u.username IS NULL OR u.username <> d.username
    )
        THROW 51150, 'DEV demo username/email collision. No account was modified.', 1;

    INSERT INTO dbo.[User] (username,full_name,email,password_hash,phone,auth_provider,is_active)
    SELECT d.username, d.full_name, d.email, d.password_hash, d.phone, 'LOCAL', 1
    FROM @Demo d
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.[User] u
        WHERE u.username = d.username OR u.email = d.email
    );

    UPDATE u
       SET u.password_hash = d.password_hash,
           u.auth_provider = 'LOCAL',
           u.is_active = 1
    FROM dbo.[User] u
    JOIN @Demo d ON d.username = u.username AND d.email = u.email;

    DELETE ur
    FROM dbo.[UserRole] ur
    JOIN dbo.[User] u ON u.id = ur.user_id
    JOIN @Demo d ON d.username = u.username AND d.email = u.email
    JOIN dbo.[Role] expected ON expected.role_name = d.role_name
    WHERE ur.role_id <> expected.id;

    INSERT INTO dbo.[UserRole](user_id,role_id,description)
    SELECT u.id, r.id, N'DEV demo: expected role after F5'
    FROM dbo.[User] u
    JOIN @Demo d ON d.username = u.username AND d.email = u.email
    JOIN dbo.[Role] r ON r.role_name = d.role_name
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.[UserRole] ur
        WHERE ur.user_id=u.id AND ur.role_id=r.id
    );

    INSERT INTO dbo.[Customer](user_id,full_name,phone,address)
    SELECT u.id,d.full_name,d.phone,N'Địa chỉ demo, Việt Nam'
    FROM dbo.[User] u
    JOIN @Demo d ON d.username=u.username AND d.email=u.email
    WHERE d.role_name=N'CUSTOMER'
      AND NOT EXISTS(SELECT 1 FROM dbo.[Customer] c WHERE c.user_id=u.id);

    COMMIT TRANSACTION;

    PRINT N'DEV seed: 5 demo accounts assigned BCrypt passwords for Qwer@1234 and expected roles.';
    SELECT d.username, d.role_name AS expected_role,
           CASE WHEN u.id IS NULL THEN N'NOT FOUND / EMAIL COLLISION'
                WHEN r.id IS NULL THEN N'EXISTS / CHECK ROLE'
                ELSE N'READY / PASSWORD RESET TO DEV VALUE' END AS account_status
    FROM @Demo d
    LEFT JOIN dbo.[User] u ON u.username=d.username
    LEFT JOIN dbo.UserRole ur ON ur.user_id=u.id
    LEFT JOIN dbo.[Role] r ON r.id=ur.role_id AND r.role_name=d.role_name
    ORDER BY d.role_name;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO

USE [CyberPhoneDB];
GO
SET XACT_ABORT ON;
BEGIN TRY
 BEGIN TRANSACTION;
 DECLARE @NewPermissions TABLE (id BIGINT PRIMARY KEY, code VARCHAR(60));
 INSERT dbo.Permission(code,name,module)
 OUTPUT inserted.id,inserted.code INTO @NewPermissions(id,code)
 SELECT v.code,v.name,v.module FROM (VALUES
  ('REPORT_VIEW',N'Xem báo cáo chi tiết','DASHBOARD'),
  ('REPORT_EXPORT',N'Xuất Excel/PDF','DASHBOARD'),
  ('PAYMENT_VIEW',N'Xem thanh toán','PAYMENT')
 ) v(code,name,module)
 WHERE NOT EXISTS(SELECT 1 FROM dbo.Permission p WHERE p.code=v.code);
 INSERT dbo.RolePermission(role_id,permission_id)
 SELECT r.id,n.id FROM dbo.[Role] r CROSS JOIN @NewPermissions n
 WHERE r.role_name='ADMIN' OR (r.role_name='MANAGER' AND n.code IN ('REPORT_VIEW','REPORT_EXPORT','PAYMENT_VIEW'))
   OR (r.role_name='SALES' AND n.code='PAYMENT_VIEW');
 COMMIT;
 PRINT N'V006: management report/payment permissions installed (preserves existing grants).';
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
GO

USE [CyberPhoneDB];
GO
IF OBJECT_ID(N'dbo.CheckoutMutex', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.CheckoutMutex (id INT NOT NULL PRIMARY KEY);
END;
GO
IF NOT EXISTS (SELECT 1 FROM dbo.CheckoutMutex WHERE id = 1)
    INSERT dbo.CheckoutMutex(id) VALUES (1);
GO
PRINT N'V007: CheckoutMutex initialized for JPA checkout serialization.';
GO

USE [CyberPhoneDB];
GO
SET XACT_ABORT ON;
GO
BEGIN TRY
    BEGIN TRANSACTION;

    DECLARE @sqlCmd NVARCHAR(MAX);

    IF EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
               WHERE c.object_id=OBJECT_ID(N'dbo.CheckoutIdempotency')
                 AND c.name=N'request_hash' AND t.name=N'char')
    BEGIN
        ALTER TABLE dbo.CheckoutIdempotency ALTER COLUMN request_hash VARCHAR(64) NOT NULL;
    END;

    IF EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
               WHERE c.object_id=OBJECT_ID(N'dbo.SalesOrder')
                 AND c.name=N'guest_access_hash' AND t.name=N'char')
    BEGIN
        ALTER TABLE dbo.SalesOrder ALTER COLUMN guest_access_hash VARCHAR(64) NULL;
    END;

    IF EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
               WHERE c.object_id=OBJECT_ID(N'dbo.PasswordResetToken')
                 AND c.name=N'token_hash' AND t.name=N'char')
    BEGIN
        DECLARE @uq SYSNAME;
        SELECT @uq=k.name
        FROM sys.key_constraints k
        JOIN sys.index_columns ic ON ic.object_id=k.parent_object_id
                                 AND ic.index_id=k.unique_index_id
                                 AND ic.key_ordinal=1
        JOIN sys.columns c ON c.object_id=ic.object_id AND c.column_id=ic.column_id
        WHERE k.parent_object_id=OBJECT_ID(N'dbo.PasswordResetToken')
          AND k.type=N'UQ' AND c.name=N'token_hash'
          AND NOT EXISTS (
              SELECT 1 FROM sys.index_columns more
              WHERE more.object_id=k.parent_object_id
                AND more.index_id=k.unique_index_id AND more.key_ordinal>1
          );
        IF @uq IS NULL
            THROW 51080, 'Cannot locate PasswordResetToken.token_hash unique constraint.', 1;
        SET @sqlCmd = N'ALTER TABLE dbo.PasswordResetToken DROP CONSTRAINT ' + QUOTENAME(@uq);
        EXEC sys.sp_executesql @sqlCmd;
        ALTER TABLE dbo.PasswordResetToken ALTER COLUMN token_hash VARCHAR(64) NOT NULL;
        SET @sqlCmd = N'ALTER TABLE dbo.PasswordResetToken ADD CONSTRAINT ' + QUOTENAME(@uq) + N' UNIQUE (token_hash)';
        EXEC sys.sp_executesql @sqlCmd;
    END;

    IF EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
               WHERE c.object_id=OBJECT_ID(N'dbo.ProductReview')
                 AND c.name=N'rating' AND t.name=N'tinyint')
    BEGIN
        IF EXISTS (SELECT 1 FROM sys.check_constraints
                   WHERE parent_object_id=OBJECT_ID(N'dbo.ProductReview')
                     AND name=N'CK_ProductReview_Rating')
            ALTER TABLE dbo.ProductReview DROP CONSTRAINT CK_ProductReview_Rating;

        ALTER TABLE dbo.ProductReview ALTER COLUMN rating INT NOT NULL;
        ALTER TABLE dbo.ProductReview WITH CHECK ADD CONSTRAINT CK_ProductReview_Rating
            CHECK (rating BETWEEN 1 AND 5);
    END;

    IF EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON t.user_type_id=c.user_type_id
               WHERE c.object_id=OBJECT_ID(N'dbo.CheckoutIdempotency') AND c.name=N'request_key'
                 AND t.name=N'varchar' AND c.max_length<>100)
    BEGIN
        IF EXISTS (SELECT 1 FROM dbo.CheckoutIdempotency WHERE DATALENGTH(request_key)>100)
            THROW 51086, 'Cannot change request_key to VARCHAR(100): existing key exceeds 100 bytes.', 1;

        DECLARE @keyPk SYSNAME;
        SELECT @keyPk=k.name
        FROM sys.key_constraints k
        JOIN sys.index_columns ic ON ic.object_id=k.parent_object_id
                                 AND ic.index_id=k.unique_index_id AND ic.key_ordinal=1
        JOIN sys.columns c ON c.object_id=ic.object_id AND c.column_id=ic.column_id
        WHERE k.parent_object_id=OBJECT_ID(N'dbo.CheckoutIdempotency')
          AND k.type=N'PK' AND c.name=N'request_key';
        IF @keyPk IS NULL
            THROW 51087, 'Cannot locate CheckoutIdempotency.request_key primary key.', 1;
        SET @sqlCmd = N'ALTER TABLE dbo.CheckoutIdempotency DROP CONSTRAINT ' + QUOTENAME(@keyPk);
        EXEC sys.sp_executesql @sqlCmd;
        ALTER TABLE dbo.CheckoutIdempotency ALTER COLUMN request_key VARCHAR(100) NOT NULL;
        SET @sqlCmd = N'ALTER TABLE dbo.CheckoutIdempotency ADD CONSTRAINT ' + QUOTENAME(@keyPk) + N' PRIMARY KEY (request_key)';
        EXEC sys.sp_executesql @sqlCmd;
    END;

    IF NOT EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
                   WHERE c.object_id=OBJECT_ID(N'dbo.CheckoutIdempotency') AND c.name=N'request_hash'
                     AND t.name=N'varchar' AND c.max_length=64 AND c.is_nullable=0)
        THROW 51081, 'CheckoutIdempotency.request_hash must be VARCHAR(64) NOT NULL.', 1;
    IF NOT EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
                   WHERE c.object_id=OBJECT_ID(N'dbo.SalesOrder') AND c.name=N'guest_access_hash'
                     AND t.name=N'varchar' AND c.max_length=64 AND c.is_nullable=1)
        THROW 51082, 'SalesOrder.guest_access_hash must be VARCHAR(64) NULL.', 1;
    IF NOT EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
                   WHERE c.object_id=OBJECT_ID(N'dbo.PasswordResetToken') AND c.name=N'token_hash'
                     AND t.name=N'varchar' AND c.max_length=64 AND c.is_nullable=0)
        THROW 51083, 'PasswordResetToken.token_hash must be VARCHAR(64) NOT NULL.', 1;
    IF NOT EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
                   WHERE c.object_id=OBJECT_ID(N'dbo.ProductReview') AND c.name=N'rating'
                     AND t.name=N'int' AND c.is_nullable=0)
        THROW 51084, 'ProductReview.rating must be INT NOT NULL.', 1;
    IF NOT EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON c.user_type_id=t.user_type_id
                   WHERE c.object_id=OBJECT_ID(N'dbo.CheckoutIdempotency') AND c.name=N'request_key'
                     AND t.name=N'varchar' AND c.max_length=100 AND c.is_nullable=0)
        THROW 51085, 'CheckoutIdempotency.request_key must be VARCHAR(100) NOT NULL.', 1;

    COMMIT TRANSACTION;
    PRINT N'V008 OK: JPA/SQL Server types reconciled (data preserved).';
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO

USE [CyberPhoneDB];
GO
SET NOCOUNT ON;
DECLARE @Expected TABLE (
  table_name SYSNAME NOT NULL,
  column_name SYSNAME NOT NULL,
  sql_type SYSNAME NOT NULL,
  max_length SMALLINT NULL,
  numeric_precision TINYINT NULL,
  numeric_scale TINYINT NULL,
  nullable BIT NOT NULL,
  identity_column BIT NOT NULL,
  computed_column BIT NOT NULL,
  PRIMARY KEY (table_name,column_name)
);
INSERT INTO @Expected(table_name,column_name,sql_type,max_length,numeric_precision,numeric_scale,nullable,identity_column,computed_column)
VALUES
(N'Category',N'category_name',N'nvarchar',300,NULL,NULL,0,0,0),
(N'Category',N'description',N'nvarchar',-1,NULL,NULL,1,0,0),
(N'Category',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Category',N'is_active',N'bit',NULL,NULL,NULL,0,0,0),
(N'ChatConversation',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'ChatConversation',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'ChatConversation',N'status',N'varchar',20,NULL,NULL,0,0,0),
(N'ChatConversation',N'user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ChatMessage',N'content',N'nvarchar',4000,NULL,NULL,0,0,0),
(N'ChatMessage',N'conversation_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ChatMessage',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'ChatMessage',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'ChatMessage',N'read_at',N'datetime2',NULL,NULL,0,1,0,0),
(N'ChatMessage',N'sender_user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'CheckoutIdempotency',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'CheckoutIdempotency',N'order_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'CheckoutIdempotency',N'request_hash',N'varchar',64,NULL,NULL,0,0,0),
(N'CheckoutIdempotency',N'request_key',N'varchar',100,NULL,NULL,0,0,0),
(N'CheckoutMutex',N'id',N'int',NULL,NULL,NULL,0,0,0),
(N'Customer',N'address',N'nvarchar',1000,NULL,NULL,1,0,0),
(N'Customer',N'full_name',N'nvarchar',300,NULL,NULL,0,0,0),
(N'Customer',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Customer',N'phone',N'varchar',20,NULL,NULL,0,0,0),
(N'Customer',N'user_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'DeviceAssignment',N'assigned_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'DeviceAssignment',N'device_unit_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'DeviceAssignment',N'order_detail_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'DeviceUnit',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'DeviceUnit',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'DeviceUnit',N'imei',N'varchar',20,NULL,NULL,1,0,0),
(N'DeviceUnit',N'product_variant_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'DeviceUnit',N'serial_number',N'varchar',100,NULL,NULL,1,0,0),
(N'DeviceUnit',N'status',N'nvarchar',60,NULL,NULL,0,0,0),
(N'Discount',N'code',N'varchar',50,NULL,NULL,0,0,0),
(N'Discount',N'discount_type',N'varchar',30,NULL,NULL,0,0,0),
(N'Discount',N'discount_value',N'decimal',NULL,18,2,0,0,0),
(N'Discount',N'end_date',N'datetime2',NULL,NULL,0,0,0,0),
(N'Discount',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Discount',N'max_discount_amount',N'decimal',NULL,18,2,1,0,0),
(N'Discount',N'name',N'nvarchar',400,NULL,NULL,0,0,0),
(N'Discount',N'scope',N'varchar',30,NULL,NULL,0,0,0),
(N'Discount',N'start_date',N'datetime2',NULL,NULL,0,0,0,0),
(N'OrderDetail',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'OrderDetail',N'line_total',N'decimal',NULL,18,2,1,0,1),
(N'OrderDetail',N'order_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'OrderDetail',N'product_variant_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'OrderDetail',N'quantity',N'int',NULL,NULL,NULL,0,0,0),
(N'OrderDetail',N'snapshot_product_name',N'nvarchar',400,NULL,NULL,1,0,0),
(N'OrderDetail',N'snapshot_sku',N'varchar',100,NULL,NULL,1,0,0),
(N'OrderDetail',N'unit_price',N'decimal',NULL,18,2,0,0,0),
(N'OrderStatusHistory',N'changed_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'OrderStatusHistory',N'changed_by_user_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'OrderStatusHistory',N'from_status',N'nvarchar',60,NULL,NULL,1,0,0),
(N'OrderStatusHistory',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'OrderStatusHistory',N'note',N'nvarchar',1000,NULL,NULL,1,0,0),
(N'OrderStatusHistory',N'order_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'OrderStatusHistory',N'to_status',N'nvarchar',60,NULL,NULL,0,0,0),
(N'PasswordResetToken',N'consumed_at',N'datetime2',NULL,NULL,0,1,0,0),
(N'PasswordResetToken',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'PasswordResetToken',N'expires_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'PasswordResetToken',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'PasswordResetToken',N'token_hash',N'varchar',64,NULL,NULL,0,0,0),
(N'PasswordResetToken',N'user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'PaymentHistory',N'actor_user_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'PaymentHistory',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'PaymentHistory',N'event',N'varchar',30,NULL,NULL,0,0,0),
(N'PaymentHistory',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'PaymentHistory',N'note',N'nvarchar',600,NULL,NULL,1,0,0),
(N'PaymentHistory',N'order_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'Permission',N'code',N'varchar',60,NULL,NULL,0,0,0),
(N'Permission',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Permission',N'module',N'varchar',40,NULL,NULL,0,0,0),
(N'Permission',N'name',N'nvarchar',240,NULL,NULL,0,0,0),
(N'PermissionAudit',N'actor_user_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'PermissionAudit',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'PermissionAudit',N'granted',N'bit',NULL,NULL,NULL,0,0,0),
(N'PermissionAudit',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'PermissionAudit',N'permission_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'PermissionAudit',N'role_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'Product',N'brand',N'nvarchar',200,NULL,NULL,1,0,0),
(N'Product',N'category_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'Product',N'description',N'nvarchar',-1,NULL,NULL,1,0,0),
(N'Product',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Product',N'is_active',N'bit',NULL,NULL,NULL,0,0,0),
(N'Product',N'name',N'nvarchar',400,NULL,NULL,0,0,0),
(N'ProductFavorite',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'ProductFavorite',N'product_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ProductFavorite',N'user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ProductReview',N'comment',N'nvarchar',4000,NULL,NULL,0,0,0),
(N'ProductReview',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'ProductReview',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'ProductReview',N'product_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ProductReview',N'rating',N'int',NULL,NULL,NULL,0,0,0),
(N'ProductReview',N'status',N'varchar',20,NULL,NULL,0,0,0),
(N'ProductReview',N'updated_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'ProductReview',N'user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ProductVariant',N'color',N'nvarchar',200,NULL,NULL,1,0,0),
(N'ProductVariant',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'ProductVariant',N'img_url',N'nvarchar',2000,NULL,NULL,1,0,0),
(N'ProductVariant',N'price',N'decimal',NULL,18,2,0,0,0),
(N'ProductVariant',N'product_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ProductVariant',N'ram',N'nvarchar',100,NULL,NULL,1,0,0),
(N'ProductVariant',N'reserved_quantity',N'int',NULL,NULL,NULL,0,0,0),
(N'ProductVariant',N'sku',N'varchar',100,NULL,NULL,0,0,0),
(N'ProductVariant',N'status',N'nvarchar',60,NULL,NULL,0,0,0),
(N'ProductVariant',N'stock_quantity',N'int',NULL,NULL,NULL,0,0,0),
(N'ProductVariant',N'storage',N'nvarchar',100,NULL,NULL,1,0,0),
(N'ProductVariantImage',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'ProductVariantImage',N'image_url',N'nvarchar',2000,NULL,NULL,0,0,0),
(N'ProductVariantImage',N'is_primary',N'bit',NULL,NULL,NULL,0,0,0),
(N'ProductVariantImage',N'product_variant_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'ProductVariantImage',N'sort_order',N'int',NULL,NULL,NULL,0,0,0),
(N'Role',N'description',N'nvarchar',1000,NULL,NULL,1,0,0),
(N'Role',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Role',N'role_name',N'nvarchar',200,NULL,NULL,0,0,0),
(N'RolePermission',N'permission_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'RolePermission',N'role_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'SalesOrder',N'contact_name',N'nvarchar',300,NULL,NULL,1,0,0),
(N'SalesOrder',N'contact_phone',N'varchar',20,NULL,NULL,0,0,0),
(N'SalesOrder',N'created_at',N'datetime2',NULL,NULL,0,0,0,0),
(N'SalesOrder',N'created_by_user_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'SalesOrder',N'customer_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'SalesOrder',N'discount_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'SalesOrder',N'fulfillment_method',N'varchar',20,NULL,NULL,0,0,0),
(N'SalesOrder',N'guest_access_hash',N'varchar',64,NULL,NULL,1,0,0),
(N'SalesOrder',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'SalesOrder',N'order_discount_total',N'decimal',NULL,18,2,0,0,0),
(N'SalesOrder',N'paid_at',N'datetime2',NULL,NULL,0,1,0,0),
(N'SalesOrder',N'payment_method',N'nvarchar',100,NULL,NULL,0,0,0),
(N'SalesOrder',N'payment_note',N'nvarchar',600,NULL,NULL,1,0,0),
(N'SalesOrder',N'payment_status',N'varchar',25,NULL,NULL,0,0,0),
(N'SalesOrder',N'shipping_address',N'nvarchar',1000,NULL,NULL,1,0,0),
(N'SalesOrder',N'shipping_fee',N'decimal',NULL,18,2,0,0,0),
(N'SalesOrder',N'status',N'nvarchar',60,NULL,NULL,0,0,0),
(N'SalesOrder',N'subtotal',N'decimal',NULL,18,2,0,0,0),
(N'SalesOrder',N'total_amount',N'decimal',NULL,18,2,0,0,0),
(N'StockIssue',N'created_by_user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockIssue',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'StockIssue',N'issue_date',N'datetime2',NULL,NULL,0,0,0,0),
(N'StockIssue',N'order_id',N'bigint',NULL,NULL,NULL,1,0,0),
(N'StockIssue',N'status',N'nvarchar',60,NULL,NULL,0,0,0),
(N'StockIssue',N'total_cost',N'decimal',NULL,18,2,0,0,0),
(N'StockIssueDetail',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'StockIssueDetail',N'line_total',N'decimal',NULL,18,2,1,0,1),
(N'StockIssueDetail',N'product_variant_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockIssueDetail',N'quantity',N'int',NULL,NULL,NULL,0,0,0),
(N'StockIssueDetail',N'stock_issue_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockIssueDetail',N'unit_cost',N'decimal',NULL,18,2,0,0,0),
(N'StockReceipt',N'created_by_user_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockReceipt',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'StockReceipt',N'receipt_date',N'datetime2',NULL,NULL,0,0,0,0),
(N'StockReceipt',N'status',N'nvarchar',60,NULL,NULL,0,0,0),
(N'StockReceipt',N'supplier_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockReceipt',N'total_amount',N'decimal',NULL,18,2,0,0,0),
(N'StockReceiptDetail',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'StockReceiptDetail',N'line_total',N'decimal',NULL,18,2,1,0,1),
(N'StockReceiptDetail',N'product_variant_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockReceiptDetail',N'quantity',N'int',NULL,NULL,NULL,0,0,0),
(N'StockReceiptDetail',N'stock_receipt_id',N'bigint',NULL,NULL,NULL,0,0,0),
(N'StockReceiptDetail',N'unit_cost',N'decimal',NULL,18,2,0,0,0),
(N'Supplier',N'address',N'nvarchar',1000,NULL,NULL,1,0,0),
(N'Supplier',N'email',N'nvarchar',508,NULL,NULL,1,0,0),
(N'Supplier',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'Supplier',N'name',N'nvarchar',400,NULL,NULL,0,0,0),
(N'Supplier',N'phone',N'varchar',20,NULL,NULL,1,0,0),
(N'User',N'auth_provider',N'varchar',30,NULL,NULL,0,0,0),
(N'User',N'date_of_birth',N'date',NULL,NULL,NULL,1,0,0),
(N'User',N'email',N'nvarchar',508,NULL,NULL,1,0,0),
(N'User',N'full_name',N'nvarchar',300,NULL,NULL,0,0,0),
(N'User',N'gender',N'nvarchar',40,NULL,NULL,1,0,0),
(N'User',N'id',N'bigint',NULL,NULL,NULL,0,1,0),
(N'User',N'is_active',N'bit',NULL,NULL,NULL,0,0,0),
(N'User',N'password_hash',N'nvarchar',510,NULL,NULL,1,0,0),
(N'User',N'phone',N'varchar',20,NULL,NULL,1,0,0),
(N'User',N'username',N'nvarchar',200,NULL,NULL,1,0,0);

DECLARE @Mismatches TABLE (
 table_name SYSNAME, column_name SYSNAME, expected_type SYSNAME,
 actual_type SYSNAME NULL, details NVARCHAR(500)
);
INSERT INTO @Mismatches(table_name,column_name,expected_type,actual_type,details)
SELECT e.table_name,e.column_name,e.sql_type,t.name,
       CONCAT(N'Expected byte length=',COALESCE(CONVERT(VARCHAR(10),e.max_length),N'-'),
              N', actual=',COALESCE(CONVERT(VARCHAR(10),c.max_length),N'-'),
              N'; expected nullable=',e.nullable,N', actual=',COALESCE(CONVERT(VARCHAR(10),c.is_nullable),N'-'),
              N'; expected precision/scale=',COALESCE(CONVERT(VARCHAR(10),e.numeric_precision),N'-'),N'/',COALESCE(CONVERT(VARCHAR(10),e.numeric_scale),N'-'),
              N', actual=',COALESCE(CONVERT(VARCHAR(10),c.precision),N'-'),N'/',COALESCE(CONVERT(VARCHAR(10),c.scale),N'-'),
              N'; expected identity/computed=',e.identity_column,N'/',e.computed_column)
FROM @Expected e
LEFT JOIN sys.schemas sc ON sc.name=N'dbo'
LEFT JOIN sys.tables tb ON tb.name=e.table_name AND tb.schema_id=sc.schema_id
LEFT JOIN sys.columns c ON c.object_id=tb.object_id AND c.name=e.column_name
LEFT JOIN sys.types t ON t.user_type_id=c.user_type_id
WHERE c.column_id IS NULL
   OR t.name<>e.sql_type
   OR (e.max_length IS NOT NULL AND c.max_length<>e.max_length)
   OR (e.numeric_precision IS NOT NULL AND c.precision<>e.numeric_precision)
   OR (e.numeric_scale IS NOT NULL AND c.scale<>e.numeric_scale)
   OR (c.is_computed=0 AND c.is_nullable<>e.nullable)
   OR c.is_identity<>e.identity_column
   OR c.is_computed<>e.computed_column;

SELECT table_name,column_name,expected_type,actual_type,details FROM @Mismatches ORDER BY table_name,column_name;
IF EXISTS (SELECT 1 FROM @Mismatches)
    THROW 51090, 'JPA schema audit FAIL: review the mismatch result set above.', 1;

IF OBJECT_ID(N'dbo.UserRole',N'U') IS NULL OR OBJECT_ID(N'dbo.DiscountVariant',N'U') IS NULL
    THROW 51091, 'Missing UserRole or DiscountVariant association table.', 1;

PRINT N'JPA SCHEMA AUDIT PASS: 29 entities / 175 mapped columns / 2 association tables.';

DECLARE @ExpectedFk TABLE (
  child_table SYSNAME NOT NULL,child_column SYSNAME NOT NULL,
  parent_table SYSNAME NOT NULL,parent_column SYSNAME NOT NULL
);
INSERT INTO @ExpectedFk(child_table,child_column,parent_table,parent_column)
VALUES
(N'ChatConversation',N'user_id',N'User',N'id'),
(N'ChatMessage',N'conversation_id',N'ChatConversation',N'id'),
(N'ChatMessage',N'sender_user_id',N'User',N'id'),
(N'CheckoutIdempotency',N'order_id',N'SalesOrder',N'id'),
(N'Customer',N'user_id',N'User',N'id'),
(N'DeviceAssignment',N'device_unit_id',N'DeviceUnit',N'id'),
(N'DeviceAssignment',N'order_detail_id',N'OrderDetail',N'id'),
(N'DeviceUnit',N'product_variant_id',N'ProductVariant',N'id'),
(N'DiscountVariant',N'discount_id',N'Discount',N'id'),
(N'DiscountVariant',N'product_variant_id',N'ProductVariant',N'id'),
(N'OrderDetail',N'order_id',N'SalesOrder',N'id'),
(N'OrderDetail',N'product_variant_id',N'ProductVariant',N'id'),
(N'OrderStatusHistory',N'changed_by_user_id',N'User',N'id'),
(N'OrderStatusHistory',N'order_id',N'SalesOrder',N'id'),
(N'PasswordResetToken',N'user_id',N'User',N'id'),
(N'PaymentHistory',N'actor_user_id',N'User',N'id'),
(N'PaymentHistory',N'order_id',N'SalesOrder',N'id'),
(N'PermissionAudit',N'actor_user_id',N'User',N'id'),
(N'PermissionAudit',N'permission_id',N'Permission',N'id'),
(N'PermissionAudit',N'role_id',N'Role',N'id'),
(N'Product',N'category_id',N'Category',N'id'),
(N'ProductFavorite',N'product_id',N'Product',N'id'),
(N'ProductFavorite',N'user_id',N'User',N'id'),
(N'ProductReview',N'product_id',N'Product',N'id'),
(N'ProductReview',N'user_id',N'User',N'id'),
(N'ProductVariant',N'product_id',N'Product',N'id'),
(N'ProductVariantImage',N'product_variant_id',N'ProductVariant',N'id'),
(N'RolePermission',N'permission_id',N'Permission',N'id'),
(N'RolePermission',N'role_id',N'Role',N'id'),
(N'SalesOrder',N'created_by_user_id',N'User',N'id'),
(N'SalesOrder',N'customer_id',N'Customer',N'id'),
(N'SalesOrder',N'discount_id',N'Discount',N'id'),
(N'StockIssue',N'created_by_user_id',N'User',N'id'),
(N'StockIssue',N'order_id',N'SalesOrder',N'id'),
(N'StockIssueDetail',N'product_variant_id',N'ProductVariant',N'id'),
(N'StockIssueDetail',N'stock_issue_id',N'StockIssue',N'id'),
(N'StockReceipt',N'created_by_user_id',N'User',N'id'),
(N'StockReceipt',N'supplier_id',N'Supplier',N'id'),
(N'StockReceiptDetail',N'product_variant_id',N'ProductVariant',N'id'),
(N'StockReceiptDetail',N'stock_receipt_id',N'StockReceipt',N'id'),
(N'UserRole',N'role_id',N'Role',N'id'),
(N'UserRole',N'user_id',N'User',N'id');
DECLARE @MissingFk TABLE (child_table SYSNAME,child_column SYSNAME,parent_table SYSNAME,parent_column SYSNAME);
INSERT INTO @MissingFk(child_table,child_column,parent_table,parent_column)
SELECT e.child_table,e.child_column,e.parent_table,e.parent_column
FROM @ExpectedFk e
WHERE NOT EXISTS (
 SELECT 1 FROM sys.foreign_key_columns fkc
 JOIN sys.foreign_keys fk ON fk.object_id=fkc.constraint_object_id AND fk.is_disabled=0
 JOIN sys.tables ct ON ct.object_id=fkc.parent_object_id
 JOIN sys.schemas cs ON cs.schema_id=ct.schema_id AND cs.name=N'dbo'
 JOIN sys.columns cc ON cc.object_id=ct.object_id AND cc.column_id=fkc.parent_column_id
 JOIN sys.tables pt ON pt.object_id=fkc.referenced_object_id
 JOIN sys.schemas ps ON ps.schema_id=pt.schema_id AND ps.name=N'dbo'
 JOIN sys.columns pc ON pc.object_id=pt.object_id AND pc.column_id=fkc.referenced_column_id
 WHERE ct.name=e.child_table AND cc.name=e.child_column
   AND pt.name=e.parent_table AND pc.name=e.parent_column
);
SELECT * FROM @MissingFk ORDER BY child_table,child_column;
IF EXISTS (SELECT 1 FROM @MissingFk)
 THROW 51092, 'FK AUDIT FAIL: missing or disabled expected foreign keys.', 1;
PRINT N'FK AUDIT PASS: 42 expected enabled foreign key relationships.';

GO

USE [CyberPhoneDB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
GO
BEGIN TRY
 BEGIN TRANSACTION;
 DECLARE @Admin BIGINT=(SELECT id FROM dbo.[User] WHERE username=N'cyberadmin');
 DECLARE @Customer BIGINT=(SELECT id FROM dbo.[Customer] WHERE user_id=(SELECT id FROM dbo.[User] WHERE username=N'cybercustomer'));
 IF @Admin IS NULL OR @Customer IS NULL THROW 52100,'V4 demo: run V005 demo-account seed first.',1;

 INSERT dbo.Category(category_name,description,is_active)
 SELECT v.title,N'V4-DEMO: dữ liệu minh họa để kiểm thử',1
 FROM (VALUES(N'iPhone'),(N'iPad'),(N'AirPods'),(N'Phụ kiện'),(N'Apple Watch')) v(title)
 WHERE NOT EXISTS(SELECT 1 FROM dbo.Category c WHERE c.category_name=v.title);

 DECLARE @Products TABLE(name NVARCHAR(200),category NVARCHAR(150),description NVARCHAR(400),basePrice DECIMAL(18,2),slug VARCHAR(60));
 INSERT @Products VALUES
 (N'iPhone 16 Pro Max',N'iPhone',N'Bản demo · máy mới · nhiều cấu hình',31990000,'iphone-16-pro-max'),
 (N'iPhone 16 Pro',N'iPhone',N'Bản demo · máy mới · nhiều màu',27490000,'iphone-16-pro'),
 (N'iPhone 16',N'iPhone',N'Bản demo · thiết kế và hiệu năng',20490000,'iphone-16'),
 (N'iPhone 15 Pro Max',N'iPhone',N'Bản demo · sản phẩm Apple',23990000,'iphone-15-pro-max'),
 (N'iPhone 15',N'iPhone',N'Bản demo · iPhone tiêu chuẩn',16990000,'iphone-15'),
 (N'iPhone 14',N'iPhone',N'Bản demo · model thế hệ trước',12490000,'iphone-14'),
 (N'iPhone 13',N'iPhone',N'Bản demo · model tiết kiệm',9990000,'iphone-13'),
 (N'iPad Air',N'iPad',N'Bản demo · máy tính bảng',15990000,'ipad-air'),
 (N'iPad Mini',N'iPad',N'Bản demo · máy tính bảng nhỏ gọn',12490000,'ipad-mini'),
 (N'AirPods Pro',N'AirPods',N'Bản demo · tai nghe chống ồn',5490000,'airpods-pro'),
 (N'AirPods 4',N'AirPods',N'Bản demo · tai nghe không dây',3490000,'airpods-4'),
 (N'Apple Watch Series',N'Apple Watch',N'Bản demo · đồng hồ thông minh',8990000,'apple-watch'),
 (N'Ốp lưng MagSafe',N'Phụ kiện',N'Bản demo · phụ kiện bảo vệ',490000,'case-magsafe'),
 (N'Cáp USB-C 1m',N'Phụ kiện',N'Bản demo · phụ kiện sạc',390000,'cable-usbc'),
 (N'Củ sạc USB-C 20W',N'Phụ kiện',N'Bản demo · phụ kiện nguồn',590000,'charger-20w');

 INSERT dbo.Product(category_id,name,brand,description,is_active)
 SELECT c.id,p.name,N'Apple',p.description,1
 FROM @Products p JOIN dbo.Category c ON c.category_name=p.category
 WHERE NOT EXISTS(SELECT 1 FROM dbo.Product a WHERE a.name=p.name AND a.brand=N'Apple');

 DECLARE @Variants TABLE(sku VARCHAR(100) PRIMARY KEY,name NVARCHAR(200),price DECIMAL(18,2),storage NVARCHAR(50),color NVARCHAR(100),slug VARCHAR(60));
 INSERT @Variants
 SELECT 'V4-'+UPPER(p.slug)+'-BASE',p.name,p.basePrice,
   CASE WHEN p.category IN(N'Phụ kiện',N'AirPods',N'Apple Watch') THEN N'Tiêu chuẩn' ELSE N'128GB' END,
   N'Đen',p.slug
 FROM @Products p;
 INSERT @Variants
 SELECT 'V4-'+UPPER(p.slug)+'-PLUS',p.name,p.basePrice+2000000,N'256GB',N'Titan tự nhiên',p.slug
 FROM @Products p WHERE p.category IN(N'iPhone',N'iPad');
 INSERT dbo.ProductVariant(product_id,sku,color,storage,ram,price,img_url,status)
 SELECT pr.id,v.sku,v.color,v.storage,N'8GB',v.price,
   '/demo/'+v.slug+'.svg',N'ACTIVE'
 FROM @Variants v JOIN dbo.Product pr ON pr.name=v.name AND pr.brand=N'Apple'
 WHERE NOT EXISTS(SELECT 1 FROM dbo.ProductVariant e WHERE e.sku=v.sku);

 INSERT dbo.Supplier(name,phone,address,email)
 SELECT v.name,v.phone,N'Kho minh họa V4 · Việt Nam',v.email
 FROM(VALUES(N'V4-DEMO Apple Distributor','0901000001',N'apple-demo@example.test'),
            (N'V4-DEMO Mobile Supply','0901000002',N'mobile-demo@example.test'),
            (N'V4-DEMO Accessories','0901000003',N'accessories-demo@example.test'))v(name,phone,email)
 WHERE NOT EXISTS(SELECT 1 FROM dbo.Supplier s WHERE s.name=v.name);

 INSERT dbo.Discount(code,name,scope,discount_type,discount_value,max_discount_amount,start_date,end_date)
 SELECT v.code,v.name,'ORDER',v.kind,v.amount,v.maxAmount,DATEADD(day,-30,SYSUTCDATETIME()),DATEADD(day,365,SYSUTCDATETIME())
 FROM(VALUES('V4WELCOME10',N'V4-DEMO Giảm 10%','PERCENT',CONVERT(DECIMAL(18,2),10),CONVERT(DECIMAL(18,2),500000)),
           ('V4SAVE200',N'V4-DEMO Giảm 200.000','AMOUNT',CONVERT(DECIMAL(18,2),200000),CONVERT(DECIMAL(18,2),NULL)),
           ('V4SAVE5',N'V4-DEMO Giảm 5%','PERCENT',CONVERT(DECIMAL(18,2),5),CONVERT(DECIMAL(18,2),400000))) v(code,name,kind,amount,maxAmount)
 WHERE NOT EXISTS(SELECT 1 FROM dbo.Discount d WHERE d.code=v.code);
 COMMIT TRANSACTION;
 PRINT N'V4 DEMO: categories, products, SKU, suppliers and discount codes ready.';
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
GO

BEGIN TRY
 BEGIN TRANSACTION;
 DECLARE @Admin BIGINT=(SELECT id FROM dbo.[User] WHERE username='cyberadmin');
 DECLARE @Supplier BIGINT,@Receipt BIGINT,@ReceiptDate DATETIME2(0);
 DECLARE @sid INT=1;
 WHILE @sid<=3
 BEGIN
   SELECT @Supplier=id FROM dbo.Supplier
   WHERE name=CASE @sid WHEN 1 THEN N'V4-DEMO Apple Distributor'
     WHEN 2 THEN N'V4-DEMO Mobile Supply' ELSE N'V4-DEMO Accessories' END;
   SET @ReceiptDate=DATEADD(day,@sid-1,CONVERT(DATETIME2(0),'2026-10-01T00:00:00'));
   IF NOT EXISTS(SELECT 1 FROM dbo.StockReceipt
     WHERE supplier_id=@Supplier AND receipt_date=@ReceiptDate)
   BEGIN
     INSERT dbo.StockReceipt(supplier_id,created_by_user_id,receipt_date,status,total_amount)
     VALUES(@Supplier,@Admin,@ReceiptDate,N'DRAFT',0);
     SET @Receipt=SCOPE_IDENTITY();
     INSERT dbo.StockReceiptDetail(stock_receipt_id,product_variant_id,quantity,unit_cost)
     SELECT @Receipt, v.id,30,CONVERT(DECIMAL(18,2),v.price*0.7)
     FROM (
       SELECT id,price,ROW_NUMBER() OVER(ORDER BY sku) rn FROM dbo.ProductVariant
       WHERE sku LIKE 'V4-%' OR sku='IP15-DEMO-128-BL'
     ) v WHERE (v.rn-1)%3=@sid-1;
     EXEC dbo.usp_ConfirmStockReceipt @Receipt;
   END;
   SET @sid=@sid+1;
 END;
 COMMIT;
 PRINT N'V4 DEMO: three stock receipts processed.';
END TRY BEGIN CATCH IF XACT_STATE()<>0 ROLLBACK; THROW; END CATCH;
GO

BEGIN TRY
 BEGIN TRANSACTION;
 DECLARE @Admin BIGINT=(SELECT id FROM dbo.[User] WHERE username='cyberadmin');
 DECLARE @DemoUser BIGINT=(SELECT id FROM dbo.[User] WHERE username='cybercustomer');
 DECLARE @Customer BIGINT=(SELECT id FROM dbo.Customer WHERE user_id=@DemoUser);
 DECLARE @n INT=1;
 WHILE @n<=30
 BEGIN
   DECLARE @DemoName NVARCHAR(150)=N'V4-DEMO-ORDER-'+RIGHT('000'+CONVERT(VARCHAR(3),@n),3);
   IF NOT EXISTS(SELECT 1 FROM dbo.SalesOrder WHERE contact_name=@DemoName)
   BEGIN
     DECLARE @Variant BIGINT, @Price DECIMAL(18,2), @Status NVARCHAR(30),
             @Order BIGINT, @issue BIGINT, @created DATETIME2(0);
     SELECT @Variant=x.id,@Price=x.price FROM (
       SELECT id,price,ROW_NUMBER() OVER(ORDER BY sku) row_no
       FROM dbo.ProductVariant WHERE sku LIKE 'V4-%' AND sku NOT LIKE 'V4-APPLE-WATCH%'
     ) x WHERE x.row_no=1+(@n-1)%15;
     IF @Variant IS NULL THROW 52102,'V4 demo SKU not found.',1;
     SET @Status=CASE @n%7 WHEN 0 THEN N'PENDING' WHEN 1 THEN N'CONFIRMED'
       WHEN 2 THEN N'PREPARING' WHEN 3 THEN N'SHIPPED' WHEN 4 THEN N'COMPLETED'
       WHEN 5 THEN N'CANCELLED' ELSE N'PICKUP_READY' END;
     SET @created=DATEADD(day,-(@n*2),SYSUTCDATETIME());
     DECLARE @Bank BIT=CASE WHEN @n%2=0 THEN 1 ELSE 0 END;
     DECLARE @paid BIT=CASE WHEN (@Bank=1 AND @Status IN(N'SHIPPED',N'COMPLETED',N'PICKUP_READY'))
       OR (@Bank=0 AND @Status=N'COMPLETED') THEN 1 ELSE 0 END;
     DECLARE @Shipping DECIMAL(18,2)=CASE WHEN @n%4=0 THEN 0 ELSE 30000 END;
     INSERT dbo.SalesOrder(customer_id,created_by_user_id,contact_name,contact_phone,
       shipping_address,fulfillment_method,payment_method,status,subtotal,order_discount_total,
       shipping_fee,total_amount,created_at,payment_status,paid_at,payment_note)
     VALUES(@Customer,@DemoUser,@DemoName,'0900000015',
       CASE WHEN @Shipping=0 THEN NULL ELSE N'Địa chỉ demo, Việt Nam' END,
       CASE WHEN @Shipping=0 THEN 'PICKUP' ELSE 'DELIVERY' END,
       CASE WHEN @Bank=1 THEN 'BANK_TRANSFER' ELSE 'COD' END,
       CASE WHEN @Status IN(N'SHIPPED',N'COMPLETED',N'PICKUP_READY') THEN N'PREPARING' ELSE @Status END,
       @Price,0,@Shipping,@Price+@Shipping,@created,
       CASE WHEN @paid=1 THEN 'PAID' ELSE 'UNPAID' END,
       CASE WHEN @paid=1 THEN DATEADD(day,1,@created) ELSE NULL END,
       N'V4-DEMO: giao dịch giả lập, không phải tiền thực nhận');
     SET @Order=SCOPE_IDENTITY();
     INSERT dbo.OrderDetail(order_id,product_variant_id,unit_price,quantity,snapshot_sku,snapshot_product_name)
     SELECT @Order,v.id,v.price,1,v.sku,p.name FROM dbo.ProductVariant v
       JOIN dbo.Product p ON p.id=v.product_id WHERE v.id=@Variant;
     INSERT dbo.OrderStatusHistory(order_id,from_status,to_status,changed_by_user_id,note,changed_at)
     VALUES(@Order,NULL,'PENDING',@DemoUser,N'V4-DEMO: đặt hàng minh họa',@created);
     IF @Status='CANCELLED'
     BEGIN
       INSERT dbo.OrderStatusHistory(order_id,from_status,to_status,changed_by_user_id,note,changed_at)
       VALUES(@Order,'PENDING','CANCELLED',@DemoUser,N'Khách hủy: dữ liệu demo',DATEADD(hour,1,@created));
     END
     ELSE
     BEGIN
       UPDATE dbo.ProductVariant
       SET reserved_quantity=reserved_quantity+1
       WHERE id=@Variant AND stock_quantity-reserved_quantity>=1;
       IF @@ROWCOUNT<>1 THROW 52103,'V4 demo: insufficient stock to reserve.',1;
       IF @Status<>'PENDING'
         INSERT dbo.OrderStatusHistory(order_id,from_status,to_status,changed_by_user_id,note,changed_at)
         VALUES(@Order,'PENDING','CONFIRMED',@Admin,N'Nhân viên xác nhận đơn demo',DATEADD(hour,1,@created));
       IF @Status IN(N'PREPARING',N'SHIPPED',N'COMPLETED',N'PICKUP_READY')
         INSERT dbo.OrderStatusHistory(order_id,from_status,to_status,changed_by_user_id,note,changed_at)
         VALUES(@Order,'CONFIRMED','PREPARING',@Admin,N'Đang chuẩn bị hàng demo',DATEADD(hour,2,@created));
       IF @Status IN(N'SHIPPED',N'COMPLETED',N'PICKUP_READY')
       BEGIN
         INSERT dbo.StockIssue(order_id,created_by_user_id,issue_date,total_cost,status)
         VALUES(@Order,@Admin,DATEADD(hour,3,@created),0,N'DRAFT');
         SET @issue=SCOPE_IDENTITY();
         INSERT dbo.StockIssueDetail(stock_issue_id,product_variant_id,quantity,unit_cost)
         VALUES(@issue,@Variant,1,CONVERT(DECIMAL(18,2),@Price*0.7));
         EXEC dbo.usp_ConfirmStockIssue @issue;
         UPDATE dbo.SalesOrder SET status=@Status WHERE id=@Order;
         INSERT dbo.OrderStatusHistory(order_id,from_status,to_status,changed_by_user_id,note,changed_at)
         VALUES(@Order,'PREPARING',@Status,@Admin,N'Xuất hàng minh họa',DATEADD(hour,3,@created));
       END
     END
     IF @paid=1
       INSERT dbo.PaymentHistory(order_id,actor_user_id,event,note,created_at)
       VALUES(@Order,@Admin,'PAID',N'V4-DEMO: thanh toán mô phỏng, KHÔNG phải giao dịch thực',DATEADD(day,1,@created));
   END;
   SET @n=@n+1;
 END;
 COMMIT;
 PRINT N'V4 DEMO: 30 example orders, stock issues, payment history and order history ready.';
END TRY BEGIN CATCH IF XACT_STATE()<>0 ROLLBACK; THROW; END CATCH;
GO

BEGIN TRY
 BEGIN TRANSACTION;
 IF NOT EXISTS(SELECT 1 FROM dbo.StockIssue WHERE order_id IS NULL
   AND issue_date=CONVERT(DATETIME2(0),'2026-10-04T08:00:00'))
 BEGIN
   DECLARE @Issue BIGINT,@Variant BIGINT;
   SELECT @Variant=MIN(id) FROM dbo.ProductVariant WHERE sku LIKE 'V4-%';
   INSERT dbo.StockIssue(order_id,created_by_user_id,issue_date,total_cost,status)
   VALUES(NULL,(SELECT id FROM dbo.[User] WHERE username='cyberwarehouse'),
        CONVERT(DATETIME2(0),'2026-10-04T08:00:00'),0,'DRAFT');
   SET @Issue=SCOPE_IDENTITY();
   INSERT dbo.StockIssueDetail(stock_issue_id,product_variant_id,quantity,unit_cost)
   SELECT @Issue,id,2,CONVERT(DECIMAL(18,2),price*0.7)
   FROM dbo.ProductVariant WHERE id=@Variant;
   EXEC dbo.usp_ConfirmStockIssue @Issue;
 END;
 COMMIT;
 PRINT N'V4 DEMO: manual outbound stock issue ready.';
END TRY BEGIN CATCH IF XACT_STATE()<>0 ROLLBACK; THROW; END CATCH;
GO

BEGIN TRY
 BEGIN TRANSACTION;
 DECLARE @FanRole BIGINT=(SELECT id FROM dbo.Role WHERE role_name=N'CUSTOMER');
 DECLARE @BaseHash NVARCHAR(255)=(SELECT password_hash FROM dbo.[User] WHERE username=N'cybercustomer');
 DECLARE @i INT=1;
 WHILE @i<=9
 BEGIN
  DECLARE @Username NVARCHAR(100)=N'v4demofan'+RIGHT('00'+CONVERT(VARCHAR(2),@i),2);
  DECLARE @Email NVARCHAR(254)=@Username+N'@example.test';
  IF NOT EXISTS(SELECT 1 FROM dbo.[User] WHERE username=@Username)
   INSERT dbo.[User](username,full_name,email,password_hash,phone,auth_provider,is_active)
   VALUES(@Username,N'V4 DEMO Fan '+CONVERT(NVARCHAR(3),@i),@Email,@BaseHash,
          '090088'+RIGHT('0000'+CONVERT(VARCHAR(4),@i),4),'LOCAL',1);
  DECLARE @U BIGINT=(SELECT id FROM dbo.[User] WHERE username=@Username AND email=@Email);
  IF @U IS NULL THROW 52120,'Demo customer username collision.',1;
  IF NOT EXISTS(SELECT 1 FROM dbo.UserRole WHERE user_id=@U AND role_id=@FanRole)
   INSERT dbo.UserRole(user_id,role_id,description) VALUES(@U,@FanRole,N'V4 DEMO CUSTOMER');
  IF NOT EXISTS(SELECT 1 FROM dbo.Customer WHERE user_id=@U)
   INSERT dbo.Customer(user_id,full_name,phone,address)
   VALUES(@U,N'V4 DEMO Fan '+CONVERT(NVARCHAR(3),@i),'090088'+RIGHT('0000'+CONVERT(VARCHAR(4),@i),4),N'DEMO');
  INSERT dbo.ProductFavorite(user_id,product_id,created_at)
  SELECT @U,p.id,DATEADD(day,-@i,SYSUTCDATETIME())
  FROM dbo.Product p WHERE p.name IN
    (N'iPhone 16 Pro Max',N'iPhone 16',N'iPhone 15',N'iPad Air',N'AirPods Pro')
    AND NOT EXISTS(SELECT 1 FROM dbo.ProductFavorite f WHERE f.product_id=p.id AND f.user_id=@U);
  INSERT dbo.ProductReview(product_id,user_id,rating,comment,status,created_at,updated_at)
  SELECT p.id,@U,3+(@i%3),N'V4-DEMO: nhận xét dùng để thử chức năng duyệt đánh giá',
      CASE WHEN @i%3=0 THEN 'PENDING' WHEN @i%3=1 THEN 'APPROVED' ELSE 'HIDDEN' END,
      DATEADD(day,-@i,SYSUTCDATETIME()),DATEADD(day,-@i,SYSUTCDATETIME())
  FROM dbo.Product p WHERE p.name IN(N'iPhone 16 Pro Max',N'iPhone 15',N'AirPods Pro')
  AND NOT EXISTS(SELECT 1 FROM dbo.ProductReview r WHERE r.product_id=p.id AND r.user_id=@U);
  SET @i=@i+1;
 END;
 COMMIT;
 PRINT N'V4 DEMO: reviews (pending/approved/hidden) and favorite rankings ready.';
END TRY BEGIN CATCH IF XACT_STATE()<>0 ROLLBACK; THROW; END CATCH;
GO

BEGIN TRY
 BEGIN TRANSACTION;
 DECLARE @SerialSku BIGINT=(SELECT id FROM dbo.ProductVariant WHERE sku='V4-APPLE-WATCH-BASE');
 IF @SerialSku IS NULL THROW 52130,'V4 serial SKU missing.',1;
 DECLARE @Physical INT=(SELECT stock_quantity FROM dbo.ProductVariant WHERE id=@SerialSku);
 DECLARE @i INT=1;
 WHILE @i<=@Physical
 BEGIN
   DECLARE @IMEI VARCHAR(20)=CONVERT(VARCHAR(20),CONVERT(BIGINT,350000000000000)+@i);
   IF NOT EXISTS(SELECT 1 FROM dbo.DeviceUnit WHERE imei=@IMEI)
     INSERT dbo.DeviceUnit(product_variant_id,imei,serial_number,status,created_at)
     VALUES(@SerialSku,@IMEI,'V4-DEMO-SERIAL-'+RIGHT('000'+CONVERT(VARCHAR(3),@i),3),
            'IN_STOCK',SYSUTCDATETIME());
   SET @i=@i+1;
 END;
 COMMIT;
 PRINT N'V4 DEMO: IMEI / Serial stock units seeded.';
END TRY BEGIN CATCH IF XACT_STATE()<>0 ROLLBACK; THROW; END CATCH;
GO

SELECT N'Products' item,COUNT_BIG(*) quantity FROM dbo.Product
UNION ALL SELECT N'SKUs',COUNT_BIG(*) FROM dbo.ProductVariant
UNION ALL SELECT N'Orders',COUNT_BIG(*) FROM dbo.SalesOrder
UNION ALL SELECT N'Receipts confirmed',COUNT_BIG(*) FROM dbo.StockReceipt WHERE status='CONFIRMED'
UNION ALL SELECT N'Issues confirmed',COUNT_BIG(*) FROM dbo.StockIssue WHERE status='CONFIRMED'
UNION ALL SELECT N'Payment events',COUNT_BIG(*) FROM dbo.PaymentHistory
UNION ALL SELECT N'Favorites',COUNT_BIG(*) FROM dbo.ProductFavorite
UNION ALL SELECT N'Reviews',COUNT_BIG(*) FROM dbo.ProductReview;
PRINT N'V4 DEMO DATA PASS: sample dataset available for catalog, orders, inventory and reports.';
GO

USE [CyberPhoneDB];
GO
IF OBJECT_ID(N'dbo.ProductSpecification',N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ProductSpecification (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        product_id BIGINT NOT NULL,
        spec_label NVARCHAR(100) NOT NULL,
        spec_value NVARCHAR(500) NOT NULL,
        sort_order INT NOT NULL CONSTRAINT DF_V5_ProductSpec_Order DEFAULT(0),
        CONSTRAINT FK_V5_ProductSpec_Product FOREIGN KEY(product_id) REFERENCES dbo.Product(id),
        CONSTRAINT UQ_V5_ProductSpec_Key UNIQUE(product_id,spec_label)
    );
END;
GO
IF OBJECT_ID(N'dbo.V5DevSeedLedger',N'U') IS NULL
BEGIN
    CREATE TABLE dbo.V5DevSeedLedger (
        seed_key VARCHAR(100) NOT NULL PRIMARY KEY,
        completed_at DATETIME2(0) NOT NULL CONSTRAINT DF_V5_SeedCompleted DEFAULT(SYSUTCDATETIME())
    );
END;
GO

UPDATE v SET v.ram = NULL
FROM dbo.ProductVariant v
JOIN dbo.Product p ON p.id=v.product_id
JOIN dbo.Category c ON c.id=p.category_id
WHERE v.sku LIKE 'V4-%'
  AND c.category_name IN (N'Phụ kiện',N'AirPods',N'Apple Watch')
  AND v.ram=N'8GB';
GO
SET XACT_ABORT ON;
GO
BEGIN TRY
    BEGIN TRANSACTION;
    IF NOT EXISTS (SELECT 1 FROM dbo.V5DevSeedLedger WITH (UPDLOCK,HOLDLOCK)
                   WHERE seed_key='V5_DEMO_VARIANTS_RECEIPT')
    BEGIN

        INSERT INTO dbo.ProductVariant(product_id,sku,color,storage,ram,price,img_url,status)
        SELECT p.id,CONCAT('V5-',p.id,'-B'),N'Đen',COALESCE(base.storage,N'Tiêu chuẩn'),
               base.ram,base.price,base.img_url,N'ACTIVE'
        FROM dbo.Product p
        CROSS APPLY (SELECT TOP 1 v.storage,v.ram,v.price,v.img_url,v.sku
                     FROM dbo.ProductVariant v WHERE v.product_id=p.id ORDER BY v.id) base
        WHERE (base.sku LIKE 'V4-%' OR base.sku LIKE 'IP15-DEMO%')
          AND (SELECT COUNT(*) FROM dbo.ProductVariant v WHERE v.product_id=p.id)<2
          AND NOT EXISTS (SELECT 1 FROM dbo.ProductVariant v WHERE v.sku=CONCAT('V5-',p.id,'-B'));

        INSERT INTO dbo.ProductVariant(product_id,sku,color,storage,ram,price,img_url,status)
        SELECT p.id,CONCAT('V5-',p.id,'-C'),N'Xanh',COALESCE(base.storage,N'Tiêu chuẩn'),
               base.ram,base.price,base.img_url,N'ACTIVE'
        FROM dbo.Product p
        CROSS APPLY (SELECT TOP 1 v.storage,v.ram,v.price,v.img_url,v.sku
                     FROM dbo.ProductVariant v WHERE v.product_id=p.id ORDER BY v.id) base
        WHERE (base.sku LIKE 'V4-%' OR base.sku LIKE 'IP15-DEMO%')
          AND (SELECT COUNT(*) FROM dbo.ProductVariant v WHERE v.product_id=p.id)<3
          AND NOT EXISTS (SELECT 1 FROM dbo.ProductVariant v WHERE v.sku=CONCAT('V5-',p.id,'-C'));

        DECLARE @supplier BIGINT=(SELECT TOP 1 id FROM dbo.Supplier ORDER BY id);
        DECLARE @actor BIGINT=(SELECT TOP 1 id FROM dbo.[User] WHERE username='cyberadmin');
        IF @supplier IS NULL OR @actor IS NULL
            THROW 53001,'V5: missing demo supplier/admin. Execute the V4 base seed first.',1;
        DECLARE @receipt BIGINT;
        INSERT INTO dbo.StockReceipt(supplier_id,created_by_user_id,receipt_date,total_amount,status)
        VALUES(@supplier,@actor,SYSUTCDATETIME(),0,'DRAFT');
        SET @receipt=SCOPE_IDENTITY();
        INSERT INTO dbo.StockReceiptDetail(stock_receipt_id,product_variant_id,quantity,unit_cost)
        SELECT @receipt,v.id,8,CAST(v.price * 0.75 AS DECIMAL(18,2))
        FROM dbo.ProductVariant v WHERE v.sku LIKE 'V5-%' AND (v.sku LIKE '%-B' OR v.sku LIKE '%-C');

        UPDATE v SET stock_quantity=v.stock_quantity + d.quantity
        FROM dbo.ProductVariant v JOIN dbo.StockReceiptDetail d ON d.product_variant_id=v.id
        WHERE d.stock_receipt_id=@receipt;
        UPDATE dbo.StockReceipt
           SET status='CONFIRMED',
               total_amount=(SELECT COALESCE(SUM(d.unit_cost*d.quantity),0)
                             FROM dbo.StockReceiptDetail d WHERE d.stock_receipt_id=@receipt)
         WHERE id=@receipt;
        INSERT INTO dbo.V5DevSeedLedger(seed_key) VALUES('V5_DEMO_VARIANTS_RECEIPT');
    END;
    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO

INSERT INTO dbo.ProductSpecification(product_id,spec_label,spec_value,sort_order)
SELECT p.id,N'Thương hiệu',COALESCE(NULLIF(p.brand,N''),N'Đang cập nhật'),1
FROM dbo.Product p WHERE NOT EXISTS
 (SELECT 1 FROM dbo.ProductSpecification s WHERE s.product_id=p.id AND s.spec_label=N'Thương hiệu');
INSERT INTO dbo.ProductSpecification(product_id,spec_label,spec_value,sort_order)
SELECT p.id,N'Dòng sản phẩm',p.name,2
FROM dbo.Product p WHERE NOT EXISTS
 (SELECT 1 FROM dbo.ProductSpecification s WHERE s.product_id=p.id AND s.spec_label=N'Dòng sản phẩm');
INSERT INTO dbo.ProductSpecification(product_id,spec_label,spec_value,sort_order)
SELECT p.id,N'Bộ nhớ / phiên bản',COALESCE(NULLIF(base.storage,N''),N'Không áp dụng'),3
FROM dbo.Product p
OUTER APPLY (SELECT TOP 1 v.storage FROM dbo.ProductVariant v WHERE v.product_id=p.id ORDER BY v.id) base
WHERE NOT EXISTS (SELECT 1 FROM dbo.ProductSpecification s WHERE s.product_id=p.id AND s.spec_label=N'Bộ nhớ / phiên bản');
INSERT INTO dbo.ProductSpecification(product_id,spec_label,spec_value,sort_order)
SELECT p.id,N'Ghi chú kỹ thuật',N'Dữ liệu minh họa cho đồ án; cần xác minh thông số thật trước khi bán.',4
FROM dbo.Product p WHERE NOT EXISTS
 (SELECT 1 FROM dbo.ProductSpecification s WHERE s.product_id=p.id AND s.spec_label=N'Ghi chú kỹ thuật');
GO

INSERT INTO dbo.Discount(code,name,scope,discount_type,discount_value,max_discount_amount,start_date,end_date)
SELECT d.code,d.name,d.scope,d.discount_type,d.discount_value,d.max_discount_amount,
       CAST('2026-01-01T00:00:00' AS DATETIME2(0)),CAST('2034-12-31T23:59:59' AS DATETIME2(0))
FROM (VALUES
 ('V5HOADON5',N'Giảm 5% hóa đơn','ORDER','PERCENT',CAST(5 AS DECIMAL(18,2)),CAST(250000 AS DECIMAL(18,2))),
 ('V5HOADON10',N'Giảm 10% hóa đơn','ORDER','PERCENT',CAST(10 AS DECIMAL(18,2)),CAST(500000 AS DECIMAL(18,2))),
 ('V5GIAM50K',N'Giảm 50.000đ hóa đơn','ORDER','AMOUNT',CAST(50000 AS DECIMAL(18,2)),CAST(NULL AS DECIMAL(18,2))),
 ('V5GIAM100K',N'Giảm 100.000đ hóa đơn','ORDER','AMOUNT',CAST(100000 AS DECIMAL(18,2)),CAST(NULL AS DECIMAL(18,2))),
 ('V5SKU5',N'Giảm 5% SKU V5','VARIANT','PERCENT',CAST(5 AS DECIMAL(18,2)),CAST(300000 AS DECIMAL(18,2))),
 ('V5SKU10',N'Giảm 10% SKU V5','VARIANT','PERCENT',CAST(10 AS DECIMAL(18,2)),CAST(500000 AS DECIMAL(18,2))),
 ('V5SKU75K',N'Giảm 75.000đ SKU V5','VARIANT','AMOUNT',CAST(75000 AS DECIMAL(18,2)),CAST(NULL AS DECIMAL(18,2)))
 ) d(code,name,scope,discount_type,discount_value,max_discount_amount)
WHERE NOT EXISTS(SELECT 1 FROM dbo.Discount x WHERE x.code=d.code);
GO
INSERT INTO dbo.DiscountVariant(discount_id,product_variant_id)
SELECT d.id,v.id FROM dbo.Discount d CROSS JOIN dbo.ProductVariant v
WHERE d.code IN ('V5SKU5','V5SKU10','V5SKU75K') AND v.sku LIKE 'V5-%'
AND NOT EXISTS(SELECT 1 FROM dbo.DiscountVariant link
               WHERE link.discount_id=d.id AND link.product_variant_id=v.id);
GO

IF NOT EXISTS (SELECT 1 FROM dbo.CheckoutMutex WHERE id=1)
    THROW 53002,'V5: checkout mutex missing. Run V007 setup.',1;
IF NOT EXISTS (SELECT 1 FROM dbo.ProductSpecification)
    THROW 53003,'V5: specifications not seeded.',1;
SELECT N'V5 SPECIFICATIONS' AS metric,COUNT(*) AS amount FROM dbo.ProductSpecification
UNION ALL SELECT N'V5 SKU',COUNT(*) FROM dbo.ProductVariant WHERE sku LIKE 'V5-%'
UNION ALL SELECT N'V5 DISCOUNT',COUNT(*) FROM dbo.Discount WHERE code LIKE 'V5%';
PRINT N'V5 CATALOG + SPECIFICATIONS + VARIANT DISCOUNTS PASS';
GO

USE [CyberPhoneDB];
GO
SET XACT_ABORT ON;
BEGIN TRY
 BEGIN TRANSACTION;
 IF NOT EXISTS (SELECT 1 FROM dbo.Permission WHERE code='CUSTOMER_VIEW')
     INSERT dbo.Permission(code,name,module) VALUES ('CUSTOMER_VIEW',N'Xem khách hàng và lịch sử đơn hàng','CUSTOMER');
 INSERT dbo.RolePermission(role_id,permission_id)
 SELECT r.id,p.id FROM dbo.[Role] r CROSS JOIN dbo.Permission p
 WHERE p.code='CUSTOMER_VIEW' AND r.role_name IN ('ADMIN','MANAGER','SALES')
   AND NOT EXISTS (SELECT 1 FROM dbo.RolePermission rp WHERE rp.role_id=r.id AND rp.permission_id=p.id);
 COMMIT TRANSACTION;
 PRINT N'V008 OK: customer CRM permission seeded for ADMIN/MANAGER/SALES';
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
 THROW;
END CATCH;
GO
