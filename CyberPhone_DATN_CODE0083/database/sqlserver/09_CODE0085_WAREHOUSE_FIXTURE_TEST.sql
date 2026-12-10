/*
 * CODE0085 integration fixture for Cyberphone_DATN_CODE0083_TEST only.
 * Adds synthetic catalog, inventory, receipt, movement and 51 IMEI rows.
 * Idempotent by unique marker values; never deletes or resets existing data/sequences.
 * Run with: sqlcmd -S localhost\MSSQLSERVER02 -d Cyberphone_DATN_CODE0083_TEST -E -b -i database/sqlserver/09_CODE0085_WAREHOUSE_FIXTURE_TEST.sql
 */
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST'
    THROW 51000, 'Refusing to seed: current database is not Cyberphone_DATN_CODE0083_TEST.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    DECLARE @categoryId BIGINT, @productId BIGINT, @variantId BIGINT;
    DECLARE @supplierId BIGINT, @receiptId BIGINT, @receiptItemId BIGINT;
    DECLARE @actorId BIGINT, @movementId BIGINT, @deviceId BIGINT;
    DECLARE @now DATETIME2(3) = SYSUTCDATETIME();
    DECLARE @markerCount INT;

    SELECT @markerCount = COUNT(*)
    FROM dbo.ProductVariant WITH (UPDLOCK, HOLDLOCK)
    WHERE sku_code = 'C0085-TEST-001';

    IF @markerCount > 0
    BEGIN
        IF @markerCount <> 1
            THROW 51001, 'Fixture marker is duplicated; no changes were made.', 1;
        IF NOT EXISTS (SELECT 1 FROM dbo.InventoryBalance WHERE variant_id =
                       (SELECT id FROM dbo.ProductVariant WHERE sku_code = 'C0085-TEST-001'))
           OR (SELECT COUNT(*) FROM dbo.DeviceUnit d JOIN dbo.ProductVariant v ON v.id=d.variant_id
               WHERE v.sku_code = 'C0085-TEST-001' AND d.imei LIKE '8500000000000%') <> 51
           OR NOT EXISTS (SELECT 1 FROM dbo.StockReceipt WHERE receipt_code = 'C0085-TEST-RECEIPT-001')
           OR NOT EXISTS (SELECT 1 FROM dbo.InventoryMovement WHERE event_key = 'C0085-TEST-MOVEMENT-001')
            THROW 51002, 'Fixture exists only partially; inspect TEST data before rerunning.', 1;
        COMMIT TRANSACTION;
        PRINT 'CODE0085 TEST fixture already exists; no rows inserted.';
        RETURN;
    END;

    IF EXISTS (SELECT 1 FROM dbo.Category WHERE slug='code0085-test-warehouse')
       OR EXISTS (SELECT 1 FROM dbo.Product WHERE slug='code0085-test-warehouse-phone')
       OR EXISTS (SELECT 1 FROM dbo.Supplier WHERE supplier_code='C0085-TEST-SUPPLIER')
       OR EXISTS (SELECT 1 FROM dbo.StockReceipt WHERE receipt_code='C0085-TEST-RECEIPT-001')
       OR EXISTS (SELECT 1 FROM dbo.AppUser WHERE username='code0085.test.disabled')
        THROW 51003, 'A fixture marker conflicts with pre-existing TEST data; no rows inserted.', 1;

    SET @actorId = NEXT VALUE FOR dbo.Seq_AppUser_Id;
    INSERT dbo.AppUser (id, username, email, password_hash, full_name, phone, status,
                        role_version, reset_token_hash, reset_expires_at, created_at, updated_at)
    VALUES (@actorId, 'code0085.test.disabled', 'code0085.test.disabled@example.invalid',
            '!NON_LOGINABLE_CODE0085_TEST_FIXTURE!', N'CODE0085 test fixture (disabled)', NULL,
            'DISABLED', 0, NULL, NULL, @now, @now);

    SET @categoryId = NEXT VALUE FOR dbo.Seq_Category_Id;
    INSERT dbo.Category (id, parent_id, name, slug, status, created_at)
    VALUES (@categoryId, NULL, N'CODE0085 Test Warehouse', 'code0085-test-warehouse', 'ACTIVE', @now);

    SET @productId = NEXT VALUE FOR dbo.Seq_Product_Id;
    INSERT dbo.Product (id, category_id, name, slug, product_type, brand_name, description,
                        status, created_at, updated_at)
    VALUES (@productId, @categoryId, N'CODE0085 Synthetic Phone', 'code0085-test-warehouse-phone',
            'PHONE', N'CyberPhone Test', N'Synthetic data for isolated warehouse integration checks.',
            'ACTIVE', @now, @now);

    SET @variantId = NEXT VALUE FOR dbo.Seq_ProductVariant_Id;
    INSERT dbo.ProductVariant (id, product_id, sku_code, variant_name, variant_signature,
                               price, sale_price, sale_start_at, sale_end_at, status, created_at, updated_at)
    VALUES (@variantId, @productId, 'C0085-TEST-001', N'CODE0085 Test 128 GB', 'CODE0085-TEST-128GB',
            10000000, NULL, NULL, NULL, 'ACTIVE', @now, @now);

    SET @supplierId = NEXT VALUE FOR dbo.Seq_Supplier_Id;
    INSERT dbo.Supplier (id, supplier_code, name, phone, email, address, status, created_at)
    VALUES (@supplierId, 'C0085-TEST-SUPPLIER', N'CODE0085 Synthetic Supplier', NULL,
            'code0085.supplier@example.invalid', N'TEST fixture only', 'ACTIVE', @now);

    SET @receiptId = NEXT VALUE FOR dbo.Seq_StockReceipt_Id;
    INSERT dbo.StockReceipt (id, receipt_code, supplier_id, status, note, created_by, confirmed_by,
                             confirmed_at, void_approved_by, void_reason, voided_at, created_at, updated_at)
    VALUES (@receiptId, 'C0085-TEST-RECEIPT-001', @supplierId, 'CONFIRMED',
            N'Synthetic CODE0085 warehouse fixture; no real purchase.', @actorId, @actorId,
            @now, NULL, NULL, NULL, @now, @now);

    SET @receiptItemId = NEXT VALUE FOR dbo.Seq_StockReceiptItem_Id;
    INSERT dbo.StockReceiptItem (id, receipt_id, variant_id, quantity, unit_cost, note)
    VALUES (@receiptItemId, @receiptId, @variantId, 10, 8000000,
            N'Synthetic quantity for inventory read checks.');

    INSERT dbo.InventoryBalance (variant_id, on_hand, reserved, version, updated_at)
    VALUES (@variantId, 10, 2, 0, @now);

    SET @movementId = NEXT VALUE FOR dbo.Seq_InventoryMovement_Id;
    INSERT dbo.InventoryMovement (id, event_key, variant_id, device_unit_id, receipt_item_id,
                                  stock_receipt_device_id, order_item_id, return_inspection_id,
                                  movement_type, on_hand_delta, reserved_delta, performed_by, note, created_at)
    VALUES (@movementId, 'C0085-TEST-MOVEMENT-001', @variantId, NULL, @receiptItemId,
            NULL, NULL, NULL, 'RECEIPT_CONFIRM', 10, 0, @actorId,
            N'Synthetic CODE0085 TEST movement fixture.', @now);

    DECLARE @i INT = 1;
    WHILE @i <= 51
    BEGIN
        SET @deviceId = NEXT VALUE FOR dbo.Seq_DeviceUnit_Id;
        INSERT dbo.DeviceUnit (id, imei, variant_id, status, condition_status, condition_note, created_at, updated_at)
        VALUES (@deviceId, RIGHT('000000000000000' + CONVERT(VARCHAR(15), 850000000000000 + @i), 15),
                @variantId, CASE WHEN @i = 51 THEN 'AVAILABLE' ELSE 'SOLD' END,
                'NEW', N'Synthetic CODE0085 pagination fixture.', @now, @now);
        SET @i += 1;
    END;

    COMMIT TRANSACTION;
    PRINT 'CODE0085 TEST fixture inserted successfully.';
    SELECT 'Cyberphone_DATN_CODE0083_TEST' AS database_name, @variantId AS variant_id,
           'C0085-TEST-001' AS sku, 10 AS on_hand, 2 AS reserved, 8 AS available,
           @receiptId AS receipt_id, 'AVAILABLE device expected at page=2,size=50' AS device_page_check;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;



SELECT v.sku_code,
       b.on_hand AS ton_vat_ly,
       b.reserved AS da_giu,
       b.on_hand - b.reserved AS kha_dung
FROM dbo.ProductVariant AS v
JOIN dbo.InventoryBalance AS b ON b.variant_id = v.id
WHERE v.sku_code = 'C0085-TEST-001';