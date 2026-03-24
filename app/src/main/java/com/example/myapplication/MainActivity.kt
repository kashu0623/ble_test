package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SensorDataScreen(viewModel) }
    }
}

@Composable
fun SensorDataScreen(viewModel: MainViewModel) {
    val sensorData by viewModel.sensorData.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "수신된 센서 데이터", modifier = Modifier.padding(bottom = 16.dp))

        Text(text = "타임스탬프: ${sensorData.timestamp}")
        Text(text = String.format("온도: %.2f ℃", sensorData.temperatureCelsius))
        Text(text = "배터리 원시값: ${sensorData.batteryRaw}")
        Text(text = "수신된 PPG 데이터 크기: ${sensorData.ppgDataSize} bytes")
        Text(text = "수신된 IMU 데이터 크기: ${sensorData.imuDataSize} bytes")

        Spacer(modifier = Modifier.height(24.dp))

        Button(
                onClick = {
                    // TODO: 친구에게 받은 204바이트 길이의 헥사 문자열 6개를 배열로 넣습니다.
                    val dummyHex =
                            listOf(
                                    "0000...", // 첫 번째 패킷
                                    "0000..." // ... 여섯 번째 패킷까지
                            )
                    viewModel.injectDummyData(dummyHex)
                }
        ) { Text("헥사 코드 더미 데이터 테스트") }
    }
}
