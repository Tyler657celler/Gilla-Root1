package com.example.quest3utility

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val purple = Color.parseColor("#A855F7")
    private val panel = Color.parseColor("#1C0F2E")
    private val soft = Color.parseColor("#C9B8E0")
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        page.addView(text("Quest Utility", 30f, purple, true))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(list)
        page.addView(Button(this).apply {
            text = "Check again"
            isAllCaps = false
            textSize = 18f
            setTextColor(Color.BLACK)
            background = box(purple)
            setOnClickListener { refresh() }
        }, spaced(dp(56)))
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(page)
        })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        list.removeAllViews()
        listOf(Checks.device(), Checks.firmware(), Checks.adb(this), Checks.root()).forEach { r ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(14), dp(18), dp(14))
                background = box(panel)
            }
            card.addView(text(r.title, 16f, purple, false))
            card.addView(text(r.status, 22f, Color.WHITE, true))
            card.addView(text(r.details, 15f, soft, false))
            list.addView(card, spaced(LinearLayout.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun box(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(12).toFloat()
    }

    private fun spaced(height: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, height).apply { topMargin = dp(14) }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
