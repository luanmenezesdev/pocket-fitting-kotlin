package br.com.pocketfitting

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class CheckoutActivity : Activity() {
    private lateinit var content: LinearLayout
    private var confirmed = false
    private val backToCatalog = Runnable { finish() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bag = catalog.firstOrNull { it.id == intent.getIntExtra(BAG_ID, -1) } ?: run { finish(); return }
        val pad = (24 * resources.displayMetrics.density).toInt()
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val scroll = ScrollView(this).apply { fitsSystemWindows = true; isFillViewport = true; addView(content) }
        setContentView(scroll)
        if (savedInstanceState?.getBoolean("confirmed") == true) {
            confirm()
            return
        }
        content.addView(Button(this).apply { text = "Voltar"; setOnClickListener { finish() } }, LinearLayout.LayoutParams(-2,-2))
        content.addView(TextView(this).apply {
            text = "Checkout"
            textSize = 30f
            setTypeface(Typeface.SERIF, Typeface.BOLD)
        })
        content.addView(ImageView(this).apply {
            setImageResource(bag.photo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(-1, pad * 10))
        content.addView(TextView(this).apply { text = bag.name; textSize = 22f; setTypeface(null, Typeface.BOLD) })
        content.addView(TextView(this).apply { text = bag.price; textSize = 20f; setPadding(0, pad / 2, 0, pad) })
        content.addView(Button(this).apply { text = "Comprar agora"; setOnClickListener { confirm() } })
    }

    private fun confirm() {
        confirmed = true
        content.removeAllViews()
        content.gravity = Gravity.CENTER
        content.addView(TextView(this).apply {
            gravity = Gravity.CENTER
            text = "✓"
            textSize = 48f
            setTextColor(0xff825066.toInt())
        })
        content.addView(TextView(this).apply {
            text = "Compra realizada com sucesso."
            textSize = 23f
            gravity = Gravity.CENTER
            accessibilityLiveRegion = android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE
        })
        content.addView(TextView(this).apply { text = "Redirecionando para o início…"; gravity = Gravity.CENTER })
        content.postDelayed(backToCatalog, 3000)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("confirmed", confirmed)
    }

    override fun onDestroy() {
        if (::content.isInitialized) content.removeCallbacks(backToCatalog)
        super.onDestroy()
    }
}
