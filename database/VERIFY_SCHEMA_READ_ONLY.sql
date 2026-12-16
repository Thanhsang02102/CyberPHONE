-- CyberPhone V7 - SQL SERVER READ-ONLY diagnostics
-- No DROP / ALTER / INSERT / UPDATE. Use on your DEV CyberPhoneDB.
USE [CyberPhoneDB];
GO
SET NOCOUNT ON;
PRINT N'V7 - READ ONLY / DATABASE CHECK';
SELECT DB_NAME() AS database_name, @@SERVERNAME AS server_name, SYSDATETIME() AS local_time;
SELECT t.name AS table_name, COUNT(c.column_id) AS column_count
FROM sys.tables AS t JOIN sys.schemas AS s ON s.schema_id=t.schema_id
LEFT JOIN sys.columns c ON c.object_id=t.object_id
WHERE s.name=N'dbo' AND t.name IN (N'ProductVariant',N'Product',N'Category',
 N'CheckoutMutex',N'CheckoutIdempotency',N'SalesOrder',N'OrderDetail',N'Customer',N'StockReceipt',N'StockIssue',N'Discount')
GROUP BY t.name ORDER BY t.name;
GO
IF OBJECT_ID(N'dbo.CheckoutMutex',N'U') IS NOT NULL
    SELECT N'checkout_mutex' AS check_name,COUNT(*) AS rows_found FROM dbo.CheckoutMutex WHERE id=1;
ELSE SELECT N'checkout_mutex_missing' AS check_name,CONVERT(INT,0) AS rows_found;
IF OBJECT_ID(N'dbo.ProductVariant',N'U') IS NOT NULL
BEGIN
    SELECT N'variants_total' AS check_name,COUNT(*) AS total FROM dbo.ProductVariant;
    SELECT TOP(30) v.id,v.sku,v.stock_quantity,v.reserved_quantity,
           v.stock_quantity-v.reserved_quantity AS available_quantity,
           p.name AS product_name
    FROM dbo.ProductVariant v LEFT JOIN dbo.Product p ON p.id=v.product_id ORDER BY v.id;
    SELECT N'bad_stock' AS check_name,COUNT(*) AS bad_rows
    FROM dbo.ProductVariant WHERE stock_quantity<0 OR reserved_quantity<0 OR reserved_quantity>stock_quantity;
    SELECT N'variant_missing_product' AS check_name,COUNT(*) AS bad_rows
    FROM dbo.ProductVariant v LEFT JOIN dbo.Product p ON p.id=v.product_id WHERE p.id IS NULL;
END;
IF OBJECT_ID(N'dbo.SalesOrder',N'U') IS NOT NULL
BEGIN
    SELECT status,payment_method,payment_status,COUNT(*) AS orders,
          SUM(total_amount) AS gross_total
    FROM dbo.SalesOrder GROUP BY status,payment_method,payment_status ORDER BY status,payment_method;
    SELECT N'broken_order_customer' AS check_name,COUNT(*) AS bad_rows
    FROM dbo.SalesOrder o LEFT JOIN dbo.Customer c ON c.id=o.customer_id WHERE c.id IS NULL;
END;
IF OBJECT_ID(N'dbo.OrderDetail',N'U') IS NOT NULL
BEGIN
    SELECT N'broken_order_lines' AS check_name,COUNT(*) AS bad_rows
    FROM dbo.OrderDetail d LEFT JOIN dbo.SalesOrder o ON o.id=d.order_id
         LEFT JOIN dbo.ProductVariant v ON v.id=d.product_variant_id
    WHERE o.id IS NULL OR v.id IS NULL;
END;
GO
SELECT t.name AS table_name,c.name AS column_name,ty.name AS sql_type,
       c.max_length,c.precision,c.scale,c.is_nullable
FROM sys.columns c JOIN sys.tables t ON t.object_id=c.object_id
JOIN sys.types ty ON c.user_type_id=ty.user_type_id
WHERE (t.name=N'ProductVariant' AND c.name IN(N'stock_quantity',N'reserved_quantity',N'product_id',N'price'))
   OR (t.name=N'CheckoutIdempotency' AND c.name IN(N'request_key',N'request_hash'))
   OR (t.name=N'SalesOrder' AND c.name IN(N'created_at',N'paid_at',N'payment_method',N'payment_status'))
ORDER BY t.name,c.name;
PRINT N'V7 READ ONLY CHECK FINISHED. Review result sets; no schema/data changed.';
GO
