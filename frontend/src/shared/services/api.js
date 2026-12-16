/**
 * Task: S1-06 | Trí
 */
import axios from 'axios'
import {
    reactive
}
from 'vue'
const origin = import.meta.env.VITE_API_ORIGIN || ''
export const api = axios.create({
    baseURL: origin + '/api', timeout: 15000
}
)
const saved = (() => {
    try {
        return JSON.parse(sessionStorage.getItem('cyberphone_user') || 'null')
    }
    catch {
        return null
    }
}
)()
export const session = reactive({
    token: sessionStorage.getItem('cyberphone_token'), user: saved, permissions: []
}
)
export const isAdmin = () => !!session.user?.roles?.includes('ADMIN')
// [S1-06] Cập nhật dữ liệu nghiệp vụ
export function setSession(result) {
    session.token = result.accessToken
    session.user = result.user
    sessionStorage.setItem('cyberphone_token', result.accessToken)
    sessionStorage.setItem('cyberphone_user', JSON.stringify(result.user))
    syncPermissions().catch (() => {
    }
    )
}
// [S1-06] Cấu trúc backend và cấu hình
export function logout() {
    session.token = null
    session.user = null
    session.permissions = []
    sessionStorage.removeItem('cyberphone_token')
    sessionStorage.removeItem('cyberphone_user')
}
api.interceptors.request.use(config => {
    if (session.token) config.headers.Authorization = 'Bearer ' + session.token
    return config
}
)
api.interceptors.response.use(r => r, error => {
    if (error.response?.status === 401 && session.token) logout()
    return Promise.reject(error)
}
)
// [S1-06] Cấu trúc backend và cấu hình
export function errorText(error) {
    if (!error.response) return 'Không thể kết nối máy chủ. Kiểm tra backend và mạng.'
    const data = error.response.data
    const details = data?.details && typeof data.details === 'object' ? Object.values(data.details).join('; ') : ''
    return details || data?.message || 'Yêu cầu thất bại (' + error.response.status + ')'
}
export const catalogApi = {
    // [S2-07] categories → GET /categories | Gia Anh
    categories: () => api.get('/categories').then(r => r.data),
    // [S2-06] products → GET /products | Gia Anh
    products: (params, signal) => api.get('/products', {
        params, signal
    }
    ).then(r => r.data),
    // [S2-05] detail → GET /products/ | Gia Anh
    detail: id => api.get('/products/' + id).then(r => r.data),
    // [S2-15] specs → GET /products/ | Gia Anh
    specs: id => api.get('/products/' + id + '/specifications').then(r => r.data),
    // [S3-06] discounts → GET /products/ | Gia Anh
    discounts: id => api.get('/products/' + id + '/discounts').then(r => r.data)
}
export const authApi = {
    // [S2-02] register → POST /auth/register
    register: data => api.post('/auth/register', data).then(r => r.data),
    // [S2-02] quickRegister → POST /auth/quick-register
    quickRegister: data => api.post('/auth/quick-register', data).then(r => r.data),
    // [S2-02] login → POST /auth/login
    login: data => api.post('/auth/login', data).then(r => r.data),
    // [S2-04] me → GET /account/me
    me: () => api.get('/account/me').then(r => r.data),
    // [S2-04] update → PUT /account/me
    update: data => api.put('/account/me', data).then(r => r.data)
}
export const adminApi = {
    // [S2-07] categories → GET /admin/categories | Gia Anh
    categories: () => api.get('/admin/categories').then(r => r.data),
    // [S2-07] addCategory → POST /admin/categories | Gia Anh
    addCategory: body => api.post('/admin/categories', body).then(r => r.data),
    // [S2-07] updateCategory → PUT /admin/categories/ | Gia Anh
    updateCategory: (id, body) => api.put('/admin/categories/'+id, body).then(r => r.data),
    // [S2-07] hideCategory → PATCH /admin/categories/ | Gia Anh
    hideCategory: id => api.patch('/admin/categories/'+id+'/hide').then(r => r.data),
    // [S2-08] categoryVisibility → PATCH /admin/categories/ | Gia Anh
    categoryVisibility: (id, active) => api.patch('/admin/categories/'+id+'/visibility', {
        active
    }
    ).then(r => r.data),
    // [S2-08] products → GET /admin/products | Gia Anh
    products: () => api.get('/admin/products').then(r => r.data),
    // [S2-08] addProduct → POST /admin/products | Gia Anh
    addProduct: body => api.post('/admin/products', body).then(r => r.data),
    // [S2-08] updateProduct → PUT /admin/products/ | Gia Anh
    updateProduct: (id, body) => api.put('/admin/products/'+id, body).then(r => r.data),
    // [S2-08] hideProduct → PATCH /admin/products/ | Gia Anh
    hideProduct: id => api.patch('/admin/products/'+id+'/hide').then(r => r.data),
    // [S2-08] productVisibility → PATCH /admin/products/ | Gia Anh
    productVisibility: (id, active) => api.patch('/admin/products/'+id+'/visibility', {
        active
    }
    ).then(r => r.data),
    // [S2-08] addVariant → POST /admin/products/ | Gia Anh
    addVariant: (id, body) => api.post('/admin/products/'+id+'/variants', body).then(r => r.data),
    uploadProductImage: file => {
        const body = new FormData()
        body.append('image', file)
        return api.post('/admin/products/images/upload', body).then(r => r.data)
    },
    // [S2-08] updateVariant → PUT /admin/variants/ | Gia Anh
    updateVariant: (id, body) => api.put('/admin/variants/'+id, body).then(r => r.data),
    // [S2-08] hideVariant → PATCH /admin/variants/ | Gia Anh
    hideVariant: id => api.patch('/admin/variants/'+id+'/hide').then(r => r.data),
    // [S2-08] variantVisibility → PATCH /admin/variants/ | Gia Anh
    variantVisibility: (id, active) => api.patch('/admin/variants/'+id+'/visibility', {
        active
    }
    ).then(r => r.data)
}
export const hasRole = (...roles) => roles.some(role => session.user?.roles?.includes(role))
export const orderApi = {
    // [S3-03] checkout → POST /orders/checkout | Dũng
    checkout: (data, key) => api.post('/orders/checkout', data, {
        headers: {
            'Idempotency-Key': key
        }
    }
    ).then(r => r.data),
    // [S4-07] mine → GET /account/orders | Dũng
    mine: () => api.get('/account/orders').then(r => r.data),
    // [S4-07] mineDetail → GET /account/orders/ | Dũng
    mineDetail: id => api.get('/account/orders/' + id).then(r => r.data),
    // [S4-07] cancelMine → POST /account/orders/ | Dũng
    cancelMine: (id, reason) => api.post('/account/orders/' + id + '/cancel', {
        reason
    }
    ).then(r => r.data),
    // [S4-07] guest → GET /orders/guest/ | Dũng
    guest: (id, token) => api.get('/orders/guest/' + id, {
        headers: {
            'X-Order-Token': token
        }
    }
    ).then(r => r.data),
    // [S4-04] staff → GET /staff/orders | Dũng
    staff: status => api.get('/staff/orders', {
        params: status ? {
            status
        }
        : {
        }
    }
    ).then(r => r.data),
    // [S4-04] staffDetail → GET /staff/orders/ | Dũng
    staffDetail: id => api.get('/staff/orders/' + id).then(r => r.data),
    // [S4-01] transition → POST /staff/orders/ | Dũng
    transition: (id, action, note) => api.post('/staff/orders/' + id + '/status', {
        action, note
    }
    ).then(r => r.data),
    // [S5-03] dashboard → GET /admin/dashboard | Tuấn
    dashboard: () => api.get('/admin/dashboard').then(r => r.data)
}
export const warehouseApi = {
    // [S4-03] stock → GET /warehouse/stock | Sang
    stock: () => api.get('/warehouse/stock').then(r => r.data),
    // [S4-09] reconciliation → GET /warehouse/reconciliation | Sang
    reconciliation: () => api.get('/warehouse/reconciliation').then(r => r.data),
    // [S4-03] suppliers → GET /warehouse/suppliers | Sang
    suppliers: () => api.get('/warehouse/suppliers').then(r => r.data),
    // [S4-03] addSupplier → POST /warehouse/suppliers | Sang
    addSupplier: data => api.post('/warehouse/suppliers', data).then(r => r.data),
    // [S4-03] receipts → GET /warehouse/receipts | Sang
    receipts: () => api.get('/warehouse/receipts').then(r => r.data),
    // [S4-03] receiptDetail → GET /warehouse/receipts/${id} | Sang
    receiptDetail: id => api.get(`/warehouse/receipts/${id}`).then(r => r.data),
    // [S4-03] createReceipt → POST /warehouse/receipts | Sang
    createReceipt: data => api.post('/warehouse/receipts', data).then(r => r.data),
    // [S4-03] confirmReceipt → POST /warehouse/receipts/${id}/confirm | Sang
    confirmReceipt: id => api.post(`/warehouse/receipts/${id}/confirm`).then(r => r.data),
}

