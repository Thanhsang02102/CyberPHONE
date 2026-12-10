import test from 'node:test'
import assert from 'node:assert/strict'
import {
  filterStaffOrders,
  buildPrepareAssignments,
  normalizeMineDetail,
  normalizeMinePage,
  normalizeStaffDetail,
  normalizeStaffListRow,
  prepareDeviceDemand
} from '../frontend/src/services/orderAdapters.js'

test('history maps grandTotal and preserves a legitimate zero; missing money fails closed', () => {
  const rows = normalizeMinePage({ content: [
    { id: '1', grandTotal: 123000 },
    { id: '2', grandTotal: 0 }
  ] })
  assert.deepEqual(rows.map(row => row.total), [123000, 0])
  assert.throws(() => normalizeMinePage({ content: [{ id: '3' }] }), /tổng tiền/)
})

test('customer detail retains shipping, cancellation/payment/review flags and real line identity', () => {
  const detail = normalizeMineDetail({
    order: { id: '81', grandTotal: 153000 }, paymentMethod: 'QR', fulfillmentMethod: 'PICKUP',
    recipientName: 'Test', recipientPhone: '000', deliveryAddress: null,
    subtotal: 153000, skuDiscount: 0, couponDiscount: 0, shippingFee: 0,
    canRequestCancellation: true, cancelReason: null, cancelledAt: null,
    paymentReviewStatus: 'REPORTED', paymentReportedAt: '2026-01-01T00:00:00',
    canReportBankTransfer: false, canReview: true,
    items: [{ id: 'order-item-12', variantId: 7, lineTotal: 153000 }]
  }, '81')
  assert.equal(detail.total, 153000)
  assert.equal(detail.shippingFee, 0)
  assert.equal(detail.fulfillment, 'PICKUP')
  assert.equal(detail.canRequestCancellation, true)
  assert.equal(detail.paymentReviewStatus, 'REPORTED')
  assert.equal(detail.paymentReportedAt, '2026-01-01T00:00:00')
  assert.equal(detail.canReportBankTransfer, false)
  assert.equal(detail.canReview, true)
  assert.equal(detail.lines[0].id, 'order-item-12')
  assert.equal(detail.lines[0].variantId, 7)
})

test('staff mapping retains pickup method, OrderItem id and trusted product type', () => {
  const detail = normalizeStaffDetail({
    id: 9, code: 'ORD-9', status: 'CONFIRMED', paymentStatus: 'PAID',
    fulfillmentStatus: 'PREPARING', fulfillmentMethod: 'PICKUP', grandTotal: 123000,
    lines: [{ id: 12, variantId: 7, productType: 'IPHONE', lineTotal: 123000 }]
  })
  assert.equal(detail.fulfillmentMethod, 'PICKUP')
  assert.equal(detail.lines[0].id, 12)
  assert.equal(detail.lines[0].variantId, 7)
  assert.equal(detail.lines[0].productType, 'IPHONE')
})

test('staff filters order, fulfillment, and payment statuses independently across all loaded rows', () => {
  const rows = Array.from({ length: 51 }, (_, i) => normalizeStaffListRow({
    id: i + 1, code: `ORD-${i + 1}`, status: i === 50 ? 'CONFIRMED' : 'PENDING',
    fulfillmentStatus: i === 50 ? 'READY_FOR_PICKUP' : 'NOT_STARTED',
    paymentStatus: i === 50 ? 'PAID' : 'UNPAID', grandTotal: i === 50 ? 123000 : 0
  }))
  const result = filterStaffOrders(rows, {
    orderStatus: 'CONFIRMED', fulfillmentStatus: 'READY_FOR_PICKUP', paymentStatus: 'PAID'
  })
  assert.equal(rows.length, 51)
  assert.equal(result.length, 1)
  assert.equal(result[0].id, 51)
  assert.equal(result[0].total, 123000)
})

test('accessory-only preparation requires no device list and submits no IMEI assignments', () => {
  const lines = [{ id: 41, variantId: 12, productType: 'ACCESSORY' }]
  assert.deepEqual(prepareDeviceDemand(lines, 'NOT_STARTED'), [])
  assert.deepEqual(buildPrepareAssignments(lines, [], 'NOT_STARTED'), [])
})

test('mixed preparation maps only phone OrderItem IDs to distinct matching devices', () => {
  const lines = [
    { id: 10, variantId: 7, productType: 'IPHONE', sku: 'PHONE-7' },
    { id: 11, variantId: 7, productType: 'IPHONE', sku: 'PHONE-7' },
    { id: 12, variantId: 9, productType: 'ACCESSORY', sku: 'CASE-9' }
  ]
  assert.equal(prepareDeviceDemand(lines, 'NOT_STARTED').length, 2)
  assert.deepEqual(buildPrepareAssignments(lines, [
    { id: 100, variantId: 7, status: 'AVAILABLE' },
    { id: 101, variantId: 7, status: 'AVAILABLE' }
  ], 'NOT_STARTED'), [
    { orderItemId: 10, deviceUnitId: 100 },
    { orderItemId: 11, deviceUnitId: 101 }
  ])
})

test('preparing retry preserves assigned IDs, while missing phone stock fails closed', () => {
  const assigned = [{ id: 10, variantId: 7, productType: 'IPHONE', deviceUnitId: 100 }]
  assert.deepEqual(prepareDeviceDemand(assigned, 'PREPARING'), [])
  assert.deepEqual(buildPrepareAssignments(assigned, [], 'PREPARING'), [
    { orderItemId: 10, deviceUnitId: 100 }
  ])
  assert.throws(() => buildPrepareAssignments([
    { id: 10, variantId: 7, productType: 'IPHONE', sku: 'PHONE-7' }
  ], [], 'NOT_STARTED'), /Không có IMEI AVAILABLE/)
})
