package br.com.pocketfitting

import android.content.Context
import android.graphics.Canvas
import android.graphics.Typeface
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

internal class PocketSplash(
    context: Context,
    private var onFirstDraw: (() -> Unit)? = null
) : FrameLayout(context) {
    init {
        setBackgroundResource(R.drawable.splash_background)
        isClickable = true
        val logo = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), 0, dp(16), 0)
        }
        logo.addView(ImageView(context).apply {
            setImageResource(R.drawable.pocket_symbol)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(108), dp(108)))
        val lettering = Typeface.create("cursive", Typeface.NORMAL)
        val wordmark = resources.getString(R.string.app_name).split(" ", limit = 2)
        for ((index, word) in wordmark.withIndex()) {
            logo.addView(TextView(context).apply {
                text = word
                textSize = if (index == 0) 48f else 66f
                typeface = lettering
                gravity = Gravity.CENTER
                setTextColor(context.getColor(R.color.pocket_ink))
                maxLines = 1
            })
        }
        addView(logo, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        val callback = onFirstDraw
        onFirstDraw = null
        callback?.invoke()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
