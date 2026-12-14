package com.example.robobench.domain.engine

enum class ProtocolKind(val label: String) {
    UART("UART Serial"),
    I2C("I²C Bus"),
    SPI("SPI Bus"),
    CAN("CAN 2.0A")
}

data class SignalChannelWave(
    val name: String,
    val levels: List<Int>, // 0 or 1 per half-bit slot
    val annotations: List<Pair<Int, String>> // slot index -> label
)

data class ProtocolFrameResult(
    val title: String,
    val bitTimingSummary: String,
    val channels: List<SignalChannelWave>,
    val notes: String
)

object ProtocolEngine {

    fun buildUartFrame(byteValue: Int, baudRate: Int): ProtocolFrameResult {
        val b = byteValue and 0xFF
        val levels = mutableListOf<Int>()
        val ann = mutableListOf<Pair<Int, String>>()
        // Idle HIGH
        levels.addAll(listOf(1, 1))
        ann.add(0 to "IDLE")
        // Start bit LOW
        levels.addAll(listOf(0, 0))
        ann.add(2 to "START")
        // 8 data bits LSB first
        for (bit in 0..7) {
            val v = (b shr bit) and 1
            val slot = levels.size
            levels.addAll(listOf(v, v))
            ann.add(slot to "D$bit=$v")
        }
        // Stop bit HIGH
        val stopSlot = levels.size
        levels.addAll(listOf(1, 1, 1, 1))
        ann.add(stopSlot to "STOP")

        val bitPeriodUs = 1_000_000.0 / baudRate.coerceAtLeast(300)
        return ProtocolFrameResult(
            title = "UART 8N1 Frame (0x${b.toString(16).uppercase().padStart(2, '0')})",
            bitTimingSummary = "Baud: $baudRate bps  |  Bit period: ${String.format("%.1f", bitPeriodUs)} µs  |  10-bit Frame: ${String.format("%.1f", bitPeriodUs * 10)} µs",
            channels = listOf(SignalChannelWave("TX / RX", levels, ann)),
            notes = "UART transmits LSB first with no shared clock; transmitter and receiver baud rates must match within ~2%."
        )
    }

    fun buildI2cFrame(address7Bit: Int, dataByte: Int, isRead: Boolean): ProtocolFrameResult {
        val addr = address7Bit and 0x7F
        val data = dataByte and 0xFF
        val scl = mutableListOf<Int>()
        val sda = mutableListOf<Int>()
        val ann = mutableListOf<Pair<Int, String>>()

        // START: SDA falls while SCL HIGH
        scl.addAll(listOf(1, 1))
        sda.addAll(listOf(1, 0))
        ann.add(0 to "START")

        // 7-bit address MSB first
        for (bit in 6 downTo 0) {
            val v = (addr shr bit) and 1
            val s = scl.size
            scl.addAll(listOf(0, 1))
            sda.addAll(listOf(v, v))
            if (bit == 6 || bit == 0) ann.add(s to "A$bit")
        }
        // R/W bit
        val rw = if (isRead) 1 else 0
        ann.add(scl.size to if (isRead) "R" else "W")
        scl.addAll(listOf(0, 1))
        sda.addAll(listOf(rw, rw))

        // ACK (LOW)
        ann.add(scl.size to "ACK")
        scl.addAll(listOf(0, 1))
        sda.addAll(listOf(0, 0))

        // 4 MSB data bits shown clearly + summary
        for (bit in 7 downTo 4) {
            val v = (data shr bit) and 1
            val s = scl.size
            scl.addAll(listOf(0, 1))
            sda.addAll(listOf(v, v))
            if (bit == 7) ann.add(s to "D7..D4")
        }

        // STOP: SDA rises while SCL HIGH
        ann.add(scl.size to "STOP")
        scl.addAll(listOf(0, 1, 1))
        sda.addAll(listOf(0, 0, 1))

        return ProtocolFrameResult(
            title = "I²C Transaction (Addr 0x${addr.toString(16).uppercase()}, Data 0x${data.toString(16).uppercase()})",
            bitTimingSummary = "Mode: Standard 100 kHz / Fast 400 kHz  |  Open-Drain Pull-ups Required (4.7 kΩ)",
            channels = listOf(
                SignalChannelWave("SCL (Clock)", scl, emptyList()),
                SignalChannelWave("SDA (Data)", sda, ann)
            ),
            notes = "Data on SDA must remain stable while SCL is HIGH; transitions during SCL HIGH encode START and STOP conditions."
        )
    }

