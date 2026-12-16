<script setup>
/**
 * Task: S5-04 | Tuấn
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { customerManagementApi, errorText } from '../../../shared/services/api'
import { money } from '../../cart/stores/cart'
import ManagementTableToolbar from '../../../shared/components/ManagementTableToolbar.vue'
import TablePagination from '../../../shared/components/TablePagination.vue'
import StatusTag from '../../../shared/components/StatusTag.vue'
const route = useRoute(), router = useRouter()
const people = ref([]), person = ref(null), error = ref(''), busy = ref(false), search = ref(''), tier = ref(''),
    sort = ref('NEWEST'), page = ref(1), size = ref(10)
const detailMode = computed(() => !!route.params.id)
const filtered = computed(() => people.value.filter(x => `${x.id} ${x.username||''} ${x.fullName||''} ${x.phone||''} ${x.email||''}`.toLowerCase().includes(search.value.toLowerCase())&&(!tier.value||x.tier===tier.value)).sort((a, b) => sort.value==='SPENT'?b.paidTotal-a.paidTotal:b.id-a.id))
const orderPage = ref(1), orderSize = ref(10)
const visibleOrders = computed(() => (person.value?.orders||[]).slice((orderPage.value-1)*orderSize.value, orderPage.value*orderSize.value))
const visible = computed(() => filtered.value.slice((page.value-1)*size.value, page.value*size.value))
watch([search, tier, sort, size], () => page.value = 1)
// [S5-04] Tải danh sách và dữ liệu giao diện | Tuấn
async function load(){
    busy.value = true;
    error.value = '';
    try{
        if (detailMode.value)person.value = await customerManagementApi.detail(route.params.id)
        else people.value = await customerManagementApi.list()
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        busy.value = false
    }
}
onMounted(load);
watch(() => route.params.id, () => {
    page.value = 1;orderPage.value = 1;load()
})
</script>
<template>
<section class="mg-page-head">
    <div><span class="mg-kicker">CUSTOMER · CRM</span>
        <h1>{{detailMode?'Hồ sơ khách hàng':'Quản lý người dùng / Khách hàng'}}</h1>
        <p>Lịch sử mua hàng và liên hệ, tách biệt với quản lý tài khoản và phân quyền.</p>
    </div>
    <!-- [S5-04] Nút ← Danh sách | Tuấn --><button v-if="detailMode" class="v7-action v7-action-view" @click="router.push('/management/customers')">← Danh sách</button>
</section>
<p v-if="error" class="alert">{{error}}</p>
<div v-if="!detailMode" class="panel"><!-- [S5-04] Ô tìm kiếm Tìm ID, tên, số điện thoại, email; bộ lọc Nhóm khách, Sắp xếp | Tuấn --><ManagementTableToolbar
        v-model:search="search"
        v-model:filter-one="tier"
        v-model:filter-two="sort"
        placeholder="Tìm ID, tên, số điện thoại, email"
        filter-one-label="Nhóm khách"
        filter-two-label="Sắp xếp"
        :filter-one-options="[{value:'THUONG',label:'Thông thường'},{value:'THAN_THIET',label:'Thân thiết'},{value:'VIP',label:'VIP'}]"
        :filter-two-options="[{value:'NEWEST',label:'Mới nhất'},{value:'SPENT',label:'Chi tiêu đã thu'}]"
        @refresh="load"
    />
    <div class="overflow">
        <table>
            <thead>
                <tr>
                    <th>STT</th>
                    <th>ID</th>
                    <th>Khách hàng</th>
                    <th>Số điện thoại</th>
                    <th>Địa chỉ</th>
                    <th>Nhóm</th>
                    <th>Đơn</th>
                    <th>Đã thu</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(c,i) in visible" :key="c.id">
                    <td>{{(page-1)*size+i+1}}</td>
                    <td>#{{c.id}}</td>
                    <td><strong>{{c.fullName}}</strong><small>{{c.username||'Khách vãng lai (đơn V7 trở về trước)'}}</small>
                    </td>
                    <td>{{c.phone}}</td>
                    <td>{{c.address||'—'}}</td>
                    <td><span :class="['v7-tag',c.tier==='VIP'?'v7-tag-warning':c.tier==='THAN_THIET'?'v7-tag-success':'v7-tag-info']">{{c.tier==='VIP'?'VIP':c.tier==='THAN_THIET'?'Thân thiết':'Thông thường'}}</span>
                    </td>
                    <td>{{c.orderCount}}</td>
                    <td>{{money(c.paidTotal)}}</td>
                    <td><!-- [S5-04] Nút Xem đơn | Tuấn --><button class="v7-action v7-action-view" @click="router.push('/management/customers/'+c.id)">Xem đơn</button>
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
    <!-- [S5-04] Nút Trước/Sau; chọn số hàng/trang | Tuấn --><TablePagination v-model:page="page" v-model:page-size="size" :total="filtered.length"/>
</div>
<div v-else-if="person" class="panel">
    <h2>{{person.fullName}} · Khách #{{person.id}}</h2>
    <p>{{person.phone}} · {{person.address||'Chưa có địa chỉ'}}</p>
    <p>Nhóm khách: {{person.tier}} · {{person.orderCount}} đơn · Đã thanh toán:<strong>{{money(person.paidTotal)}}</strong>
    </p>
    <p class="muted">Phân nhóm demo: Thân thiết từ 2 đơn hoàn thành hoặc 20 triệu đã thu; VIP từ 5 đơn hoàn thành hoặc 50 triệu đã thu. Không tính đơn hủy.</p>
    <h3>Lịch sử đơn hàng</h3>
    <div class="overflow">
        <table>
            <thead>
                <tr>
                    <th>Mã đơn</th>
                    <th>Ngày đặt</th>
                    <th>Trạng thái</th>
                    <th>Thanh toán</th>
                    <th>Giá trị</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="o in visibleOrders" :key="o.id">
                    <td>#{{o.id}}</td>
                    <td>{{o.createdAt}}</td>
                    <td><StatusTag :value="o.status"/>
                    </td>
                    <td><StatusTag :value="o.paymentStatus"/>
                    </td>
                    <td>{{money(o.total)}}</td>
                    <td><RouterLink class="v7-action v7-action-view" :to="'/management/orders?order='+o.id">Xem đơn</RouterLink>
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
    <!-- [S5-04] Nút Trước/Sau; chọn số hàng/trang | Tuấn --><TablePagination v-model:page="orderPage" v-model:page-size="orderSize" :total="person.orders?.length||0" />
</div>
</template>
