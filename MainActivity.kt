package dev.nexterm

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*

class MainActivity : Activity() {
    private val sessions = mutableListOf<Session>()
    private var current = 0
    private var nextId = 1
    private lateinit var out: TextView
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private lateinit var tabs: LinearLayout
    private lateinit var history: History

    private val gray = Color.parseColor("#8A8A8A")
    private val line = Color.parseColor("#2A2A2A")

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        history = History(this)
        val dp = resources.displayMetrics.density
        fun px(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.BLACK); setPadding(px(8), px(28), px(8), px(8)) }

        tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        root.addView(HorizontalScrollView(this).apply { addView(tabs) })

        out = TextView(this).apply {
            typeface = Typeface.MONOSPACE; textSize = 13f; setTextColor(Color.WHITE)
            setTextIsSelectable(true); setPadding(px(4), px(8), px(4), px(8))
        }
        scroll = ScrollView(this).apply { addView(out) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(Color.BLACK) }
        fun btn(t: String, f: () -> Unit) = TextView(this).apply {
            text = t; typeface = Typeface.MONOSPACE; textSize = 18f; setTextColor(Color.WHITE)
            setPadding(px(14), px(10), px(14), px(10)); setOnClickListener { f() }
        }
        bar.addView(btn("↑") { history.prev()?.let { input.setText(it); input.setSelection(it.length) } })
        bar.addView(btn("↓") { history.next()?.let { input.setText(it); input.setSelection(it.length) } })
        input = EditText(this).apply {
            typeface = Typeface.MONOSPACE; textSize = 14f; setTextColor(Color.WHITE); setHintTextColor(gray)
            hint = "comando"; setBackgroundColor(Color.BLACK); setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            imeOptions = EditorInfo.IME_ACTION_SEND
            setOnEditorActionListener { _, _, _ -> send(); true }
        }
        bar.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        bar.addView(btn("⏎") { send() })
        root.addView(View(this).apply { setBackgroundColor(line) }, LinearLayout.LayoutParams(-1, 1))
        root.addView(bar)
        setContentView(root)

        newSession()
    }

    private fun send() {
        val cmd = input.text.toString().trim()
        if (cmd.isEmpty()) return
        history.add(cmd); input.setText("")
        sessions[current].run(cmd)
    }

    private fun newSession() {
        val s = Session(nextId++, filesDir)
        s.buffer.append("NEXTERM 0.1 — Your terminal. Your environment.\n")
        sessions.add(s); select(sessions.size - 1)
    }

    private fun select(i: Int) {
        sessions.getOrNull(current)?.onChange = null
        current = i
        val s = sessions[i]
        s.onChange = { render() }
        render(); renderTabs()
    }

    private fun render() {
        out.text = sessions[current].buffer
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun renderTabs() {
        tabs.removeAllViews()
        val dp = resources.displayMetrics.density
        sessions.forEachIndexed { i, s ->
            tabs.addView(TextView(this).apply {
                text = "${s.id}"; typeface = Typeface.MONOSPACE; textSize = 14f
                setTextColor(if (i == current) Color.BLACK else Color.WHITE)
                setBackgroundColor(if (i == current) Color.WHITE else Color.BLACK)
                setPadding((14 * dp).toInt(), (6 * dp).toInt(), (14 * dp).toInt(), (6 * dp).toInt())
                setOnClickListener { select(i) }
                setOnLongClickListener {
                    if (sessions.size > 1) { s.close(); sessions.removeAt(i); select(minOf(current, sessions.size - 1)) }
                    true
                }
            })
        }
        tabs.addView(TextView(this).apply {
            text = "+"; typeface = Typeface.MONOSPACE; textSize = 14f; setTextColor(Color.WHITE)
            setPadding((14 * dp).toInt(), (6 * dp).toInt(), (14 * dp).toInt(), (6 * dp).toInt())
            setOnClickListener { newSession() }
        })
    }

    override fun onDestroy() { sessions.forEach { it.close() }; super.onDestroy() }
}
