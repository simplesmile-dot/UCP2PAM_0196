package com.example.ternakku.ui1.navigation

sealed class AppRoute(val route: String) {
    data object Login : AppRoute("login")
    data object Register : AppRoute("register")
    data object HewanList : AppRoute("hewan_list")
    data object HewanCreate : AppRoute("hewan_form")
    data object HewanEdit : AppRoute("hewan_form/{id}") {
        fun createRoute(id: String) = "hewan_form/$id"
    }
    data object HewanDetail : AppRoute("hewan_detail/{id}") {
        fun createRoute(id: String) = "hewan_detail/$id"
    }
}