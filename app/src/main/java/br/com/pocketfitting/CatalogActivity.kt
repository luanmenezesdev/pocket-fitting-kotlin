package br.com.pocketfitting

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Space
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
            setBackgroundColor(getColor(R.color.pocket_background))
            if (Build.VERSION.SDK_INT >= 30) {
                setOnApplyWindowInsetsListener { view, insets ->
                    val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                    insets
                }
            }
        }
        val store = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(12), dp(10), dp(16))
        }
        store.addView(TextView(this).apply {
            setText(R.string.catalog_title)
            setBackgroundResource(R.drawable.pocket_note)
            setPadding(dp(12), dp(16), dp(12), dp(16))
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.pocket_berry))
            setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL))
        }, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(5), dp(4), dp(5), dp(12))
        })
        for (pair in catalog.chunked(2)) {
            val row = LinearLayout(this).apply { isBaselineAligned = false }
            store.addView(row)
            for (bag in pair) {
                row.addView(productCard(bag), cardColumn())
            }
            if (pair.size == 1) row.addView(Space(this), cardColumn())
        }
        scroll.addView(store)
        val root = FrameLayout(this).apply { addView(scroll) }
        if (savedInstanceState == null) {
            splash = PocketSplash(this) { scheduleSplashDismissal() }.also { root.addView(it) }
            if (Build.VERSION.SDK_INT >= 31) {
                splashScreen.setOnExitAnimationListener { systemSplash ->
                    systemSplash.remove()
                    scheduleSplashDismissal()
                }
            }
        }
        setContentView(root)
    }

    private fun scheduleSplashDismissal() {
        splash?.apply {
            removeCallbacks(dismissSplash)
            postDelayed(dismissSplash, 1100)
        }
    }

    override fun onDestroy() {
        splash?.removeCallbacks(dismissSplash)
        super.onDestroy()
    }

    private fun cardColumn() = LinearLayout.LayoutParams(0, -1, 1f).apply {
        setMargins(dp(5), dp(5), dp(5), dp(5))
    }

    private fun productCard(bag: Bag) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setBackgroundResource(R.drawable.pocket_card)
        setPadding(dp(9), dp(9), dp(9), dp(9))
        addView(ImageView(context).apply {
            setImageResource(bag.photo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(-1, dp(132)))
        addView(TextView(context).apply {
            text = bag.name
            textSize = 15f
            minLines = 2
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.pocket_ink))
        })
        addView(Space(context), LinearLayout.LayoutParams(1, 0, 1f))
        addView(TextView(context).apply {
            text = bag.price
            gravity = Gravity.CENTER
            textSize = 15f
            setTextColor(getColor(R.color.pocket_muted))
        })
        addView(Button(context).apply {
            setText(R.string.app_name)
            contentDescription = getString(R.string.try_bag, bag.name)
            setOnClickListener {
                startActivity(Intent(context, FittingActivity::class.java).putExtra(BAG_ID, bag.id))
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    }
}
