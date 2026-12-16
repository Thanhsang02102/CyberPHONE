/**
 * Task: S4-08 | Trí
 */

// ==================== IMPORT ====================

import {
  createRouter,
  createWebHistory
} from 'vue-router'

import {
  session,
  isAdmin, hasRole, hasPermission, syncPermissions
} from '../shared/services/api'

// ==================== VIEWS ====================

import Catalog from '../modules/catalog/views/Catalog.vue'
import ProductDetail from '../modules/catalog/views/ProductDetail.vue'
import Login from '../modules/account/views/Login.vue'
import Register from '../modules/account/views/Register.vue'
import Profile from '../modules/account/views/Profile.vue'
import ManagementProducts from '../modules/catalog/views/ManagementProducts.vue'
import Cart from '../modules/cart/views/Cart.vue'
import Checkout from '../modules/order/views/Checkout.vue'
import CheckoutAccount from '../modules/account/views/CheckoutAccount.vue'
import ManagementCustomers from '../modules/account/views/ManagementCustomers.vue'
import OrderDetail from '../modules/order/views/OrderDetail.vue'
import OrderHistory from '../modules/order/views/OrderHistory.vue'
import StaffOrders from '../modules/order/views/StaffOrders.vue'
import Warehouse from '../modules/warehouse/views/Warehouse.vue'
import ForgotPassword from '../modules/account/views/ForgotPassword.vue'
import Favorites from '../modules/favorite/views/Favorites.vue'
import AdminFeatures from '../modules/management/views/AdminFeatures.vue'
import ManagementLayout from '../shared/layouts/ManagementLayout.vue'
import ManagementHome from '../modules/report/views/ManagementHome.vue'
import ManagementReports from '../modules/report/views/ManagementReports.vue'
import ManagementPayments from '../modules/payment/views/ManagementPayments.vue'
import ManagementPermissions from '../modules/account/views/ManagementPermissions.vue'
import ManagementCategories from '../modules/catalog/views/ManagementCategories.vue'


// ==================== CREATE ROUTER ====================

