<script setup>
/**
 * Task: S4-07 | Dũng
 */
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { session, orderApi, paymentInfoApi, errorText } from '../../../shared/services/api'
import { money } from '../../cart/stores/cart'
import { printOrderDocument } from '../../../shared/utils/printDocuments.js'
const route = useRoute(), order = ref(null), error = ref(''), loading = ref(false), paymentInfo = ref(null)
const cancelBusy = ref(false), cancelReason = ref(''), showCancel = ref(false)
let paymentRefreshTimer
const token = ref(sessionStorage.getItem(`cyberphone_guest_order_${route.params.id}`) || '')
const paymentCode = computed(() => `${paymentInfo.value?.paymentCodePrefix || 'CP'}${order.value?.id || ''}`)
const paymentQrUrl = computed(() => {
    const amount = Number(order.value?.total)
    if (paymentInfo.value?.bankCode && paymentInfo.value.accountNumber && Number.isFinite(amount) && amount > 0) {
        const url = new URL('https://vietqr.app/img')
        url.searchParams.set('acc', paymentInfo.value.accountNumber)
        url.searchParams.set('bank', paymentInfo.value.bankCode)
        url.searchParams.set('amount', String(Math.round(amount)))
        url.searchParams.set('des', paymentCode.value)
        return url.toString()
    }
    return paymentInfo.value?.qrImageUrl || ''
})
// [S4-07] Tải danh sách và dữ liệu giao diện | Dũng
async function load() {
    if (loading.value) return
    loading.value = true;
    error.value = ''
    try {
        if (session.token){
            try{
                order.value = await orderApi.mineDetail(route.params.id)
            }
            catch (e){
                if (token.value && e.response?.status===404)order.value = await orderApi.guest(route.params.id, token.value)
                else throw e
            }
        }
        else order.value = await orderApi.guest(route.params.id, token.value)
        if (order.value?.paymentMethod==='BANK_TRANSFER' && !paymentInfo.value)paymentInfo.value = await paymentInfoApi.get()
        if (!session.token && token.value) sessionStorage.setItem(`cyberphone_guest_order_${route.params.id}`, token.value)
    }
    catch (e) {
        error.value = errorText(e)
    }
    finally {
        loading.value = false
    }
}
// [S4-07] Xử lý thao tác cancelOrder | Dũng
async function cancelOrder() {
    if (cancelBusy.value || cancelReason.value.trim().length<5 || cancelReason.value.trim().length>500)return
    if (!confirm('Xác nhận hủy đơn #'+order.value.id+'? Tồn giữ chỗ sẽ được hoàn lại.'))return
    cancelBusy.value = true;
    error.value = ''
    try{
        await orderApi.cancelMine(order.value.id, cancelReason.value.trim());
        showCancel.value = false;
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        cancelBusy.value = false
    }
}
// [S4-07] Xử lý thao tác copyToken | Dũng
function copyToken() {
    if (token.value && navigator.clipboard) navigator.clipboard.writeText(token.value)
}
onMounted(async() => {
    await load()
    paymentRefreshTimer = setInterval(() => {
        if (order.value?.paymentMethod==='BANK_TRANSFER' && order.value.paymentStatus==='UNPAID'
                && order.value.status!=='CANCELLED' && paymentInfo.value?.automaticConfirmationAvailable)load()
    }, 5000)
})
onUnmounted(() => clearInterval(paymentRefreshTimer))
watch(() => route.params.id, load)
</script>
<template>
<section class="section-heading"><span class="eyebrow">Chi tiết đơn hàng</span>
    <h1>Đơn #{{ route.params.id }}</h1>
</section>
<form v-if="!session.token && !order" class="panel token-form" @submit.prevent="load">
    <label>Mã tra cứu bí mật (được lưu trong trình duyệt sau khi đặt hàng)<!-- [S4-07] Ô Mã tra cứu bí mật (được lưu trong trình duyệt sau khi đặt hàng) | Dũng --><input v-model.trim="token" placeholder="Dán mã tra cứu" />
    </label>
    <button class="primary">Tra cứu</button>
</form>
<p v-if="loading" class="notice">Đang kiểm tra đơn hàng…</p>
<p v-if="error" class="alert" role="alert">{{ error }}</p>
<div v-if="order" class="v8-print-actions"><!-- [S4-07] Nút In/Lưu PDF đơn hàng | Dũng --><button type="button" class="v7-action v7-action-view" @click="printOrderDocument(order)">In / Lưu PDF phiếu xác nhận đơn</button>
    <p class="muted">Đây là phiếu xác nhận đơn hàng, không phải hóa đơn VAT.</p>
