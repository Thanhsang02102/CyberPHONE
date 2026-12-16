<script setup>
/**
 * Task: S1-08 | Dũng
 */
import { useRouter, useRoute } from 'vue-router'
import ChatWidget from './shared/components/ChatWidget.vue'

import {
    session,
    isAdmin, hasRole, hasPermission,
    logout
}
from './shared/services/api'

// ==================== ROUTER ====================

const router = useRouter()
const route = useRoute()
const management = () => route.path.startsWith('/management')

// ==================== LOGOUT ====================

// [S1-08] Xử lý thao tác signOut | Dũng
function signOut() {
    logout()
    router.push('/products')
}
</script>

<template>

<div>
    <!-- ==================== HEADER ==================== -->
    <header v-if="!management()" class="topbar">
        <div class="container nav">
            <!-- BRAND -->
            <RouterLink
          class="brand"
          to="/products"
        >CYBER<span>PHONE</span><small>iPhone boutique</small></RouterLink>
            <!-- ==================== NAVIGATION ==================== -->
            <nav class="navlinks">
                <!-- PRODUCTS -->
                <RouterLink to="/products">iPhone</RouterLink><RouterLink to="/cart">Giỏ hàng</RouterLink><RouterLink v-if="session.token" to="/account/orders">Đơn của tôi</RouterLink><RouterLink v-if="session.token" to="/account/favorites">Yêu thích</RouterLink><RouterLink
                    v-if="session.permissions.some(x=>['DASHBOARD_VIEW','REPORT_VIEW','PAYMENT_VIEW','ORDER_VIEW','WAREHOUSE_VIEW','PRODUCT_VIEW','USER_MANAGE','PERMISSION_MANAGE','CHAT_SUPPORT','REVIEW_MODERATE','DISCOUNT_MANAGE'].includes(x))"
                    to="/management"
                >Hệ thống quản lý</RouterLink>
                <!-- ACCOUNT -->
                <RouterLink
            v-if="session.token"
            to="/account"
          >Tài khoản</RouterLink>
                <!-- LOGIN -->
                <RouterLink
            v-if="!session.token"
            to="/login"
          >Đăng nhập</RouterLink>
                <!-- LOGOUT -->
                <!-- [S1-08] Nút Đăng xuất | Dũng --><button
            v-else
            class="linkbutton"
            @click="signOut"
          >Đăng xuất</button>
            </nav>
        </div>
    </header>
    <!-- ==================== MAIN CONTENT ==================== -->
    <main :class="management() ? 'management-root' : 'container'"><RouterView />
    </main>
    <!-- ==================== FOOTER ==================== -->
    <ChatWidget v-if="session.token && !management()" />
    <footer v-if="!management()" class="footer">CyberPhone · MVP 6 Sprint · iPhone & phụ kiện</footer>
</div>
</template>