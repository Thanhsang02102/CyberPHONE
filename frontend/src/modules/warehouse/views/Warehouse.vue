<script setup>
/**
 * Task: S4-03 | Sang
 */
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const route = useRoute(), router = useRouter()
import { warehouseApi, errorText, operationsApi, hasPermission } from '../../../shared/services/api'
import { money } from '../../cart/stores/cart'
import ManagementTableToolbar from '../../../shared/components/ManagementTableToolbar.vue'
import StatusTag from '../../../shared/components/StatusTag.vue'
import TablePagination from '../../../shared/components/TablePagination.vue'
import { printWarehouseVoucher } from '../../../shared/utils/printDocuments.js'
const stock = ref([]), suppliers = ref([]), receipts = ref([]), reconcile = ref([])
const error = ref(''), success = ref(''), busy = ref(false), tab = ref('inventory'), showForm = ref(false),
    search = ref(''), firstFilter = ref(''), secondFilter = ref(''), sectionErrors = ref({
})
const listPage = ref(1), listSize = ref(10)
const supplier = reactive({
    name:'', phone:'', address:'', email:''
})
const receipt = reactive({
    supplierId:'', items:[{
        variantId:'', quantity:1, unitCost:0
    }
    ]
})
const selectedVariant = ref(''), registeredDevices = ref([]), allDevices = ref([]), showDeviceForm = ref(false), imei = ref(''), serialNumber = ref('')
// [S4-03] Xử lý thao tác openForm | Sang
function openForm(section){
    showForm.value = true;
    router.push({
        path:'/management/warehouse', query:{
            tab:section, action:'new'
        }
    })
}
// [S4-03] Xử lý thao tác closeForm | Sang
function closeForm(){
    showForm.value = false;
    router.push({
        path:'/management/warehouse', query:{
            tab:tab.value
        }
    })
}
// [S4-03] Xử lý thao tác loadAllDevices | Sang
async function loadAllDevices(){
    try{
        allDevices.value = await operationsApi.allDevices()
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S4-03] Xử lý thao tác loadDevices | Sang
async function loadDevices(){
    error.value = '';
    if (!selectedVariant.value)return;
    try{
        registeredDevices.value = await operationsApi.devices(Number(selectedVariant.value))
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S4-03] Xử lý thao tác registerDevice | Sang
async function registerDevice(){
    try{
        await operationsApi.registerDevice(Number(selectedVariant.value), {
            imei:imei.value, serialNumber:serialNumber.value
        });
        imei.value = '';
        serialNumber.value = '';
        await loadDevices();
        await loadAllDevices();
        showDeviceForm.value = false;
        success.value = 'Đã ghi nhận thiết bị (không tự cộng tồn)'
    }
    catch (e){
        error.value = errorText(e)
    }
}
const mismatches = computed(() => reconcile.value.filter(x => Number(x.reservationDelta)!==0))
const sectionStatus = computed(() => tab.value==='inventory'?['ACTIVE','HIDDEN','OUT_OF_STOCK']:
tab.value==='receipt'?['DRAFT','CONFIRMED','CANCELLED']:
tab.value==='devices'?['IN_STOCK','SOLD','ISSUED']:
tab.value==='audit'?['MATCH','MISMATCH']:
tab.value==='supplier'?['Có SĐT','Chưa có SĐT']:[])
const secondOptions = computed(() => tab.value==='inventory'?['CÒN HÀNG','HẾT HÀNG']:
tab.value==='receipt'?['Có nhà cung cấp','Chưa có nhà cung cấp']:
tab.value==='devices'?['Có IMEI','Chỉ Serial']:
tab.value==='audit'?['Còn hàng','Hết hàng']:
tab.value==='supplier'?['Có email','Chưa có email']:[])
// [S4-03] Xử lý thao tác searchRow | Sang
function searchRow(row){
    return Object.values(row).some(v => v!=null&&String(v).toLowerCase().includes(search.value.toLowerCase()))
}
// [S4-03] Xử lý thao tác filterRow | Sang
function filterRow(row){
    if (!searchRow(row))return false
    if (firstFilter.value){
        if (tab.value==='inventory'&&firstFilter.value==='OUT_OF_STOCK'&&Number(row.availableQuantity)>0)return false
        else if (tab.value==='inventory'&&firstFilter.value!=='OUT_OF_STOCK'&&row.status!==firstFilter.value)return false
        else if (tab.value==='audit'&&firstFilter.value==='MATCH'&&Number(row.reservationDelta)!==0)return false
        else if (tab.value==='audit'&&firstFilter.value==='MISMATCH'&&Number(row.reservationDelta)===0)return false
        else if (tab.value==='supplier'&&firstFilter.value==='Có SĐT'&&!row.phone)return false
        else if (tab.value==='supplier'&&firstFilter.value==='Chưa có SĐT'&&row.phone)return false
        else if (!['inventory','audit','supplier'].includes(tab.value)&&row.status!==firstFilter.value)return false
    }
    if (secondFilter.value){
        if (tab.value==='inventory'&&secondFilter.value==='CÒN HÀNG'&&Number(row.availableQuantity)<=0)return false
        if (tab.value==='inventory'&&secondFilter.value==='HẾT HÀNG'&&Number(row.availableQuantity)>0)return false
        if (tab.value==='receipt'&&secondFilter.value==='Có nhà cung cấp'&&(!row.supplierName||row.supplierName==='?'))return false
        if (tab.value==='receipt'&&secondFilter.value==='Chưa có nhà cung cấp'&&row.supplierName&&row.supplierName!=='?')return false
        if (tab.value==='supplier'&&secondFilter.value==='Có email'&&!row.email)return false
        if (tab.value==='supplier'&&secondFilter.value==='Chưa có email'&&row.email)return false
        if (tab.value==='devices'&&secondFilter.value==='Có IMEI'&&!row.imei)return false
        if (tab.value==='devices'&&secondFilter.value==='Chỉ Serial'&&row.imei)return false
        if (tab.value==='audit'&&secondFilter.value==='Còn hàng'&&Number(row.stockQuantity)<=0)return false
        if (tab.value==='audit'&&secondFilter.value==='Hết hàng'&&Number(row.stockQuantity)>0)return false
    }
    return true
}
// [S4-03] Bộ lọc/tìm kiếm, sắp xếp kết quả | Sang
const shownStock = computed(() => stock.value.filter(filterRow))
// [S4-03] Bộ lọc/tìm kiếm, sắp xếp kết quả | Sang
const shownSuppliers = computed(() => suppliers.value.filter(filterRow))
// [S4-03] Bộ lọc/tìm kiếm, sắp xếp kết quả | Sang
const shownReceipts = computed(() => receipts.value.filter(filterRow))
// [S4-03] Bộ lọc/tìm kiếm, sắp xếp kết quả | Sang
const shownDevices = computed(() => allDevices.value.filter(filterRow))
// [S4-03] Bộ lọc/tìm kiếm, sắp xếp kết quả | Sang
const shownAudit = computed(() => reconcile.value.filter(filterRow))
const paginate = items => items.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value)
watch([search, firstFilter, secondFilter, listSize], () => listPage.value = 1)
// [S4-03] Tải danh sách và dữ liệu giao diện | Sang
async function load(){
    error.value = '';
    sectionErrors.value = {
    }
    // A single failed endpoint must NOT blank the other warehouse pages.
    const tasks = [['inventory', warehouseApi.stock], ['supplier', warehouseApi.suppliers],
    ['receipt', warehouseApi.receipts], ['audit', warehouseApi.reconciliation]]
    const outcomes = await Promise.allSettled(tasks.map(([, fn]) => fn()))
    const targets = {
        inventory:stock, supplier:suppliers, receipt:receipts, audit:reconcile
    }
    outcomes.forEach((result, i) => {
        const name = tasks[i][0]
        if (result.status==='fulfilled')targets[name].value = result.value
        else{
            targets[name].value = [];sectionErrors.value[name] = errorText(result.reason)
        }
    })
}
// [S4-03] Nút Tìm kiếm/Lọc lại danh sách | Sang
async function run(fn, message){
    if (busy.value)return;
    error.value = '';
    success.value = '';
    busy.value = true;
    try{
        await fn();
        success.value = message;
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        busy.value = false
    }
}
// [S4-03] Xử lý thao tác submitReceipt | Sang
function submitReceipt(){
    run(async() => {
        await warehouseApi.createReceipt({
            supplierId:Number(receipt.supplierId), items:receipt.items.map(x => ({
                variantId:Number(x.variantId), quantity:Number(x.quantity), unitCost:Number(x.unitCost)
            }
            ))
        });receipt.items = [{
            variantId:'', quantity:1, unitCost:0
        }
        ]
    }
    ,'Đã tạo phiếu nhập DRAFT. Cần xác nhận để cộng tồn.')
}
// [S4-03] Nút Thêm/Lưu nhà cung cấp | Sang
function addSupplier(){
    run(async() => {
        await warehouseApi.addSupplier(supplier);supplier.name = '';supplier.phone = '';supplier.address = '';supplier.email = ''
    }
    ,'Đã thêm nhà cung cấp')
}
// [S4-03] Nút In/PDF chứng từ kho | Sang
async function printVoucher(id){
    error.value = ''
    // Mở tab đồng bộ với cú click để tránh trình duyệt chặn popup sau lời gọi API bất đồng bộ.
    const printWindow = window.open('','_blank')
    if (!printWindow){
        error.value = 'Trình duyệt chặn cửa sổ in. Hãy bật pop-up cho localhost.';
        return
    }
    printWindow.document.write('<p style="font:16px sans-serif;padding:24px">Đang chuẩn bị chứng từ…</p>')
    try{
        const data = await warehouseApi.receiptDetail(id)
        printWarehouseVoucher(data, 'NHẬP KHO', printWindow)
    }
    catch (e){
        printWindow.close();
        error.value = errorText(e)
    }
}
// [S4-03] Nút Xác nhận nhập kho | Sang
function confirmReceipt(id){
    if (confirm('Xác nhận nhập kho #'+id+'?'))run(() => warehouseApi.confirmReceipt(id),'Phiếu nhập đã được xác nhận')
}
// [S4-03] Chuyển tab chức năng kho | Sang
function pickTab(value){
    listPage.value = 1;
    search.value = '';
    firstFilter.value = '';
    secondFilter.value = '';
    const valid = ['inventory','audit', ...(hasPermission('WAREHOUSE_CREATE')?['receipt','supplier']:[]),
        ...(hasPermission('DEVICE_MANAGE')?['devices']:[])]
    tab.value = valid.includes(value)?value:'inventory'
}
watch(() => route.query.tab, pickTab)
watch(() => route.query.action, v => {
    showForm.value = v==='new'
})
onMounted(() => {
    pickTab(route.query.tab);showForm.value = route.query.action==='new';load();if (hasPermission('DEVICE_MANAGE'))loadAllDevices()
})
</script>
<template>
<section class="section-heading"><span class="eyebrow">Warehouse · Quản lý kho</span>
    <h1>Kho theo SKU</h1>
    <p class="muted">Nhập kho tăng tồn vật lý; tồn khả dụng bằng tồn vật lý trừ lượng đang giữ cho đơn.</p>
</section>
<div class="tabs"><!-- [S4-03] Các nút chuyển tab Tồn kho/Nhập/Nhà cung cấp/IMEI | Sang --><button
        v-for="[key,label] in [['inventory','Tồn kho'],...(hasPermission('WAREHOUSE_CREATE')?[['receipt','Nhập kho'],['supplier','Nhà cung cấp']]:[]),['audit','Đối chiếu'], ...(hasPermission('DEVICE_MANAGE')?[['devices','IMEI / Serial']]:[])]"
        :key="key"
        :class="{active:tab===key}"
        @click="tab=key;showForm=false;router.push({path:'/management/warehouse',query:{tab:key}})"
    >{{ label }}</button>
</div>
<p v-if="error || sectionErrors[tab]" class="alert" role="alert">{{ error || sectionErrors[tab] }}</p>
<!-- [S2-12] Ô tìm kiếm Tìm theo mã, SKU, tên, chứng từ...; bộ lọc Trạng thái, Lọc bổ sung | Trí --><ManagementTableToolbar
    v-if="!showForm"
    v-model:search="search"
    v-model:filter-one="firstFilter"
    v-model:filter-two="secondFilter"
    placeholder="Tìm theo mã, SKU, tên, chứng từ..."
    filter-one-label="Trạng thái"
    filter-two-label="Lọc bổ sung"
    :filter-one-options="sectionStatus"
    :filter-two-options="secondOptions"
    :create-label="['receipt','supplier','devices'].includes(tab) && (tab==='devices'?hasPermission('DEVICE_MANAGE'):hasPermission('WAREHOUSE_CREATE')) ? ('Thêm '+({receipt:'phiếu nhập',supplier:'nhà cung cấp',devices:'IMEI / Serial'}[tab])):''"
    @create="tab==='devices'?(showDeviceForm=true):openForm(tab)"
    @refresh="load"
/>
<p v-if="success" class="success">{{ success }}</p>
<div v-if="tab==='inventory'" class="panel overflow">
    <div class="flex-head">
        <h2>Tồn theo biến thể</h2>
    </div>
    <table>
        <thead>
            <tr>
                <th>STT</th>
                <th>SKU / Sản phẩm</th>
                <th>Tồn vật lý</th>
                <th>Đang giữ cho đơn</th>
                <th>Còn khả dụng</th>
            </tr>
        </thead>
        <tbody>
            <tr v-for="(v,i) in paginate(shownStock)" :key="v.id">
                <td>{{(listPage-1)*listSize+i+1}}</td>
                <td><strong>{{ v.sku }}</strong><small class="muted"> · {{ v.productName }}</small>
                </td>
                <td>{{ v.stockQuantity }}</td>
                <td>{{ v.reservedQuantity }}</td>
                <td><strong>{{ v.availableQuantity }}</strong>
                </td>
            </tr>
        </tbody>
    </table>
    <!-- [S4-03] Nút Trước/Sau; chọn số hàng/trang | Sang --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownStock.length" />
</div>
<div v-if="tab==='receipt' && !showForm" class="panel">
    <div class="v4-toolbar">
        <h2>Danh sách phiếu nhập</h2>
    </div>
    <div class="overflow">
        <table>
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Phiếu nhập</th>
                    <th>Nhà cung cấp</th>
                    <th>Ngày lập</th>
                    <th>Giá trị</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(r,i) in paginate(shownReceipts)" :key="r.id">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td>#{{r.id}}</td>
                    <td>{{r.supplierName}}</td>
                    <td>{{r.createdAt}}</td>
                    <td>{{money(r.total)}}</td>
                    <td><StatusTag :value="r.status" />
                    </td>
                    <td>
                        <div class="v7-action-set"><!-- [S2-12] Nút Xác nhận nhập kho | Trí --><button
                                v-if="r.status==='DRAFT' && hasPermission('WAREHOUSE_CONFIRM')"
                                class="v7-action v7-action-confirm"
                                :disabled="busy"
                                @click="confirmReceipt(r.id)"
                            >Xác nhận nhập</button><!-- [S4-03] Nút In/PDF chứng từ kho | Sang --><button type="button" class="v7-action v7-action-view" @click="printVoucher(r.id)">In / PDF</button>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S4-03] Nút Trước/Sau; chọn số hàng/trang | Sang --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownReceipts.length" />
    </div>
