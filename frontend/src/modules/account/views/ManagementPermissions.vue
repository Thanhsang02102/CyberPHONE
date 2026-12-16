<script setup>
/**
 * Task: S2-12 | Trí
 */
import { ref, computed, onMounted, watch } from 'vue'
import TablePagination from '../../../shared/components/TablePagination.vue'
import ManagementTableToolbar from '../../../shared/components/ManagementTableToolbar.vue'
import { operationsApi, syncPermissions, errorText } from '../../../shared/services/api'
const page = ref(1), pageSize = ref(10)
const roles = ref([]), permissions = ref([]), baseline = ref({
}), draft = ref({
}), search = ref(''), moduleFilter = ref(''), roleFilter = ref(''), busy = ref(false), error = ref(''), message = ref('')
const key = (r, p) => `${r}:${p}`
const changed = computed(() => Object.keys(draft.value).filter(k => draft.value[k]!==baseline.value[k]))
const moduleOptions = computed(() => [...new Set(permissions.value.map(p => p.module))].sort())
const visibleRoles = computed(() => roleFilter.value?roles.value.filter(r => String(r.id)===roleFilter.value):roles.value)
const filtered = computed(() => permissions.value.filter(p => (!moduleFilter.value||
    p.module===moduleFilter.value) && `${p.code} ${p.name} ${p.module}`.toLowerCase().includes(search.value.toLowerCase())))
