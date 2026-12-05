
package com.vdgroup.belgodriver

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {

    companion object {
        private const val START_URL = "https://belgo.id/"
        private const val BELGO_HOST = "belgo.id"
    }

    private lateinit var web: WebView

    private var uploadCallback: ValueCallback<Array<Uri>>? = null
    private var geoCallback: GeolocationPermissions.Callback? = null
    private var geoOrigin: String? = null

    // Pemilih foto dan dokumen
    private val picker =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            val data = result.data

            val selected = if (result.resultCode != RESULT_OK) {
                null
            } else {
                when {
                    data?.clipData != null -> {
                        Array(data.clipData!!.itemCount) { i ->
                            data.clipData!!.getItemAt(i).uri
                        }
                    }

                    data?.data != null -> {
                        arrayOf(data.data!!)
                    }

                    else -> null
                }
            }

            uploadCallback?.onReceiveValue(selected)
            uploadCallback = null
        }

    // Permintaan izin lokasi GPS
    private val locationRequest =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { grants ->

            val allowed =
                grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            geoCallback?.invoke(geoOrigin, allowed, false)

            geoCallback = null
            geoOrigin = null
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        // Splash screen Android
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Pengaturan area status bar dan navigation bar
        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        // Membuat WebView
        web = WebView(this)

        web.setBackgroundColor(Color.WHITE)

        setContentView(web)

        // Pengaturan cookie dan sesi login
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(web, true)
        }

        // Pengaturan WebView
        web.settings.apply {

            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true

            setSupportMultipleWindows(false)
            javaScriptCanOpenWindowsAutomatically = false

            allowFileAccess = false
            allowContentAccess = true

            loadsImagesAutomatically = true
            setGeolocationEnabled(true)
        }

        // Navigasi website BELGO
        web.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {

                val host = request?.url?.host ?: return false

                return host != BELGO_HOST &&
                       host != "www.$BELGO_HOST"
            }
        }

        // Upload dokumen dan akses GPS
        web.webChromeClient = object : WebChromeClient() {

            override fun onShowFileChooser(
                view: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {

                uploadCallback?.onReceiveValue(null)
                uploadCallback = callback

                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {

                    addCategory(Intent.CATEGORY_OPENABLE)

                    type = "*/*"

                    putExtra(
                        Intent.EXTRA_MIME_TYPES,
                        arrayOf("image/*", "application/pdf")
                    )

                    putExtra(
                        Intent.EXTRA_ALLOW_MULTIPLE,
                        true
                    )
                }

                picker.launch(
                    Intent.createChooser(
                        intent,
                        "Pilih foto atau dokumen"
                    )
                )

                return true
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {

                if (
                    origin == null ||
                    Uri.parse(origin).host != BELGO_HOST
                ) {
                    callback?.invoke(origin, false, false)
                    return
                }

                val fineGranted =
                    ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                val coarseGranted =
                    ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                if (fineGranted || coarseGranted) {

                    callback?.invoke(origin, true, false)

                } else {

                    geoCallback = callback
                    geoOrigin = origin

                    locationRequest.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }

        // Tombol kembali Android
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (::web.isInitialized && web.canGoBack()) {
                        web.goBack()
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )

        // Memulihkan halaman atau membuka website
        if (savedInstanceState != null) {

            val restored = web.restoreState(savedInstanceState)

            if (restored == null) {
                web.loadUrl(START_URL)
            }

        } else {

            web.loadUrl(START_URL)
        }
    }

    // Menyimpan kondisi halaman saat aplikasi berpindah
    override fun onSaveInstanceState(outState: Bundle) {

        if (::web.isInitialized) {
            web.saveState(outState)
        }

        super.onSaveInstanceState(outState)
    }

    // Membersihkan WebView
    override fun onDestroy() {

        uploadCallback?.onReceiveValue(null)
        uploadCallback = null

        geoCallback?.invoke(geoOrigin, false, false)
        geoCallback = null
        geoOrigin = null

        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }

        super.onDestroy()
    }
}
