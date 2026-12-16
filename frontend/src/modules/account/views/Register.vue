<script setup>
/**
 * Task: S2-02 | Trí
 */
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { authApi, errorText } from '../../../shared/services/api'

// ==================== ROUTER ====================

const router = useRouter()

// ==================== FORM ====================

const form = reactive({
    fullName: '',
    username: '',
    email: '',
    phone: '',
    password: ''
})

// ==================== STATE ====================

const submitting = ref(false)
const error = ref('')
const confirm = ref('')

// ==================== REGISTER ====================

// [S2-02] Nút Gửi biểu mẫu | Trí
async function submit() {

    // Kiểm tra mật khẩu xác nhận
    if (form.password !== confirm.value) {
        error.value = 'Hai mật khẩu không khớp'
        return
    }

    submitting.value = true
    error.value = ''

    try {
        // Gửi thông tin đăng ký đến backend
        await authApi.register(form)

        // Chuyển đến trang đăng nhập sau khi đăng ký thành công
        router.push({
            path: '/login',
            query: {
                registered: '1'
            }
        })

    }
    catch (e) {
        error.value = errorText(e)

    }
    finally {
        submitting.value = false
    }
}
</script>

<template>

<!-- ==================== REGISTER PAGE ==================== -->
<section class="auth-page">
    <div class="auth-card">
        <!-- ==================== HEADER ==================== -->
        <span class="eyebrow">THÀNH VIÊN MỚI</span>
        <h1>Tạo tài khoản</h1>
        <!-- ==================== REGISTER FORM ==================== -->
        <form @submit.prevent="submit">
            <!-- FULL NAME -->
            <label>Họ và tên<!-- [S2-02] Ô Họ và tên | Trí --><input
            v-model.trim="form.fullName"
            required
            minlength="2"
            maxlength="150"
          />
            </label>
            <!-- USERNAME -->
            <label>Tên đăng nhập<!-- [S2-02] Ô Tên đăng nhập | Trí --><input
            v-model.trim="form.username"
            required
            minlength="3"
            maxlength="100"
            autocomplete="username"
          />
            </label>
            <!-- EMAIL -->
            <label>Email<!-- [S2-02] Ô Email | Trí --><input
            v-model.trim="form.email"
            type="email"
            required
            maxlength="254"
          />
            </label>
            <!-- PHONE -->
            <label>Số điện thoại<!-- [S2-02] Ô Số điện thoại | Trí --><input
            v-model.trim="form.phone"
            required
            minlength="8"
            maxlength="20"
          />
            </label>
            <!-- PASSWORD -->
            <label>Mật khẩu (8–72 ký tự)<!-- [S2-02] Ô Mật khẩu (8–72 ký tự) | Trí --><input
            v-model="form.password"
            type="password"
            required
            minlength="8"
            maxlength="72"
            autocomplete="new-password"
          />
            </label>
            <!-- CONFIRM PASSWORD -->
            <label>Nhập lại mật khẩu<!-- [S2-02] Ô Nhập lại mật khẩu | Trí --><input
            v-model="confirm"
            type="password"
            required
            autocomplete="new-password"
          />
            </label>
            <!-- ==================== ERROR MESSAGE ==================== -->
            <p
          v-if="error"
          role="alert"
          class="alert"
        >{{ error }}</p>
            <!-- ==================== SUBMIT BUTTON ==================== -->
            <button
          class="primary"
          :disabled="submitting"
        >{{
            submitting
              ? 'Đang tạo tài khoản...'
              : 'Đăng ký'
          }}</button>
        </form>
        <!-- ==================== LOGIN LINK ==================== -->
        <p>Đã có tài khoản?<RouterLink to="/login">Đăng nhập</RouterLink>
        </p>
    </div>
</section>
</template>