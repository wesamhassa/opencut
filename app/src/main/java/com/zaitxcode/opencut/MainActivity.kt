package com.zaitxcode.opencut

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeCutApp()
        }
    }
}

@Composable
private fun WeCutApp() {
    val background = Color(0xFF101114)
    val accent = Color(0xFFE3B75B)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .height(88.dp)
                            .background(accent, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "W",
                            color = background,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "We Cut",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "محرّر الفيديو",
                        color = accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "مساحة بسيطة لصناعة مقاطعك",
                        color = Color(0xFFB8BAC2),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = "الإصدار التأسيسي",
                    color = Color(0xFF777B86),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
