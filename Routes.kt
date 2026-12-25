package com.example.ui.navigation

object Routes {
    const val STUDIO = "studio"
    const val CLUBS = "clubs"
    const val OVERLAYS = "overlays"
    const val PROFILE = "profile"
    const val STREAM_SETUP = "stream_setup"
    const val LIVE_STUDIO = "live_studio"
    const val CLUB_DETAIL = "club_detail/{clubId}"

    fun clubDetail(clubId: Long): String = "club_detail/$clubId"
}
