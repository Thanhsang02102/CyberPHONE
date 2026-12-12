# CyberPHONE
1. Chạy database:
`00_CODE0083_SETUP_DEV.sql`
`01_SETUP_ALL_DEV.sql`
`08_SETUP_ROLE_PERMISSIONS_DEV.sql`

2. Chạy backend
cd backend
Set-ExecutionPolicy -Scope Process Bypass
.\setup-local.ps1 -Reconfigure
.\run-backend.ps1

4. Chạy fronten
cd frontend
npm.cmd ci
npm.cmd run dev
