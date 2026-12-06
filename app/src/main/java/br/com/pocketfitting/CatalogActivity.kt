package br.com.pocketfitting

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private data class Bag(val name: String, val cents: Int, val photo: Int)

private val catalog = listOf(
    Bag("Bolsa Vermelho Sangue", 14975, R.drawable.purse_5),
    Bag("Bolsa Rosé com Corrente", 18725, R.drawable.purse_6),
    Bag("Mochila Caramelo", 15500, R.drawable.purse_7),
    Bag("Bolsa Preta com Detalhes Prateados", 12000, R.drawable.purse_8),
    Bag("Bolsa Retrô", 16850, R.drawable.purse_9)
)

class CatalogActivity : Activity() {
    private val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply {
            id = android.R.id.list
            setBackgroundColor(Color.WHITE)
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
            textSize = 28f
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
        setContentView(scroll)
    }

    private fun productCard(bag: Bag) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(6), dp(18), dp(6), dp(4))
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
            text = currency.format(bag.cents / 100.0)
            textSize = 15f
        })
    }
}
