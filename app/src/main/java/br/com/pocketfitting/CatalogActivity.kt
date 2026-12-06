package br.com.pocketfitting

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.roundToInt

class CatalogActivity : Activity() {
    private var splash: PocketSplash? = null
    private val dismissSplash = Runnable {
        splash?.let { (it.parent as? FrameLayout)?.removeView(it) }
        splash = null
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.PocketTheme)
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply {
            id = android.R.id.list
            setBackgroundColor(0xfffffaf8.toInt())
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                setOnApplyWindowInsetsListener { view, insets ->
                    val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                    insets
                }
            }
        }
        val store = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        store.addView(TextView(this).apply {
            text = "Lojinha de bolsas"
            setPadding(0, dp(8), 0, dp(10))
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(142, 64, 89))
            setTypeface(Typeface.SERIF, Typeface.BOLD)
        })
        for (pair in catalog.chunked(2)) {
            val row = LinearLayout(this)
            store.addView(row)
            for (bag in pair) {
                row.addView(productCard(bag), LinearLayout.LayoutParams(0, -2, 1f))
            }
            if (pair.size == 1) row.addView(android.widget.Space(this), LinearLayout.LayoutParams(0, 1, 1f))
        }
        scroll.addView(store)
        val root = FrameLayout(this).apply { addView(scroll) }
        if (savedInstanceState == null) {
            splash = PocketSplash(this).also {
                root.addView(it)
                it.postDelayed(dismissSplash, 900)
            }
        }
        setContentView(root)
    }

    override fun onDestroy() {
        splash?.removeCallbacks(dismissSplash)
        super.onDestroy()
    }

    private fun productCard(bag: Bag) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(6), dp(12), dp(6), dp(8))
        addView(ImageView(context).apply {
            setImageResource(bag.photo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(-1, dp(145)))
        addView(TextView(context).apply {
            text = bag.name
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(49, 37, 43))
        })
        addView(TextView(context).apply {
            text = bag.price
            textSize = 15f
        })
        addView(android.widget.Button(context).apply {
            text = "Pocket Fitting"
            isAllCaps = false
            contentDescription = "Experimentar " + bag.name
            setOnClickListener {
                startActivity(android.content.Intent(context, FittingActivity::class.java).putExtra(BAG_ID, bag.id))
            }
        })
    }
}