</div>
<div v-if="order" class="checkout-layout">
    <div class="panel">
        <h2>Trạng thái:<span class="status">{{ order.status }}</span>
        </h2>
        <p><strong>Người nhận:</strong> {{ order.contactName }}</p>
        <p><strong>Điện thoại:</strong> {{ order.phone }}</p>
        <p><strong>Hình thức:</strong> {{ order.fulfillment === 'PICKUP' ? 'Nhận tại quầy' : 'Giao tận nơi' }}</p>
        <p v-if="order.address"><strong>Địa chỉ:</strong> {{ order.address }}</p>
        <div
            v-if="session.token && ['PENDING','CONFIRMED'].includes(order.status) && order.paymentStatus==='UNPAID'"
            class="cancel-section"
        ><!-- [S4-07] Nút Yêu cầu hủy đơn/Đóng biểu mẫu hủy | Dũng --><button type="button" @click="showCancel=!showCancel">{{ showCancel?'Đóng':'Yêu cầu hủy đơn' }}</button>
            <form v-if="showCancel" @submit.prevent="cancelOrder">
                <label>Lý do hủy (bắt buộc)
                    <!-- [S4-07] Ô Lý do hủy (bắt buộc) | Dũng --><textarea v-model.trim="cancelReason" minlength="5" maxlength="500" required placeholder="Ví dụ: Đặt nhầm phiên bản sản phẩm" />
                </label>
                <!-- [S4-07] Nút Gửi/Lưu biểu mẫu | Dũng --><button type="submit" class="primary" :disabled="cancelBusy || cancelReason.trim().length<5">{{ cancelBusy?'Đang hủy…':'Xác nhận hủy đơn' }}</button>
            </form>
        </div>
        <h3>Sản phẩm</h3>
        <div v-for="line in order.lines" :key="line.variantId" class="order-mini">
            <div>{{ line.productName }}<small class="muted"> · {{ line.sku }} × {{ line.quantity }}</small>
            </div>
            <strong>{{ money(line.lineTotal) }}</strong>
        </div>
    </div>
    <aside class="panel">
        <h2>Thanh toán {{ order.paymentMethod==='BANK_TRANSFER' ? 'chuyển khoản' : 'COD' }}</h2>
        <p><strong>Trạng thái:</strong> {{ order.paymentStatus || 'UNPAID' }}</p>
        <div v-if="order.paymentMethod==='BANK_TRANSFER' && order.paymentStatus!=='PAID'" class="notice"><img
                v-if="paymentQrUrl"
                class="payment-qr"
                :src="paymentQrUrl"
                alt="Mã QR chuyển khoản theo đơn hàng"
            />
            <p v-if="paymentInfo?.demoMode" class="alert" role="alert"><strong>THÔNG TIN DEMO — KHÔNG CHUYỂN TIỀN THẬT.</strong> Ảnh QR hiện tại chỉ để thử giao diện; nhóm phải thay bằng thông tin đã xác minh.</p>
            <p v-if="paymentInfo?.configured"><strong>Ngân hàng:</strong> {{ paymentInfo.bankName }}<br><strong>Chủ tài khoản:</strong> {{ paymentInfo.accountHolder }}<br><strong>Số tài khoản:</strong> {{ paymentInfo.accountNumber }}</p>
            <p v-else>Chưa cấu hình đầy đủ QR/tài khoản ngân hàng của cửa hàng. Vui lòng liên hệ nhân viên trước khi chuyển tiền.</p>
            <strong>Nội dung chuyển khoản: {{ paymentCode }}</strong>
            <p>Số tiền cần chuyển: {{ money(order.total) }}.</p>
            <p v-if="paymentInfo?.automaticConfirmationAvailable">SePay sẽ tự xác nhận sau khi nhận đúng số tiền và nội dung chuyển khoản.</p>
            <p v-else>Nhân viên sẽ xác nhận thanh toán sau khi đối chiếu tiền thực nhận.</p>
        </div>
        <div class="order-mini"><span>Phí giao hàng</span><strong>{{ money(order.shippingFee) }}</strong>
        </div>
        <div class="order-mini"><span>Tạm tính</span><strong>{{ money(order.subtotal) }}</strong>
        </div>
        <div class="order-mini"><span>Giảm giá</span><strong>− {{ money(order.discount) }}</strong>
        </div>
        <hr/>
        <h2>{{ money(order.total) }}</h2>
        <h3>Lịch sử trạng thái</h3>
        <ol class="timeline">
            <li v-for="(h,i) in order.history" :key="i"><strong>{{ h.toStatus }}</strong><small class="muted"> · {{ h.changedAt }}</small>
                <p>{{ h.note }}</p>
            </li>
        </ol>
        <p v-if="!session.token" class="notice">Hãy lưu mã tra cứu bí mật trên thiết bị này; đừng chia sẻ với người khác.</p>
        <!-- [S4-07] Nút Sao chép mã tra cứu | Dũng --><button v-if="!session.token" type="button" @click="copyToken">Sao chép mã tra cứu</button>
    </aside>
</div>
</template>
