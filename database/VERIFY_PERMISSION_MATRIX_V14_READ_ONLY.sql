-- CyberPhone V14 | Kiểm tra dữ liệu ma trận quyền (CHỈ ĐỌC).
-- Chạy bằng SSMS trong đúng database CyberPhone mà backend kết nối.
-- Không tạo/sửa/xóa bảng hoặc dữ liệu.
SELECT @@SERVERNAME AS sql_server, DB_NAME() AS database_name;

SELECT 'roles' AS item, COUNT(*) AS total FROM dbo.[Role]
UNION ALL SELECT 'permissions', COUNT(*) FROM dbo.Permission
UNION ALL SELECT 'role_permission_grants', COUNT(*) FROM dbo.RolePermission;

SELECT r.id AS role_id, r.role_name,
       COUNT(rp.permission_id) AS granted_permissions
FROM dbo.[Role] r
LEFT JOIN dbo.RolePermission rp ON rp.role_id = r.id
GROUP BY r.id, r.role_name
ORDER BY r.role_name;

SELECT r.role_name, p.module, p.code, p.name
FROM dbo.RolePermission rp
JOIN dbo.[Role] r ON r.id = rp.role_id
JOIN dbo.Permission p ON p.id = rp.permission_id
ORDER BY r.role_name, p.module, p.code;

SELECT CASE WHEN EXISTS (
    SELECT 1 FROM dbo.RolePermission rp
    JOIN dbo.[Role] r ON r.id = rp.role_id
    JOIN dbo.Permission p ON p.id = rp.permission_id
    WHERE r.role_name = 'ADMIN' AND p.code = 'PERMISSION_MANAGE'
) THEN 'OK' ELSE 'MISSING' END AS admin_core_permission_status;
