import assert from 'node:assert/strict'
import test from 'node:test'
import {
  mapWarehouseInventoryRow,
  warehouseRowsAll,
  warehouseSpringRowsAll
} from '../frontend/src/services/warehousePages.js'

const page = (number, size, total, rows) => ({ page: number, size, total, rows })
const springPage = (number, size, totalElements, content) => ({
  number: number - 1, size, totalElements, numberOfElements: content.length, content
})

test('loads all rows using 1-based pages, including an AVAILABLE device on page 2', async () => {
  const calls = []
  const result = await warehouseRowsAll(async (endpoint, params) => {
    calls.push([endpoint, params.page, params.size])
    if (params.page === 1) return page(1, 2, 3, [{ id: 1 }, { id: 2 }])
    if (params.page === 2) return page(2, 2, 3, [{ id: 3, variantId: 1, status: 'AVAILABLE' }])
    throw new Error(`Unexpected page ${params.page}`)
  }, '/warehouse/devices', 2)

  assert.deepEqual(calls, [['/warehouse/devices', 1, 2], ['/warehouse/devices', 2, 2]])
  assert.equal(result.length, 3)
  assert.deepEqual(result[2], { id: 3, variantId: 1, status: 'AVAILABLE' })
})

test('empty result still validates page metadata and returns an empty array', async () => {
  const result = await warehouseRowsAll(async (_endpoint, params) => page(params.page, params.size, 0, []), '/warehouse/devices', 10)
  assert.deepEqual(result, [])
})

test('normalizes Spring Page movements and requests page 2 with the endpoint 1-based index', async () => {
  const calls = []
  const result = await warehouseSpringRowsAll(async (_endpoint, params) => {
    calls.push(params.page)
    return params.page === 1
      ? springPage(1, 2, 3, [{ id: 30 }, { id: 20 }])
      : springPage(2, 2, 3, [{ id: 10 }])
  }, '/warehouse/inventory/movements', 2)

  assert.deepEqual(calls, [1, 2])
  assert.deepEqual(result.map(row => row.id), [30, 20, 10])
})

test('rejects a Spring Page whose zero-based page metadata does not match the request', async () => {
  await assert.rejects(
    warehouseSpringRowsAll(async (_endpoint, params) => params.page === 1
      ? springPage(1, 1, 2, [{ id: 1 }])
      : springPage(1, 1, 2, [{ id: 1 }]), '/warehouse/inventory/movements', 1),
    /metadata Page không hợp lệ/
  )
})

test('rejects an incorrect page label instead of silently duplicating a page', async () => {
  await assert.rejects(
    warehouseRowsAll(async (_endpoint, params) => params.page === 1
      ? page(1, 1, 2, [{ id: 1 }])
      : page(1, 1, 2, [{ id: 1 }]), '/warehouse/devices', 1),
    /metadata phân trang không hợp lệ/
  )
})

test('rejects incomplete rows and changing totals', async () => {
  await assert.rejects(
    warehouseRowsAll(async (_endpoint, params) => page(params.page, 2, 3, params.page === 1 ? [{ id: 1 }] : [{ id: 3 }]), '/warehouse/devices', 2),
    /số dòng không khớp/
  )
  await assert.rejects(
    warehouseRowsAll(async (_endpoint, params) => params.page === 1
      ? page(1, 1, 2, [{ id: 1 }])
      : page(2, 1, 3, [{ id: 2 }]), '/warehouse/devices', 1),
    /Tổng số dòng kho thay đổi/
  )
})

test('bounds concurrent page requests and refuses more than 10000 pages', async () => {
  let active = 0
  let maxActive = 0
  const rows = await warehouseRowsAll(async (_endpoint, params) => {
    active++
    maxActive = Math.max(maxActive, active)
    await new Promise(resolve => setTimeout(resolve, 2))
    active--
    return page(params.page, params.size, 17, [{ id: params.page }])
  }, '/warehouse/devices', 1)
  assert.equal(rows.length, 17)
  assert.ok(maxActive <= 4)
  await assert.rejects(
    warehouseRowsAll(async (_endpoint, params) => page(params.page, params.size, 10001, Array.from({ length: params.size }, (_, i) => i)), '/warehouse/devices', 1),
    /vượt giới hạn phân trang/
  )
})

test('maps stock fields and preserves the backend SKU without defaults', () => {
  assert.deepEqual(mapWarehouseInventoryRow({
    variantId: 1, onHand: 10, reserved: 2, available: 8, sku: 'IP15-128-BLK', productName: 'iPhone 15 128GB'
  }), {
    id: 1, variantId: 1, sku: 'IP15-128-BLK', productName: 'iPhone 15 128GB',
    stockQuantity: 10, reservedQuantity: 2, availableQuantity: 8
  })
})

test('fails closed for missing SKU or inconsistent stock arithmetic', () => {
  assert.throws(() => mapWarehouseInventoryRow({ variantId: 1, onHand: 10, reserved: 2, available: 8 }), /SKU không hợp lệ/)
  assert.throws(() => mapWarehouseInventoryRow({
    variantId: 1, onHand: 10, reserved: 2, available: 7, sku: 'SKU-1', productName: 'Variant 1'
  }), /SKU không hợp lệ/)
})
