package br.com.pocketfitting

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.*
import android.widget.*

internal const val BAG_ID = "bag_id"
private const val HOST = "appassets.androidplatform.net"

class FittingActivity : Activity() {
    private lateinit var bag: Bag
    private lateinit var frame: FrameLayout
    private lateinit var controls: LinearLayout
    private lateinit var status: TextView
    private lateinit var brand: PocketSplash
    private lateinit var retry: Button
    private lateinit var checkout: Button
    private var ready = false
    private val showCheckout = Runnable { checkout.visibility = View.VISIBLE }
    private var scene: WebView? = null
    private var permissionRequested = false
    private val timeout = Runnable { failed() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bag = catalog.firstOrNull { it.id == intent.getIntExtra(BAG_ID, -1) } ?: run { finish(); return }
        frame = FrameLayout(this).apply { fitsSystemWindows = true; setBackgroundColor(getColor(R.color.pocket_background)) }
        brand = PocketSplash(this)
        frame.addView(brand, FrameLayout.LayoutParams(-1, -1))
        controls = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        status = TextView(this).apply {
            setBackgroundResource(R.drawable.pocket_note)
            setTextColor(getColor(R.color.pocket_ink))
            textSize = 15f
            setPadding(dp(14), dp(10), dp(14), dp(10))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        controls.addView(Button(this).apply { setText(R.string.back); setOnClickListener { finish() } },
            LinearLayout.LayoutParams(-2, -2))
        controls.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        retry = Button(this).apply {
            setText(R.string.ar_retry)
            visibility = View.GONE
            setOnClickListener { openCamera() }
        }
        controls.addView(retry, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        frame.addView(controls, FrameLayout.LayoutParams(-1, -2, Gravity.TOP).apply {
            setMargins(dp(12), dp(10), dp(12), 0)
        })
        checkout = Button(this).apply {
            setText(R.string.shop_now)
            visibility = View.GONE
            setOnClickListener {
                startActivity(android.content.Intent(context, CheckoutActivity::class.java).putExtra(BAG_ID, bag.id))
                finish()
            }
        }
        frame.addView(checkout, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            setMargins(dp(24), 0, dp(24), dp(16))
        })
        setContentView(frame)
    }

    override fun onStart() {
        super.onStart()
        if (!isFinishing && !permissionRequested) openCamera()
    }

    private fun openCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            loadScene()
        } else {
            status.visibility = View.VISIBLE
            status.setText(R.string.camera_prompt)
            retry.visibility = View.GONE
            permissionRequested = true
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 1)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode != 1) return
        permissionRequested = false
        if (results.firstOrNull() == PackageManager.PERMISSION_GRANTED) loadScene()
        else failed(R.string.camera_denied)
    }

    private fun loadScene() {
        closeScene()
        retry.visibility = View.GONE
        brand.visibility = View.VISIBLE
        status.visibility = View.VISIBLE
        status.text = getString(R.string.ar_loading, bag.name)
        val web = WebView(this)
        scene = web
        web.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = false
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val uri = request.url
                if (uri.scheme in listOf("blob", "data")) return null
                val path = uri.path.orEmpty().removePrefix("/")
                if (uri.scheme == "https" && uri.host == HOST && ".." !in path &&
                    (path.startsWith("ar/") || path == "models/purse-${bag.id}.glb")) {
                    val mime = when (path.substringAfterLast('.')) {
                        "html" -> "text/html"
                        "js" -> "application/javascript"
                        "glb" -> "model/gltf-binary"
                        else -> "application/octet-stream"
                    }
                    try { return WebResourceResponse(mime, null, assets.open(path)) }
                    catch (_: java.io.IOException) { /* Missing asset */ }
                }
                return WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), null)
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                if (scene === web && request.origin.host == HOST && request.origin.scheme == "https" &&
                    PermissionRequest.RESOURCE_VIDEO_CAPTURE in request.resources &&
                    checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
                    request.grant(arrayOf(PermissionRequest.RESOURCE_VIDEO_CAPTURE))
                else request.deny()
            }
        }
        web.addJavascriptInterface(object {
            @JavascriptInterface fun state(value: String) = runOnUiThread {
                if (scene !== web) return@runOnUiThread
                if (!ready && value in listOf("ready", "found", "lost")) {
                    brand.visibility = View.GONE
                    ready = true
                    frame.postDelayed(showCheckout, 20000)
                }
                when (value) {
                    "ready", "lost" -> {
                        frame.removeCallbacks(timeout)
                        status.setText(R.string.ar_find_marker)
                    }
                    "found" -> {
                        frame.removeCallbacks(timeout)
                        status.setText(R.string.ar_gestures)
                    }
                    "error" -> failed()
                }
            }
        }, "Fitting")
        frame.addView(web, 0, FrameLayout.LayoutParams(-1, -1))
        val page = Uri.parse("https://$HOST/ar/scene.html").buildUpon()
            .appendQueryParameter("bag", bag.id.toString()).appendQueryParameter("scale", bag.scale)
            .appendQueryParameter("ambient", bag.ambient.toString())
            .appendQueryParameter("directional", bag.directional.toString()).build()
        frame.postDelayed(timeout, 45000)
        web.loadUrl(page.toString())
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun failed(message: Int? = null) {
        closeScene()
        brand.visibility = View.GONE
        status.visibility = if (message == null) View.GONE else View.VISIBLE
        message?.let { status.setText(it) }
        retry.visibility = View.VISIBLE
    }

    private fun closeScene() {
        ready = false
        frame.removeCallbacks(showCheckout)
        checkout.visibility = View.GONE
        frame.removeCallbacks(timeout)
        scene?.let {
            scene = null
            it.removeJavascriptInterface("Fitting")
            frame.removeView(it)
            it.stopLoading()
            it.destroy()
        }
    }

    override fun onStop() {
        if (::frame.isInitialized) closeScene()
        super.onStop()
    }
}
