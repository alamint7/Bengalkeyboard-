package com.banglakeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("bangla_kb_prefs", Context.MODE_PRIVATE)
        val bg = Color.parseColor("#000000")
        val card = Color.parseColor("#181818")
        val btnPrimary = Color.parseColor("#3D3D3D")
        val textPrimary = Color.parseColor("#FFFFFF")
        val textSecondary = Color.parseColor("#A0A0A0")

        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(36), dp(20), dp(28))
        }
        val title = TextView(this).apply {
            text = "Bangla Keyboard"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textPrimary)
        }
        val subtitle = TextView(this).apply {
            text = "অভ্র (Avro Phonetic) • প্রভাত (Probhat) • English"
            textSize = 14f
            setTextColor(textSecondary)
            setPadding(0, dp(4), 0, dp(20))
        }
        container.addView(title)
        container.addView(subtitle)

        val setupCard = makeCard(card)
        setupCard.addView(makeSectionTitle("Setup (2 Steps)", textPrimary))
        val enableBtn = makeButton("1. Enable Keyboard", btnPrimary, textPrimary) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        val selectBtn = makeButton("2. Select Bangla Keyboard", Color.parseColor("#2A2A2A"), textPrimary) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        setupCard.addView(enableBtn)
        setupCard.addView(selectBtn)
        container.addView(setupCard)

        val prefCard = makeCard(card)
        prefCard.addView(makeSectionTitle("Settings", textPrimary))
        val vibrateSwitch = Switch(this).apply {
            text = "Key Vibration (Haptic)"
            textSize = 15f
            setTextColor(textPrimary)
            isChecked = prefs.getBoolean("vibrate", true)
            setPadding(0, dp(6), 0, dp(10))
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("vibrate", checked).apply()
            }
        }
        prefCard.addView(vibrateSwitch)
        val defaultLabel = TextView(this).apply {
            text = "Default Layout"
            textSize = 13f
            setTextColor(textSecondary)
            setPadding(0, dp(6), 0, dp(4))
        }
        prefCard.addView(defaultLabel)
        val radioGroup = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        val savedMode = prefs.getString("default_mode", "AVRO")
        val modes = listOf("AVRO" to "অভ্র", "PROBHAT" to "প্রভাত", "ENGLISH" to "EN")
        for ((key, label) in modes) {
            val rb = RadioButton(this).apply {
                text = label
                setTextColor(textPrimary)
                isChecked = savedMode == key
                setPadding(0, 0, dp(14), 0)
                setOnClickListener { prefs.edit().putString("default_mode", key).apply() }
            }
            radioGroup.addView(rb)
        }
        prefCard.addView(radioGroup)
        container.addView(prefCard)

        val testCard = makeCard(card)
        testCard.addView(makeSectionTitle("Test Keyboard", textPrimary))
        val hint = TextView(this).apply {
            text = "Avro tip: type 'ami bangla bhalobashi' → আমি বাংলা ভালোবাসি"
            textSize = 12f
            setTextColor(textSecondary)
            setPadding(0, 0, 0, dp(8))
        }
        val testBox = EditText(this).apply {
            this.hint = "Tap here to test typing..."
            setHintTextColor(textSecondary)
            setTextColor(textPrimary)
            textSize = 16f
            minHeight = dp(90)
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#0D0D0D"))
                setStroke(dp(1), Color.parseColor("#333333"))
            }
        }
        testCard.addView(hint)
        testCard.addView(testBox)
        container.addView(testCard)
        scroll.addView(container)
        setContentView(scroll)
    }

    private fun makeCard(color: Int): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(color)
                setStroke(dp(1), Color.parseColor("#2A2A2A"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
    }

    private fun makeSectionTitle(text: String, color: Int): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            setPadding(0, 0, 0, dp(10))
        }
    }

    private fun makeButton(text: String, bgColor: Int, txtColor: Int, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(txtColor)
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(bgColor)
                setStroke(dp(1), Color.parseColor("#555555"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46)
            ).apply { bottomMargin = dp(10) }
            setOnClickListener { onClick() }
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
