package org.katoridao.asm_kot1041_ph64276.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import org.katoridao.asm_kot1041_ph64276.model.OrderWithDetails
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp

val ORDER_STATUSES = listOf("đang xử lý", "đã xác nhận", "đang giao hàng", "đã hủy", "đã nhận hàng")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageOrdersScreen(navController: NavController, viewModel: ViewModelApp = viewModel()) {
    val orders by viewModel.orders

    LaunchedEffect(Unit) {
        viewModel.getOrders()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Quản lý đơn hàng", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {
        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders, key = { it.order.id }) { orderDetails ->
                    OrderCard(order = orderDetails, onStatusChange = { newStatus ->
                        viewModel.updateOrderStatus(orderDetails.order, newStatus)
                    })
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: OrderWithDetails, onStatusChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    val isStatusEditable = order.order.status != "đã hủy" && order.order.status != "đã nhận hàng"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDetails = !showDetails },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Mã đơn: ${order.order.id}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = order.order.date, fontSize = 14.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Khách hàng: ${order.order.customerName}", fontWeight = FontWeight.SemiBold)
            Text(text = "Email: ${order.order.customerEmail}")
            Text(text = "SĐT: ${order.order.customerPhone}")
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Tổng tiền: ${order.order.totalPrice.formatVietnameseCurrency()}₫", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Trạng thái: ")
                Box {
                    Text(
                        text = order.order.status,
                        modifier = Modifier.clickable(enabled = isStatusEditable) { expanded = true },
                        color = when (order.order.status) {
                            "đang xử lý" -> Color.Blue
                            "đã xác nhận" -> Color(0xFF357a38)
                            "đang giao hàng" -> Color.Magenta
                            "đã hủy" -> Color.Red
                            "đã nhận hàng" -> Color.Gray
                            else -> Color.Black
                        }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        ORDER_STATUSES.forEach { status ->
                            DropdownMenuItem(text = {Text(text = status)}, onClick = {
                                onStatusChange(status)
                                expanded = false
                            })
                        }
                    }
                }
            }
            if (showDetails) {
                Spacer(modifier = Modifier.height(16.dp))
                order.itemsWithProducts.forEach { item ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Image(
                            painter = rememberAsyncImagePainter(item.productImage),
                            contentDescription = item.productName,
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.LightGray),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(text = item.productName, fontWeight = FontWeight.Bold)
                            Text(text = "Số lượng: ${item.quantity}")
                            Text(text = "Giá: ${item.price.formatVietnameseCurrency()}₫")
                        }
                    }
                }
            }
        }
    }
}