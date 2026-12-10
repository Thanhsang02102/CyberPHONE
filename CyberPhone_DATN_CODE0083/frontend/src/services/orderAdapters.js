function requiredMoney(value, field) {
  const amount = Number(value)
  if (value === null || value === undefined || value === '' || !Number.isFinite(amount) || amount < 0) {
    throw new Error(`Dữ liệu ${field} của đơn hàng không hợp lệ.`)
  }
  return amount
}

export function normalizeMinePage(page) {
  if (!Array.isArray(page?.content)) throw new Error('Backend trả về danh sách đơn hàng không hợp lệ.')
  return page.content.map(order => ({ ...order, total: requiredMoney(order.grandTotal, 'tổng tiền') }))
}

export function normalizeMineDetail(detail, requestedId) {
  if (!detail?.order || !Array.isArray(detail.items)) throw new Error('Backend trả về chi tiết đơn hàng không hợp lệ.')
  const skuDiscount = requiredMoney(detail.skuDiscount, 'giảm giá SKU')
  const couponDiscount = requiredMoney(detail.couponDiscount, 'giảm giá đơn hàng')
  return { ...detail.order, id: detail.order.id || requestedId, contactName: detail.recipientName,
    phone: detail.recipientPhone, address: detail.deliveryAddress, paymentMethod: detail.paymentMethod,
    fulfillment: detail.fulfillmentMethod, subtotal: requiredMoney(detail.subtotal, 'tạm tính'),
    skuDiscount, couponDiscount, shippingFee: requiredMoney(detail.shippingFee, 'phí giao hàng'),
    discount: skuDiscount + couponDiscount, total: requiredMoney(detail.order.grandTotal, 'tổng tiền'),
    canRequestCancellation: detail.canRequestCancellation, cancelReason: detail.cancelReason,
    cancelledAt: detail.cancelledAt, paymentReviewStatus: detail.paymentReviewStatus,
    paymentReportedAt: detail.paymentReportedAt, canReportBankTransfer: detail.canReportBankTransfer,
    canReview: detail.canReview,
    lines: detail.items.map(line => ({ ...line, variantId: line.variantId,
      lineTotal: requiredMoney(line.lineTotal, 'thành tiền dòng hàng') })) }
}

function normalizeStaffLine(line) {
  return { id: line.id, variantId: line.variantId, productType: line.productType,
    productName: line.productName, sku: line.sku, variant: line.variant, quantity: line.quantity,
    lineTotal: line.lineTotal, allocationStatus: line.allocationStatus, deviceUnitId: line.deviceUnitId }
}

export function normalizeStaffDetail(order) {
  return { id: order.id, code: order.code, channel: order.channel, status: order.status,
    paymentStatus: order.paymentStatus, fulfillmentStatus: order.fulfillmentStatus,
    paymentMethod: order.paymentMethod, fulfillmentMethod: order.fulfillmentMethod,
    contactName: order.recipientName, phone: order.recipientPhone, address: order.deliveryAddress,
    total: requiredMoney(order.grandTotal, 'tổng tiền'), createdAt: order.createdAt,
    lines: (order.lines || []).map(normalizeStaffLine) }
}

export function normalizeStaffListRow(order) {
  return { ...order, contactName: order.recipientName, phone: order.recipientPhone,
    total: requiredMoney(order.grandTotal, 'tổng tiền'), fulfillment: order.fulfillmentStatus }
}

export function filterStaffOrders(rows, { keyword = '', orderStatus = '', fulfillmentStatus = '', paymentStatus = '' } = {}) {
  const query = keyword.toLocaleLowerCase()
  return rows.filter(order => `${order.id} ${order.code || ''} ${order.contactName || ''} ${order.phone || ''}`
    .toLocaleLowerCase().includes(query)
    && (!orderStatus || order.status === orderStatus)
    && (!fulfillmentStatus || order.fulfillmentStatus === fulfillmentStatus)
    && (!paymentStatus || order.paymentStatus === paymentStatus))
}

function phoneLinesForPreparation(lines) {
  if (!Array.isArray(lines) || lines.length === 0) throw new Error('Đơn không có dòng hàng để chuẩn bị.')
  if (lines.some(line => !['IPHONE', 'ACCESSORY'].includes(line.productType))) {
    throw new Error('Không xác định được loại sản phẩm của đơn; không thể chuẩn bị an toàn.')
  }
  const phones = lines.filter(line => line.productType === 'IPHONE')
  if (phones.some(line => !Number.isSafeInteger(Number(line.id)) || Number(line.id) < 1 ||
      !Number.isSafeInteger(Number(line.variantId)) || Number(line.variantId) < 1)) {
    throw new Error('Dữ liệu dòng điện thoại thiếu mã dòng hoặc SKU hợp lệ.')
  }
  return phones
}

export function prepareDeviceDemand(lines, fulfillmentStatus) {
  const phones = phoneLinesForPreparation(lines)
  if (fulfillmentStatus === 'PREPARING') {
    if (phones.some(line => !Number.isSafeInteger(Number(line.deviceUnitId)) || Number(line.deviceUnitId) < 1)) {
      throw new Error('Đơn đang chuẩn bị nhưng thiếu IMEI đã gán; cần kiểm tra trạng thái kho trước khi thử lại.')
    }
    return []
  }
  if (phones.some(line => line.deviceUnitId != null)) {
    throw new Error('Dòng điện thoại đã có IMEI trước khi bắt đầu chuẩn bị; cần kiểm tra dữ liệu đơn.')
  }
  return phones
}

export function buildPrepareAssignments(lines, devices, fulfillmentStatus) {
  const phones = phoneLinesForPreparation(lines)
  if (fulfillmentStatus === 'PREPARING') {
    if (phones.some(line => !Number.isSafeInteger(Number(line.deviceUnitId)) || Number(line.deviceUnitId) < 1)) {
      throw new Error('Đơn đang chuẩn bị nhưng thiếu IMEI đã gán; cần kiểm tra trạng thái kho trước khi thử lại.')
    }
    return phones.map(line => ({ orderItemId: Number(line.id), deviceUnitId: Number(line.deviceUnitId) }))
  }
  if (phones.some(line => line.deviceUnitId != null)) {
    throw new Error('Dòng điện thoại đã có IMEI trước khi bắt đầu chuẩn bị; cần kiểm tra dữ liệu đơn.')
  }
  const available = Array.isArray(devices) ? devices : []
  const used = new Set()
  return phones.map(line => {
    const candidate = available.find(device => String(device.variantId) === String(line.variantId) &&
      device.status === 'AVAILABLE' && !used.has(String(device.id)))
    if (!candidate) throw new Error(`Không có IMEI AVAILABLE phù hợp cho SKU ${line.sku || line.variantId}.`)
    const deviceId = Number(candidate.id)
    if (!Number.isSafeInteger(deviceId) || deviceId < 1) throw new Error('Backend trả về mã thiết bị không hợp lệ.')
    used.add(String(deviceId))
    return { orderItemId: Number(line.id), deviceUnitId: deviceId }
  })
}
