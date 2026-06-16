package com.example.coffeebliss.ui.navigation

/** Central list of navigation routes. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val ADMIN_LOGIN = "admin_login"

    // Member area (memberId comes from the session)
    const val MEMBER_HOME = "member_home"

    // Admin area
    const val ADMIN_HOME = "admin_home"
    const val ADD_MEMBER = "add_member"
    const val MEMBER_DETAIL = "member_detail/{memberId}"
    const val ADD_TRANSACTION = "add_transaction/{memberId}"

    fun memberDetail(memberId: Long) = "member_detail/$memberId"
    fun addTransaction(memberId: Long) = "add_transaction/$memberId"
}
