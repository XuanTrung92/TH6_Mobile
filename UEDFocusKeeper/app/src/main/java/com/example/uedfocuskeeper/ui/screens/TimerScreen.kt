package com.example.uedfocuskeeper.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uedfocuskeeper.ui.components.CustomTimerCanvas
import com.example.uedfocuskeeper.viewmodel.TimerStatus
import com.example.uedfocuskeeper.viewmodel.TimerViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current

    // Trạng thái hiển thị Dialog thông báo hoàn thành
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    // Quan sát các luồng dữ liệu từ ViewModel
    val courseName by viewModel.courseName.collectAsStateWithLifecycle()
    val timeLeft by viewModel.timeLeftInSeconds.collectAsStateWithLifecycle()
    val totalTime by viewModel.totalTimeInSeconds.collectAsStateWithLifecycle()
    val status by viewModel.timerStatus.collectAsStateWithLifecycle()

    // Lắng nghe sự kiện finishEvent từ ViewModel để hiện Dialog
    LaunchedEffect(viewModel.finishEvent) {
        viewModel.finishEvent.collectLatest { message ->
            dialogMessage = message
            showDialog = true
        }
    }

    // Giao diện Dialog thông báo
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Chúc mừng!", fontWeight = FontWeight.Bold) },
            text = { Text(dialogMessage) },
            confirmButton = {
                Button(
                    onClick = { showDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Tuyệt vời!")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UED Focus Keeper", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        // Sử dụng AutoMirrored để tránh lỗi Deprecated
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "Xem Lịch sử"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Nhập tên môn học
            OutlinedTextField(
                value = courseName,
                onValueChange = { viewModel.updateCourseName(it) },
                label = { Text("Tên môn học") },
                placeholder = { Text("Ví dụ: Lập trình Android") },
                modifier = Modifier.fillMaxWidth(),
                enabled = status == TimerStatus.IDLE,
                singleLine = true
            )

            // Nhập thời gian tập trung
            OutlinedTextField(
                value = if (totalTime == 0) "" else (totalTime / 60).toString(),
                onValueChange = {
                    val mins = it.toIntOrNull() ?: 0
                    viewModel.updateTotalTime(mins)
                },
                label = { Text("Thời gian tập trung (phút)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = status == TimerStatus.IDLE,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Vòng tròn đếm ngược
            CustomTimerCanvas(
                timeLeftInSeconds = timeLeft,
                totalTimeInSeconds = totalTime
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Các nút điều khiển
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                when (status) {
                    TimerStatus.IDLE, TimerStatus.PAUSED -> {
                        Button(
                            onClick = { viewModel.startTimer(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        ) {
                            Text("BẮT ĐẦU", color = Color.White)
                        }
                    }
                    TimerStatus.RUNNING -> {
                        Button(
                            onClick = { viewModel.pauseTimer(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107)),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        ) {
                            Text("TẠM DỪNG", color = Color.Black)
                        }
                    }
                }

                Button(
                    onClick = { viewModel.resetTimer(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("HỦY", color = Color.White)
                }
            }
        }
    }
}