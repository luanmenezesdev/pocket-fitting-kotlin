package br.com.pocketfitting

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class CheckoutActivity : Activity() {
    private lateinit var content: LinearLayout
    private var confirmed = false
    private val backToCatalog = Runnable { finish() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bag = catalog.firstOrNull { it.id == intent.getIntExtra(BAG_ID, -1) } ?: run {
            finish()
            return
        }
        val pad = dp(20)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val scroll = ScrollView(this).apply {
            fitsSystemWindows = true
            isFillViewport = true
            addView(content)
        }
        setContentView(scroll)
        if (savedInstanceState?.getBoolean("confirmed") == true) {
            confirm()
            return
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(Button(this).apply {
            setText(R.string.back)
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(-2, -2))
        header.addView(TextView(this).apply {
            setText(R.string.checkout_title)
            textSize = 24f
            setTextColor(getColor(R.color.pocket_berry))
            setTypeface(null, Typeface.BOLD)
        }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(16) })
        content.addView(header)
        content.addView(ImageView(this).apply {
            setImageResource(bag.photo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundResource(R.drawable.pocket_card)
            setPadding(pad, pad, pad, pad)
        }, LinearLayout.LayoutParams(-1, dp(250)).apply { topMargin = dp(16) })
        content.addView(TextView(this).apply {
            text = bag.name
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.pocket_ink))
            setTypeface(null, Typeface.BOLD)
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })
        content.addView(TextView(this).apply {
            text = bag.price
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.pocket_berry))
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        content.addView(Button(this).apply {
            setText(R.string.buy_now)
            setOnClickListener { confirm() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(20) })
    }

    private fun confirm() {
        confirmed = true
        content.removeAllViews()
        content.gravity = Gravity.CENTER
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundResource(R.drawable.pocket_card)
        }
        card.addView(TextView(this).apply {
            text = "✓"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.pocket_berry))
            setBackgroundResource(R.drawable.pocket_note)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(54), dp(54)))
        card.addView(TextView(this).apply {
            setText(R.string.purchase_success)
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.pocket_ink))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
        card.addView(TextView(this).apply {
            setText(R.string.purchase_redirect)
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.pocket_muted))
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        content.addView(card, LinearLayout.LayoutParams(-1, -2))
        content.postDelayed(backToCatalog, 3000)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("confirmed", confirmed)
    }

    override fun onDestroy() {
        if (::content.isInitialized) content.removeCallbacks(backToCatalog)
        super.onDestroy()
    }
}