    fun buildSpiFrame(byteValue: Int, spiMode: Int): ProtocolFrameResult {
        val b = byteValue and 0xFF
        val mode = spiMode.coerceIn(0, 3)
        val cpol = (mode shr 1) and 1
        val cpha = mode and 1
        val cs = mutableListOf<Int>()
        val sclk = mutableListOf<Int>()
        val mosi = mutableListOf<Int>()
        val ann = mutableListOf<Pair<Int, String>>()

        // CS idle HIGH then pulled LOW
        cs.addAll(listOf(1, 0))
        sclk.addAll(listOf(cpol, cpol))
        mosi.addAll(listOf(0, 0))
        ann.add(0 to "CS↓")

        for (bit in 7 downTo 0) {
            val v = (b shr bit) and 1
            val s = sclk.size
            cs.addAll(listOf(0, 0))
            if (cpha == 0) {
                sclk.addAll(listOf(cpol, 1 - cpol))
            } else {
                sclk.addAll(listOf(1 - cpol, cpol))
            }
            mosi.addAll(listOf(v, v))
            ann.add(s to "B$bit=$v")
        }

        cs.addAll(listOf(1, 1))
        sclk.addAll(listOf(cpol, cpol))
        mosi.addAll(listOf(0, 0))
        ann.add(sclk.size - 2 to "CS↑")

        return ProtocolFrameResult(
            title = "SPI Mode $mode (CPOL=$cpol, CPHA=$cpha) — 0x${b.toString(16).uppercase()}",
            bitTimingSummary = "Full-Duplex Synchronous  |  Idle Clock: ${if (cpol == 1) "HIGH" else "LOW"}  |  Sample Edge: ${if (cpha == 0) "Leading" else "Trailing"}",
            channels = listOf(
                SignalChannelWave("CS (Active Low)", cs, emptyList()),
                SignalChannelWave("SCLK", sclk, emptyList()),
                SignalChannelWave("MOSI", mosi, ann)
            ),
            notes = "SPI achieves multi-MHz throughput with separate MOSI/MISO lines and per-device Chip Select (CS)."
        )
    }

    fun buildCanFrame(canId11Bit: Int, dataByte: Int): ProtocolFrameResult {
        val id = canId11Bit and 0x7FF
        val canH = mutableListOf<Int>()
        val canL = mutableListOf<Int>()
        val ann = mutableListOf<Pair<Int, String>>()

        fun pushBit(dominantZero: Boolean, label: String? = null) {
            if (label != null) ann.add(canH.size to label)
            // Dominant (0) -> CANH=HIGH, CANL=LOW; Recessive (1) -> both mid/recessive represented as 0/1 contrast
            val h = if (dominantZero) 1 else 0
            val l = if (dominantZero) 0 else 1
            canH.addAll(listOf(h, h))
            canL.addAll(listOf(l, l))
        }

        pushBit(false, "IDLE")
        pushBit(true, "SOF")
        for (bit in 5 downTo 0) {
            val isZero = ((id shr bit) and 1) == 0
            pushBit(isZero, if (bit == 5) "ID" else null)
        }
        pushBit(true, "RTR")
        pushBit(true, "DLC")
        for (bit in 3 downTo 0) {
            val isZero = ((dataByte shr bit) and 1) == 0
            pushBit(isZero, if (bit == 3) "DATA" else null)
        }
        pushBit(true, "ACK")
        pushBit(false, "EOF")

        return ProtocolFrameResult(
            title = "CAN 2.0A Standard Frame (ID 0x${id.toString(16).uppercase()})",
            bitTimingSummary = "Differential Twisted Pair (120 Ω termination each end)  |  Non-Destructive Arbitration",
            channels = listOf(
                SignalChannelWave("CAN_H", canH, ann),
                SignalChannelWave("CAN_L", canL, emptyList())
            ),
            notes = "Lower numeric CAN IDs win bus arbitration because dominant (0) bits override recessive (1) bits."
        )
    }
}
