-- CODE0020 / READ-ONLY. Execute only with a SQL Server session already connected to intended isolated database.
SET NOCOUNT ON;
SELECT @@VERSION AS sql_server_version, DB_NAME() AS connected_database, SUSER_SNAME() AS login_name;
SELECT name FROM sys.tables WHERE schema_id = SCHEMA_ID('dbo') ORDER BY name;
-- Expected target names: Cyberphone_DATN_CODE0083 or Cyberphone_DATN_CODE0083_TEST. Never V15/production.