// CyberPhone Update: actual permissions come from server DB; do not trust role-only UI.
// [S1-06] Cấu trúc backend và cấu hình
export async function syncPermissions() {
    if (!session.token) {
        session.permissions = [];
        return []
    }
    const {
        data
    }
 = await api.get('/account/permissions')
    session.permissions = Array.isArray(data) ? data : []
    return session.permissions
}
export const hasPermission = code => session.permissions.includes(code)
export const interactionApi = {
    // [S5-07] reviews → GET /products/${product}/reviews | Tuấn
    reviews: product => api.get(`/products/${product}/reviews`).then(r => r.data),
    // [S5-07] review → PUT /account/reviews/${product} | Tuấn
    review: (product, data) => api.put(`/account/reviews/${product}`, data).then(r => r.data),
    // [S5-07] deleteReview → DELETE /account/reviews/${product} | Tuấn
    deleteReview: product => api.delete(`/account/reviews/${product}`).then(r => r.data),
    // [S5-08] favorites → GET /account/favorites | Tuấn
    favorites: () => api.get('/account/favorites').then(r => r.data),
    // [S5-08] addFavorite → PUT /account/favorites/${id} | Tuấn
    addFavorite: id => api.put(`/account/favorites/${id}`).then(r => r.data),
    // [S5-08] removeFavorite → DELETE /account/favorites/${id} | Tuấn
    removeFavorite: id => api.delete(`/account/favorites/${id}`).then(r => r.data),
    // [S5-09] startChat → POST /chat/conversations | Tuấn
    startChat: () => api.post('/chat/conversations').then(r => r.data),
    // [S5-09] myChats → GET /chat/conversations | Tuấn
    myChats: () => api.get('/chat/conversations').then(r => r.data),
    // [S5-09] messages → GET /chat/conversations/${id}/messages | Tuấn
    messages: id => api.get(`/chat/conversations/${id}/messages`).then(r => r.data),
    // [S5-09] send → POST /chat/conversations/${id}/messages | Tuấn
    send: (id, content) => api.post(`/chat/conversations/${id}/messages`, {
        content
    }
    ).then(r => r.data)
}
export const operationsApi = {
    // [S2-12] matrix → GET /admin/permissions
    matrix: () => api.get('/admin/permissions').then(r => r.data),
    // [S2-12] grants → GET /admin/permissions/roles/${role}
    grants: role => api.get(`/admin/permissions/roles/${role}`).then(r => r.data),
    // [S2-12] grant → PUT /admin/permissions/roles/${role}
    grant: (role, permissionId, granted) => api.put(`/admin/permissions/roles/${role}`, {
        permissionId, granted
    }
    ).then(r => r.data),
    // [S2-12] grantBatch → PUT /admin/permissions/batch
    grantBatch: changes => api.put('/admin/permissions/batch', {
        changes
    }
    ).then(r => r.data),
    // [S2-14] roles → GET /admin/roles
    roles: () => api.get('/admin/roles').then(r => r.data),
    // [S2-14] users → GET /admin/users
    users: q => api.get('/admin/users', {
        params:q?{
            q
        }
        :{
        }
    }
    ).then(r => r.data),
    // [S2-14] active → PATCH /admin/users/${id}/active
    active: (id, enabled) => api.patch(`/admin/users/${id}/active`, {
        enabled
    }
    ).then(r => r.data),
    // [S2-14] grantUserRole → PUT /admin/users/${id}/roles
    grantUserRole: (id, roleId, grant) => api.put(`/admin/users/${id}/roles`, {
        roleId, grant
    }
    ).then(r => r.data),
    // [S3-06] discounts → GET /admin/discounts | Gia Anh
    discounts: () => api.get('/admin/discounts').then(r => r.data),
    // [S3-06] discountVariantOptions → GET /admin/discounts/variants | Gia Anh
    discountVariantOptions: () => api.get('/admin/discounts/variants').then(r => r.data),
    // [S3-06] addDiscount → POST /admin/discounts | Gia Anh
    addDiscount: body => api.post('/admin/discounts', body).then(r => r.data),
    // [S3-06] stopDiscount → POST /admin/discounts/${id}/stop | Gia Anh
    stopDiscount: id => api.post(`/admin/discounts/${id}/stop`).then(r => r.data),
    // [S3-06] editDiscount → PUT /admin/discounts/${id} | Gia Anh
    editDiscount: (id, body) => api.put(`/admin/discounts/${id}`, body).then(r => r.data),
    // [S5-07] reviews → GET /admin/reviews | Tuấn
    reviews: () => api.get('/admin/reviews').then(r => r.data),
    // [S5-07] moderate → PUT /admin/reviews/${id}/status | Tuấn
    moderate: (id, status) => api.put(`/admin/reviews/${id}/status`, {
        status
    }
    ).then(r => r.data),
    // [S5-08] favoriteStats → GET /admin/favorites/stats | Tuấn
    favoriteStats: () => api.get('/admin/favorites/stats').then(r => r.data),
    // [S5-09] chats → GET /admin/chats | Tuấn
    chats: () => api.get('/admin/chats').then(r => r.data),
    // [S5-09] messages → GET /admin/chats/${id}/messages | Tuấn
    messages: id => api.get(`/admin/chats/${id}/messages`).then(r => r.data),
    // [S5-09] reply → POST /admin/chats/${id}/messages | Tuấn
    reply: (id, content) => api.post(`/admin/chats/${id}/messages`, {
        content
    }
    ).then(r => r.data),
    // [S5-09] close → POST /admin/chats/${id}/close | Tuấn
    close: id => api.post(`/admin/chats/${id}/close`).then(r => r.data),
    // [S2-15] images → GET /products/${product}/images | Gia Anh
    images: product => api.get(`/products/${product}/images`).then(r => r.data),
    // [S2-15] allImages → GET /admin/images | Gia Anh
    allImages: () => api.get('/admin/images').then(r => r.data),
    // [S2-15] addImage → POST /admin/variants/${variant}/images | Gia Anh
    addImage: (variant, body) => api.post(`/admin/variants/${variant}/images`, body).then(r => r.data),
    // [S2-15] deleteImage → DELETE /admin/images/${id} | Gia Anh
    deleteImage: id => api.delete(`/admin/images/${id}`).then(r => r.data),
    // [S4-05] confirmPayment → POST /admin/orders/${id}/confirm-payment | Dũng
    confirmPayment: (id, note) => api.post(`/admin/orders/${id}/confirm-payment`, {
        note
    }
    ).then(r => r.data),
    // [S4-10] devices → GET /warehouse/variants/${variant}/devices | Sang
    devices: variant => api.get(`/warehouse/variants/${variant}/devices`).then(r => r.data),
    // [S4-10] allDevices → GET /warehouse/devices | Sang
    allDevices: () => api.get('/warehouse/devices').then(r => r.data),
    // [S4-10] registerDevice → POST /warehouse/variants/${variant}/devices | Sang
    registerDevice: (variant, body) => api.post(`/warehouse/variants/${variant}/devices`, body).then(r => r.data)
}
export const resetApi = {
    // [S2-04] request → POST /auth/forgot-password
    request: email => api.post('/auth/forgot-password', {
        email
    }
    ).then(r => r.data),
    // [S2-04] confirm → POST /auth/reset-password
    confirm: (token, newPassword) => api.post('/auth/reset-password', {
        token, newPassword
    }
    ).then(r => r.data)
}

