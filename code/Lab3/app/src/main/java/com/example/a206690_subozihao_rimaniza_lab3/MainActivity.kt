package com.example.a206690_subozihao_rimaniza_lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a206690_subozihao_rimaniza_lab3.ui.theme.A206690Theme
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Task 1：整棵 UI 树都挂在自定义主题下面
            A206690Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreenLayout(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HomeScreenLayout(modifier: Modifier = Modifier) {
    // ---------------- 状态管理（Lab 2 原有的三个） ----------------
    var userName by remember { mutableStateOf("Subo Zihao") }
    var stepCount by remember { mutableStateOf(8450) }
    var inputSteps by remember { mutableStateOf("") }

    // ---------------- Lab 3 新增：控制卡片展开/收起 ----------------
    var isExpanded by remember { mutableStateOf(false) }

    // 由 stepCount 推导出来的值，state 一变界面就跟着变
    val goal = 10000
    val calories = (stepCount * 0.064).roundToInt()
    val activeMinutes = 45 + ((stepCount - 8450).coerceAtLeast(0) / 120)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 展示学号 (Lab 2 视频与作业考核要求)
        Text(
            text = "Matric No: A206690",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // 1. 顶部欢迎与个人信息
        HeaderSection(userName = userName)

        // 2. 核心每日步数大卡片（Task 3：点击展开 + 动画）
        BannerSection(
            stepCount = stepCount,
            goal = goal,
            expanded = isExpanded,
            onToggle = { isExpanded = !isExpanded }
        )

        // 3. 数据统计卡片 (Calories & Active Time)
        StatCardsSection(calories = calories, activeMinutes = activeMinutes)

        // 4. 交互输入框和按钮 (TextField + Button)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Update Tracker Data",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // 交互组件 1：TextField 接收用户输入的步数
                OutlinedTextField(
                    value = inputSteps,
                    onValueChange = { newValue ->
                        // 只允许数字，避免输入非法内容
                        if (newValue.all { it.isDigit() }) inputSteps = newValue
                    },
                    label = { Text("Enter added steps (e.g. 1000)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // 交互组件 2：Button 点击后通过 State 改变动态刷新 UI
                Button(
                    onClick = {
                        val added = inputSteps.toIntOrNull() ?: 0
                        stepCount += added
                        inputSteps = "" // 点击后清空输入框
                    },
                    enabled = (inputSteps.toIntOrNull() ?: 0) > 0,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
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
            Text(
                text = "Welcome back,",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SZ",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * Task 2：从原来的 Box 改成 Card。
 * Task 3：整张卡可点击，点击后 isExpanded 翻转 ->
 *         animateContentSize() 把卡片高度从"收起"平滑过渡到"展开"。
 */
@Composable
fun BannerSection(
    stepCount: Int,
    goal: Int,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    // 箭头旋转动画
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "chevron"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onToggle),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.inverseSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Goal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$stepCount Steps",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.inverseOnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (stepCount >= goal) "Goal reached" else "Active Progress",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                // 展开提示箭头
                Text(
                    text = "\u25be",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f),
                    modifier = Modifier.rotate(chevron)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 右下角的小圆按钮（保留 Lab 2 的星标样式）
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "\u2605",
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontSize = 18.sp
                    )
                }
            }

            // ---- 展开后才出现的内容 ----
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                GoalRow("Daily goal", "$goal steps")
                GoalRow("Remaining", "${(goal - stepCount).coerceAtLeast(0)} steps")
                GoalRow(
                    "Progress",
                    "${((stepCount.toFloat() / goal) * 100).coerceAtMost(100f).roundToInt()} %"
                )
                GoalRow("Calories", "${(stepCount * 0.064).roundToInt()} kcal")
            }
        }
    }
}

@Composable
fun GoalRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.inverseOnSurface
        )
    }
}

@Composable
fun StatCardsSection(calories: Int, activeMinutes: Int) {
    Column {
        Text(
            text = "Activity Metrics",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MetricCard(title = "Calories", value = "$calories kcal", tag = "\uD83D\uDD25")
            }
            Box(modifier = Modifier.weight(1f)) {
                MetricCard(title = "Active Time", value = "$activeMinutes mins", tag = "\u23F1")
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, tag: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium,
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(text = tag, fontSize = 20.sp)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    A206690Theme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            HomeScreenLayout(modifier = Modifier.padding(innerPadding))
        }
    }
}
