package com.jarvis.ultra

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.*
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var answer: TextView
    private lateinit var status: TextView
    private lateinit var orb: JarvisOrbView
    private lateinit var input: EditText
    private var speechRecognizer: SpeechRecognizer? = null
    private val requestMic = 501
    private val requestSpeech = 502

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(2, 9, 20)
        window.navigationBarColor = Color.rgb(2, 9, 20)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val base = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(Color.rgb(3, 12, 27))
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 28f
            letterSpacing = 0.24f
            setTextColor(Color.rgb(112, 231, 255))
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "PERSONAL AI INTERFACE"
            textSize = 10f
            letterSpacing = 0.22f
            setTextColor(Color.rgb(103, 166, 194))
            gravity = Gravity.CENTER
        }
        orb = JarvisOrbView(this)
        status = TextView(this).apply {
            text = "SYSTEM READY · TAP THE MIC"
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(121, 232, 255))
            gravity = Gravity.CENTER
        }
        answer = TextView(this).apply {
            text = "Hello. I am JARVIS. Tap the microphone and speak in Hindi or English."
            textSize = 15f
            setTextColor(Color.rgb(221, 249, 255))
            setPadding(16, 18, 16, 18)
            setBackgroundColor(Color.rgb(5, 29, 48))
        }
        input = EditText(this).apply {
            hint = "Type a command..."
            setHintTextColor(Color.rgb(105, 145, 165))
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val mic = makeButton("🎙  SPEAK") { startListening() }
        val send = makeButton("SEND") { handle(input.text.toString()) }
        row.addView(mic, LinearLayout.LayoutParams(0, 54, 1f).apply { rightMargin = 8 })
        row.addView(send, LinearLayout.LayoutParams(0, 54, 1f))
        val quick = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("TIME", "YOUTUBE", "GOOGLE").forEach { label ->
            quick.addView(makeButton(label) { handle(label) },
                LinearLayout.LayoutParams(0, 46, 1f).apply { leftMargin = 4; rightMargin = 4 })
        }
        base.addView(title, matchWrap())
        base.addView(subtitle, matchWrap())
        base.addView(orb, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.1f))
        base.addView(status, matchWrap())
        base.addView(answer, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 104).apply { topMargin = 14; bottomMargin = 12 })
        base.addView(input, matchWrap())
        base.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 58).apply { topMargin = 8 })
        base.addView(quick, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 54).apply { topMargin = 8 })
        setContentView(base)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(7, 72, 108))
        setOnClickListener { action() }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            showReply("Speech recognition is not available on this device.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestMic)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS")
        }
        try {
            status.text = "LISTENING..."
            orb.listening = true
            startActivityForResult(intent, requestSpeech)
        } catch (_: Exception) {
            orb.listening = false
            showReply("Could not start voice recognition. Please try again.")
        }
    }

    @Deprecated("Legacy activity result API used for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech) {
            orb.listening = false
            if (resultCode == RESULT_OK) {
                val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                if (!spoken.isNullOrBlank()) handle(spoken)
                else showReply("I did not catch that. Please try again.")
            } else showReply("Voice input cancelled. Tap the microphone to try again.")
        }
    }

    private fun handle(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        input.setText("")
        val q = text.lowercase(Locale.ROOT)
        when {
            q.contains("time") || q.contains("समय") || q.contains("कितने बजे") ->
                showReply("The time is " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()))
            q.contains("date") || q.contains("तारीख") ->
                showReply("Today is " + SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date()))
            q.contains("youtube") || q.contains("यूट्यूब") -> {
                showReply("Opening YouTube.")
                openUrl("https://www.youtube.com")
            }
            q.contains("google") || q.contains("गूगल") || q.contains("search") -> {
                showReply("Opening Google.")
                openUrl("https://www.google.com")
            }
            q.contains("hello") || q.contains("hi") || q.contains("नमस्ते") || q.contains("हेलो") ->
                showReply("Hello! JARVIS is online. How can I help you?")
            q.contains("who are you") || q.contains("तुम कौन") ->
                showReply("I am JARVIS, your personal assistant prototype.")
            else -> showReply("I heard: $text. My basic voice controls are working. A real AI brain still needs an AI service connection.")
        }
    }

    private fun openUrl(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
        catch (_: Exception) { showReply("I could not open that link.") }
    }

    private fun showReply(text: String) {
        answer.text = text
        status.text = "JARVIS ONLINE"
        speak(text)
    }

    private fun speak(text: String) {
        if (!::tts.isInitialized) return
        val language = if (text.any { it in '\u0900'..'\u097F' }) Locale("hi", "IN") else Locale("en", "IN")
        val result = tts.setLanguage(language)
        tts.setSpeechRate(0.92f)
        tts.setPitch(0.82f)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.language = Locale.US
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) speak("JARVIS systems online.")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        speechRecognizer?.destroy()
        super.onDestroy()
    }
}

class JarvisOrbView(context: Context) : View(context) {
    var listening = false
        set(value) { field = value; invalidate() }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var angle = 0f
    private val cyan = Color.rgb(70, 225, 255)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) * 0.245f
        angle = (angle + 1.2f) % 360f
        val glow = if (listening) 90f else 55f
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(cx, cy, radius * 1.5f,
            intArrayOf(Color.WHITE, cyan, Color.rgb(4, 82, 145), Color.rgb(2, 13, 29)),
            floatArrayOf(0f, .12f, .55f, 1f), Shader.TileMode.CLAMP)
        paint.setShadowLayer(glow, 0f, 0f, cyan)
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null
        paint.clearShadowLayer()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = if (listening) Color.WHITE else cyan
        canvas.save()
        canvas.rotate(angle, cx, cy)
        canvas.drawOval(cx - radius * 1.45f, cy - radius * .38f,
            cx + radius * 1.45f, cy + radius * .38f, paint)
        canvas.restore()
        paint.strokeWidth = 1.4f
        paint.color = Color.argb(150, 35, 155, 255)
        canvas.save()
        canvas.rotate(-angle * .7f, cx, cy)
        canvas.drawOval(cx - radius * 1.7f, cy - radius * .5f,
            cx + radius * 1.7f, cy + radius * .5f, paint)
        canvas.restore()
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(cx - radius * .25f, cy - radius * .28f, radius * .08f, paint)
        postInvalidateDelayed(30)
    }
}
