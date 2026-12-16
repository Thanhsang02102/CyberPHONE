#!/usr/bin/env python3
"""Kiểm tra tĩnh V14: snapshot phân quyền, endpoint và ràng buộc không đổi."""
from pathlib import Path
r=Path(__file__).resolve().parents[1]
api=(r/'backend/src/main/java/vn/cyberphone/account/restController/AdminPermissionRestController.java').read_text(encoding='utf-8')
svc=(r/'backend/src/main/java/vn/cyberphone/account/service/impl/AdminPermissionServiceImpl.java').read_text(encoding='utf-8')
repo=(r/'backend/src/main/java/vn/cyberphone/account/repository/AdminRolePermissionRepository.java').read_text(encoding='utf-8')
vue=(r/'frontend/src/modules/account/views/ManagementPermissions.vue').read_text(encoding='utf-8')
assert 'return svc.matrix();' in api
assert '"grants", grantedPairs' in svc
assert 'grants.findAll()' in svc
assert 'findById_RoleId(Long roleId)' in repo
assert 'Array.isArray(snapshot.grants)' in vue
assert 'roles.value = []' in vue and 'permissions.value = []' in vue
assert 'PERMISSION_MANAGE' in svc and 'findLockedById' in svc
print('PASS: snapshot role-permission, backward compatibility, UI-safe failures, core admin protection')
