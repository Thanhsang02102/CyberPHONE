<!-- Task: S3-06/S4-01/S4-04 | Owner roadmap: Tuấn/Sang | AI-assisted continuation -->
<script setup>
import { ref,onMounted,computed,watch } from 'vue'
import { useRoute,useRouter } from 'vue-router'
const route=useRoute(),router=useRouter()
import { orderApi,errorText,hasPermission,operationsApi } from '../services/api'
import { buildPrepareAssignments, filterStaffOrders, prepareDeviceDemand } from '../services/orderAdapters.js'
import { money } from '../stores/cart'
import ManagementTableToolbar from '../components/ManagementTableToolbar.vue'
import StatusTag from '../components/StatusTag.vue'
import TablePagination from '../components/TablePagination.vue'
import { printOrderDocument } from '../utils/printDocuments.js'

const orders=ref([]),selected=ref(null),filter=ref(''),fulfillmentFilter=ref(''),keyword=ref(''),paymentStatus=ref(''),busy=ref(false),error=ref(''),notice=ref('')
const page=ref(1),pageSize=ref(10)
// Keep the list rows in sync with the normalized fields produced by orderApi.staffList().
const filteredOrders=computed(()=>filterStaffOrders(orders.value,{keyword:keyword.value,orderStatus:filter.value,
  fulfillmentStatus:fulfillmentFilter.value,paymentStatus:paymentStatus.value}))
const pagedOrders=computed(()=>filteredOrders.value.slice((page.value-1)*pageSize.value,page.value*pageSize.value))
watch([keyword,filter,fulfillmentFilter,paymentStatus,pageSize],()=>page.value=1)

// Server gates: fulfillment transitions and staff cancel/confirm require ORDER_MANAGE
// (FulfillmentTransitionRestController, CancelOrderRestController, StaffOrderConfirmRestController).
const canManage=computed(()=>hasPermission('ORDER_MANAGE'))
const canConfirmPayment=computed(()=>hasPermission('PAYMENT_MANAGE'))

// Actions are keyed by (orderStatus, fulfillmentStatus). orderStatus only moves
// PENDING->CONFIRMED->COMPLETED/CANCELLED; fulfillment moves through the transition routes.
const actionsFor = o => {
  if (!o) return []
  const s = o.status, f = o.fulfillmentStatus
  const list = []
  if (s === 'PENDING') { list.push(['CONFIRM','Xác nhận đơn']); list.push(['CANCEL','Hủy đơn']) }
  else if (s === 'CONFIRMED') {
    if (f === 'NOT_STARTED' || f === 'PREPARING') list.push(['PREPARE','Chuẩn bị hàng (gán IMEI)'])
    if (f === 'PREPARING') {
      if (o.fulfillmentMethod === 'PICKUP') list.push(['READY_FOR_PICKUP','Sẵn sàng nhận tại quầy'])
      else list.push(['HANDOVER','Giao vận (xuất kho)'])
    }
    if (f === 'READY_FOR_PICKUP') list.push(['PICKUP_HANDOVER','Xác nhận đã nhận tại quầy'])
    if (f === 'IN_TRANSIT') { list.push(['CONFIRM_DELIVERY','Xác nhận giao thành công']); list.push(['DELIVERY_FAILED','Giao thất bại']) }
    list.push(['CANCEL','Hủy đơn'])
  }
  return list
}
const availableActions = computed(()=>actionsFor({...selected.value}))
const dataWarning = computed(()=>selected.value?.status==='CONFIRMED'
  && ['NOT_STARTED','PREPARING'].includes(selected.value?.fulfillmentStatus)
  && !['PICKUP','DELIVERY'].includes(selected.value?.fulfillmentMethod)
  ? 'Không xác định được hình thức nhận hàng. Đã ẩn thao tác bàn giao; cần kiểm tra dữ liệu đơn.' : '')

async function load(){ error.value='';try{orders.value=await orderApi.staffList()}catch(e){error.value=errorText(e)} }
async function openOrder(id){ error.value='';try{selected.value=await orderApi.staffDetail(id);if(String(route.query.order)!==String(id))await router.push({path:'/management/orders',query:{order:id}})}catch(e){error.value=errorText(e)} }
function closeOrder(){selected.value=null;router.push('/management/orders')}

