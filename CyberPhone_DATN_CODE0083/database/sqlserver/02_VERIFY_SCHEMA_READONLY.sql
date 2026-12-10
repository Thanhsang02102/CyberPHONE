-- CODE0020 / READ ONLY verification on selected isolated V3.6 database.
SET NOCOUNT ON;
IF DB_NAME() NOT IN (N'Cyberphone_DATN_CODE0083', N'Cyberphone_DATN_CODE0083_TEST')
    THROW 51030, 'Refusing verification outside V3.6 isolated DB', 1;
DECLARE @target_count INT, @column_count INT, @fk_count INT;
SELECT @target_count=COUNT(*) FROM sys.tables t WHERE t.schema_id=SCHEMA_ID('dbo') AND t.name IN (
    N'AppUser',
    N'Role',
    N'UserRole',
    N'Customer',
    N'Category',
    N'Product',
    N'ProductVariant',
    N'VariantAttribute',
    N'ProductImage',
    N'CartItem',
    N'Discount',
    N'Supplier',
    N'StockReceipt',
    N'StockReceiptItem',
    N'StockReceiptDevice',
    N'DeviceUnit',
    N'InventoryBalance',
    N'InventoryMovement',
    N'SalesOrder',
    N'OrderItem',
    N'PaymentTransaction',
    N'Refund',
    N'ReturnRequest',
    N'ReturnInspection',
    N'ProductFavorite',
    N'ProductReview',
    N'AuditLog',
    N'AuthSession'
);
SELECT @column_count=COUNT(*) FROM sys.columns c
JOIN sys.tables t ON t.object_id=c.object_id
WHERE t.schema_id=SCHEMA_ID('dbo') AND t.name IN (
    N'AppUser',
    N'Role',
    N'UserRole',
    N'Customer',
    N'Category',
    N'Product',
    N'ProductVariant',
    N'VariantAttribute',
    N'ProductImage',
    N'CartItem',
    N'Discount',
    N'Supplier',
    N'StockReceipt',
    N'StockReceiptItem',
    N'StockReceiptDevice',
    N'DeviceUnit',
    N'InventoryBalance',
    N'InventoryMovement',
    N'SalesOrder',
    N'OrderItem',
    N'PaymentTransaction',
    N'Refund',
    N'ReturnRequest',
    N'ReturnInspection',
    N'ProductFavorite',
    N'ProductReview',
    N'AuditLog',
    N'AuthSession'
);
SELECT @fk_count=COUNT(*) FROM sys.foreign_keys f
JOIN sys.tables t ON t.object_id=f.parent_object_id
WHERE t.schema_id=SCHEMA_ID('dbo') AND t.name IN (
    N'AppUser',
    N'Role',
    N'UserRole',
    N'Customer',
    N'Category',
    N'Product',
    N'ProductVariant',
    N'VariantAttribute',
    N'ProductImage',
    N'CartItem',
    N'Discount',
    N'Supplier',
    N'StockReceipt',
    N'StockReceiptItem',
    N'StockReceiptDevice',
    N'DeviceUnit',
    N'InventoryBalance',
    N'InventoryMovement',
    N'SalesOrder',
    N'OrderItem',
    N'PaymentTransaction',
    N'Refund',
    N'ReturnRequest',
    N'ReturnInspection',
    N'ProductFavorite',
    N'ProductReview',
    N'AuditLog',
    N'AuthSession'
);
SELECT DB_NAME() AS database_name, @target_count AS actual_tables, 28 AS expected_tables,
 @column_count AS actual_columns, 328 AS expected_columns, @fk_count AS actual_foreign_keys, 60 AS expected_foreign_keys;
IF @target_count <> 28 OR @column_count <> 328 OR @fk_count <> 60
 THROW 51031, 'V3.6 schema inventory mismatch. Inspect sys tables/columns/FKs; no automatic repair.', 1;
SELECT t.name AS table_name, COUNT(c.column_id) AS actual_columns
 FROM sys.tables t JOIN sys.columns c ON c.object_id=t.object_id
 WHERE t.schema_id=SCHEMA_ID('dbo') AND t.name IN (
    N'AppUser',
    N'Role',
    N'UserRole',
    N'Customer',
    N'Category',
    N'Product',
    N'ProductVariant',
    N'VariantAttribute',
    N'ProductImage',
    N'CartItem',
    N'Discount',
    N'Supplier',
    N'StockReceipt',
    N'StockReceiptItem',
    N'StockReceiptDevice',
    N'DeviceUnit',
    N'InventoryBalance',
    N'InventoryMovement',
    N'SalesOrder',
    N'OrderItem',
    N'PaymentTransaction',
    N'Refund',
    N'ReturnRequest',
    N'ReturnInspection',
    N'ProductFavorite',
    N'ProductReview',
    N'AuditLog',
    N'AuthSession'
) GROUP BY t.name ORDER BY t.name;
-- These counts do NOT validate all indexes, FK semantics, seed, Hibernate or transactions.
