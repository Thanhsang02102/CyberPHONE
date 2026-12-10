-- CODE0084 additive AuditLog ID sequence for existing TEST database. NOT RUN in assistant environment.
-- REQUIRE: Backup first and execute in SSMS only after selecting Cyberphone_DATN_CODE0083_TEST.
-- This script does not reset data or restart an existing sequence.
IF DB_NAME() <> N'Cyberphone_DATN_CODE0083_TEST'
    THROW 51084, 'CODE0084 wrong target database', 1;
GO

IF OBJECT_ID(N'dbo.AuditLog', N'U') IS NULL
    THROW 51084, 'AuditLog table missing; apply TEST setup first', 1;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.sequences
    WHERE schema_id = SCHEMA_ID(N'dbo') AND name = N'Seq_AuditLog_Id'
)
BEGIN
    DECLARE @start_audit_log BIGINT;
    SELECT @start_audit_log = ISNULL(MAX([id]), 0) + 1 FROM [dbo].[AuditLog];
    DECLARE @command NVARCHAR(MAX) =
        N'CREATE SEQUENCE [dbo].[Seq_AuditLog_Id] AS BIGINT START WITH '
        + CONVERT(NVARCHAR(32), @start_audit_log)
        + N' INCREMENT BY 1 NO CYCLE;';
    EXEC (@command);
END;
GO

SELECT name, current_value, is_cached
FROM sys.sequences
WHERE schema_id = SCHEMA_ID(N'dbo') AND name = N'Seq_AuditLog_Id';
GO
