package org.katoridao.asm_kot1041_ph64276.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import org.katoridao.asm_kot1041_ph64276.model.CartItemWithProduct
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp

@Composable
fun CartScreen(navController: NavController, viewModel: ViewModelApp = viewModel()) {
    val cartItems by viewModel.cartItems
    val totalPrice by viewModel.totalPrice

    LaunchedEffect(Unit) {
        viewModel.getCartItems()
    }

    Scaffold(
        topBar = {
            CartHeader(title = "Giỏ hàng")
        },
        bottomBar = {
            CartFooter(totalPrice = totalPrice) {
                viewModel.createOrder()
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "Giỏ hàng của bạn trống", fontSize = 18.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                items(cartItems) { item ->
                    CartItemView(
                        item = item,
                        onQuantityChange = { newQuantity ->
                            if (newQuantity > 0) {
                                viewModel.updateCartItem(item, newQuantity)
                            } else {
                                viewModel.deleteCartItem(item.id)
                            }
                        },
                        onDelete = { viewModel.deleteCartItem(item.id) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CartHeader(title: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
        Divider(color = Color.LightGray, thickness = 1.dp)
    }
}


@Composable
fun CartItemView(
    item: CartItemWithProduct,
    onQuantityChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberAsyncImagePainter(item.product.image),
            contentDescription = item.product.name,
            modifier = Modifier
                .size(80.dp)
                .background(Color.LightGray),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier
            .padding(start = 16.dp)
            .weight(1f)) {
            Text(text = item.product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                text = "${item.product.price.formatVietnameseCurrency()}đ",
                fontSize = 14.sp,
                color = Color.Red,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                        .clickable { onQuantityChange(item.quantity - 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("-", fontSize = 16.sp, textAlign = TextAlign.Center)
                }
                Text(
                    text = "${item.quantity}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                        .clickable { onQuantityChange(item.quantity + 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", fontSize = 16.sp, textAlign = TextAlign.Center)
                }
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
        }
    }
}

@Composable
fun CartFooter(totalPrice: Double, onCheckout: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Divider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tổng: ${totalPrice.toInt().formatVietnameseCurrency()}đ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = onCheckout) {
                Text(text = "Thanh toán")
            }
        }
    }
}
