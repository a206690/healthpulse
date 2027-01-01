package com.example.a206690_subozihao_rimaniza_lab2 // 注意修改为你自己的 Package 名称

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreenLayout(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HomeScreenLayout(modifier: Modifier = Modifier) {
    // 状态管理 (State Management)
    var userName by remember { mutableStateOf("Subo Zihao") }
    var stepCount by remember { mutableStateOf(8450) }
    var inputSteps by remember { mutableStateOf("") }

    // 加上 verticalScroll 防止小屏幕下下方组件被遮挡
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 展示学号 (Lab 2 视频与作业考核要求)
        Text(
            text = "Matric No: A206690",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2563EB)
        )

        // 1. 顶部欢迎与个人信息
        HeaderSection(userName = userName)

        // 2. 核心每日步数大卡片
        BannerSection(stepCount = stepCount)

        // 3. 数据统计卡片 (Calories & Active Time)
        StatCardsSection()

        // 4. Lab 2 要求的交互输入框和按钮 (TextField + Button)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Update Tracker Data",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                // 交互组件 1：TextField 接收用户输入的步数
                OutlinedTextField(
                    value = inputSteps,
                    onValueChange = { inputSteps = it },
                    label = { Text("Enter added steps (e.g. 1000)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 交互组件 2：Button 点击后通过 State 改变动态刷新 UI
                Button(
                    onClick = {
                        val added = inputSteps.toIntOrNull() ?: 0
                        stepCount += added
                        inputSteps = "" // 点击后清空输入框
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text("Add Steps")
                }
            }
        }
    }
}

@Composable
fun HeaderSection(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "Welcome back,", fontSize = 14.sp, color = Color.Gray)
            Text(
                text = userName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF2563EB)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SZ",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun BannerSection(stepCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text(text = "Daily Goal", color = Color.LightGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$stepCount Steps",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Active Progress", color = Color(0xFF10B981), fontSize = 12.sp)
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFF38BDF8))
                .align(Alignment.BottomEnd),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "★", color = Color.White, fontSize = 18.sp)
        }
    }
}

@Composable
fun StatCardsSection() {
    Column {
        Text(
            text = "Activity Metrics",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MetricCard(title = "Calories", value = "540 kcal", tag = "🔥")
            }
            Box(modifier = Modifier.weight(1f)) {
                MetricCard(title = "Active Time", value = "45 mins", tag = "⏱️")
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, tag: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = title, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = tag, fontSize = 20.sp)
        }
    }
}
