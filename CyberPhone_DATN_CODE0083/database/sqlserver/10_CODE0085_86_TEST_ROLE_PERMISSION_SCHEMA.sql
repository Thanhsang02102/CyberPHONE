/* CODE0085/CODE0086 TEST prerequisite.
   Adds only the application role-permission mapping table when absent.
   Does not seed/grant permissions or alter existing rows.
   Safe to rerun; TEST database guard is mandatory.
*/
USE [Cyberphone_DATN_CODE0083_TEST];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST'
    THROW 51810, 'Refusing role-permission schema setup outside Cyberphone_DATN_CODE0083_TEST', 1;
IF OBJECT_ID(N'dbo.Role', N'U') IS NULL
    THROW 51811, 'Required dbo.Role table is missing; inspect TEST schema before setup', 1;
IF OBJECT_ID(N'dbo.RolePermission', N'U') IS NULL
BEGIN
    BEGIN TRANSACTION;
    CREATE TABLE dbo.RolePermission (
        role_id BIGINT NOT NULL,
        permission_code VARCHAR(50) NOT NULL,
        granted BIT NOT NULL,
        CONSTRAINT PK_RolePermission PRIMARY KEY (role_id, permission_code),
        CONSTRAINT FK_RolePermission_Role FOREIGN KEY (role_id) REFERENCES dbo.Role(id)
    );
    COMMIT TRANSACTION;
END
ELSE IF COL_LENGTH(N'dbo.RolePermission', N'role_id') IS NULL
     OR COL_LENGTH(N'dbo.RolePermission', N'permission_code') IS NULL
     OR COL_LENGTH(N'dbo.RolePermission', N'granted') IS NULL
    THROW 51812, 'Existing RolePermission table does not match expected schema; inspect before repair', 1;
GO
SELECT DB_NAME() AS database_name, OBJECT_ID(N'dbo.RolePermission', N'U') AS role_permission_table_id;
