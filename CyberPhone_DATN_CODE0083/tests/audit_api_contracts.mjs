/** Static CODE0083 adapter/controller contract audit; this is not an HTTP test. */
import assert from 'node:assert/strict'
import { readFileSync, readdirSync } from 'node:fs'
import { join, relative, resolve, sep } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = resolve(fileURLToPath(new URL('..', import.meta.url)))
const javaRoot = join(root, 'backend', 'src', 'main', 'java', 'cyberphone', 'com')

function walk(directory) {
  return readdirSync(directory, { withFileTypes: true }).flatMap(entry => {
    const path = join(directory, entry.name)
    return entry.isDirectory() ? walk(path) : entry.name.endsWith('.java') ? [path] : []
  })
}

const controllerFiles = walk(javaRoot).filter(path => path.includes(`${sep}restController${sep}`))
const routes = []
for (const file of controllerFiles) {
  const source = readFileSync(file, 'utf8')
  assert.match(source, /@RestController\b/, `Missing @RestController: ${file}`)
  const base = source.match(/@RequestMapping\s*\(\s*"([^"\n]+)"/)?.[1] ?? ''
  for (const match of source.matchAll(/@(Get|Post|Put|Patch|Delete)Mapping(?:\s*\(\s*"([^"\n]+)"\s*\))?/g)) {
    const path = base + (match[2] ?? '')
    assert(path.startsWith('/api/v1/'), `Unexpected controller path ${path}`)
    routes.push({ method: match[1].toUpperCase(), path, file: relative(root, file) })
  }
}

const byKey = new Map()
for (const route of routes) {
  const key = `${route.method} ${route.path}`
  assert(!byKey.has(key), `Duplicate HTTP source mapping ${key}`)
  byKey.set(key, route)
}

function routeExists(method, path) {
  return routes.some(route => {
    if (route.method !== method) return false
    const expression = route.path
      .split('/')
      .map(part => /^\{[^}]+\}$/.test(part) ? '[^/]+' : part.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'))
      .join('/')
    return new RegExp(`^${expression}$`).test(path)
  })
}

const uiContracts = [
  ['GET', '/api/v1/categories'],
  ['GET', '/api/v1/products'],
  ['GET', '/api/v1/products/1'],
  ['POST', '/api/v1/auth/register'],
  ['POST', '/api/v1/auth/login'],
  ['GET', '/api/v1/me'],
  ['PATCH', '/api/v1/me'],
  ['GET', '/api/v1/me/orders'],
  ['GET', '/api/v1/me/cart'],
  ['PUT', '/api/v1/me/cart/items/1'],
  ['DELETE', '/api/v1/me/cart/items/1'],
  ['GET', '/api/v1/warehouse/inventory'],
  ['GET', '/api/v1/me/favorites'],
  ['PUT', '/api/v1/me/favorites/1'],
  ['DELETE', '/api/v1/me/favorites/1'],
  ['POST', '/api/v1/me/reviews'],
  ['GET', '/api/v1/admin/roles'],
  ['GET', '/api/v1/admin/users'],
  ['GET', '/api/v1/admin/users/1'],
  ['PATCH', '/api/v1/admin/users/1/status'],
  ['PUT', '/api/v1/admin/users/1/roles']
]
for (const [method, path] of uiContracts) {
  assert(routeExists(method, path), `Frontend API contract has no backend controller: ${method} ${path}`)
}

const adapter = readFileSync(join(root, 'frontend', 'src', 'services', 'api.js'), 'utf8')
assert.match(adapter, /baseURL: `\$\{baseURL\}\/api\/v1`/, 'Frontend must use the versioned API')
assert.match(adapter, /X-XSRF-TOKEN/, 'Frontend mutations must send the CSRF token')
assert.match(adapter, /FEATURE_UNAVAILABLE/, 'Unsupported legacy actions must fail visibly')

const security = readFileSync(join(javaRoot, 'config', 'HttpSecurityBoundaryConfiguration.java'), 'utf8')
assert.match(security, /\.anyRequest\(\)\.denyAll\(\)/, 'Security must fail closed for undeclared routes')
assert.match(security, /CookieCsrfTokenRepository\.withHttpOnlyFalse\(\)/, 'CSRF token repository missing')
assert.match(security, /GET, "\/api\/v1\/admin\/roles", "\/api\/v1\/admin\/users"/, 'Admin user read routes need explicit controller-gated allowlisting')
assert.match(security, /PUT, "\/api\/v1\/admin\/users\/\*\/roles"/, 'Admin user role updates need explicit allowlisting')
assert.match(security, /PATCH, "\/api\/v1\/admin\/users\/\*\/status"/, 'Admin user status updates need explicit allowlisting')
const permitted = []
for (const match of security.matchAll(/\.requestMatchers\(HttpMethod\.(GET|POST|PUT|PATCH|DELETE),([\s\S]*?)\)\.permitAll\(\)/g)) {
  for (const path of match[2].matchAll(/"(\/api\/v1\/[^"\n]+)"/g)) {
    permitted.push({ method: match[1], path: path[1] })
  }
}
function isPermitted(method, path) {
  return permitted.some(rule => {
    if (rule.method !== method) return false
    const expression = rule.path
      .replace(/\{[^}]+\}/g, '*')
      .split('*')
      .map(part => part.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'))
      .join('[^/]+')
    return new RegExp(`^${expression}$`).test(path)
  })
}
const denied = routes.filter(route => !isPermitted(route.method, route.path))
assert.deepEqual(
  new Set(denied.map(route => `${route.method} ${route.path}`)),
  new Set(),
  'Every frontend contract must be explicitly allowlisted to a controller gate'
)

console.log(JSON.stringify({
  audit: 'CODE0083_SOURCE_ONLY',
  controllers: controllerFiles.length,
  mappings: routes.length,
  uiContracts: uiContracts.length,
  securityDenied: denied.map(route => `${route.method} ${route.path}`),
  limitations: ['No HTTP/JWT/CSRF runtime invocation', 'No SQL Server/JPA transaction proof']
}, null, 2))
