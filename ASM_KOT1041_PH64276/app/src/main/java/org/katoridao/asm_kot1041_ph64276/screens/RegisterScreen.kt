package org.katoridao.asm_kot1041_ph64276.screens

import android.util.Patterns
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
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import org.katoridao.asm_kot1041_ph64276.R
import org.katoridao.asm_kot1041_ph64276.model.User
import org.katoridao.asm_kot1041_ph64276.services.RetrofitClient
import java.util.UUID

@Composable
fun RegisterScreen(navController: NavController) {

    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()


    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.register),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 150.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // sign up text
            Text(
                text = "Đăng ký",
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                color = Color.Black
            )

            // create account text
            Text(
                text = "Tạo tài khoản",
                modifier = Modifier.padding(vertical = 10.dp),
                fontSize = 25.sp,
                color = Color.Black
            )

            // Input Fields
            OutlinedTextField(
                value = name,
                onValueChange = { txt -> name = txt },
                label = { Text("Họ tên") },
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
                value = email,
                onValueChange = { txt -> email = txt },
                placeholder = { Text("E-mail") },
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
                value = phone,
                onValueChange = { txt -> phone = txt },
                placeholder = { Text("Số điện thoại") },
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
                value = password,
                onValueChange = { txt -> password = txt },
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

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { txt -> confirmPassword = txt },
                placeholder = { Text("Nhập lại mật khẩu") },
                modifier = Modifier
                    .width(350.dp)
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.Gray,
                ),
                singleLine = true,
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Text(
                        text = if (confirmPasswordVisible) "Ẩn" else "Hiện",
                        modifier = Modifier.clickable { confirmPasswordVisible = !confirmPasswordVisible }
                    )
                }
            )

            // T&C Row 1
            Row(modifier = Modifier.padding(top = 10.dp)) {
                Text(text = "Để đăng ký tài khoản, bạn đồng ý ")
                Text(
                    text = "Terms &",
                )
            }

            // T&C Row 2
            Row(modifier = Modifier.padding(bottom = 10.dp)) {
                Text(
                    text = "Conditions",
                )
                Text(text = " and ")
                Text(
                    text = "Privacy Policy",
                )
            }

            // btnSignin
            Button(
                onClick = { 
                    coroutineScope.launch {
                        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                            Toast.makeText(context, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            Toast.makeText(context, "Email không hợp lệ", Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        if (password.length < 6) {
                            Toast.makeText(context, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        if (password != confirmPassword) {
                            Toast.makeText(context, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        try {
                            val users = RetrofitClient.instance.getUsers()
                            if (users.any { it.email == email }) {
                                Toast.makeText(context, "Email đã tồn tại", Toast.LENGTH_SHORT).show()
                                return@launch
                            }

                            val user = User(id = UUID.randomUUID().toString(), name = name, email = email, phone = phone, password = password)
                            val response = RetrofitClient.instance.registerUser(user)
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Đăng ký thành công", Toast.LENGTH_SHORT).show()
                                name = ""
                                email = ""
                                phone = ""
                                password = ""
                                confirmPassword = ""
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.Register.route) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, "Đăng ký thất bại", Toast.LENGTH_SHORT).show()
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
                    text = "Đăng ký",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // move to login
            Row {
                Text(text = "Bạn đã có tài khoản? ")
                Text(
                    text = "Đăng nhập",
                    color = Color.Green,
                    modifier = Modifier.clickable {
                        navController.navigate(Screen.Login.route)
                    }
                )
            }
        }
    }
}