</div>
<div v-if="tab==='receipt' && showForm" class="panel v4-editor">
    <form class="admin-form" @submit.prevent="submitReceipt">
        <div class="v4-toolbar">
            <h2>Thêm phiếu nhập</h2>
            <!-- [S4-03] Nút Trở về danh sách | Sang --><button type="button" @click="closeForm">← Danh sách</button>
        </div>
        <label>Nhà cung cấp
            <!-- [S4-03] Bộ lọc Nhà cung cấp | Sang --><select v-model="receipt.supplierId" required>
                <option disabled value="">Chọn nhà cung cấp</option>
                <option v-for="s in suppliers" :key="s.id" :value="s.id">{{ s.name }}</option>
            </select>
        </label>
        <div v-for="(line,i) in receipt.items" :key="i" class="stock-form-line">
            <label>SKU
                <!-- [S4-03] Bộ lọc SKU | Sang --><select v-model="line.variantId" required>
                    <option disabled value="">Chọn SKU</option>
                    <option v-for="v in stock" :key="v.id" :value="v.id">{{ v.sku }}</option>
                </select>
            </label>
            <label>Số lượng<!-- [S4-03] Ô Số lượng | Sang --><input v-model.number="line.quantity" type="number" min="1" required />
            </label>
            <label>Giá vốn (VND)<!-- [S4-03] Ô Giá vốn (VND) | Sang --><input v-model.number="line.unitCost" type="number" min="0" step="1" required />
            </label>
            <!-- [S4-03] Nút Xóa dòng SKU trong phiếu nhập | Sang --><button type="button" @click="receipt.items.splice(i,1)" :disabled="receipt.items.length===1">Xóa</button>
        </div>
        <!-- [S4-03] Nút Thêm SKU vào phiếu nhập | Sang --><button type="button" @click="receipt.items.push({variantId:'',quantity:1,unitCost:0})">+ Thêm SKU</button><button class="primary" :disabled="busy">Lưu phiếu nhập DRAFT</button>
    </form>
