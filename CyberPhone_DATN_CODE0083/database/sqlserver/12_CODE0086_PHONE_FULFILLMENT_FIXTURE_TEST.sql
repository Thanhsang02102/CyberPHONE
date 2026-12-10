/* Additive CODE0086 phone order/IMEI fixture for isolated TEST.
   Does not change CODE0085 rows or reset/delete existing data. Idempotent by SKU marker.
*/
USE [Cyberphone_DATN_CODE0083_TEST];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST'
    THROW 51840, 'Refusing phone fixture outside Cyberphone_DATN_CODE0083_TEST', 1;

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @now DATETIME2(3)=SYSUTCDATETIME();
    DECLARE @category BIGINT, @product BIGINT, @variant BIGINT, @movement BIGINT, @actor BIGINT;
    DECLARE @existing BIGINT=(SELECT id FROM dbo.ProductVariant WHERE sku_code='C0086-TEST-PHONE-001');
    IF @existing IS NOT NULL
    BEGIN
        IF NOT EXISTS(SELECT 1 FROM dbo.Product p JOIN dbo.ProductVariant v ON v.product_id=p.id
                      JOIN dbo.InventoryBalance b ON b.variant_id=v.id
                      WHERE v.id=@existing AND p.product_type='IPHONE' AND b.on_hand=10 AND b.reserved=0)
           OR (SELECT COUNT(*) FROM dbo.DeviceUnit WHERE variant_id=@existing AND imei LIKE '8600000000000%')<>4
            THROW 51841, 'Existing CODE0086 phone fixture differs; inspect before rerun', 1;
        COMMIT TRANSACTION;
        PRINT 'CODE0086 phone fixture already exists; no rows inserted.';
        RETURN;
    END;
    IF EXISTS(SELECT 1 FROM dbo.Product WHERE slug='code0086-test-phone')
       OR EXISTS(SELECT 1 FROM dbo.InventoryMovement WHERE event_key='C0086-TEST-PHONE-MOVEMENT-001')
        THROW 51842, 'CODE0086 phone marker is partial; inspect before rerun', 1;
    SELECT @category=id FROM dbo.Category WHERE slug='code0085-test-warehouse';
    SELECT TOP (1) @actor=id FROM dbo.AppUser WHERE username='code0085.test.disabled';
    IF @category IS NULL OR @actor IS NULL
        THROW 51843, 'Required existing TEST fixture anchors are missing', 1;

    SET @product=NEXT VALUE FOR dbo.Seq_Product_Id;
    INSERT dbo.Product(id,category_id,name,slug,product_type,brand_name,description,status,created_at,updated_at)
    VALUES(@product,@category,N'CODE0086 Synthetic iPhone','code0086-test-phone','IPHONE',
           N'CyberPhone Test',N'Synthetic CODE0086 phone order and fulfillment fixture.','ACTIVE',@now,@now);
    SET @variant=NEXT VALUE FOR dbo.Seq_ProductVariant_Id;
    INSERT dbo.ProductVariant(id,product_id,sku_code,variant_name,variant_signature,price,sale_price,
                              sale_start_at,sale_end_at,status,created_at,updated_at)
    VALUES(@variant,@product,'C0086-TEST-PHONE-001',N'CODE0086 Test 128 GB','CODE0086-TEST-PHONE-128GB',
           5000000,NULL,NULL,NULL,'ACTIVE',@now,@now);
    INSERT dbo.InventoryBalance(variant_id,on_hand,reserved,version,updated_at)
    VALUES(@variant,10,0,0,@now);
    SET @movement=NEXT VALUE FOR dbo.Seq_InventoryMovement_Id;
    INSERT dbo.InventoryMovement(id,event_key,variant_id,device_unit_id,receipt_item_id,
           stock_receipt_device_id,order_item_id,return_inspection_id,movement_type,
           on_hand_delta,reserved_delta,performed_by,note,created_at)
    VALUES(@movement,'C0086-TEST-PHONE-MOVEMENT-001',@variant,NULL,NULL,NULL,NULL,NULL,
           'RECEIPT_CONFIRM',10,0,@actor,N'Synthetic CODE0086 phone test stock.',@now);

    DECLARE @i INT=1,@device BIGINT;
    WHILE @i<=4
    BEGIN
        SET @device=NEXT VALUE FOR dbo.Seq_DeviceUnit_Id;
        INSERT dbo.DeviceUnit(id,imei,variant_id,status,condition_status,condition_note,created_at,updated_at)
        VALUES(@device,RIGHT('000000000000000'+CONVERT(VARCHAR(15),860000000000000+@i),15),
               @variant,'AVAILABLE','NEW',N'Synthetic CODE0086 phone fulfillment device.',@now,@now);
        SET @i+=1;
    END;
    COMMIT TRANSACTION;
    SELECT DB_NAME() AS database_name,'C0086-TEST-PHONE-001' AS sku,10 AS on_hand,0 AS reserved,
           10 AS available,4 AS available_devices;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
