<script setup>
/**
 * Task: S5-11 | Tuấn
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { operationsApi, errorText, hasPermission, syncPermissions } from '../../../shared/services/api'
import ManagementTableToolbar from '../../../shared/components/ManagementTableToolbar.vue'
import StatusTag from '../../../shared/components/StatusTag.vue'
import TablePagination from '../../../shared/components/TablePagination.vue'
const route = useRoute(), router = useRouter()
const listPage = ref(1), listSize = ref(10)
const definitions = [
['users','Tài khoản','USER_MANAGE'],
['discounts','Mã giảm giá','DISCOUNT_MANAGE'], ['reviews','Đánh giá','REVIEW_MODERATE'],
['favorites','Yêu thích','FAVORITE_STATS'], ['chat','Chat hỗ trợ','CHAT_SUPPORT'],
['images','Ảnh sản phẩm','IMAGE_MANAGE']
]
const tabs = computed(() => definitions.filter(x => hasPermission(x[2])))
const tab = ref(''), error = ref(''), notice = ref(''), busy = ref(false)
const roles = ref([]), perms = ref([]), role = ref(''), grants = ref([])
const users = ref([]), search = ref(''), userRole = ref(''), statusFilter = ref(''), roleFilter = ref(''), roleByUser = ref({
}), discountSearch = ref(''), discountScope = ref(''), discountState = ref(''), reviewSearch = ref(''), reviewStatus = ref(''), reviewRating = ref('')
const discounts = ref([]), discount = ref({
    code:'', name:'', scope:'ORDER', variantIds:[], discountType:'PERCENT', value:10, maxAmount:null,
        startDate:'2026-11-11T00:00:00', endDate:'2026-12-31T23:59:59'
})
const editingDiscount = ref(null), showDiscountForm = ref(false), productOptions = ref([])
// [S2-14] Bộ lọc/tìm kiếm, sắp xếp kết quả | Trí
const filteredUsers = computed(() => users.value.filter(u => `${u.username} ${u.email} ${u.fullName||''}`.toLowerCase().includes(search.value.toLowerCase())&&
    (!statusFilter.value||(statusFilter.value==='ACTIVE'?u.active:!u.active))&&(!roleFilter.value||String(u.roles||
    '').split(',').map(x => x.trim()).includes(roleFilter.value))))
// [S3-09] Bộ lọc/tìm kiếm, sắp xếp kết quả | Gia Anh
const filteredDiscounts = computed(() => discounts.value.filter(d => `${d.code} ${d.name}`.toLowerCase().includes(discountSearch.value.toLowerCase())&&
    (!discountScope.value||d.scope===discountScope.value)&&(!discountState.value||
    (discountState.value==='ACTIVE'?new Date(d.endDate)>new Date():new Date(d.endDate)<=new Date()))))
// [S5-07] Bộ lọc/tìm kiếm, sắp xếp kết quả | Tuấn
const filteredReviews = computed(() => reviews.value.filter(d => `${d.productName} ${d.author} ${d.comment}`.toLowerCase().includes(reviewSearch.value.toLowerCase())&&(!reviewStatus.value||d.status===reviewStatus.value)&&(!reviewRating.value||Number(d.rating)===Number(reviewRating.value))))
const reviews = ref([]), stats = ref([]), chats = ref([]), chatId = ref(null), messages = ref([]), reply = ref('')
const imageVariant = ref(''), images = ref([]), imageUrl = ref(''), productId = ref(''), showImageForm = ref(false)
// V7 shared client-side search/filter state for every management list.
const favoriteSearch = ref(''), favoriteLevel = ref(''), favoriteSort = ref('DESC')
const chatSearch = ref(''), chatState = ref(''), chatSort = ref('DESC')
const imageSearch = ref(''), imagePriority = ref(''), imageSort = ref('ASC')
// [S5-08] Bộ lọc/tìm kiếm, sắp xếp kết quả | Tuấn
const shownFavorites = computed(() => stats.value.filter(s => {
    const name = String(s.name||'').toLowerCase()
    const count = Number(s.favorites)||0
    return name.includes(favoriteSearch.value.toLowerCase())&&(!favoriteLevel.value||(favoriteLevel.value==='POPULAR'?count>=5:count<5))
}).sort((a, b) => favoriteSort.value==='DESC'?Number(b.favorites)-Number(a.favorites):Number(a.favorites)-Number(b.favorites)))
// [S5-09] Bộ lọc/tìm kiếm, sắp xếp kết quả | Tuấn
const shownChats = computed(() => chats.value.filter(c => `${c.id} ${c.customer||''}`.toLowerCase().includes(chatSearch.value.toLowerCase())&&
    (!chatState.value||c.status===chatState.value)).sort((a, b) => chatSort.value==='DESC'?b.id-a.id:a.id-b.id))
// [S2-15] Bộ lọc/tìm kiếm, sắp xếp kết quả | Gia Anh
const shownImages = computed(() => images.value.filter(i => `${i.id} ${i.variantId} ${i.sku||''} ${i.imageUrl||''}`.toLowerCase().includes(imageSearch.value.toLowerCase())&&(!imagePriority.value||(imagePriority.value==='PRIMARY'?i.isPrimary:!i.isPrimary))).sort((a, b) => imageSort.value==='ASC'?(a.sortOrder??0)-(b.sortOrder??0):(b.sortOrder??0)-(a.sortOrder??0)))
// [S5-11] Đổi bộ lọc, đặt lại phân trang | Tuấn
function onFiltersChanged(){
    listPage.value = 1
}
watch([search, statusFilter, roleFilter, discountSearch, discountScope, discountState, reviewSearch, reviewStatus,
    reviewRating, favoriteSearch, favoriteLevel, favoriteSort, chatSearch, chatState, chatSort, imageSearch,
    imagePriority, imageSort, listSize], onFiltersChanged)
// [S2-14] Dữ liệu phân trang của bảng | Trí
const pageUsers = computed(() => filteredUsers.value.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value))
// [S3-09] Dữ liệu phân trang của bảng | Gia Anh
const pageDiscounts = computed(() => filteredDiscounts.value.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value))
// [S5-07] Dữ liệu phân trang của bảng | Tuấn
const pageReviews = computed(() => filteredReviews.value.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value))
// [S5-08] Dữ liệu phân trang của bảng | Tuấn
const pageFavorites = computed(() => shownFavorites.value.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value))
// [S5-09] Dữ liệu phân trang của bảng | Tuấn
const pageChats = computed(() => shownChats.value.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value))
// [S2-15] Dữ liệu phân trang của bảng | Gia Anh
const pageImages = computed(() => shownImages.value.slice((listPage.value-1)*listSize.value, listPage.value*listSize.value))
// [S5-11] Tải danh sách và dữ liệu giao diện | Tuấn
async function load(){
    error.value = '';
    notice.value = ''
    try {
        switch (tab.value){
            case 'permissions':{
                const m = await operationsApi.matrix();
                roles.value = m.roles;
                perms.value = m.permissions;
                if (!role.value)role.value = m.roles[0]?.id||'';
                await loadGrants();
                break
            }
            case 'users':roles.value = await operationsApi.roles();
            users.value = await operationsApi.users();
            break
            case 'discounts':discounts.value = await operationsApi.discounts();
            break
            case 'reviews':reviews.value = await operationsApi.reviews();
            break
            case 'favorites':stats.value = await operationsApi.favoriteStats();
            break
            case 'chat':chats.value = await operationsApi.chats();
            break
            case 'images':images.value = await operationsApi.allImages();
            break
        }
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S2-12] Dropdown chọn vai trò trong ma trận | Trí
async function loadGrants(){
    if (role.value)grants.value = await operationsApi.grants(role.value)
}
// [S2-12] Bật/Tắt quyền trong ma trận | Trí
async function changeGrant(p, val){
    busy.value = true;
    error.value = '';
    try{
        await operationsApi.grant(role.value, p.id, val);
        notice.value = 'Đã lưu quyền';
        await loadGrants();
        await syncPermissions()
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        busy.value = false
    }
}
// [S2-14] Nút Khóa/Mở khóa tài khoản | Trí
async function toggleUser(u){
    if (!confirm((u.active?'Khóa':'Mở khóa')+' tài khoản '+u.username+'?'))return;
    try{
        await operationsApi.active(u.id, !u.active);
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S2-14] Nút Gán/Thu hồi vai trò | Trí
async function addRole(u, grant){
    const id = Number(roleByUser.value[u.id]);
    const item = roles.value.find(r => r.id===id)
    if (!item){
        error.value = 'Hãy chọn vai trò ngay tại dòng tài khoản này.';
        return
    }
    const has = String(u.roles||'').split(',').map(x => x.trim()).includes(item.name)
    if (grant&&has){
        error.value = 'Tài khoản đã có vai trò này';
        return
    }
    if (!grant&&!has){
        error.value = 'Tài khoản hiện không có vai trò này';
        return
    }
    if (!confirm(`${grant?'GÁN':'THU HỒI'} quyền ${item.name} ${grant?'cho':'khỏi'} tài khoản ${u.username}?`))return
    try{
        await operationsApi.grantUserRole(u.id, id, grant);
        await load();
        notice.value = 'Đã cập nhật vai trò '+u.username
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S3-09] Nút Thêm/Sửa mã giảm giá | Gia Anh
function openDiscountForm(d = null){
    editingDiscount.value = d?.id||null
    if (d)discount.value = {
        ...discount.value, code:d.code, name:d.name, scope:d.scope||'ORDER', variantIds:d.variantIds||[],
            discountType:d.discountType, value:d.value, maxAmount:d.maxAmount, startDate:String(d.startDate).replace(' ',
            'T').slice(0, 19), endDate:String(d.endDate).replace(' ','T').slice(0, 19)
    }
    else discount.value = {
        code:'', name:'', scope:'ORDER', variantIds:[], discountType:'PERCENT', value:10, maxAmount:null,
            startDate:'2026-11-11T00:00:00', endDate:'2027-12-31T23:59:59'
    }
    showDiscountForm.value = true;
    operationsApi.discountVariantOptions().then(v => {
        productOptions.value = v
    }).catch (e => {
        error.value = errorText(e)
    })
    router.push({
        path:'/management/features', query:{
            tab:'discounts', action:d?'edit':'new'
        }
    })
}
// [S3-09] Nút Trở về danh sách mã giảm giá | Gia Anh
function closeDiscountForm(){
    showDiscountForm.value = false;
    editingDiscount.value = null;
    router.push({
        path:'/management/features', query:{
            tab:'discounts'
        }
    })
}
// [S3-09] Nút Lưu/Thêm mã giảm giá | Gia Anh
async function createDiscount(){
    busy.value = true;
    try{
        if (editingDiscount.value){
            await operationsApi.editDiscount(editingDiscount.value, discount.value);
            editingDiscount.value = null
        }
        else await operationsApi.addDiscount(discount.value);
        await load();
        closeDiscountForm();
        notice.value = 'Đã lưu mã giảm giá'
    }
    catch (e){
        error.value = errorText(e)
    }
    finally{
        busy.value = false
    }
}
// [S3-09] Nút Sửa mã giảm giá | Gia Anh
function selectDiscount(d){
    openDiscountForm(d)
}
// [S3-09] Nút Ngừng mã giảm giá | Gia Anh
async function stopDiscount(id){
    if (!confirm('Ngừng mã giảm giá này?'))return;
    try{
        await operationsApi.stopDiscount(id);
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S5-07] Nút Duyệt/Ẩn đánh giá | Tuấn
async function moderate(id, status){
    try{
        await operationsApi.moderate(id, status);
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S5-09] Nút Mở cuộc trò chuyện | Tuấn
async function openChat(id){
    chatId.value = id;
    await refreshMessages()
}
// [S5-11] Tải lịch sử tin nhắn | Tuấn
async function refreshMessages(){
    try{
        messages.value = await operationsApi.messages(chatId.value)
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S5-09] Nút Gửi tin nhắn | Tuấn
async function send(){
    if (!reply.value.trim())return;
    try{
        await operationsApi.reply(chatId.value, reply.value);
        reply.value = '';
        await refreshMessages()
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S5-09] Nút Đóng hội thoại | Tuấn
async function closeChat(){
    try{
        await operationsApi.close(chatId.value);
        chatId.value = null;
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S2-15] Nút Thêm ảnh SKU | Gia Anh
async function addImage(){
    try{
        await operationsApi.addImage(Number(imageVariant.value), {
            url:imageUrl.value, primary:!images.value.length, sortOrder:images.value.length
        });
        imageUrl.value = '';
        showImageForm.value = false;
        await load();
        notice.value = 'Đã thêm ảnh'
    }
    catch (e){
        error.value = errorText(e)
    }
}
// [S2-15] Nút Xóa ảnh SKU | Gia Anh
async function removeImage(id){
    if (!confirm('Xóa ảnh này?'))return;
    try{
        await operationsApi.deleteImage(id);
        await load()
    }
    catch (e){
        error.value = errorText(e)
    }
}
onMounted(async() => {
    tab.value = tabs.value.some(x => x[0]===route.query.tab)?route.query.tab:tabs.value[0]?.[0]||
        '';showDiscountForm.value = route.query.action==='new';if (tab.value)await load()
})
watch(() => route.query.tab, async v => {
    listPage.value = 1;if (tabs.value.some(x => x[0]===v)){
        tab.value = v;showDiscountForm.value = route.query.action==='new';await load()
    }
})
</script>
<template>
<section class="section-heading"><span class="eyebrow">CyberPhone · Admin</span>
    <h1>Quản lý nghiệp vụ</h1>
    <p class="muted">Các tab hiển thị theo quyền thực tế. Backend kiểm tra lại mọi thao tác.</p>
</section>
<div class="admin-tabs"><!-- [S5-11] Nút Tải lại danh sách | Tuấn --><button v-for="t in tabs" :key="t[0]" :class="{active:tab===t[0]}" @click="tab=t[0];load()">{{ t[1] }}</button>
</div>
<p v-if="error" class="alert">{{ error }}</p>
<p v-if="notice" class="success">{{ notice }}</p>
<div v-if="!tab" class="panel">Tài khoản chưa được cấp quyền quản lý chức năng nào.</div>
<div v-if="tab==='permissions'" class="panel">
    <h2>Ma trận phân quyền theo vai trò</h2>
    <label>Vai trò
        <!-- [S2-12] Bộ lọc Vai trò | Trí --><select v-model="role" @change="loadGrants">
            <option v-for="r in roles" :key="r.id" :value="r.id">{{ r.name }}</option>
        </select>
    </label>
    <div class="admin-list">
        <label v-for="g in grants" :key="g.id" class="admin-row"><span>{{ g.code }}<small class="muted">{{ perms.find(p=>p.id===g.id)?.name }}</small></span><!-- [S2-12] Ô bật/tắt quyền trong ma trận phân quyền | Trí --><input type="checkbox" :checked="g.granted" :disabled="busy" @change="changeGrant(g,$event.target.checked)" />
        </label>
    </div>
</div>
<div v-if="tab==='users'" class="panel">
    <h2>Tài khoản</h2>
    <!-- [S2-14] Ô tìm kiếm Tìm tên, username, email; bộ lọc Trạng thái tài khoản, Vai trò | Trí --><ManagementTableToolbar
        v-model:search="search"
        v-model:filter-one="statusFilter"
        v-model:filter-two="roleFilter"
        placeholder="Tìm tên, username, email"
        filter-one-label="Trạng thái tài khoản"
        filter-two-label="Vai trò"
        :filter-one-options="[{value:'ACTIVE',label:'Đang hoạt động'},{value:'LOCKED',label:'Đã khóa'}]"
        :filter-two-options="roles.map(r=>({value:r.name,label:r.name}))"
        @refresh="load"
    />
    <p class="notice">Mỗi tài khoản có một ô chọn vai trò riêng. Chọn vai trò rồi mới Gán hoặc Thu hồi. Khóa tài khoản không xóa lịch sử đơn hàng.</p>
    <div class="overflow">
        <table>
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Tài khoản</th>
                    <th>Vai trò hiện tại</th>
                    <th>Trạng thái</th>
                    <th>Vai trò cần chỉnh</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(u,i) in pageUsers" :key="u.id">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td><strong>{{u.username}}</strong><small>{{u.fullName}} · {{u.email}}</small>
                    </td>
                    <td><span class="v5-tag">{{u.roles||'Chưa có'}}</span>
                    </td>
                    <td><span :class="['v5-tag',u.active?'v5-tag-ok':'v5-tag-bad']">{{u.active?'Hoạt động':'Bị khóa'}}</span>
                    </td>
                    <td>
                        <!-- [S2-14] Bộ lọc/chọn id] | Trí --><select v-model="roleByUser[u.id]">
                            <option value="">Chọn vai trò</option>
                            <option v-for="r in roles" :key="r.id" :value="r.id">{{r.name}}</option>
                        </select>
                    </td>
                    <td>
                        <div class="v7-action-set"><!-- [S2-14] Nút Khóa/Mở khóa tài khoản | Trí --><button :class="['v7-action',u.active?'v7-action-danger':'v7-action-show']" @click="toggleUser(u)">{{u.active?'Khóa':'Mở khóa'}}</button><!-- [S2-14] Nút Gán/Thu hồi vai trò | Trí --><button class="v7-action v7-action-show" :disabled="!roleByUser[u.id]" @click="addRole(u,true)">Gán</button><!-- [S2-14] Nút Gán/Thu hồi vai trò | Trí --><button class="v7-action v7-action-danger" :disabled="!roleByUser[u.id]" @click="addRole(u,false)">Thu hồi</button>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S2-14] Nút Trước/Sau; chọn số hàng/trang | Trí --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="filteredUsers.length" />
    </div>
    <p v-if="!filteredUsers.length" class="muted">Không tìm thấy tài khoản.</p>
</div>
<div v-if="tab==='discounts' && !showDiscountForm" class="panel">
    <h2>Danh sách mã giảm giá</h2>
    <!-- [S3-09] Ô tìm kiếm Tìm mã ưu đãi, tên; bộ lọc Phạm vi, Hiệu lực | Gia Anh --><ManagementTableToolbar
        v-model:search="discountSearch"
        v-model:filter-one="discountScope"
        v-model:filter-two="discountState"
        placeholder="Tìm mã ưu đãi, tên"
        filter-one-label="Phạm vi"
        filter-two-label="Hiệu lực"
        :filter-one-options="[{value:'ORDER',label:'Toàn hóa đơn'},{value:'VARIANT',label:'Theo SKU'}]"
        :filter-two-options="[{value:'ACTIVE',label:'Còn hạn'},{value:'INACTIVE',label:'Hết hạn'}]"
        create-label="Thêm mã giảm giá"
        @create="openDiscountForm()"
        @refresh="load"
    />
    <div class="overflow">
        <table class="v7-operation-table">
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Mã giảm giá</th>
                    <th>Tên ưu đãi</th>
                    <th>Phạm vi</th>
                    <th>Loại / Giá trị</th>
                    <th>Ngày bắt đầu</th>
                    <th>Hạn dùng</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(d,i) in pageDiscounts" :key="d.id">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td><strong>{{d.code}}</strong>
                    </td>
                    <td>{{d.name}}</td>
                    <td><StatusTag :value="d.scope==='ORDER'?'Áp dụng đơn':'Theo SKU'" />
                    </td>
                    <td>{{d.discountType==='PERCENT'?d.value+'%':d.value+' đ'}}</td>
                    <td>{{d.startDate}}</td>
                    <td>{{d.endDate}}</td>
                    <td>
                        <div class="v7-action-set"><!-- [S3-09] Nút Sửa mã giảm giá | Gia Anh --><button class="v7-action v7-action-edit" @click="selectDiscount(d)">Sửa</button><!-- [S3-09] Nút Ngừng mã giảm giá | Gia Anh --><button class="v7-action v7-action-hide" @click="stopDiscount(d.id)">Ngừng</button>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S3-09] Nút Trước/Sau; chọn số hàng/trang | Gia Anh --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="filteredDiscounts.length" />
    </div>
    <p v-if="!filteredDiscounts.length" class="muted">Không có mã giảm giá phù hợp.</p>
</div>
<div v-if="tab==='discounts' && showDiscountForm" class="panel v4-editor">
    <div class="v4-toolbar">
        <h2>{{editingDiscount?'Cập nhật':'Thêm mới'}} mã giảm giá</h2>
        <!-- [S3-09] Nút ← Danh sách | Gia Anh --><button @click="closeDiscountForm">← Danh sách</button>
    </div>
    <form class="admin-form" @submit.prevent="createDiscount">
        <label>Mã<!-- [S3-09] Ô Mã | Gia Anh --><input v-model.trim="discount.code" required />
        </label>
        <label>Tên<!-- [S3-09] Ô Tên | Gia Anh --><input v-model.trim="discount.name" required />
        </label>
        <label>Phạm vi
            <!-- [S3-09] Bộ lọc Phạm vi | Gia Anh --><select v-model="discount.scope" @change="discount.variantIds=[]">
                <option value="ORDER">Giảm trên hóa đơn</option>
                <option value="VARIANT">Giảm theo SKU</option>
            </select>
        </label>
        <label v-if="discount.scope==='VARIANT'">SKU áp dụng (Ctrl/Shift để chọn nhiều)
            <!-- [S3-09] Bộ lọc SKU áp dụng (Ctrl/Shift để chọn nhiều) | Gia Anh --><select v-model="discount.variantIds" multiple size="6" required>
                <option v-for="v in productOptions" :key="v.id" :value="v.id">{{ v.label }}</option>
            </select>
        </label>
        <label>Loại
            <!-- [S3-09] Bộ lọc Loại | Gia Anh --><select v-model="discount.discountType">
                <option>PERCENT</option>
                <option>AMOUNT</option>
            </select>
        </label>
        <label>Giá trị<!-- [S3-09] Ô Giá trị | Gia Anh --><input v-model.number="discount.value" type="number" min="0" required />
        </label>
        <label>Giảm tối đa<!-- [S3-09] Ô Giảm tối đa | Gia Anh --><input v-model.number="discount.maxAmount" type="number" min="0" />
        </label>
        <label>Từ ngày<!-- [S3-09] Ô Từ ngày | Gia Anh --><input v-model="discount.startDate" type="datetime-local" required />
        </label>
        <label>Đến ngày<!-- [S3-09] Ô Đến ngày | Gia Anh --><input v-model="discount.endDate" type="datetime-local" required />
        </label>
        <button class="primary">{{ editingDiscount ? 'Lưu sửa mã' : 'Tạo mã' }}</button>
    </form>
</div>
<div v-if="tab==='reviews'" class="panel">
    <h2>Duyệt đánh giá</h2>
    <!-- [S5-07] Ô tìm kiếm Tìm nội dung, sản phẩm, khách hàng; bộ lọc Trạng thái, Số sao | Tuấn --><ManagementTableToolbar
        v-model:search="reviewSearch"
        v-model:filter-one="reviewStatus"
        v-model:filter-two="reviewRating"
        placeholder="Tìm nội dung, sản phẩm, khách hàng"
        filter-one-label="Trạng thái"
        filter-two-label="Số sao"
        :filter-one-options="['PENDING','APPROVED','HIDDEN']"
        :filter-two-options="[1,2,3,4,5].map(n=>({label:n+' sao',value:String(n)}))"
        @refresh="load"
    />
    <div class="overflow">
        <table class="v7-operation-table">
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Sản phẩm</th>
                    <th>Khách hàng</th>
                    <th>Đánh giá</th>
                    <th>Nội dung</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(r,i) in pageReviews" :key="r.id">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td>{{r.productName}}</td>
                    <td>{{r.author}}</td>
                    <td><span class="v7-tag v7-tag-warning">{{r.rating}} ★</span>
                    </td>
                    <td>{{r.comment}}</td>
                    <td><StatusTag :value="r.status" />
                    </td>
                    <td>
                        <div class="v7-action-set"><!-- [S5-07] Nút Duyệt/Ẩn đánh giá | Tuấn --><button class="v7-action v7-action-show" :disabled="r.status==='APPROVED'" @click="moderate(r.id,'APPROVED')">{{r.status==='HIDDEN'?'Hiện lại':'Duyệt'}}</button><!-- [S5-07] Nút Duyệt/Ẩn đánh giá | Tuấn --><button class="v7-action v7-action-hide" :disabled="r.status==='HIDDEN'" @click="moderate(r.id,'HIDDEN')">Ẩn</button>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S5-07] Nút Trước/Sau; chọn số hàng/trang | Tuấn --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="filteredReviews.length" />
    </div>
    <p v-if="!filteredReviews.length" class="muted">Không có đánh giá phù hợp.</p>
</div>
<div v-if="tab==='favorites'" class="panel">
    <h2>Thống kê yêu thích</h2>
    <!-- [S5-08] Ô tìm kiếm Tìm sản phẩm được yêu thích; bộ lọc Mức độ, Sắp xếp lượt | Tuấn --><ManagementTableToolbar
        v-model:search="favoriteSearch"
        v-model:filter-one="favoriteLevel"
        v-model:filter-two="favoriteSort"
        placeholder="Tìm sản phẩm được yêu thích"
        filter-one-label="Mức độ"
        filter-two-label="Sắp xếp lượt"
        :filter-one-options="[{value:'POPULAR',label:'Từ 5 lượt'},{value:'LOW',label:'Dưới 5 lượt'}]"
        :filter-two-options="[{value:'DESC',label:'Nhiều nhất trước'},{value:'ASC',label:'Ít nhất trước'}]"
        @refresh="load"
    />
    <div class="overflow">
        <table class="v7-operation-table">
            <thead>
                <tr>
                    <th>STT</th>
                    <th>ID sản phẩm</th>
                    <th>Tên sản phẩm</th>
                    <th>Số lượt yêu thích</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(s,i) in pageFavorites" :key="s.productId">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td>#{{s.productId}}</td>
                    <td><strong>{{s.name}}</strong>
                    </td>
                    <td><span class="v7-tag v7-tag-info">{{s.favorites}} lượt</span>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S5-08] Nút Trước/Sau; chọn số hàng/trang | Tuấn --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownFavorites.length" />
    </div>
    <p v-if="!shownFavorites.length" class="muted">Chưa có sản phẩm phù hợp.</p>
</div>
<div v-if="tab==='chat'" class="panel">
    <h2>Chat hỗ trợ</h2>
    <!-- [S5-09] Ô tìm kiếm Tìm số hội thoại hoặc tên khách; bộ lọc Trạng thái, Thứ tự | Tuấn --><ManagementTableToolbar
        v-model:search="chatSearch"
        v-model:filter-one="chatState"
        v-model:filter-two="chatSort"
        placeholder="Tìm số hội thoại hoặc tên khách"
        filter-one-label="Trạng thái"
        filter-two-label="Thứ tự"
        :filter-one-options="['OPEN','CLOSED']"
        :filter-two-options="[{value:'DESC',label:'Mới nhất'},{value:'ASC',label:'Cũ nhất'}]"
        @refresh="load"
    />
    <div class="overflow">
        <table class="v7-operation-table">
            <thead>
                <tr>
                    <th>STT</th>
                    <th>Mã hội thoại</th>
                    <th>Khách hàng</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(c,i) in pageChats" :key="c.id">
                    <td>{{(listPage-1)*listSize+i+1}}</td>
                    <td>#{{c.id}}</td>
                    <td>{{c.customer}}</td>
                    <td><StatusTag :value="c.status" />
                    </td>
                    <td>
                        <div class="v7-action-set"><!-- [S5-09] Nút Xem / trả lời | Tuấn --><button class="v7-action v7-action-view" @click="openChat(c.id)">Xem / trả lời</button>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S5-09] Nút Trước/Sau; chọn số hàng/trang | Tuấn --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownChats.length" />
    </div>
    <div v-if="chatId" class="v7-chat-thread">
        <div class="v4-toolbar">
            <h3>Hội thoại #{{chatId}}</h3>
            <!-- [S5-11] Nút Làm mới dữ liệu | Tuấn --><button class="v7-action v7-action-view" @click="refreshMessages">Làm mới tin nhắn</button>
        </div>
        <p v-for="m in messages" :key="m.id"><strong>{{m.sender}}:</strong> {{m.content}}</p>
        <form @submit.prevent="send" class="v7-chat-reply"><!-- [S5-11] Ô nhập reply | Tuấn --><input v-model.trim="reply" maxlength="2000" required /><button class="v7-action v7-action-confirm">Gửi</button>
        </form>
        <!-- [S5-09] Nút Đóng hội thoại | Tuấn --><button class="v7-action v7-action-danger" @click="closeChat">Đóng hội thoại</button>
    </div>
    <p v-if="!shownChats.length" class="muted">Không có hội thoại phù hợp.</p>
</div>
<div v-if="tab==='images'" class="panel">
    <h2>Ảnh sản phẩm theo SKU</h2>
    <p class="muted">Danh sách ảnh từ tất cả SKU; sử dụng tìm kiếm và bộ lọc chung để tra cứu.</p>
    <!-- [S2-15] Ô tìm kiếm Tìm mã ảnh, SKU hoặc URL ảnh; bộ lọc Loại ảnh, Thứ tự | Gia Anh --><ManagementTableToolbar
        v-model:search="imageSearch"
        v-model:filter-one="imagePriority"
        v-model:filter-two="imageSort"
        placeholder="Tìm mã ảnh, SKU hoặc URL ảnh"
        filter-one-label="Loại ảnh"
        filter-two-label="Thứ tự"
        :filter-one-options="[{value:'PRIMARY',label:'Ảnh chính'},{value:'SECONDARY',label:'Ảnh phụ'}]"
        :filter-two-options="[{value:'ASC',label:'Tăng dần'},{value:'DESC',label:'Giảm dần'}]"
        :create-label="'Thêm ảnh'"
        @create="showImageForm=true"
        @refresh="load"
    />
  <form v-if="showImageForm" class="admin-form v7-form-card" @submit.prevent="addImage">
    <div class="v4-toolbar">
      <h3>Thêm ảnh SKU</h3>
      <!-- [S2-15] Nút Đóng form | Gia Anh -->
      <button type="button" class="v7-action v7-action-view" @click="showImageForm=false">Đóng form</button>
    </div>
    <label>ID SKU<!-- [S2-15] Ô ID SKU | Gia Anh -->
      <input type="number" v-model.number="imageVariant" min="1" required />
    </label>
    <label>Ảnh URL HTTP(S)<!-- [S2-15] Ô Ảnh URL HTTP(S) | Gia Anh -->
      <input type="file" accept="image/png,image/jpeg,image/gif" @change="selectImage" required />"
    </label>
    <button class="v7-action v7-action-create">Lưu ảnh</button>
  </form>
  <p v-if="!shownImages.length" class="muted">Chưa có ảnh phù hợp.</p>
    <div class="overflow">
        <table class="v7-operation-table">
            <thead>
                <tr>
                    <th>STT</th>
                    <th>ID ảnh</th>
                    <th>SKU</th>
                    <th>Hình ảnh</th>
                    <th>URL</th>
                    <th>Loại</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="(i,n) in pageImages" :key="i.id">
                    <td>{{(listPage-1)*listSize+n+1}}</td>
                    <td>#{{i.id}}</td>
                    <td><strong>{{i.sku||"—"}}</strong><small>#{{i.variantId}}</small>
                    </td>
                    <td><img :src="i.imageUrl" alt="Ảnh SKU" loading="lazy" />
                    </td>
                    <td style="max-width:270px;word-break:break-all">{{i.imageUrl}}</td>
                    <td><span :class="['v7-tag',i.isPrimary?'v7-tag-success':'v7-tag-info']">{{i.isPrimary?'Ảnh chính':'Ảnh phụ'}}</span>
                    </td>
                    <td><!-- [S2-15] Nút Xóa ảnh SKU | Gia Anh --><button class="v7-action v7-action-danger" @click="removeImage(i.id)">Xóa</button>
                    </td>
                </tr>
            </tbody>
        </table>
        <!-- [S2-15] Nút Trước/Sau; chọn số hàng/trang | Gia Anh --><TablePagination v-model:page="listPage" v-model:page-size="listSize" :total="shownImages.length" />
    </div>

</div>
</template>
