package org.katoridao.asm_kot1041_ph64276.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import org.katoridao.asm_kot1041_ph64276.R
import org.katoridao.asm_kot1041_ph64276.model.Product
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp

@Composable
fun ProItem(product: Product, modifier: Modifier = Modifier, navController: NavController) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                navController.navigate("Detail/${product.id}")
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Image
            Image(
                painter = rememberAsyncImagePainter(product.image),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFf0f0f0)),
                contentScale = ContentScale.Crop
            )

            // Name
            Text(
                text = product.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = Color(0xFF333333)
                ),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(top = 10.dp)
            )

            // Price
            Text(
                // Định dạng tiền tệ
                text = "${product.price.toLong().formatVietnameseCurrency()}₫",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                ),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(top = 6.dp, bottom = 10.dp)
            )
        }
    }
}

// Hàm format tiền tệ
fun Long.formatVietnameseCurrency(): String {
    return "%,d".format(this).replace(',', '.')
}
// --- Hết Component ProItem ---

@Composable
fun HomeScreen(navController: NavController, viewModel: ViewModelApp = viewModel()) {
    val products by viewModel.listProduct
    var searchQuery by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.getListProduct()
    }

    LaunchedEffect(viewModel.scrollToTop) {
        viewModel.scrollToTop.collect {
            coroutineScope.launch {
                scrollState.animateScrollTo(0)
            }
        }
    }

    val filteredProducts = products?.filter { 
        it.name.contains(searchQuery, ignoreCase = true) 
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8)) // Thêm màu nền cho toàn bộ màn hình
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Tìm kiếm sản phẩm...", color = Color.Gray) },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search Icon",
                    tint = SaddleBrown
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            singleLine = true
        )

        // Banner
        BannerSection()

        // Danh mục nổi bật (NSFW)
        if (filteredProducts == null) {
            CircularProgressIndicator(color = SaddleBrown)
        } else {
            ProductGridSection(products = filteredProducts, navController)
        }

        // Khoảng trống cuối cùng
        Spacer(modifier = Modifier.height(100.dp))
    }
}


@Composable
fun BannerSection() {
    // Tương đương với styles.banner
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(AntiqueWhite) // Changed color for a rustic feel
            .clickable {  }
    ) {
        // Banner Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center // Center content vertically
        ) {
            // Title
            Text(
                text = "Săn đồ độc,\nđậm chất riêng", // Thrift shop themed title
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = SaddleBrown, // Earthy color
                lineHeight = 30.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Hàng mới mỗi ngày →", // Thrift shop themed subtitle
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = BurlyWood // A lighter brown
            )
        }

        // Banner Image
        Image(
            painter = painterResource(id = R.drawable.thriftshop), // Bạn nên thay thế ảnh này bằng một ảnh phù hợp hơn với cửa hàng đồ cũ
            contentDescription = "Banner Image",
            modifier = Modifier
                .width(150.dp) // Adjusted width
                .fillMaxHeight(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ProductGridSection(products: List<Product>, navController: NavController) {
    // Tương đương với styles.section
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        // Section Title
        Text(
            text = "Hàng mới về", // Giữ nguyên theo code mẫu (Danh mục nổi bật)
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 15.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 2000.dp),
            contentPadding = PaddingValues(horizontal = 0.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products) { product ->
                ProItem(product = product,
                    modifier = Modifier
                        .fillMaxWidth(),
                    navController = navController
                )
            }
        }
    }
}