</div>
<div v-if="tab==='supplier' && !showForm" class="panel">
    <div class="v4-toolbar">
        <h2>Nhà cung cấp</h2>
    </div>
    <div class="overflow">
        <table>
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Mã</th>
                    <th>Nhà cung cấp</th>
                    <th>Điện thoại</th>
                    <th>Email</th>
                    <th>Địa chỉ</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(item,i) in paginate(shownSuppliers)" :key="item.id">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td>#{{item.id}}</td>
                    <td><strong>{{item.name}}</strong>
                    </td>
                    <td>{{item.phone}}</td>
                    <td>{{item.email}}</td>
                    <td>{{item.address}}</td>
                </tr>
            </tbody>
        </table>
        <!-- [S4-03] Nút Trước/Sau; chọn số hàng/trang | Sang --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownSuppliers.length" />
    </div>
</div>
<div v-if="tab==='supplier' && showForm" class="panel v4-editor">
    <form class="admin-form" @submit.prevent="addSupplier">
        <div class="v4-toolbar">
            <h2>Thêm nhà cung cấp</h2>
            <!-- [S4-03] Nút Trở về danh sách | Sang --><button type="button" @click="closeForm">← Danh sách</button>
        </div>
        <label>Tên<!-- [S4-03] Ô Tên | Sang --><input v-model.trim="supplier.name" required maxlength="200" />
        </label>
        <label>Điện thoại<!-- [S4-03] Ô Điện thoại | Sang --><input v-model.trim="supplier.phone" maxlength="20" />
        </label>
        <label>Địa chỉ<!-- [S4-03] Ô Địa chỉ | Sang --><input v-model.trim="supplier.address" maxlength="500" />
        </label>
        <label>Email<!-- [S4-03] Ô Email | Sang --><input v-model.trim="supplier.email" type="email" maxlength="254" />
        </label>
        <button class="primary" :disabled="busy">Thêm nhà cung cấp</button>
    </form>