const router = createRouter({

  history: createWebHistory(),

  routes: [

    // Trang mặc định
    {
      path: '/',
      redirect: '/products'
    },

    // Danh sách sản phẩm
    {
      path: '/products',
      component: Catalog
    },

    // Chi tiết sản phẩm
    {
      path: '/products/:id',
      component: ProductDetail
    },

    // Đăng nhập
    {
      path: '/login',
      component: Login
    },

    // Đăng ký
    {
      path: '/register',
      component: Register
    },

    // Hồ sơ cá nhân
    {
      path: '/account',
      component: Profile,
      meta: {
        login: true
      }
    },

    // Quản trị sản phẩm
    {
      path: '/admin/catalog',
      redirect: '/management/products',
      meta: { permission: 'PRODUCT_VIEW' }
    },
    { path:'/cart', component: Cart },
    { path:'/checkout-account', component: CheckoutAccount },
    { path:'/checkout', component: Checkout, meta:{login:true} },
    { path:'/orders/:id', component: OrderDetail },
    { path:'/account/orders', component: OrderHistory, meta:{login:true} },
    { path:'/staff/orders', redirect:'/management/orders', meta:{permission:'ORDER_VIEW'} },
    { path:'/warehouse', redirect:'/management/warehouse', meta:{permission:'WAREHOUSE_VIEW'} },
    { path:'/admin/dashboard', redirect:'/management/dashboard', meta:{permission:'DASHBOARD_VIEW'} },
    { path:'/forgot-password', component: ForgotPassword },
    { path:'/account/favorites', component: Favorites, meta:{login:true} },
    { path:'/admin/features', redirect:'/management/features', meta:{login:true} },
    {path:'/management',component:ManagementLayout,meta:{management:true},children:[
      {path:'',redirect:'/management/dashboard'},
      {path:'dashboard',component:ManagementHome,meta:{management:true}},
      {path:'orders',component:StaffOrders,meta:{permission:'ORDER_VIEW'}},
      {path:'payments',component:ManagementPayments,meta:{permission:'PAYMENT_VIEW'}},
      {path:'reports',component:ManagementReports,meta:{permission:'REPORT_VIEW'}},
      {path:'customers',component:ManagementCustomers,meta:{permission:'CUSTOMER_VIEW'}},
      {path:'customers/:id',component:ManagementCustomers,meta:{permission:'CUSTOMER_VIEW'}},
      {path:'products',component:ManagementProducts,meta:{permission:'PRODUCT_VIEW'}},
      {path:'products/new',component:ManagementProducts,meta:{permission:'PRODUCT_CREATE'}},
      {path:'products/:id/edit',component:ManagementProducts,meta:{permission:'PRODUCT_UPDATE'}},
      {path:'products/:id/variants/new',component:ManagementProducts,meta:{permission:'PRODUCT_CREATE'}},
      {path:'products/:id/variants/:variantId/edit',component:ManagementProducts,meta:{permission:'PRODUCT_UPDATE'}},
      {path:'categories',component:ManagementCategories,meta:{permission:'CATEGORY_VIEW'}},
      {path:'categories/new',component:ManagementCategories,meta:{permission:'CATEGORY_CREATE'}},
      {path:'categories/:id/edit',component:ManagementCategories,meta:{permission:'CATEGORY_UPDATE'}},
      {path:'warehouse',component:Warehouse,meta:{permission:'WAREHOUSE_VIEW'}},
      {path:'permissions',component:ManagementPermissions,meta:{permission:'PERMISSION_MANAGE'}},
      {path:'features',component:AdminFeatures,meta:{management:true}},
    ]},
    // Đường dẫn không tồn tại
    {
      path: '/:pathMatch(.*)*',
      redirect: '/products'
    }

  ]
})

// ==================== NAVIGATION GUARD ====================

router.beforeEach(async to => {

  // Kiểm tra đăng nhập
  if (
    (to.meta.login || to.meta.admin || to.meta.roles || to.meta.permission || to.meta.management)
    && !session.token
  ) {
    return {
      path: '/login',
      query: {
        redirect: to.fullPath
      }
    }
  }

  if (session.token) {
    try { await syncPermissions() } catch { return '/login' }
  }
  if (to.meta.management && !session.permissions.some(x=>['DASHBOARD_VIEW','REPORT_VIEW','PAYMENT_VIEW','ORDER_VIEW','WAREHOUSE_VIEW','PRODUCT_VIEW','USER_MANAGE','PERMISSION_MANAGE','CHAT_SUPPORT','REVIEW_MODERATE','DISCOUNT_MANAGE','FAVORITE_STATS','IMAGE_MANAGE','CUSTOMER_VIEW'].includes(x))) return '/products'
  if (to.path==='/management/dashboard' && !['DASHBOARD_VIEW','ORDER_VIEW','WAREHOUSE_VIEW'].some(hasPermission)) {
    const next=[['REPORT_VIEW','/management/reports'],['PAYMENT_VIEW','/management/payments'],['PRODUCT_VIEW','/management/products'],['CATEGORY_VIEW','/management/categories'],['USER_MANAGE','/management/features?tab=users'],['PERMISSION_MANAGE','/management/permissions'],['CHAT_SUPPORT','/management/features?tab=chat'],['REVIEW_MODERATE','/management/features?tab=reviews']].find(([p])=>hasPermission(p))
    return next?.[1] || '/products'
  }
  if (to.meta.permission && !hasPermission(to.meta.permission)) return '/products' 
  if(to.meta.roles && !hasRole(...to.meta.roles)) return '/products' 

  // Kiểm tra quyền ADMIN
  if (to.meta.admin && !isAdmin()) {
    return '/products'
  }

})

// ==================== EXPORT ====================

export default router