// PREPARE requires assignments: exactly one AVAILABLE device per IPHONE line, none for accessories.
// We resolve the mapping from the warehouse device list at the moment of the action.
async function doPrepare(){
  if(!selected.value)return
  const lines=selected.value.lines||[]
  try{
    const phoneLines=prepareDeviceDemand(lines,selected.value.fulfillmentStatus)
    const devices=phoneLines.length?await orderApi.devices():[]
    const assignments=buildPrepareAssignments(lines,devices,selected.value.fulfillmentStatus)
    if(!confirm(assignments.length
      ?`Gán/giữ ${assignments.length} IMEI cho ${assignments.length} dòng điện thoại và chuyển đơn sang chuẩn bị?`
      :'Đơn chỉ có phụ kiện; tiếp tục chuẩn bị mà không gán IMEI?'))return
    busy.value=true;error.value='';notice.value=''
    await orderApi.transition(selected.value.id,'PREPARE',{assignments})
    notice.value='Đã gán IMEI và chuyển đơn sang chuẩn bị'
    await openOrder(selected.value.id);await load()
  }catch(e){error.value=errorText(e)}finally{busy.value=false}
}

async function move(action){
  if(!selected.value||busy.value)return
  if(action==='PREPARE')return doPrepare()
  let body=undefined
  if(action==='CANCEL'){
    const value=prompt('Nhập lý do hủy đơn (tối thiểu 5 ký tự):')
    if(value===null)return
    if(value.trim().length<5){error.value='Lý do hủy tối thiểu 5 ký tự';return}
    body=value.trim()
  }
  if(action==='DELIVERY_FAILED'){
    const value=prompt('Nhập lý do giao thất bại (tối thiểu 5 ký tự):')
    if(value===null)return
    if(value.trim().length<5){error.value='Lý do giao thất bại tối thiểu 5 ký tự';return}
    body=value.trim()
  }
  if(!confirm('Xác nhận hành động '+action+' cho đơn #'+(selected.value.code||selected.value.id)+'?'))return
  busy.value=true;error.value='';notice.value=''
  try{
    if(action==='CANCEL')await orderApi.cancelStaff(selected.value.id,body)
    else if(action==='CONFIRM')await orderApi.confirmStaff(selected.value.id)
    else if(action==='DELIVERY_FAILED')await orderApi.transition(selected.value.id,action,{reason:body})
    else await orderApi.transition(selected.value.id,action)
    notice.value='Đã cập nhật đơn #'+(selected.value.code||selected.value.id)
    await openOrder(selected.value.id);await load()
  }catch(e){error.value=errorText(e)}finally{busy.value=false}
}