// [S2-12] Dữ liệu phân trang của bảng | Trí
const paged = computed(() => filtered.value.slice((page.value-1)*pageSize.value, page.value*pageSize.value))
watch([search, moduleFilter, roleFilter, pageSize], () => page.value = 1)
const groups = computed(() => {
    const g = {
    }
    ;for (const p of paged.value)(g[p.module]??=[]).push(p);return Object.entries(g)
})
// [S2-12] Tải danh sách và dữ liệu giao diện | Trí
// [S2-12] Nút Tải lại: đọc ma trận quyền, chỉ hiển thị khi đã tải đủ checkbox | Trí
async function load(){
    busy.value = true
    error.value = ''
    message.value = ''
    try {
        const snapshot = await operationsApi.matrix()
        const nextRoles = Array.isArray(snapshot.roles) ? snapshot.roles : []
        const nextPermissions = Array.isArray(snapshot.permissions) ? snapshot.permissions : []
        const nextMatrix = {}

        if (Array.isArray(snapshot.grants)) {
            // [S2-12] Tải trạng thái checkbox qua một API; không gọi lần lượt từng vai trò | Trí
            const granted = new Set(snapshot.grants.map(g => key(g.roleId, g.permissionId)))
            for (const role of nextRoles) {
                for (const permission of nextPermissions) {
                    nextMatrix[key(role.id, permission.id)] = granted.has(key(role.id, permission.id))
                }
            }
        } else {
            // Tương thích với backend cũ chưa cung cấp dữ liệu grant trong snapshot.
            const rows = await Promise.all(nextRoles.map(role => operationsApi.grants(role.id)))
            nextRoles.forEach((role, i) => {
                rows[i].forEach(permission => {
                    nextMatrix[key(role.id, permission.id)] = !!permission.granted
                })
            })
        }

        roles.value = nextRoles
        permissions.value = nextPermissions
        baseline.value = { ...nextMatrix }
        draft.value = { ...nextMatrix }
    } catch (e) {
        // Không hiển thị checkbox mặc định chưa chọn nếu tải dữ liệu quyền thất bại.
        roles.value = []
        permissions.value = []
        baseline.value = {}
        draft.value = {}
        error.value = errorText(e)
    } finally {
        busy.value = false
    }
}
// [S2-12] Nút Đặt lại biểu mẫu | Trí
function reset(){
    draft.value = {
        ...baseline.value
    }
    ;
    message.value = 'Đã bỏ các thay đổi chưa lưu'
}
// [S2-12] Nút Lưu biểu mẫu | Trí
async function save(){
    if (!changed.value.length||busy.value)return
    if (!confirm(`Lưu ${changed.value.length} thay đổi quyền cho các vai trò?`))return
    busy.value = true;
    error.value = '';
    message.value = ''
    try {
        const changes = changed.value.map(k => {
            const [r, p] = k.split(':').map(Number);return {
                roleId:r, permissionId:p, granted:draft.value[k]
            }
        })
        await operationsApi.grantBatch(changes);
        await syncPermissions();
        await load();
        message.value = 'Đã lưu quyền. Những người dùng liên quan sẽ có quyền mới trong yêu cầu API tiếp theo.'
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
    <div><span class="mg-kicker">ACTOR · PERMISSION</span>
        <h1>Ma trận phân quyền</h1>
        <p>Phân quyền chung theo Role. Bỏ chọn một Actor và chọn Actor khác để chuyển quyền nghiệp vụ.</p>
    </div>
    <div class="mg-actions"><!-- [S2-12] Nút Đặt lại bộ lọc | Trí --><button @click="reset" :disabled="busy||!changed.length">Hoàn tác</button><!-- [S2-12] Nút Lưu biểu mẫu | Trí --><button class="primary" @click="save" :disabled="busy||!changed.length">Lưu thay đổi ({{ changed.length }})</button>
    </div>
</section>
<div class="panel"><!-- [S2-12] Ô tìm kiếm Tìm quyền, mã, nghiệp vụ...; bộ lọc Nhóm chức năng, Vai trò | Trí --><ManagementTableToolbar
        v-model:search="search"
        v-model:filter-one="moduleFilter"
        v-model:filter-two="roleFilter"
        placeholder="Tìm quyền, mã, nghiệp vụ..."
        filter-one-label="Nhóm chức năng"
        filter-two-label="Vai trò"
        :filter-one-options="moduleOptions"
        :filter-two-options="roles.map(r=>({value:String(r.id),label:r.name}))"
        :busy="busy"
        @refresh="load"
    />
    <p class="notice">ADMIN không thể mất quyền PERMISSION_MANAGE. Backend cập nhật toàn bộ checkbox đã sửa trong một transaction; không cần chuyển quyền từng nhân viên.</p>
    <p v-if="error" class="alert" role="alert">{{ error }}</p>
    <p v-if="message" class="success">{{ message }}</p>
    <div v-if="busy">Đang tải dữ liệu...</div>
    <div v-else class="mg-matrix-scroll">
        <table class="mg-matrix">
            <thead>
                <tr>
                    <th>Nhóm / Chức năng</th>
                    <th v-for="r in visibleRoles" :key="r.id">{{ r.name }}</th>
                </tr>
            </thead>
            <tbody v-for="[module,items] in groups" :key="module">
                <tr class="mg-matrix-group">
                    <td :colspan="visibleRoles.length+1">{{ module }}</td>
                </tr>
                <tr v-for="p in items" :key="p.id">
                    <td><strong>{{ p.name }}</strong><small>{{ p.code }}</small>
                    </td>
                    <td v-for="r in visibleRoles" :key="r.id"><!-- [S2-12] Ô nhập id)] | Trí --><input
                            type="checkbox"
                            :aria-label="r.name+' - '+p.name"
                            v-model="draft[key(r.id,p.id)]"
                            :disabled="r.name==='ADMIN'&&p.code==='PERMISSION_MANAGE'"
                            :class="{dirty:draft[key(r.id,p.id)]!==baseline[key(r.id,p.id)]}"
                        />
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
    <!-- [S2-12] Nút Trước/Sau; chọn số hàng/trang | Trí --><TablePagination v-model:page="page" v-model:page-size="pageSize" :total="filtered.length" />
    <p v-if="!filtered.length" class="muted">Không có quyền phù hợp.</p>
</div>
</template>
