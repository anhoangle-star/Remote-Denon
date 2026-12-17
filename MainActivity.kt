package com.example.denonm10eremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Remote hồng ngoại cho dàn Denon M10E (giao thức Denon/Sharp 15-bit, tần số 38kHz).
 *
 * Cấu trúc khung truyền Denon 15-bit:
 * - 5 bit Address (ví dụ: 0x02 cho Amp/System, 0x08 cho CD, 0x04 cho Tuner)
 * - 8 bit Command (LSB first)
 * - 2 bit Expansion (thường là 0)
 * - Nghỉ ~40ms rồi gửi lại khung đảo bit (inverted command)
 *
 * Lưu ý: Các mã command dưới đây là bộ mã tham khảo chuẩn Denon dòng Amp/CD/Tuner.
 * Nếu nút nào chưa khớp với đúng đời M10E của bạn, bạn chỉ cần sửa lại (address, command)
 * trong hàm bindDenon() tương ứng.
 */
class MainActivity : AppCompatActivity() {

    private var irManager: ConsumerIrManager? = null
    private lateinit var tvStatus: TextView

    companion object {
        // Denon 5-bit Device Addresses (tham khảo)
        private const val ADDR_AMP = 0x02   // Amply / System (Power, Volume, Mute, Source...)
        private const val ADDR_CD = 0x08    // Đầu CD
        private const val ADDR_TUNER = 0x04 // Tuner / Radio
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        irManager = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

        val hasIr = irManager?.hasIrEmitter() == true
        tvStatus.text = if (hasIr) {
            "IR sẵn sàng • Denon M10E"
        } else {
            "Không tìm thấy cổng IR phần cứng"
        }

        // System & Power
        bindDenon(R.id.btnPower, ADDR_AMP, 0xE1, "Power")
        bindDenon(R.id.btnSleep, ADDR_AMP, 0x62, "Sleep")
        bindDenon(R.id.btnMute, ADDR_AMP, 0xF0, "Mute")
        bindDenon(R.id.btnVolUp, ADDR_AMP, 0xF1, "Volume +")
        bindDenon(R.id.btnVolDown, ADDR_AMP, 0xF2, "Volume -")
        bindDenon(R.id.btnSdb, ADDR_AMP, 0xE6, "SDB / Tone")
        bindDenon(R.id.btnClock, ADDR_AMP, 0x65, "Clock / Timer")
        bindDenon(R.id.btnDisplay, ADDR_AMP, 0x60, "Display")

        // Source / Function
        bindDenon(R.id.btnSrcCd, ADDR_AMP, 0xC1, "CD")
        bindDenon(R.id.btnSrcTuner, ADDR_AMP, 0xC2, "Tuner")
        bindDenon(R.id.btnSrcMd, ADDR_AMP, 0xC5, "MD / Tape")
        bindDenon(R.id.btnSrcAux, ADDR_AMP, 0xC4, "AUX")
        bindDenon(R.id.btnBand, ADDR_TUNER, 0xE3, "Band (FM/AM)")
        bindDenon(R.id.btnMode, ADDR_TUNER, 0xE4, "Mode")

        // CD Playback
        bindDenon(R.id.btnPlay, ADDR_CD, 0xC8, "Play")
        bindDenon(R.id.btnPause, ADDR_CD, 0xCA, "Pause")
        bindDenon(R.id.btnStop, ADDR_CD, 0xC9, "Stop")
        bindDenon(R.id.btnNext, ADDR_CD, 0xC2, "Next")
        bindDenon(R.id.btnPrev, ADDR_CD, 0xC3, "Prev")
        bindDenon(R.id.btnFwd, ADDR_CD, 0xC4, "Forward")
        bindDenon(R.id.btnRew, ADDR_CD, 0xC5, "Rewind")
        bindDenon(R.id.btnOpenClose, ADDR_CD, 0xC1, "Open / Close")
        bindDenon(R.id.btnRepeat, ADDR_CD, 0xD1, "Repeat")
        bindDenon(R.id.btnRandom, ADDR_CD, 0xD2, "Random")

        // Tuning / Preset
        bindDenon(R.id.btnTuneUp, ADDR_TUNER, 0xC2, "CH / Tune +")
        bindDenon(R.id.btnTuneDown, ADDR_TUNER, 0xC3, "CH / Tune -")
        bindDenon(R.id.btnEnter, ADDR_AMP, 0x67, "Set / Enter")

        // Numpad
        bindDenon(R.id.btnNum1, ADDR_CD, 0x01, "1")
        bindDenon(R.id.btnNum2, ADDR_CD, 0x02, "2")
        bindDenon(R.id.btnNum3, ADDR_CD, 0x03, "3")
        bindDenon(R.id.btnNum4, ADDR_CD, 0x04, "4")
        bindDenon(R.id.btnNum5, ADDR_CD, 0x05, "5")
        bindDenon(R.id.btnNum6, ADDR_CD, 0x06, "6")
        bindDenon(R.id.btnNum7, ADDR_CD, 0x07, "7")
        bindDenon(R.id.btnNum8, ADDR_CD, 0x08, "8")
        bindDenon(R.id.btnNum9, ADDR_CD, 0x09, "9")
        bindDenon(R.id.btnNum0, ADDR_CD, 0x0A, "0")
        bindDenon(R.id.btnNumPlus10, ADDR_CD, 0x0B, "+10")
        bindDenon(R.id.btnClear, ADDR_CD, 0x0C, "Clear")
    }

