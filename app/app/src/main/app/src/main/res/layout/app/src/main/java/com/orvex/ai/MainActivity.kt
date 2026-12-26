package com.orvex.ai

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var switchMobileConnect: Switch
    private lateinit var tvStatus: TextView
    private var isMobileConnected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        switchMobileConnect = findViewById(R.id.switchMobileConnect)
        tvStatus = findViewById(R.id.tvStatus)
        val btnTestTime = findViewById<Button>(R.id.btnTestTime)
        val btnTestOnline = findViewById<Button>(R.id.btnTestOnline)

        tts = TextToSpeech(this, this)

        switchMobileConnect.setOnCheckedChangeListener { _, isChecked ->
            isMobileConnected = isChecked
            if (isChecked) {
                tvStatus.text = "Status: Mobile Connected (Active)"
                bolBoss("Orvex AI कनेक्टेड है। बोलिए क्या काम करना है?")
            } else {
                tvStatus.text = "Status: Disconnected (OFF)"
                tts.stop()
            }
        }

        btnTestTime.setOnClickListener {
            if (!isMobileConnected) {
                tvStatus.text = "पहले Mobile Connect ON करें!"
                return@setOnClickListener
            }
            val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            tvStatus.text = "Offline Reply: $timeNow"
            bolBoss("अभी $timeNow बज रहे हैं।")
        }

        btnTestOnline.setOnClickListener {
            if (!isMobileConnected) {
                tvStatus.text = "पहले Mobile Connect ON करें!"
                return@setOnClickListener
            }
            if (isInternetAvailable()) {
                tvStatus.text = "Online Mode: Internet ON hai!"
                bolBoss("इंटरनेट चालू है, ऑनलाइन काम शुरू कर रहा हूँ।")
            } else {
                tvStatus.text = "Internet OFF hai!"
                bolBoss("इंटरनेट बंद है। इस काम के लिए कृपया इंटरनेट चालू करें।")
            }
        }
    }

    private fun bolBoss(message: String) {
        tts.speak("ओके बॉस, $message", TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun isInternetAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
