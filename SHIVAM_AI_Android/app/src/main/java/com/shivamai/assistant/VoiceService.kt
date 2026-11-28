package com.shivamai.assistant

import android.app.*
import android.content.Intent
import android.os.*
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceService : Service(), TextToSpeech.OnInitListener {
    private var speech: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ready = false
    private val handler = Handler(Looper.getMainLooper())
    override fun onCreate() {
        super.onCreate()
        val channel = "shivam_voice"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(channel, "SHIVAM AI Voice", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = Notification.Builder(this, channel)
            .setContentTitle("SHIVAM AI is listening")
            .setContentText("Tap to open SHIVAM AI. Stop it from the app.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true).build()
        startForeground(71, notification)
        tts = TextToSpeech(this, this)
        if (SpeechRecognizer.isRecognitionAvailable(this)) startListening()
    }
    override fun onInit(status: Int) { ready = status == TextToSpeech.SUCCESS; if (ready) tts?.language = Locale("hi", "IN") }
    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        speech?.destroy()
        speech = SpeechRecognizer.createSpeechRecognizer(this)
        speech?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { handler.postDelayed({ startListening() }, 1200) }
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) handleCommand(spoken)
                handler.postDelayed({ startListening() }, 900)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        try { speech?.startListening(i) } catch (_: Exception) { handler.postDelayed({ startListening() }, 1500) }
    }
    private fun handleCommand(raw: String) {
        val s = raw.lowercase(Locale.ROOT)
        when {
            s.contains("youtube") && (s.contains("खोल") || s.contains("open")) -> {
                val launch = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
                if (launch != null) { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); say("YouTube खोल रहा हूँ") } else say("YouTube इंस्टॉल नहीं है")
            }
            s.contains("फोन लॉक") || s.contains("lock phone") || s.contains("स्क्रीन लॉक") -> {
                val dpm = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
                val admin = android.content.ComponentName(this, LockAdminReceiver::class.java)
                if (dpm.isAdminActive(admin)) { dpm.lockNow(); say("फोन लॉक कर रहा हूँ") } else say("फोन लॉक करने के लिए ऐप में Device Admin permission चालू करें")
            }
            s.contains("स्क्रॉल") || s.contains("scroll") -> {
                ControlAccessibilityService.instance?.swipeUp()
                say("स्क्रॉल कर रहा हूँ")
            }
            s.contains("वापस") || s.contains("back") -> { ControlAccessibilityService.instance?.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK); say("वापस जा रहा हूँ") }
            else -> say("मैंने सुना: $raw। इस कमांड के लिए AI सर्वर कनेक्शन अगली इंटीग्रेशन में जोड़ना होगा।")
        }
    }
    private fun say(text: String) { if (ready) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shivam_reply") }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onDestroy() { speech?.destroy(); tts?.shutdown(); super.onDestroy() }
    override fun onBind(intent: Intent?) = null
}
