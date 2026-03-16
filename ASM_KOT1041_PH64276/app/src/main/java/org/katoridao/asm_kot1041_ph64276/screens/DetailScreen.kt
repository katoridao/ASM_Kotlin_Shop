package org.katoridao.asm_kot1041_ph64276.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import org.katoridao.asm_kot1041_ph64276.R
import org.katoridao.asm_kot1041_ph64276.model.Product
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp

fun Int.formatVietnameseCurrency(): String {
    return "%,d".format(this).replace(',', '.')
}

@Composable
fun ProDetail(
    product: Product,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Image(
            painter = rememberAsyncImagePainter(product.image),
            contentDescription = "Product Photo",
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = product.category,
                color = Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${product.price.formatVietnameseCurrency()}đ",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Chi tiết sản phẩm",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Divider(modifier = Modifier.padding(vertical = 10.dp))

            DetailRow(label = "Kích cỡ", value = product.size)
            Spacer(modifier = Modifier.height(10.dp))
            DetailRow(label = "Xuất xứ", value = product.origin)
            Spacer(modifier = Modifier.height(10.dp))
            DetailRow(label = "Tình trạng", value = product.status)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, valueColor: Color = Color.Black) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray)
        Text(text = value, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CustomHeader(title: String, iconLeftResId: Int, iconRightResId: Int, navController: NavController) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = iconLeftResId),
                contentDescription = "Back",
                modifier = Modifier.size(24.dp).clickable { navController.popBackStack() }
            )
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Image(
                painter = painterResource(id = iconRightResId),
                contentDescription = "Cart",
                modifier = Modifier.size(24.dp).clickable { navController.navigate(Screen.Cart.route) }
            )
        }
        Divider(color = Color.LightGray, thickness = 1.dp)
    }
}

@Composable
fun CustomFooter(
    unitPrice: Int,
    quantity: Int,
    maxQuantity: Int,
    onQuantityChange: (Int) -> Unit,
    onAddToCart: () -> Unit,
) {
    val totalPrice = unitPrice * quantity

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(Color.White)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = "Tổng tiền", fontSize = 14.sp, color = Color.Gray)
            Text(
                text = "${totalPrice.formatVietnameseCurrency()}đ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                    .clickable { if (quantity > 1) onQuantityChange(quantity - 1) },
                contentAlignment = Alignment.Center
            ) {
                Text("-", fontSize = 16.sp, textAlign = TextAlign.Center)
            }

            Text(
                text = "$quantity",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            val isMaxReached = quantity >= maxQuantity
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(if (isMaxReached) Color.LightGray else Color.Transparent)
                    .border(1.dp, if (isMaxReached) Color.Gray else Color.Black, RoundedCornerShape(4.dp))
                    .clickable(enabled = !isMaxReached) { onQuantityChange(quantity + 1) },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 16.sp, textAlign = TextAlign.Center, color = if (isMaxReached) Color.Gray else Color.Black)
            }
        }

        Button(
            onClick = { if (quantity > 0 && maxQuantity > 0) onAddToCart() },
            enabled = quantity > 0 && maxQuantity > 0,
            modifier = Modifier.height(45.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Thêm vào giỏ")
        }
    }
}

@Composable
fun DetailScreen(navController: NavController, productId: String, viewModel: ViewModelApp = viewModel()) {
    val product by viewModel.selectedProduct

    LaunchedEffect(productId) {
        viewModel.getProductById(productId)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearSelectedProduct()
        }
    }

    var currentQuantity by remember { mutableIntStateOf(1) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CustomHeader(
                title = product?.name ?: "Đang tải...",
                iconLeftResId = R.drawable.back,
                iconRightResId = R.drawable.cart,
                navController = navController
            )
        },
        bottomBar = {
            product?.let {
                val maxQuantity = if (it.status.equals("hết hàng", ignoreCase = true)) 0 else 10
                CustomFooter(
                    unitPrice = it.price,
                    quantity = currentQuantity,
                    maxQuantity = maxQuantity,
                    onQuantityChange = { newCount ->
                        currentQuantity = newCount
                    },
                    onAddToCart = {
                        viewModel.addToCart(productId, currentQuantity)
                        Toast.makeText(context, "Đã thêm $currentQuantity sản phẩm", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        product?.let {
            ProDetail(
                product = it,
                modifier = Modifier.padding(paddingValues)
            )
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}
