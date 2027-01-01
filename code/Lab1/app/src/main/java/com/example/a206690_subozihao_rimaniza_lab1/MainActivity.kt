package com.example.a206690_subozihao_rimaniza_lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * LAB 1 - Basic Layout with Jetpack Compose
 *
 * Part B: re-create the main screen of my Standard App (MyFitnessPal, SDG 3 theme)
 * using ONLY Row, Column, Box, Image and Text.
 *
 * That constraint is why there is no Card, no Button and no TextField here.
 * Those are Lab 2 (interaction) and Lab 3 (Material Design). Everything on this
 * screen is static: the numbers are fixed in the layout, and the "text field" and
 * the "button" are drawn with Box + border + background.
 *
 * Layout decisions:
 *   Column  - the page, because the sections run top to bottom
 *   Row     - the greeting (name + avatar) and the two metric tiles
 *   Box     - the goal card, because the star badge has to sit on top of it
 *   Image   - the small heart icon in the goal card
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    HomeScreen()
                }
            }
        }
    }
}

// Colours of my own brand (the authenticity rule: do not copy the original assets)
private val Background = Color(0xFFF1F5F9)
private val CardWhite = Color(0xFFFFFFFF)
private val BlueAccent = Color(0xFF2563EB)
private val NavyCard = Color(0xFF0F172A)
private val MintText = Color(0xFF10B981)
private val SkyBadge = Color(0xFF38BDF8)
private val InkText = Color(0xFF1E293B)
private val GreyText = Color(0xFF6B7280)

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // matric number, required for the lab check
        Text(
            text = "Matric No: A206690",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = BlueAccent
        )

        GreetingRow()

        GoalCard()

        Text(
            text = "Activity Metrics",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkText
        )

        // Row: the two tiles sit side by side, each taking half of the width
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricTile(title = "Calories", value = "540 kcal", tag = "\uD83D\uDD25", modifier = Modifier.weight(1f))
            MetricTile(title = "Active Time", value = "45 mins", tag = "\u23F1", modifier = Modifier.weight(1f))
        }

        UpdateTrackerCard()
    }
}

/** Row: the avatar belongs beside the text, not underneath it. */
@Composable
fun GreetingRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "Welcome back,", fontSize = 14.sp, color = GreyText)
            Text(
                text = "Subo Zihao",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = InkText
            )
        }

        // Box: a square container clipped into a circle, centred content
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(BlueAccent),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "SZ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

/**
 * Box: the star badge has to overlap the dark card at the bottom right.
 * A Column would place the badge below the card instead of on top of it.
 */
@Composable
fun GoalCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NavyCard)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Daily Goal", color = Color.LightGray, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Image(
                    painter = painterResource(id = R.drawable.ic_heart),
                    contentDescription = "goal icon",
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "8450 Steps",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Active Progress", color = MintText, fontSize = 12.sp)
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SkyBadge)
                .align(Alignment.BottomEnd),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "\u2605", color = Color.White, fontSize = 18.sp)
        }
    }
}

/** A tile drawn with Box + background, because Card is not allowed in Lab 1. */
@Composable
fun MetricTile(title: String, value: String, tag: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardWhite)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontSize = 12.sp, color = GreyText)
                Text(text = tag, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InkText)
        }
    }
}

/** The input area and the button, drawn statically with Box + border. */
@Composable
fun UpdateTrackerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardWhite)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Update Tracker Data",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InkText
            )

            // looks like a text field, but it is a Box with a border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(text = "Enter added steps (e.g. 1000)", fontSize = 14.sp, color = Color(0xFF94A3B8))
            }

            // looks like a button, but it is a Box with a filled background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BlueAccent),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Add Steps", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            HomeScreen()
        }
    }
}
