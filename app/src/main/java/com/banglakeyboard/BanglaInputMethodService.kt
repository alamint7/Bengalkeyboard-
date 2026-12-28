package com.banglakeyboard

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class BanglaInputMethodService : InputMethodService() {

    private lateinit var prefs: SharedPreferences
    private lateinit var rootContainer: LinearLayout
    private lateinit var topBar: LinearLayout
    private lateinit var previewContainer: LinearLayout
    private lateinit var rowsContainer: LinearLayout

    private var currentMode: KeyboardMode = KeyboardMode.AVRO
    private var lastTextMode: KeyboardMode = KeyboardMode.AVRO
    private var shifted: Boolean = false
    private var avroBuffer: StringBuilder = StringBuilder()

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var repeatRunnable: Runnable? = null

    private val PREFS_NAME = "bangla_kb_prefs"

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedMode = prefs.getString("default_mode", "AVRO")
        currentMode = when (savedMode) {
            "ENGLISH" -> KeyboardMode.ENGLISH
            "PROBHAT" -> KeyboardMode.PROBHAT
            else -> KeyboardMode.AVRO
        }
        lastTextMode = currentMode
    }

    override fun onCreateInputView(): View {
        rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(dp(2), dp(2), dp(2), dp(6))
        }

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(34)
            )
            setPadding(dp(4), dp(2), dp(4), dp(2))
        }

        previewContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            setPadding(dp(6), 0, dp(6), 0)
        }

        rowsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        rootContainer.addView(topBar)
        rootContainer.addView(rowsContainer)

        renderKeyboard()
        return rootContainer
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        commitAvroBuffer()
        renderKeyboard()
    }

    override fun onFinishInput() {
        commitAvroBuffer()
        super.onFinishInput()
    }

    private fun isVibrateEnabled(): Boolean = prefs.getBoolean("vibrate", true)

    private fun renderKeyboard() {
        if (!::rootContainer.isInitialized) return
        rootContainer.setBackgroundColor(Color.BLACK)
        renderTopBar()
        renderRows()
    }

    private fun renderTopBar() {
        topBar.removeAllViews()
        previewContainer.removeAllViews()

        fun makeModeChip(label: String, mode: KeyboardMode): TextView {
            val isActive = (currentMode == mode) ||
                (currentMode == KeyboardMode.SYMBOLS && lastTextMode == mode)
            return TextView(this).apply {
                text = label
                textSize = 11.5f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(if (isActive) Color.WHITE else Color.parseColor("#9A9A9A"))
                setPadding(dp(9), dp(2), dp(9), dp(2))
                background = if (isActive) make3DKey(pressed = false, active = true)
                             else GradientDrawable().apply {
                                 cornerRadius = dp(6).toFloat()
                                 setColor(Color.parseColor("#181818"))
                             }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    dp(26)
                ).apply { rightMargin = dp(4) }
                setOnClickListener {
                    vibrate()
                    switchMode(mode)
                }
            }
        }

        topBar.addView(makeModeChip("EN", KeyboardMode.ENGLISH))
        topBar.addView(makeModeChip("অভ্র", KeyboardMode.AVRO))
        topBar.addView(makeModeChip("প্রভাত", KeyboardMode.PROBHAT))

        if (currentMode == KeyboardMode.AVRO && avroBuffer.isNotEmpty()) {
            val raw = avroBuffer.toString()
            val candidates = AvroPhonetic.suggestions(raw)
            for (cand in candidates) {
                val tv = TextView(this).apply {
                    text = cand
                    textSize = 14f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    setPadding(dp(8), dp(1), dp(8), dp(1))
                    background = make3DKey(pressed = false, active = false)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(26)
                    ).apply { rightMargin = dp(5) }
                    setOnClickListener {
                        vibrate()
                        currentInputConnection?.commitText(cand, 1)
                        avroBuffer.clear()
                        renderTopBar()
                    }
                }
                previewContainer.addView(tv)
            }
            val rawView = TextView(this).apply {
                text = "($raw)"
                textSize = 11f
                setTextColor(Color.parseColor("#9A9A9A"))
            }
            previewContainer.addView(rawView)
        }

        topBar.addView(previewContainer)
    }

    private fun renderRows() {
        rowsContainer.removeAllViews()
        val rows = KeyboardLayouts.getRows(currentMode, shifted)

        for ((rowIndex, row) in rows.withIndex()) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(54)
                ).apply {
                    topMargin = dp(4)
                }
                if (rowIndex == 1) {
                    setPadding(dp(10), 0, dp(2), 0)
                } else {
                    setPadding(dp(2), 0, dp(2), 0)
                }
            }

            for (spec in row) {
                val isShiftActive = (spec.code == "SHIFT" && shifted)
                val baseBg = make3DKey(pressed = false, active = isShiftActive)
                val pressBg = make3DKey(pressed = true, active = isShiftActive)

                val keyView = TextView(this).apply {
                    text = spec.label
                    gravity = Gravity.CENTER
                    setTextSize(
                        TypedValue.COMPLEX_UNIT_SP,
                        when {
                            spec.code == "ENTER" -> 26f
                            spec.code == "BACK" -> 22f
                            spec.code == "SHIFT" -> 22f
                            spec.code == "HIDE" -> 19f
                            spec.code == "SYM" || spec.code == "BACK_MODE" -> 15f
                            spec.code == "SPACE" -> 12f
                            else -> 21f
                        }
                    )
                    typeface = Typeface.DEFAULT
                    setTextColor(
                        when {
                            spec.code == "SPACE" -> Color.parseColor("#9E9E9E")
                            else -> Color.WHITE
                        }
                    )
                    background = baseBg
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, spec.weight).apply {
                        leftMargin = dp(2)
                        rightMargin = dp(2)
                    }
                    isClickable = true
                    isFocusable = false
                }

                keyView.setOnTouchListener { v, event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            v.background = pressBg
                            vibrate()
                            if (spec.code == "BACK") {
                                handleBackspace()
                                startRepeat { handleBackspace() }
                            }
                            true
                        }
                        MotionEvent.ACTION_UP -> {
                            v.background = baseBg
                            stopRepeat()
                            if (spec.code != "BACK") {
                                handleKeyPress(spec)
                            }
                            true
                        }
                        MotionEvent.ACTION_CANCEL -> {
                            v.background = baseBg
                            stopRepeat()
                            true
                        }
                        else -> false
                    }
                }

                rowLayout.addView(keyView)
            }
            rowsContainer.addView(rowLayout)
        }
    }

    private fun make3DKey(pressed: Boolean, active: Boolean): Drawable {
        val radius = dp(8).toFloat()

        val outerShadow = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.parseColor("#0A0A0A"))
        }

        val topHighlight = GradientDrawable().apply {
            cornerRadius = radius - dp(1)
            setColor(
                when {
                    pressed -> Color.parseColor("#6E6E6E")
                    active -> Color.parseColor("#8A8A8A")
                    else -> Color.parseColor("#545454")
                }
            )
        }

        val faceColors = when {
            pressed -> intArrayOf(Color.parseColor("#525252"), Color.parseColor("#353535"))
            active -> intArrayOf(Color.parseColor("#5B5B5B"), Color.parseColor("#363636"))
            else -> intArrayOf(Color.parseColor("#3E3E3E"), Color.parseColor("#242424"), Color.parseColor("#1D1D1D"))
        }

        val keyFace = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, faceColors).apply {
            cornerRadius = radius - dp(1.5f)
            setStroke(dp(1), Color.parseColor("#141414"))
        }

        val layer = LayerDrawable(arrayOf(outerShadow, topHighlight, keyFace))
        layer.setLayerInset(1, 0, 0, 0, dp(2))
        layer.setLayerInset(2, dp(1), dp(1), dp(1), dp(3))
        return layer
    }

    private fun switchMode(mode: KeyboardMode) {
        commitAvroBuffer()
        if (mode == KeyboardMode.ENGLISH || mode == KeyboardMode.AVRO || mode == KeyboardMode.PROBHAT) {
            lastTextMode = mode
        }
        currentMode = mode
        shifted = false
        renderKeyboard()
    }

    private fun handleKeyPress(spec: KeySpec) {
        val ic = currentInputConnection ?: return
        when (spec.code) {
            "SHIFT" -> {
                shifted = !shifted
                renderRows()
            }
            "SYM" -> {
                commitAvroBuffer()
                currentMode = KeyboardMode.SYMBOLS
                shifted = false
                renderKeyboard()
            }
            "HIDE" -> {
                commitAvroBuffer()
                requestHideSelf(0)
            }
            "BACK_MODE" -> {
                currentMode = lastTextMode
                shifted = false
                renderKeyboard()
            }
            "SPACE" -> {
                if (currentMode == KeyboardMode.AVRO && avroBuffer.isNotEmpty()) {
                    commitAvroBuffer()
                }
                ic.commitText(" ", 1)
            }
            "ENTER" -> {
                if (currentMode == KeyboardMode.AVRO && avroBuffer.isNotEmpty()) {
                    commitAvroBuffer()
                }
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                    ?: EditorInfo.IME_ACTION_NONE
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(action)
                } else {
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                }
            }
            else -> {
                val out = spec.output
                if (currentMode == KeyboardMode.AVRO && out.length == 1 && out[0].isLetter()) {
                    avroBuffer.append(out)
                    val converted = AvroPhonetic.transliterate(avroBuffer.toString())
                    ic.setComposingText(converted, 1)
                    if (shifted) {
                        shifted = false
                        renderRows()
                    }
                    renderTopBar()
                } else {
                    if (currentMode == KeyboardMode.AVRO && avroBuffer.isNotEmpty()) {
                        commitAvroBuffer()
                    }
                    ic.commitText(out, 1)
                    if (shifted && (currentMode == KeyboardMode.ENGLISH || currentMode == KeyboardMode.PROBHAT)) {
                        shifted = false
                        renderRows()
                    }
                }
            }
        }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (currentMode == KeyboardMode.AVRO && avroBuffer.isNotEmpty()) {
            avroBuffer.deleteCharAt(avroBuffer.length - 1)
            if (avroBuffer.isEmpty()) {
                ic.setComposingText("", 0)
            } else {
                val converted = AvroPhonetic.transliterate(avroBuffer.toString())
                ic.setComposingText(converted, 1)
            }
            renderTopBar()
            return
        }
        val selected = ic.getSelectedText(0)
        if (selected != null && selected.isNotEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun commitAvroBuffer() {
        if (avroBuffer.isNotEmpty()) {
            val converted = AvroPhonetic.transliterate(avroBuffer.toString())
            currentInputConnection?.commitText(converted, 1)
            avroBuffer.clear()
        }
    }

    private fun startRepeat(action: () -> Unit) {
        stopRepeat()
        val runnable = object : Runnable {
            override fun run() {
                action()
                repeatHandler.postDelayed(this, 65)
            }
        }
        repeatRunnable = runnable
        repeatHandler.postDelayed(runnable, 380)
    }

    private fun stopRepeat() {
        repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
        repeatRunnable = null
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        if (!isVibrateEnabled()) return
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(16, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(16)
            }
        } catch (_: Exception) {
        }
    }

    private fun dp(value: Number): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
