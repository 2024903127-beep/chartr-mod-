package com.chartr.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.ui.theme.*

@Composable
fun OnboardingScreen(onRegister: (name: String, phone: String, age: Int) -> Unit) {
    var name  by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age   by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun validate(): Boolean {
        return when {
            name.isBlank()            -> { error = "Enter your name"; false }
            phone.length != 10        -> { error = "Enter valid 10-digit number"; false }
            age.toIntOrNull() == null -> { error = "Enter valid age"; false }
            else                      -> { error = ""; true }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(48.dp))

        // Logo
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(Green, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("chartr", fontWeight = FontWeight.Black, fontSize = 28.sp, color = TextDark)
        }

        Spacer(Modifier.height(40.dp))
        Text("Create Account", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = TextDark)
        Spacer(Modifier.height(6.dp))
        Text("Enter your details to get started", fontSize = 14.sp, color = TextGrey)
        Spacer(Modifier.height(36.dp))

        ObField(label = "Full Name", hint = "e.g. Rahul Mishra",
            icon = Icons.Outlined.Person, value = name,
            onValueChange = { name = it }, keyboardType = KeyboardType.Text)
        Spacer(Modifier.height(16.dp))

        ObField(label = "Phone Number", hint = "10-digit mobile number",
            icon = Icons.Outlined.Phone, value = phone,
            onValueChange = { if (it.length <= 10) phone = it }, keyboardType = KeyboardType.Phone)
        Spacer(Modifier.height(16.dp))

        ObField(label = "Age", hint = "Your age",
            icon = Icons.Outlined.Cake, value = age,
            onValueChange = { if (it.length <= 3) age = it }, keyboardType = KeyboardType.Number)

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(36.dp))

        Button(
            onClick = { if (validate()) onRegister(name.trim(), phone.trim(), age.toInt()) },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green)
        ) {
            Text("Get Started", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(Modifier.height(16.dp))
        Text("₹200 wallet credit on signup!", color = Green,
            fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun ObField(label: String, hint: String, icon: ImageVector, value: String,
            onValueChange: (String) -> Unit, keyboardType: KeyboardType) {
    Column {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            placeholder = { Text(hint, color = TextGrey, fontSize = 14.sp) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.size(20.dp)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green,
                unfocusedBorderColor = Divider,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}