export const paymentInfoApi = {
    // [S3-08] get → GET /store/payment-instructions | Dũng
    get: () => api.get('/store/payment-instructions').then(r => r.data)
}
export const customerManagementApi = {
    // [S5-04] list → GET /management/customers | Tuấn
    list: () => api.get('/management/customers').then(r => r.data),
    // [S5-04] detail → GET /management/customers/ | Tuấn
    detail: id => api.get('/management/customers/'+id).then(r => r.data)
}

export const managementApi = {
    // [S5-03] overview → GET /management/overview | Tuấn
    overview: () => api.get('/management/overview').then(r => r.data),
    // [S4-05] payments → Gọi API | Dũng
    payments: (params = {
    }
    ) => api.get('/management/payments', {
        params
    }
    ).then(r => r.data),
    // [S5-05] report → Gọi API | Tuấn
    report: (params = {
    }
    ) => api.get('/management/reports', {
        params
    }
    ).then(r => r.data),
    // [S5-06] export → Gọi API | Tuấn
    export: async (format, params = {
    }
    ) => {
        const response = await api.get(`/management/reports/export.${format}`, {
            params, responseType:'blob', timeout:30000
        }
        )
        const filename = `CyberPhone_BaoCao_${new Date().toISOString().slice(0,10)}.${format}`
        const url = URL.createObjectURL(response.data)
        const a = document.createElement('a');
        a.href = url;
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        a.remove()
        setTimeout(() => URL.revokeObjectURL(url), 5000)
    }
}
