package org.katoridao.asm_kot1041_ph64276.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import org.katoridao.asm_kot1041_ph64276.R
import org.katoridao.asm_kot1041_ph64276.services.RetrofitClient
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp

@Composable
fun LoginScreen(navController: NavController, viewModel: ViewModelApp = viewModel()) {

    var emailOrPhone by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()


    // Sử dụng Box để đặt hình nền (ImageBackground)
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Tương đương với ImageBackground
        Image(
            painter = painterResource(id = R.drawable.login),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Tương đương với View chứa các thành phần (styles.container)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 280.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chào mừng bạn
            Text(
                text = "Chào mừng bạn",
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                color = Color.Black
            )

            // Đăng nhập tài khoản
            Text(
                text = "Đăng nhập tài khoản",
                modifier = Modifier.padding(vertical = 10.dp),
                fontSize = 25.sp,
                color = Color.Black
            )

            // Input Fields
            OutlinedTextField(
                value = emailOrPhone,
                onValueChange = { txt -> emailOrPhone = txt },
                placeholder = { Text("Nhập email và số điện thoại") },
                modifier = Modifier
                    .width(350.dp)
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.Gray,
                ),
                singleLine = true
            )
            OutlinedTextField(
                value = passwordInput,
                onValueChange = { txt -> passwordInput = txt },
                placeholder = { Text("Mật khẩu") },
                modifier = Modifier
                    .width(350.dp)
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.Gray,
                ),
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Text(
                        text = if (passwordVisible) "Ẩn" else "Hiện",
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                    )
                }
            )

            // Remember Account & Forgot Password Section
            Row(
                modifier = Modifier
                    .width(350.dp)
                    .padding(top = 10.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Forgot password?
                Text(
                    text = "Forgot password?",
                )
            }

            // Nút Đăng nhập (TouchableOpacity)
            Button(
                onClick = {
                    if (emailOrPhone.isBlank() || passwordInput.isBlank()) {
                        Toast.makeText(context, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    coroutineScope.launch {
                        try {
                            val users = RetrofitClient.instance.getUsers()
                            val user = users.find { (it.email == emailOrPhone.trim() || it.phone == emailOrPhone.trim()) && it.password == passwordInput.trim() }
                            if (user != null) {
                                viewModel.loginUser(user)
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, "Sai thông tin đăng nhập", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier
                    .width(350.dp)
            ) {
                Text(
                    text = "Đăng nhập",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(35.dp))

            // Chuyển sang màn hình Đăng ký
            Row {
                Text(text = "Bạn không có tài khoản? ")
                Text(
                    text = "Tạo tài khoản",
                    color = Color.Green,
                    modifier = Modifier.clickable {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
        }
    }
}
