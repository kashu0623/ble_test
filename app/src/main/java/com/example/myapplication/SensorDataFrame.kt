package com.example.myapplication

data class SensorDataFrame(
        val timestamp: Int = 0,
        val temperatureCelsius: Double = 0.0,
        val batteryRaw: Int = 0,
        // 전체 배열을 텍스트로 모두 표시하기 어려우므로 배열 크기나 일부 샘플만 확인용으로 저장
        val ppgDataSize: Int = 0,
        val imuDataSize: Int = 0
)