</div>
<div v-if="tab==='devices'" class="panel overflow">
    <div class="v4-toolbar">
        <h2>Danh sách IMEI / Serial (tối đa 500 mới nhất)</h2>
    </div>
    <p class="muted">Thiết bị chỉ được tạo sau khi nhập kho; đăng ký IMEI không cộng tồn kho.</p>
    <table class="v4-table">
        <thead>
            <tr>
                <th>STT</th>
                <th>ID</th>
                <th>SKU ID</th>
                <th>IMEI</th>
                <th>Serial</th>
                <th>Trạng thái</th>
            </tr>
        </thead>
        <tbody>
            <tr v-for="(d,i) in paginate(shownDevices)" :key="d.id">
                <td>{{(listPage-1)*listSize+i+1}}</td>
                <td>#{{d.id}}</td>
                <td>{{d.variantId}}</td>
                <td>{{d.imei||'—'}}</td>
                <td>{{d.serialNumber||'—'}}</td>
                <td><StatusTag :value="d.status" />
                </td>
            </tr>
        </tbody>
    </table>
    <!-- [S4-03] Nút Trước/Sau; chọn số hàng/trang | Sang --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownDevices.length" />
    <form v-if="showDeviceForm" class="admin-form" @submit.prevent="registerDevice">
        <label>SKU
            <!-- [S4-03] Bộ lọc SKU | Sang --><select v-model="selectedVariant" required>
                <option value="">Chọn SKU</option>
                <option v-for="v in stock" :key="v.id" :value="v.id">{{v.sku}} (tồn {{v.stockQuantity}})</option>
            </select>
        </label>
        <label>IMEI<!-- [S4-03] Ô IMEI | Sang --><input v-model.trim="imei" placeholder="14–16 chữ số" />
        </label>
        <label>Serial Number<!-- [S4-03] Ô Serial Number | Sang --><input v-model.trim="serialNumber" />
        </label>
        <button class="primary">Lưu thiết bị</button>
    </form>
</div>
<div v-if="tab==='audit'" class="panel overflow">
    <h2>Đối chiếu số giữ chỗ</h2>
    <p v-if="!sectionErrors.audit" :class="mismatches.length?'alert':'success'">{{ mismatches.length ? mismatches.length+' SKU có chênh lệch, cần kiểm tra' : 'Không phát hiện chênh lệch reservation trong dữ liệu trả về' }}</p>
    <table>
        <thead>
            <tr>
                <th>STT</th>
                <th>SKU</th>
                <th>Tồn</th>
                <th>Đã giữ</th>
                <th>Đơn còn mở</th>
                <th>Chênh</th>
            </tr>
        </thead>
        <tbody>
            <tr v-for="(v,i) in paginate(shownAudit)" :key="v.id">
                <td>{{(listPage-1)*listSize+i+1}}</td>
                <td>{{ v.sku }}</td>
                <td>{{ v.stockQuantity }}</td>
                <td>{{ v.reservedQuantity }}</td>
                <td>{{ v.expectedReserved }}</td>
                <td>{{ v.reservationDelta }}</td>
            </tr>
        </tbody>
    </table>
    <!-- [S4-03] Nút Trước/Sau; chọn số hàng/trang | Sang --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownAudit.length" />
</div>
</template>
