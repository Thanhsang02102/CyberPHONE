<script setup>
/**
 * Task: S5-03 | Tuấn
 */
import { ref, onMounted, computed } from 'vue'
import { managementApi, hasPermission, errorText } from '../../../shared/services/api'
import { money } from '../../cart/stores/cart'
const data = ref({
}), busy = ref(true), error = ref('')
const cards = computed(() => [
{
    label:'Đơn chờ xác nhận', value:data.value.pendingOrders, to:'/management/orders', key:'pendingOrders', icon:'◷'
}
,
{
    label:'Đơn đang xử lý', value:data.value.processingOrders, to:'/management/orders', key:'processingOrders', icon:'▣'
}
,
{
    label:'Doanh thu đã thu', value:money(data.value.paidRevenue), to:'/management/reports', key:'paidRevenue', icon:'₫'
}
,
{
    label:'Chuyển khoản chờ kiểm tra', value:data.value.unpaidTransfers, to:'/management/payments', key:'unpaidTransfers', icon:'◉'
}
,
{
    label:'Đánh giá chờ duyệt', value:data.value.reviewsPending, to:'/management/features?tab=reviews', key:'reviewsPending', icon:'☆'
}
,
{
    label:'Hội thoại đang mở', value:data.value.activeChats, to:'/management/features?tab=chat', key:'activeChats', icon:'☏'
}
,
{
    label:'Sản phẩm tồn thấp', value:data.value.lowStock?.length, to:'/management/warehouse', key:'lowStock', icon:'▥'
}
,
].filter(x => Object.prototype.hasOwnProperty.call(data.value, x.key)))
// [S5-03] Tải danh sách và dữ liệu giao diện | Tuấn
async function load(){
    busy.value = true;
    error.value = '';
    try{
        data.value = await managementApi.overview()
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        busy.value = false
    }
}
onMounted(load)
</script>
<template>
<section class="mg-page-head">
    <div><span class="mg-kicker">CYBERPHONE MANAGEMENT</span>
        <h1>Tổng quan hoạt động</h1>
        <p>Thông tin theo quyền được cấp và dữ liệu thực tế từ SQL Server.</p>
    </div>
    <!-- [S5-03] Nút Tải lại danh sách | Tuấn --><button @click="load" :disabled="busy">↻ Làm mới</button>
</section>
<p v-if="error" class="alert">{{ error }}</p>
<p v-if="busy" class="notice">Đang tải tổng quan…</p>
<template v-else>
    <div class="mg-kpi-grid"><RouterLink v-for="card in cards" :key="card.key" :to="card.to" class="mg-kpi-card"><span class="mg-kpi-icon">{{ card.icon }}</span><small>{{ card.label }}</small><strong>{{ card.value ?? 0 }}</strong><span class="muted">Xem chi tiết ›</span></RouterLink>
    </div>
    <section v-if="data.roleInsights?.length" class="v5-role-zone">
        <h2>Công việc theo vai trò đăng nhập</h2>
        <p class="muted">Những chỉ số dưới đây chỉ xuất hiện khi actor và permission tương ứng đều được cấp.</p>
        <div class="mg-kpi-grid"><RouterLink v-for="(entry,i) in data.roleInsights" :key="i" class="mg-kpi-card" :to="entry.to"><small>{{ entry.label }}</small><strong>{{ entry.value }}</strong><span class="muted">Xem nghiệp vụ ›</span></RouterLink>
        </div>
    </section>
    <div class="mg-two-col">
        <section class="panel" v-if="data.recentOrders">
            <div class="flex-head">
                <h2>Đơn hàng mới nhất</h2>
                <RouterLink to="/management/orders">Xem tất cả</RouterLink>
            </div>
            <div class="overflow">
                <table>
                    <thead>
                        <tr>
                            <th>Mã</th>
                            <th>Khách hàng</th>
                            <th>Trạng thái</th>
                            <th>Giá trị</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="o in data.recentOrders" :key="o.id">
                            <td>#{{ o.id }}</td>
                            <td>{{ o.customer }}</td>
                            <td>{{ o.status }}</td>
                            <td>{{ money(o.total) }}</td>
                        </tr>
                    </tbody>
                </table>
                <p v-if="!data.recentOrders.length" class="muted">Chưa có đơn hàng.</p>
            </div>
        </section>
        <section class="panel" v-if="data.lowStock">
            <div class="flex-head">
                <h2>Cảnh báo tồn kho</h2>
                <RouterLink to="/management/warehouse">Vào kho</RouterLink>
            </div>
            <div v-for="v in data.lowStock" :key="v.id" class="mg-alert-row">
                <div><strong>{{ v.sku }}</strong><small>{{ v.productName }}</small>
                </div>
                <b :class="{'mg-zero':v.availableQuantity<=0}">Còn {{ v.availableQuantity }}</b>
            </div>
            <p v-if="!data.lowStock.length" class="muted">Không có SKU tồn thấp theo ngưỡng 5.</p>
        </section>
    </div>
    <p class="mg-info">Các khối số liệu chỉ xuất hiện khi Actor có Permission tương ứng. Doanh thu không đồng nghĩa giá trị đơn mới tạo.</p>
</template>
</template>
