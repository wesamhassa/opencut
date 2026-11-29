package com.zaitxcode.opencut

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AppBg = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Accent = Color(0xFFE3B75B)
private val Muted = Color(0xFF9A9DA7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WeCutHome() }
    }
}

private data class ProjectItem(val name: String, val detail: String)

@Composable
private fun WeCutHome() {
    val projects = remember { mutableStateListOf<ProjectItem>() }
    var showNewProject by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("ابدأ مشروعك الأول") }
    var pickedFileName by remember { mutableStateOf<String?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            pickedFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "ملف وسائط"
            statusMessage = "تم اختيار الملف. سيتم إضافته إلى مشروعك في مرحلة المحرر."
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = AppBg) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).background(Accent, RoundedCornerShape(15.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("W", color = AppBg, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("We Cut", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("محرّر الفيديو", color = Accent, fontSize = 13.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("0.1.0", color = Muted, fontSize = 12.sp)
                    }
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text("اصنع مقطعك القادم", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(7.dp))
                            Text("اجمع الفيديو والصوت والنصوص في مشروع واحد.", color = Muted, fontSize = 14.sp)
                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = { showNewProject = true },
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg),
                                shape = RoundedCornerShape(15.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Text("  مشروع جديد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
                item {
                    Text("أدوات سريعة", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickAction(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Accent, modifier = Modifier.size(27.dp)) },
                            title = "استيراد فيديو",
                            subtitle = "من الجهاز",
                            onClick = { mediaPicker.launch(arrayOf("video/*")) },
                        )
                        QuickAction(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Default.MusicNote, contentDescription = null, tint = Accent, modifier = Modifier.size(27.dp)) },
                            title = "استيراد صوت",
                            subtitle = "ملفات صوتية",
                            onClick = { mediaPicker.launch(arrayOf("audio/*")) },
                        )
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { mediaPicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null)
                        Text("  اختيار صورة من الجهاز")
                    }
                }
                item {
                    Column {
                        Text("مشاريعي", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        if (projects.isEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Panel),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 27.dp, horizontal = 18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(Icons.Default.Movie, contentDescription = null, tint = Muted, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text("لا توجد مشاريع حتى الآن", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("اضغط «مشروع جديد» للبدء.", color = Muted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                items(projects.size) { index ->
                    val project = projects[index]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = Accent)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(project.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(project.detail, color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
                item {
                    if (pickedFileName != null) {
                        Text("آخر ملف مختار: $pickedFileName", color = Muted, fontSize = 12.sp)
                    }
                    Text(statusMessage, color = Muted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showNewProject) {
        AlertDialog(
            onDismissRequest = { showNewProject = false },
            containerColor = Panel,
            title = { Text("مشروع جديد", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    label = { Text("اسم المشروع") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Muted,
                        cursorColor = Accent,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Muted,
                        focusedLabelColor = Accent,
                        unfocusedLabelColor = Muted,
                        focusedContainerColor = Panel,
                        unfocusedContainerColor = Panel,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = projectName.trim().ifBlank { "مشروع بدون عنوان" }
                    projects.add(0, ProjectItem(name, "مشروع جديد · لم تتم إضافة وسائط بعد"))
                    projectName = ""
                    showNewProject = false
                    statusMessage = "تم إنشاء المشروع محليًا."
                }) { Text("إنشاء", color = Accent) }
            },
            dismissButton = {
                TextButton(onClick = { showNewProject = false }) { Text("إلغاء", color = Muted) }
            },
        )
    }
}

@Composable
private fun QuickAction(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(17.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            icon()
            Spacer(Modifier.height(13.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}
