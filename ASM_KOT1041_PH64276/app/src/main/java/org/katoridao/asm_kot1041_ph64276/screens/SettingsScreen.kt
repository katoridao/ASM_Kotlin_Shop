package org.katoridao.asm_kot1041_ph64276.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import org.katoridao.asm_kot1041_ph64276.R
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp

@Composable
fun SettingsScreen(navController: NavController, viewModel: ViewModelApp = viewModel()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F7))
    ) {
        Text(
            text = "Cài đặt",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 20.dp, top = 30.dp, bottom = 20.dp)
        )

        // General Settings Group
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            SettingsItem(icon = R.drawable.profile, title = "Hồ sơ của tôi") {
                navController.navigate(Screen.Profile.route)
            }
            Divider(modifier = Modifier.padding(start = 56.dp))
            SettingsItem(icon = R.drawable.cart, title = "Quản lý sản phẩm") {
                navController.navigate(Screen.ManagePro.route)
            }
            Divider(modifier = Modifier.padding(start = 56.dp))
            SettingsItem(icon = R.drawable.order, title = "Quản lý đơn hàng") {
                navController.navigate(Screen.ManageOrders.route)
            }
        }

        Spacer(Modifier.height(20.dp))

        // Logout Group
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            SettingsItem(
                title = "Đăng xuất",
                isLogout = true
            ) {
                viewModel.logout()
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }
}

@Composable
fun SettingsItem(@DrawableRes icon: Int? = null, title: String, isLogout: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isLogout) Arrangement.Center else Arrangement.Start
    ) {
        val contentColor = if (isLogout) Color.Red else Color.Black

        if (icon != null) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = title,
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 4.dp) // Adjusted padding
            )
        }

        Text(
            text = title,
            fontSize = 16.sp,
            color = contentColor,
            modifier = Modifier.padding(start = if (icon != null) 12.dp else 0.dp)
        )

        if (!isLogout) {
            Spacer(modifier = Modifier.weight(1f))
            Image(
                painter = painterResource(id = R.drawable.arrow_right),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
