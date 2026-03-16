package org.katoridao.asm_kot1041_ph64276.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import org.katoridao.asm_kot1041_ph64276.model.Product
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp
import java.util.UUID

val CATEGORIES = listOf("Thời trang", "Giày dép", "Phụ kiện")
val ORIGINS = listOf("Việt Nam", "Hà Lan", "Thái Lan", "Trung Quốc", "Đài Loan")

fun Double.formatVietnameseCurrency(): String {
    return "%,.0f".format(this).replace(',', '.')
}

@Composable
fun ManageProItem(
    item: Product,
    onEdit: (Product) -> Unit,
    onDelete: (Product) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(14.dp),
                spotColor = Color.Black.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onEdit(item) }
                )
            }
    ) {
        Image(
            painter = rememberAsyncImagePainter(item.image),
            contentDescription = item.name,
            modifier = Modifier
                .width(125.dp)
                .height(125.dp)
                .background(Color(0xFFf0f0f0)),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .height(125.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.category,
                    fontSize = 13.sp,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Column {
                Text(
                    text = "${item.price.formatVietnameseCurrency()}₫",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    text = item.status,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.status.equals("Còn hàng", ignoreCase = true)) Color(0xFF2E8B57) else Color.Red,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        IconButton(onClick = { onDelete(item) }) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageProScreen(navController: NavController, viewModel: ViewModelApp = viewModel()) {
    val products by viewModel.listProduct
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.getListProduct()
    }

    if (showAddDialog) {
        ModalAddProduct(
            onDismiss = { showAddDialog = false },
            onSave = {
                viewModel.addProduct(it)
                showAddDialog = false
            }
        )
    }

    if (showEditDialog && selectedProduct != null) {
        ModalEditProduct(
            product = selectedProduct!!,
            onDismiss = { showEditDialog = false },
            onSave = {
                viewModel.updateProduct(it)
                showEditDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onConfirm = {
                selectedProduct?.let { viewModel.deleteProduct(it.id) }
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFf8f8f8),
        topBar = {
            TopAppBar(
                title = { Text(text = "Quản lý sản phẩm", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            selectedProduct = null
                            showAddDialog = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(text = "+ Thêm", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Tìm kiếm tên sản phẩm...") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFf0f0f0),
                        unfocusedContainerColor = Color(0xFFf0f0f0),
                        disabledContainerColor = Color(0xFFf0f0f0),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 15.sp),
                    enabled = true
                )
            }
            if (products == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val filteredProducts = products?.filter {
                    it.name.contains(searchQuery, ignoreCase = true)
                }

                if (filteredProducts.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Không tìm thấy sản phẩm nào", fontSize = 16.sp, color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(filteredProducts, key = { it.id }) { item ->
                            ManageProItem(
                                item = item,
                                onEdit = {
                                    selectedProduct = it
                                    showEditDialog = true
                                },
                                onDelete = {
                                    selectedProduct = it
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModalAddProduct(
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CATEGORIES.first()) }
    var size by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf(ORIGINS.first()) }
    var status by remember { mutableStateOf("Còn hàng") }
    var image by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White)
                    .padding(20.dp)
            ) {
                Text(
                    text = "Thêm sản phẩm mới",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Column(
                    modifier = Modifier
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    TextInputField2(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Tên sản phẩm"
                    )
                    PickerGroup(
                        label = "Danh mục",
                        options = CATEGORIES,
                        selectedValue = category,
                        onSelect = { category = it }
                    )
                    TextInputField2(
                        value = size,
                        onValueChange = { size = it },
                        placeholder = "Kích thước"
                    )
                    TextInputField2(
                        value = price,
                        onValueChange = { price = it },
                        placeholder = "Giá tiền (VNĐ)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    PickerGroup(
                        label = "Xuất xứ",
                        options = ORIGINS,
                        selectedValue = origin,
                        onSelect = { origin = it }
                    )
                    PickerGroup(
                        label = "Trạng thái",
                        options = listOf("Còn hàng", "Hết hàng"),
                        selectedValue = status,
                        onSelect = { status = it }
                    )
                    TextInputField2(
                        value = image,
                        onValueChange = { image = it },
                        placeholder = "URL hình ảnh"
                    )
                }

                Row(modifier = Modifier.padding(top = 10.dp)) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFddd))
                    ) {
                        Text(text = "Hủy", fontWeight = FontWeight.Bold, color = Color(0xFF666))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val newProduct = Product(
                                id = UUID.randomUUID().toString(),
                                name = name,
                                image = image,
                                price = price.toIntOrNull() ?: 0,
                                size = size,
                                origin = origin,
                                status = status,
                                category = category
                            )
                            onSave(newProduct)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "Thêm",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModalEditProduct(
    product: Product,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf(product.name) }
    var category by remember { mutableStateOf(product.category) }
    var size by remember { mutableStateOf(product.size) }
    var price by remember { mutableStateOf(product.price.toString()) }
    var origin by remember { mutableStateOf(product.origin) }
    var status by remember { mutableStateOf(product.status) }
    var image by remember { mutableStateOf(product.image) }

    LaunchedEffect(product) {
        name = product.name
        category = product.category
        size = product.size
        price = product.price.toString()
        origin = product.origin
        status = product.status
        image = product.image
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White)
                    .padding(20.dp)
            ) {
                Text(
                    text = "Sửa sản phẩm",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Column(
                    modifier = Modifier
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    TextInputField2(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Tên sản phẩm"
                    )
                    PickerGroup(
                        label = "Danh mục",
                        options = CATEGORIES,
                        selectedValue = category,
                        onSelect = { category = it }
                    )
                    TextInputField2(
                        value = size,
                        onValueChange = { size = it },
                        placeholder = "Kích thước"
                    )
                    TextInputField2(
                        value = price,
                        onValueChange = { price = it },
                        placeholder = "Giá tiền (VNĐ)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    PickerGroup(
                        label = "Xuất xứ",
                        options = ORIGINS,
                        selectedValue = origin,
                        onSelect = { origin = it }
                    )
                    PickerGroup(
                        label = "Trạng thái",
                        options = listOf("Còn hàng", "Hết hàng"),
                        selectedValue = status,
                        onSelect = { status = it }
                    )
                    TextInputField2(
                        value = image,
                        onValueChange = { image = it },
                        placeholder = "URL hình ảnh"
                    )
                }

                Row(modifier = Modifier.padding(top = 10.dp)) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFddd))
                    ) {
                        Text(text = "Hủy", fontWeight = FontWeight.Bold, color = Color(0xFF666))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val updatedProduct = product.copy(
                                name = name,
                                image = image,
                                price = price.toIntOrNull() ?: 0,
                                size = size,
                                origin = origin,
                                status = status,
                                category = category
                            )
                            onSave(updatedProduct)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "Lưu",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TextInputField2(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(10.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFf0f0f0),
            unfocusedContainerColor = Color(0xFFf0f0f0),
            disabledContainerColor = Color(0xFFf0f0f0),
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent
        ),
        keyboardOptions = keyboardOptions
    )
}

@Composable
fun PickerGroup(
    label: String,
    options: List<String>,
    selectedValue: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.padding(bottom = 14.dp)) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFf0f0f0))
                .clickable { expanded = true }
                .padding(16.dp)
        ) {
            Text(text = selectedValue, fontSize = 15.sp)
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Xác nhận xóa") },
        text = { Text("Bạn có chắc chắn muốn xóa sản phẩm này?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Xóa")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
