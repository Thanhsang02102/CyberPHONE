<script setup>
/**
 * Task: S4-05 | Dũng
 */
import { ref, computed, onMounted, watch as importedWatch } from 'vue'
import { managementApi, operationsApi, hasPermission, errorText } from '../../../shared/services/api'
import { money } from '../../cart/stores/cart'
import ManagementTableToolbar from '../../../shared/components/ManagementTableToolbar.vue'
import StatusTag from '../../../shared/components/StatusTag.vue'
import TablePagination from '../../../shared/components/TablePagination.vue'
const payments = ref([]), status = ref(''), search = ref(''), method = ref(''), orderState = ref(''), busy = ref(false), error = ref(''), notice = ref('')
const page = ref(1), pageSize = ref(10)
const filtered = computed(() => payments.value.filter(p => `${p.id} ${p.customer} ${p.phone}`.toLowerCase().includes(search.value.toLowerCase())&&
    (!method.value||p.paymentMethod===method.value)&&(!orderState.value||p.orderStatus===orderState.value)))
// [S4-05] Dữ liệu phân trang của bảng | Dũng
const paged = computed(() => filtered.value.slice((page.value-1)*pageSize.value, page.value*pageSize.value))
watchFilters()
// [S4-05] Đặt lại trang khi đổi bộ lọc | Dũng
function watchFilters(){
    importedWatch([status, search, method, orderState, pageSize], () => page.value = 1)
}
// [S4-05] Tải danh sách và dữ liệu giao diện | Dũng
async function load(){
    busy.value = true;
    error.value = '';
    try{
        payments.value = await managementApi.payments(status.value?{
            status:status.value
        }
        :{
        })
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        busy.value = false
    }
}
// [S4-05] Xử lý thao tác confirmPayment | Dũng
async function confirmPayment(o){
    if (o.paymentMethod!=='BANK_TRANSFER'||o.paymentStatus!=='UNPAID')return
    if (!confirm(`Chỉ xác nhận sau khi đã kiểm tra tiền thực nhận. Xác nhận đơn #${o.id}?`))return
    busy.value = true;
    error.value = '';
    notice.value = ''
    try{
        await operationsApi.confirmPayment(o.id,'Đã xác minh chuyển khoản tại mục quản lý thanh toán');
        notice.value = `Đã xác nhận đơn #${o.id}`;
        await load()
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
    <div><span class="mg-kicker">SALES · FINANCE</span>
        <h1>Quản lý thanh toán</h1>
        <p>COD và chuyển khoản thủ công. Chỉ xác nhận PAID khi đã đối soát tiền.</p>
    </div>
</section>
<div class="panel"><!-- [S4-05] Ô tìm kiếm Tìm mã đơn, khách hoặc số điện thoại; bộ lọc Thanh toán, Phương thức, Trạng thái đơn | Dũng --><ManagementTableToolbar
        v-model:search="search"
        v-model:filter-one="status"
        v-model:filter-two="method"
        placeholder="Tìm mã đơn, khách hoặc số điện thoại"
        filter-one-label="Thanh toán"
        filter-two-label="Phương thức"
        v-model:filter-three="orderState"
        filter-three-label="Trạng thái đơn"
        :filter-three-options="['PENDING','CONFIRMED','PREPARING','SHIPPED','PICKUP_READY','COMPLETED','CANCELLED']"
        :filter-one-options="[{value:'UNPAID',label:'Chưa thanh toán'},{value:'PAID',label:'Đã thanh toán'}]"
        :filter-two-options="[{value:'COD',label:'COD'},{value:'BANK_TRANSFER',label:'QR chuyển khoản'}]"
        :busy="busy"
        @update:filter-one="load"
        @refresh="load"
    />
    <p class="muted">{{ filtered.length }} kết quả phù hợp</p>
    <p v-if="error" class="alert">{{ error }}</p>
    <p v-if="notice" class="success">{{ notice }}</p>
    <div class="overflow">
        <table>
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Mã đơn</th>
                    <th>Khách hàng</th>
                    <th>Phương thức</th>
                    <th>Số tiền</th>
                    <th>Thanh toán</th>
                    <th>Trạng thái đơn</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(o,i) in paged" :key="o.id">
                    <td>{{ (page-1)*pageSize+i+1 }}</td>
                    <td>#{{ o.id }}</td>
                    <td><strong>{{ o.customer }}</strong><small>{{ o.phone }}</small>
                    </td>
                    <td><StatusTag :value="o.paymentMethod" />
                    </td>
                    <td>{{ money(o.total) }}</td>
                    <td><StatusTag :value="o.paymentStatus" />
                    </td>
                    <td><StatusTag :value="o.orderStatus" />
                    </td>
                    <td>
                        <div class="v7-action-set"><!-- [S2-12] Nút Xác nhận thanh toán | Trí --><button
                                class="v7-action v7-action-confirm"
                                v-if="hasPermission('PAYMENT_CONFIRM')&&o.paymentMethod==='BANK_TRANSFER'&&o.paymentStatus==='UNPAID'&&o.orderStatus!=='CANCELLED'"
                                :disabled="busy"
                                @click="confirmPayment(o)"
                            >Xác nhận đã thu</button><RouterLink class="v7-action v7-action-view" :to="'/management/orders?order='+o.id">Xem đơn</RouterLink>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S4-05] Nút Trước/Sau; chọn số hàng/trang | Dũng --><TablePagination v-model:page="page" v-model:page-size="pageSize" :total="filtered.length" />
        <p v-if="!filtered.length&&!busy" class="muted">Không có giao dịch phù hợp.</p>
        <p v-if="busy" class="notice">Đang tải dữ liệu...</p>
    </div>
</div>
</template>