async function confirmPaid(){
  if(!selected.value||!confirm('Bạn đã kiểm tra tiền thực nhận vào ngân hàng?'))return
  const evidence=prompt('Nhập mã tham chiếu giao dịch ngân hàng (tùy chọn):')||null
  busy.value=true
  try{await operationsApi.confirmPayment(selected.value.id,evidence);await openOrder(selected.value.id);await load();notice.value='Đã xác nhận thu tiền, đơn chuyển PAID'}catch(e){error.value=errorText(e)}finally{busy.value=false}
}
async function confirmCodReceived(){
  if(!selected.value||!confirm('Xác nhận chỉ sau khi đã thực nhận tiền COD tại điểm giao/nhận hàng.'))return
  const evidence=prompt('Mã biên nhận COD (tùy chọn):')||null
  busy.value=true;error.value=''
  try{await operationsApi.confirmCodPayment(selected.value.id,evidence);await openOrder(selected.value.id);await load();notice.value='Đã ghi nhận tiền COD thực nhận'}catch(e){error.value=errorText(e)}finally{busy.value=false}
}
onMounted(async()=>{await load();if(route.query.order)await openOrder(route.query.order)})
watch(()=>route.query.order,async id=>{if(id)await openOrder(id);else selected.value=null})
</script>
<template>
  <section class="section-heading"><span class="eyebrow">Nhân viên · Quản lý đơn hàng</span><h1>Đơn hàng</h1><p class="muted">Chỉ chuyển trạng thái theo quy trình và quyền của nhân viên.</p></section>
  <div v-if="!selected" class="panel"><ManagementTableToolbar v-model:search="keyword" v-model:filter-one="filter" v-model:filter-two="paymentStatus" v-model:filter-three="fulfillmentFilter" placeholder="Tìm mã đơn, tên, SĐT" filter-one-label="Trạng thái đơn" filter-two-label="Thanh toán" filter-three-label="Giao nhận" :filter-one-options="['PENDING','CONFIRMED','COMPLETED','CANCELLED']" :filter-two-options="['PAID','UNPAID']" :filter-three-options="['NOT_STARTED','PREPARING','READY_FOR_PICKUP','IN_TRANSIT','DELIVERY_FAILED','RETURN_RECEIVED','DELIVERED','COMPLETED']" @update:filter-one="load" @refresh="load" />
    <div class="overflow"><table><thead><tr><th>STT</th><th>Mã đơn</th><th>Khách hàng</th><th>Trạng thái đơn</th><th>Giao nhận</th><th>Thanh toán</th><th>Giá trị</th><th>Thao tác</th></tr></thead><tbody><tr v-for="(o,i) in pagedOrders" :key="o.id"><td>{{(page-1)*pageSize+i+1}}</td><td>#{{o.code||o.id}}</td><td><strong>{{o.contactName||'—'}}</strong><small>{{o.phone||''}}</small></td><td><StatusTag :value="o.status" /></td><td><StatusTag :value="o.fulfillment||o.fulfillmentStatus" /></td><td><StatusTag :value="o.paymentStatus" /></td><td>{{money(o.total)}}</td><td><button class="v7-action v7-action-view" @click="openOrder(o.id)">Xem / xử lý</button></td></tr></tbody></table></div><TablePagination v-model:page="page" v-model:page-size="pageSize" :total="filteredOrders.length" />
    <p v-if="!filteredOrders.length" class="notice">Không có đơn phù hợp.</p>
  </div>
  <p v-if="error" class="alert" role="alert">{{ error }}</p><p v-if="dataWarning" class="alert" role="alert">{{ dataWarning }}</p><p v-if="notice" class="success">{{ notice }}</p>
  <div v-if="selected" class="panel selected-order"><button @click="closeOrder">← Danh sách đơn hàng</button><div class="flex-head"><h2>Chi tiết #{{ selected.code||selected.id }} <span class="status">{{ selected.status }}</span></h2><div class="v7-action-set"><button type="button" class="v7-action v7-action-view" @click="printOrderDocument(selected)">In / Lưu PDF</button><button @click="closeOrder">Đóng</button></div></div>
    <p>{{ selected.contactName||'—' }} · {{ selected.phone||'—' }}</p>
    <div class="status-row"><span>Trạng thái đơn: <StatusTag :value="selected.status" /></span><span>Giao nhận: <StatusTag :value="selected.fulfillmentStatus" /></span><span>Thanh toán: <StatusTag :value="selected.paymentStatus" /> ({{ selected.paymentMethod }})</span></div>
    <p v-if="selected.address">{{ selected.address }}</p>
    <div v-for="x in selected.lines" :key="x.id||x.variantId" class="order-mini"><span>{{ x.productName }} · {{ x.sku }} × {{ x.quantity }} <small v-if="x.deviceUnitId">IMEI #{{ x.deviceUnitId }}</small></span><strong>{{ money(x.lineTotal) }}</strong></div>
    <h3>Tổng: {{ money(selected.total) }}</h3>
    <button class="v7-action v7-action-confirm" v-if="selected.paymentMethod==='BANK_TRANSFER' && selected.paymentStatus==='UNPAID' && selected.status==='PENDING' && selected.fulfillmentStatus==='NOT_STARTED' && canConfirmPayment" :disabled="busy" @click="confirmPaid">Xác nhận đã nhận chuyển khoản</button>
    <button class="v7-action v7-action-confirm" v-if="selected.paymentMethod==='COD' && selected.paymentStatus==='UNPAID' && canConfirmPayment && ((selected.fulfillmentMethod==='DELIVERY'&&selected.fulfillmentStatus==='IN_TRANSIT')||(selected.fulfillmentMethod==='PICKUP'&&selected.fulfillmentStatus==='READY_FOR_PICKUP'))" :disabled="busy" @click="confirmCodReceived">Xác nhận đã thu COD</button>
    <div class="action-group">
      <template v-if="canManage">
        <button v-for="([action,label]) in availableActions" :key="action" :class="['v7-action',action==='CANCEL'||action==='DELIVERY_FAILED'?'v7-action-danger':'v7-action-confirm']" :disabled="busy" @click="move(action)">{{ label }}</button>
      </template>
      <p v-else class="muted">Tài khoản không có quyền thao tác đơn (ORDER_MANAGE).</p>
    </div>
  </div>
</template>
