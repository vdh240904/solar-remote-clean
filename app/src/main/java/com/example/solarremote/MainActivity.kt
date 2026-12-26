package com.example.solarremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var locked = false
    private val address = 0x00

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val ir = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        if (ir?.hasIrEmitter() != true) {
            Toast.makeText(this, "Máy không có mắt IR", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnLock).setOnClickListener {
            locked = !locked
            vibrate()
            Toast.makeText(this, if (locked) "Đã khóa nút" else "Đã mở khóa", Toast.LENGTH_SHORT).show()
        }

        val map = mapOf(
            R.id.btnOn to 0x45,
            R.id.btnOff to 0x47,
            R.id.btnBrightUp to 0x09,
            R.id.btnBrightDown to 0x15,
            R.id.btnPlus to 0x16,
            R.id.btnMinus to 0x0D,
            R.id.btnMode to 0x40,
            R.id.btnAuto to 0x44,
            R.id.btn3h to 0x0C,
            R.id.btn5h to 0x18,
            R.id.btn8h to 0x5E
        )

        map.forEach { (id, cmd) ->
            findViewById<Button>(id).setOnClickListener {
                if (locked) return@setOnClickListener
                vibrate()
                ir?.takeIf { it.hasIrEmitter() }?.transmit(38000, nec(address, cmd))
            }
        }
    }

    private fun nec(addr: Int, cmd: Int): IntArray {
        val out = ArrayList<Int>(70)
        out.add(9000); out.add(4500)
        intArrayOf(addr and 0xFF, addr.inv() and 0xFF, cmd and 0xFF, cmd.inv() and 0xFF).forEach { b ->
            for (i in 0 until 8) {
                out.add(560)
                out.add(if (((b shr i) and 1) == 1) 1690 else 560)
            }
        }
        out.add(560)
        return out.toIntArray()
    }

    private fun vibrate() {
        val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(25)
        }
    }
}

