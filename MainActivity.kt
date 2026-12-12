package com.rudra.launcher

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null
    private val requestSpeech = 100
    private val requestMic = 101
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), requestMic)
        }
        buildHome()
    }

    private fun buildHome() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 40, 28, 40)
        }
        val title = TextView(this).apply {
            text = "रुद्र"
            textSize = 34f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "नमस्ते! बोलने के लिए Voice Command दबाएँ।"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val voice = Button(this).apply {
            text = "🎙 Voice Command"
            setOnClickListener { listen() }
        }
        val youtube = Button(this).apply {
            text = "YouTube खोलें"
            setOnClickListener { openUrl("https://www.youtube.com") }
        }
        val whatsapp = Button(this).apply {
            text = "WhatsApp खोलें"
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.whatsapp")
                if (launch != null) startActivity(launch) else say("WhatsApp इस फोन में इंस्टॉल नहीं है")
            }
        }
        val search = Button(this).apply {
            text = "Google खोज"
            setOnClickListener { openUrl("https://www.google.com") }
        }
        val torch = Button(this).apply {
            text = "टॉर्च चालू / बंद"
            setOnClickListener { toggleTorch() }
        }
        listOf(title, status, voice, youtube, whatsapp, search, torch).forEach { layout.addView(it) }
        setContentView(layout)
    }

    private fun listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), requestMic)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "रुद्र को कमांड दें")
        }
        try { startActivityForResult(intent, requestSpeech) }
        catch (_: Exception) { say("इस फोन पर वॉइस पहचान उपलब्ध नहीं है") }
    }

    @Deprecated("Use Activity Result APIs in a production app")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "आपने कहा: $spoken"
            handleCommand(spoken.lowercase(Locale.ROOT))
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("यूट्यूब") || command.contains("youtube") -> openUrl("https://www.youtube.com")
            command.contains("गूगल") || command.contains("सर्च") || command.contains("खोजो") -> {
                val q = command.replace("गूगल पर", "").replace("सर्च करो", "").replace("खोजो", "").trim()
                openUrl("https://www.google.com/search?q=" + java.net.URLEncoder.encode(q, "UTF-8"))
            }
            command.contains("व्हाट्स") || command.contains("whatsapp") -> {
                val launch = packageManager.getLaunchIntentForPackage("com.whatsapp")
                if (launch != null) startActivity(launch) else say("WhatsApp इंस्टॉल नहीं है")
            }
            command.contains("टॉर्च") || command.contains("flashlight") -> toggleTorch()
            else -> say("मैंने सुना: $command. इस कमांड का सपोर्ट अभी जोड़ा जाना बाकी है।")
        }
    }

    private fun toggleTorch() {
        try {
            val manager = getSystemService(CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId == null) { say("इस फोन में टॉर्च उपलब्ध नहीं है"); return }
            torchOn = !torchOn
            manager.setTorchMode(cameraId, torchOn)
            say(if (torchOn) "टॉर्च चालू" else "टॉर्च बंद")
        } catch (_: Exception) { say("टॉर्च नियंत्रित नहीं हो सकी") }
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
    }

    private fun say(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "rudra_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