    private fun bindDenon(viewId: Int, address5Bit: Int, command8Bit: Int, label: String) {
        findViewById<Button>(viewId).setOnClickListener {
            vibrateShort()
            sendDenon(address5Bit, command8Bit, label)
        }
    }

    private fun vibrateShort() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(25)
        }
    }

    private fun sendDenon(address5Bit: Int, command8Bit: Int, label: String) {
        val manager = irManager
        if (manager == null || !manager.hasIrEmitter()) {
            Toast.makeText(this, "Máy không có hồng ngoại (IR)", Toast.LENGTH_SHORT).show()
            return
        }
        val pattern = buildDenonPattern(address5Bit, command8Bit)
        try {
            manager.transmit(38000, pattern)
            tvStatus.text = "Đã gửi: $label"
        } catch (e: Exception) {
            tvStatus.text = "Lỗi: ${e.message}"
        }
    }

    /**
     * Tạo chuỗi xung chuẩn Denon 15-bit (LSB first).
     * Pulse = 275us, Space '0' = 775us, Space '1' = 1900us.
     * Gửi 1 khung bình thường + nghỉ ~40ms + 1 khung đảo 10 bit sau (command + expansion).
     */
    private fun buildDenonPattern(address: Int, command: Int, expansion: Int = 0): IntArray {
        val pulses = mutableListOf<Int>()

        fun appendFrame(addr: Int, cmd: Int, exp: Int) {
            // 5 bit address
            for (i in 0 until 5) {
                pulses.add(275)
                pulses.add(if (((addr shr i) and 1) == 1) 1900 else 775)
            }
            // 8 bit command
            for (i in 0 until 8) {
                pulses.add(275)
                pulses.add(if (((cmd shr i) and 1) == 1) 1900 else 775)
            }
            // 2 bit expansion
            for (i in 0 until 2) {
                pulses.add(275)
                pulses.add(if (((exp shr i) and 1) == 1) 1900 else 775)
            }
            // Trailing pulse
            pulses.add(275)
        }

        // Khung 1
        appendFrame(address and 0x1F, command and 0xFF, expansion and 0x03)
        // Khoảng nghỉ giữa 2 khung
        pulses.add(40000)
        // Khung 2 (đảo bit command và expansion)
        appendFrame(address and 0x1F, command.inv() and 0xFF, expansion.inv() and 0x03)

        return pulses.toIntArray()
    }
}
