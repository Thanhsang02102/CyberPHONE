<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi, setSession, session, errorText } from '../services/api'
import { cart } from '../stores/cart'
const router=useRouter()
// Fields match the server register contract: username, email, password, fullName.
const form=reactive({username:'',email:'',password:'',fullName:''})
const busy=ref(false),error=ref('')
if (session.token && cart.items.length) router.replace('/checkout')
async function submit(){
  if(busy.value)return
  busy.value=true;error.value=''
  try{
    // 201 returns { id } only; it does not open a session. Log in with the same
    // credentials to obtain an access token, then continue to checkout with the cart kept.
    await authApi.quickRegister({ ...form })
    const result=await authApi.login({ login: form.username, password: form.password })
    setSession(result)
    await router.replace('/checkout')
  }catch(e){
    error.value=e?.response?.status===409
      ? 'Tên đăng nhập hoặc email đã được sử dụng. Hãy đăng nhập hoặc dùng thông tin khác.'
      : e?.response?.status===400
        ? 'Thông tin đăng ký chưa hợp lệ. Tên đăng nhập 3–60 ký tự (a-z,0-9,_ . -), email đúng định dạng, mật khẩu 8–72 ký tự.'
        : errorText(e)
  }finally{busy.value=false}
}
</script>
<template>
<section class="auth-page"><div class="auth-card">
  <span class="eyebrow">BƯỚC 1 / 2 · TẠO TÀI KHOẢN</span>
  <h1>Tiếp tục đặt hàng</h1>
  <p class="muted">Bạn cần đăng nhập hoặc tạo tài khoản trước khi thanh toán. Giỏ hàng vẫn được giữ nguyên.</p>
  <p v-if="!cart.items.length" class="notice">Giỏ hàng trống. <RouterLink to="/products">Chọn sản phẩm</RouterLink>.</p>
  <form v-else @submit.prevent="submit">
    <label>Họ và tên<input v-model.trim="form.fullName" required maxlength="150" autocomplete="name" /></label>
    <label>Tên đăng nhập<input v-model.trim="form.username" required minlength="3" maxlength="60" autocomplete="username" placeholder="Ví dụ: minh123" /></label>
    <label>Email<input v-model.trim="form.email" type="email" required maxlength="254" autocomplete="email" placeholder="minh@example.com" /></label>
    <label>Mật khẩu<input v-model="form.password" type="password" minlength="8" maxlength="72" autocomplete="new-password" required /></label>
    <p class="muted">Tên đăng nhập 3–60 ký tự (chữ, số, _ . -). Sau khi tạo tài khoản, hệ thống đăng nhập và tiếp tục tới đặt hàng. Số điện thoại và địa chỉ nhập ở bước tiếp theo.</p>
    <p v-if="error" class="alert" role="alert">{{error}}</p>
    <button class="primary" :disabled="busy">{{busy?'Đang tạo tài khoản…':'Tạo tài khoản và tiếp tục'}}</button>
  </form>
  <p>Đã có tài khoản? <RouterLink to="/login?redirect=/checkout">Đăng nhập để tiếp tục đặt hàng</RouterLink>.</p>
  <p><RouterLink to="/cart">← Trở về giỏ hàng</RouterLink></p>
</div></section>
</template>
