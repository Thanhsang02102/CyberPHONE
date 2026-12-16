"""Static V11 repository safeguards. Run: python tools/check_repository_v11.py.

Not a substitute for Maven + Hibernate + SQL Server runtime checks.
"""
from pathlib import Path
import re

ROOT=Path(__file__).resolve().parents[1]
CODE=ROOT/'backend/src/main/java/vn/cyberphone'
source={p.relative_to(CODE).as_posix():p.read_text(encoding='utf-8') for p in CODE.rglob('*.java')}
queries=sum(len(re.findall(r'@(?:org\.springframework\.data\.jpa\.repository\.)?Query\s*\(',src)) for src in source.values())
native=[(name,marker) for name,src in source.items() for marker in ('nativeQuery = true','createNativeQuery(','JdbcTemplate') if marker in src]
repo_files=[p for p in CODE.rglob('*Repository.java') if p.is_file()]
repo_count=len(repo_files)
stock=source['catalog/repository/AdminProductVariantRepository.java']
assert repo_count==31,f'Expected 31 repositories, got {repo_count}'
assert queries==6,f'Expected 6 JPQL @Query, got {queries}'
assert not native,f'Found direct SQL/JDBC: {native}'
assert stock.count('@Modifying(')==5,'Five atomic stock update queries must remain'
assert 'findLatestConfirmedUnitCost' in source['warehouse/repository/WarehouseStockReceiptDetailRepository.java']
assert '@EntityGraph(attributePaths = "permission")' in source['account/repository/AdminRolePermissionRepository.java']
assert 'existsById_RoleIdInAndPermission_Code' in source['account/repository/AdminRolePermissionRepository.java']
assert 'interface ActiveReservationTotal' in source['order/repository/SaleOrderDetailRepository.java']
model_to_domain={'StockReceiptDetail':'warehouse','OrderDetail':'order','RolePermission':'account'}.__getitem__
for model,field in [('StockReceiptDetail','stockReceipt'),('OrderDetail','salesOrder'),('RolePermission','permission')]: 
    assert 'public ' in source[f'{model_to_domain(model)}/entity/{model}.java'] and field in source[f'{model_to_domain(model)}/entity/{model}.java']
assert not any('recentCosts(' in src or 'findCodesForUser(' in src or 'countUserGrants(' in src for src in source.values())
print(f'PASS V11: {repo_count} repositories, {queries} JPQL @Query, no Native SQL, 5 atomic stock updates')
print('NOTE: Query derivation and transactions must also pass runtime integration checks on SQL Server.')

def model_to_domain(model):
    return {'StockReceiptDetail':'warehouse','OrderDetail':'order','RolePermission':'account'}[model]
