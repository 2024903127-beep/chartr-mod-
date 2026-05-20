package com.chartr.app.ui.screens

object Routes {
    const val SPLASH        = "splash"
    const val ONBOARDING    = "onboarding"
    const val HOME          = "home"
    const val BOOK_TICKET   = "book_ticket"
    const val BUY_PASS      = "buy_pass"
    const val TICKET_DETAIL = "ticket_detail/{ticketId}"
    const val PASS_DETAIL   = "pass_detail/{passId}"

    fun ticketDetail(id: String) = "ticket_detail/$id"
    fun passDetail(id: String)   = "pass_detail/$id"
}
