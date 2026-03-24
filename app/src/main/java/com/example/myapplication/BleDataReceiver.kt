package com.example.myapplication

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class BleDataReceiver(private val onFrameParsed: (SensorDataFrame) -> Unit) {
    private val frameBuffer = ByteArrayOutputStream()
    private var packetCount = 0

    companion object {
        const val PACKET_SIZE = 204
        const val PACKETS_PER_FRAME = 6
        const val BASE_FRAME_SIZE = 1212
    }

    fun onPacketReceived(packet: ByteArray) {
        if (packet.size != PACKET_SIZE) return

        val payload = packet.copyOfRange(2, PACKET_SIZE)
        frameBuffer.write(payload)
        packetCount++

        if (packetCount == PACKETS_PER_FRAME) {
            val baseFrame = frameBuffer.toByteArray()
            if (baseFrame.size == BASE_FRAME_SIZE) {
                parseBaseFrame(baseFrame)
            }
            frameBuffer.reset()
            packetCount = 0
        }
    }

    private fun parseBaseFrame(frame: ByteArray) {
        val buffer = ByteBuffer.wrap(frame).order(ByteOrder.LITTLE_ENDIAN)

        val header = buffer.short
        val ntcRaw = buffer.short.toInt() and 0xFFFF
        val timestamp = buffer.int
        val battRaw = buffer.short.toInt() and 0xFFFF
        val crc = buffer.short

        val ppgData = ByteArray(600)
        buffer.get(ppgData)

        val imuData = ByteArray(600)
        buffer.get(imuData)

        val temperatureC = convertNtcToCelsius(ntcRaw)

        // 조립 완료된 데이터를 UI 계층으로 전달
        val parsedData =
                SensorDataFrame(
                        timestamp = timestamp,
                        temperatureCelsius = temperatureC,
                        batteryRaw = battRaw,
                        ppgDataSize = ppgData.size,
                        imuDataSize = imuData.size
                )
        onFrameParsed(parsedData)
    }

    private fun convertNtcToCelsius(adcVal: Int): Double {
        if (adcVal <= 0) return 0.0
        val adcMax = 4096.0
        val rRef = 100000.0
        val r0 = 100000.0
        val t0 = 298.15
        val b = 3950.0

        val rNtc = rRef * ((adcMax / adcVal) - 1.0)
        val invT = (1.0 / t0) + (1.0 / b) * Math.log(rNtc / r0)
        return (1.0 / invT) - 273.15
    }
}
