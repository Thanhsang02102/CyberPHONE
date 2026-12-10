const PAGE_SIZE_LIMIT = 50
const PAGE_NUMBER_LIMIT = 10000
const PAGE_FETCH_BATCH_SIZE = 4

export function warehousePageRows(value, expectedPage, expectedSize) {
  if (!value || typeof value !== 'object' || !Array.isArray(value.rows)) {
    throw new Error('Backend kho trả về cấu trúc trang không hợp lệ.')
  }
  if (!Number.isSafeInteger(expectedPage) || expectedPage < 1 ||
      !Number.isSafeInteger(expectedSize) || expectedSize < 1 || expectedSize > PAGE_SIZE_LIMIT ||
      !Number.isSafeInteger(value.page) || value.page !== expectedPage ||
      !Number.isSafeInteger(value.size) || value.size !== expectedSize ||
      !Number.isSafeInteger(value.total) || value.total < 0 ||
      value.rows.length > expectedSize) {
    throw new Error('Backend kho trả về metadata phân trang không hợp lệ.')
  }
  const expectedRows = Math.min(expectedSize, Math.max(0, value.total - (expectedPage - 1) * expectedSize))
  if (value.rows.length !== expectedRows) {
    throw new Error('Backend kho trả về số dòng không khớp metadata phân trang.')
  }
  return { rows: value.rows, total: value.total }
}

export function warehouseSpringPageRows(value, expectedPage, expectedSize) {
  if (!value || typeof value !== 'object' || !Array.isArray(value.content)) {
    throw new Error('Backend movement trả về cấu trúc Page không hợp lệ.')
  }
  if (!Number.isSafeInteger(expectedPage) || expectedPage < 1 ||
      !Number.isSafeInteger(expectedSize) || expectedSize < 1 || expectedSize > PAGE_SIZE_LIMIT ||
      !Number.isSafeInteger(value.number) || value.number !== expectedPage - 1 ||
      !Number.isSafeInteger(value.size) || value.size !== expectedSize ||
      !Number.isSafeInteger(value.totalElements) || value.totalElements < 0 ||
      !Number.isSafeInteger(value.numberOfElements) || value.numberOfElements !== value.content.length ||
      value.content.length > expectedSize) {
    throw new Error('Backend movement trả về metadata Page không hợp lệ.')
  }
  const expectedRows = Math.min(expectedSize, Math.max(0, value.totalElements - (expectedPage - 1) * expectedSize))
  if (value.content.length !== expectedRows) {
    throw new Error('Backend movement trả về số dòng không khớp metadata Page.')
  }
  return { rows: value.content, total: value.totalElements }
}

async function readAllPages(fetchPage, endpoint, size, decodePage) {
  if (typeof fetchPage !== 'function') throw new TypeError('Hàm tải trang kho không hợp lệ.')
  if (!Number.isSafeInteger(size) || size < 1 || size > PAGE_SIZE_LIMIT) {
    throw new RangeError('Kích thước trang kho không hợp lệ.')
  }
  const first = decodePage(await fetchPage(endpoint, { page: 1, size }), 1, size)
  const pageCount = Math.max(1, Math.ceil(first.total / size))
  if (pageCount > PAGE_NUMBER_LIMIT) {
    throw new Error('Dữ liệu kho vượt giới hạn phân trang có thể tải.')
  }

  const rows = [...first.rows]
  for (let firstPage = 2; firstPage <= pageCount; firstPage += PAGE_FETCH_BATCH_SIZE) {
    const pageNumbers = Array.from(
      { length: Math.min(PAGE_FETCH_BATCH_SIZE, pageCount - firstPage + 1) },
      (_, index) => firstPage + index
    )
    const pages = await Promise.all(pageNumbers.map(async page => {
      const result = decodePage(await fetchPage(endpoint, { page, size }), page, size)
      if (result.total !== first.total) {
        throw new Error('Tổng số dòng kho thay đổi trong khi tải; vui lòng tải lại.')
      }
      return result.rows
    }))
    rows.push(...pages.flat())
  }
  return rows
}

export function warehouseRowsAll(fetchPage, endpoint, size = PAGE_SIZE_LIMIT) {
  return readAllPages(fetchPage, endpoint, size, warehousePageRows)
}

export function warehouseSpringRowsAll(fetchPage, endpoint, size = PAGE_SIZE_LIMIT) {
  return readAllPages(fetchPage, endpoint, size, warehouseSpringPageRows)
}

export function mapWarehouseInventoryRow(row) {
  const counts = [row?.onHand, row?.reserved, row?.available]
  if (!row || !Number.isSafeInteger(row.variantId) || row.variantId < 1 ||
      counts.some(value => !Number.isSafeInteger(value) || value < 0) ||
      row.reserved > row.onHand || row.available !== row.onHand - row.reserved ||
      typeof row.sku !== 'string' || !row.sku.trim() ||
      typeof row.productName !== 'string' || !row.productName.trim()) {
    throw new Error('Backend kho trả về dòng tồn kho hoặc SKU không hợp lệ.')
  }
  return {
    id: row.variantId,
    variantId: row.variantId,
    sku: row.sku,
    productName: row.productName,
    stockQuantity: row.onHand,
    reservedQuantity: row.reserved,
    availableQuantity: row.available
  }
}
