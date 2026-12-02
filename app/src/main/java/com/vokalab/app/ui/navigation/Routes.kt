package com.vokalab.app.ui.navigation

object Routes {
    // Oturum akışı
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Standart kullanıcı (User) sekmeleri ve alt ekranları
    const val USER_CATALOG = "user/catalog"
    const val USER_PRODUCT_DETAIL = "user/product/{productId}"
    const val USER_TOOLS = "user/tools"
    const val USER_TAP_BPM = "user/tools/bpm"
    const val USER_MUSIC_DISCOVERY = "user/tools/music"
    const val USER_CURRENCY = "user/tools/currency"
    const val USER_CART = "user/cart"
    const val USER_ORDERS = "user/orders"
    const val USER_PROFILE = "user/profile"

    // Yönetici (Admin) sekmeleri ve alt ekranları
    const val ADMIN_PRODUCTS = "admin/products"
    const val ADMIN_PRODUCT_ADD = "admin/product/add"
    const val ADMIN_PRODUCT_EDIT = "admin/product/edit/{productId}"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_ORDERS = "admin/orders"
    const val ADMIN_PROFILE = "admin/profile"

    fun productDetail(productId: String): String = "user/product/$productId"
    fun adminEditProduct(productId: String): String = "admin/product/edit/$productId"
}
