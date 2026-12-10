/* Additive CODE0086 accessory-only test SKU for isolated TEST orders.
   Does not reset or update existing catalog/inventory rows. Idempotent by SKU marker.
*/
USE [Cyberphone_DATN_CODE0083_TEST];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST'
    THROW 51830, 'Refusing accessory fixture outside Cyberphone_DATN_CODE0083_TEST', 1;

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @now DATETIME2(3)=SYSUTCDATETIME();
    DECLARE @category BIGINT, @product BIGINT, @variant BIGINT, @movement BIGINT, @actor BIGINT;
    DECLARE @existing BIGINT=(SELECT id FROM dbo.ProductVariant WHERE sku_code='C0086-TEST-ACC-001');
    IF @existing IS NOT NULL
    BEGIN
        IF NOT EXISTS(SELECT 1 FROM dbo.InventoryBalance WHERE variant_id=@existing AND on_hand=10 AND reserved=0)
            THROW 51831, 'Existing CODE0086 accessory fixture has unexpected stock; inspect before rerun', 1;
        COMMIT TRANSACTION;
        PRINT 'CODE0086 accessory fixture already exists; no rows inserted.';
        RETURN;
    END;
    IF EXISTS(SELECT 1 FROM dbo.Product WHERE slug='code0086-test-accessory')
       OR EXISTS(SELECT 1 FROM dbo.InventoryMovement WHERE event_key='C0086-TEST-ACC-MOVEMENT-001')
        THROW 51832, 'CODE0086 accessory marker is partial; inspect before rerun', 1;
    SELECT @category=id FROM dbo.Category WHERE slug='code0085-test-warehouse';
    SELECT TOP (1) @actor=id FROM dbo.AppUser WHERE username='code0085.test.disabled';
    IF @category IS NULL OR @actor IS NULL
        THROW 51833, 'Required existing TEST fixture anchors are missing', 1;

    SET @product=NEXT VALUE FOR dbo.Seq_Product_Id;
    INSERT dbo.Product(id,category_id,name,slug,product_type,brand_name,description,status,created_at,updated_at)
    VALUES(@product,@category,N'CODE0086 Synthetic Accessory','code0086-test-accessory','ACCESSORY',
           N'CyberPhone Test',N'Synthetic CODE0086 accessory-only and mixed-order test fixture.','ACTIVE',@now,@now);

    SET @variant=NEXT VALUE FOR dbo.Seq_ProductVariant_Id;
    INSERT dbo.ProductVariant(id,product_id,sku_code,variant_name,variant_signature,price,sale_price,
                              sale_start_at,sale_end_at,status,created_at,updated_at)
    VALUES(@variant,@product,'C0086-TEST-ACC-001',N'CODE0086 Test Accessory','CODE0086-TEST-ACC',250000,
           NULL,NULL,NULL,'ACTIVE',@now,@now);

    INSERT dbo.InventoryBalance(variant_id,on_hand,reserved,version,updated_at)
    VALUES(@variant,10,0,0,@now);
    SET @movement=NEXT VALUE FOR dbo.Seq_InventoryMovement_Id;
    INSERT dbo.InventoryMovement(id,event_key,variant_id,device_unit_id,receipt_item_id,
           stock_receipt_device_id,order_item_id,return_inspection_id,movement_type,
           on_hand_delta,reserved_delta,performed_by,note,created_at)
    VALUES(@movement,'C0086-TEST-ACC-MOVEMENT-001',@variant,NULL,NULL,NULL,NULL,NULL,
           'RECEIPT_CONFIRM',10,0,@actor,N'Synthetic CODE0086 accessory test stock.',@now);

    COMMIT TRANSACTION;
    SELECT DB_NAME() AS database_name,'C0086-TEST-ACC-001' AS sku,10 AS on_hand,0 AS reserved,10 AS available;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
