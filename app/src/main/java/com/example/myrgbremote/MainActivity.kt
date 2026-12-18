package com.example.myrgbremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var irManager: ConsumerIrManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        irManager = getSystemService(Context.CONSUMER_IR_SERVICE) as ConsumerIrManager

        val webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.addJavascriptInterface(IRBridge(), "AndroidIR")
        webView.loadUrl("file:///android_asset/index.html")

        setContentView(webView)
    }

    inner class IRBridge {
        @JavascriptInterface
        fun sendNec(hexString: String) {
            if (!irManager.hasIrEmitter()) return

            val hexCode = java.lang.Long.decode(hexString)
            val pattern = mutableListOf<Int>()

            // NEC header pulse
            pattern.add(9000)
            pattern.add(4500)

            // Convert 32-bit hex code into microsecond pulse timings
            for (i in 31 downTo 0) {
                val bit = (hexCode shr i) and 1L
                pattern.add(562)
                pattern.add(if (bit == 1L) 1687 else 562)
            }

            // Stop pulse
            pattern.add(562)

            // Transmit at 38 kHz carrier frequency
            irManager.transmit(38000, pattern.toIntArray())
        }
    }
}