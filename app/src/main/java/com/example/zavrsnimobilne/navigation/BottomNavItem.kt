package com.example.zavrsnimobilne.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.BarChart

import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val title: String, val icon: ImageVector, val route: String) {
    object Home : BottomNavItem("Početna", Icons.Default.Home, Routes.HOME)
    object Issued : BottomNavItem("Vozačke", Icons.Default.List, Routes.ISSUED_DL)
    object Requests : BottomNavItem("Zahtevi", Icons.Default.MailOutline, Routes.REQUESTS_DL)
    object Favorites : BottomNavItem("Favoriti", Icons.Default.Favorite, Routes.FAVORITES)
    object Chart : BottomNavItem("Chart", Icons.Default.BarChart, Routes.CHART)

}
