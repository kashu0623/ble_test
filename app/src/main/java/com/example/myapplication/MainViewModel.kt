package com.example.myapplication

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel : ViewModel() {
    private val _sensorData = MutableStateFlow(SensorDataFrame())
    val sensorData: StateFlow<SensorDataFrame> = _sensorData.asStateFlow()

    val bleReceiver = BleDataReceiver { parsedData -> _sensorData.value = parsedData }

    // 친구가 헥사 코드를 주면 이 함수를 통해 테스트 진행
    fun injectDummyData(hexStringArray: List<String>) {
        hexStringArray.forEach { hexString ->
            val packet = hexStringToByteArray(hexString)
            bleReceiver.onPacketReceived(packet)
        }
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] =
                    ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
