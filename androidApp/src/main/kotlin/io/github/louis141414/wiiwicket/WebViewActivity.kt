package io.github.louis141414.wiiwicket

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.webkit.WebViewAssetLoader
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI

class WebViewActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private var pendingCameraRequest: PermissionRequest? = null

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val request = pendingCameraRequest
            pendingCameraRequest = null
            if (!granted || request == null) {
                request?.deny()
                return@registerForActivityResult
            }

            val videoResources = request.resources.filter {
                it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
            }.toTypedArray()
            if (videoResources.isEmpty()) request.deny() else request.grant(videoResources)
        }

    private val storagePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                showToast("Storage permission is needed to save images on this Android version.")
            }
        }

    private inner class NativeBridge {
        @JavascriptInterface
        fun saveImage(dataUrl: String, filename: String): String =
            saveImageToGallery(dataUrl, filename)

        @JavascriptInterface
        fun shareImage(dataUrl: String, filename: String): String =
            shareImageToApp(dataUrl, filename)

        @JavascriptInterface
        fun fetchImage(url: String): String = fetchImageFromNetwork(url)

        @JavascriptInterface
        fun saveFile(dataUrl: String, filename: String, mime: String): String =
            saveFileToDownloads(dataUrl, filename, mime)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WebView.setWebContentsDebuggingEnabled(false)

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView = WebView(this).apply {
            addJavascriptInterface(NativeBridge(), "WiiwicketNative")
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                mediaPlaybackRequiresUserGesture = false
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                userAgentString = settings.userAgentString + " Desktop"
                builtInZoomControls = false
                displayZoomControls = false
            }
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    val videoResources = request.resources.filter {
                        it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
                    }.toTypedArray()
                    if (videoResources.isEmpty() || pendingCameraRequest != null) {
                        request.deny()
                        return
                    }

                    if (checkSelfPermission(Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        request.grant(videoResources)
                    } else {
                        pendingCameraRequest = request
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            }
        }

        setContentView(webView)
        enterImmersiveMode()

        val restored = savedInstanceState != null &&
            webView.restoreState(savedInstanceState) != null
        if (!restored) {
            webView.loadUrl(APP_URL)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }

    private fun enterImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                )
        }
        window.statusBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.navigationBarColor = Color.TRANSPARENT
        }
    }

    private fun saveImageToGallery(dataUrl: String, filename: String): String {
        return try {
            val bytes = decodeImage(dataUrl)
            val safeName = safeFilename(filename)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveWithMediaStore(bytes, safeName)
            } else {
                saveLegacyImage(bytes, safeName)
            }
            showToast("QR code saved to your gallery.")
            "ok"
        } catch (error: Exception) {
            "error:${error.message ?: "unknown error"}"
        }
    }

    private fun saveFileToDownloads(dataUrl: String, filename: String, mime: String): String {
        return try {
            val bytes = decodeDataUrl(dataUrl)
            val safeName = safeFilename(filename, extensionForMime(mime))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveDownloadWithMediaStore(bytes, safeName, mime)
            } else {
                saveLegacyDownload(bytes, safeName)
            }
            showToast("File saved to Downloads.")
            "ok"
        } catch (error: Exception) {
            "error:${error.message ?: "unknown error"}"
        }
    }

    private fun saveDownloadWithMediaStore(bytes: ByteArray, filename: String, mime: String) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = contentResolver
        val uri = resolver.insert(
            MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            values
        ) ?: throw IllegalStateException("Could not create a Downloads entry")

        try {
            resolver.openOutputStream(uri, "w")?.use { it.write(bytes) }
                ?: throw IllegalStateException("Could not open the Downloads file")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    private fun saveLegacyDownload(bytes: ByteArray, filename: String) {
        if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            throw IllegalStateException("storage permission was not granted")
        }
        val directory = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS
        )
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Could not create the Downloads folder")
        }
        val file = File(directory, filename)
        FileOutputStream(file).use { it.write(bytes) }
        sendBroadcast(Intent(
            Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
            Uri.fromFile(file)
        ))
    }

    private fun saveWithMediaStore(bytes: ByteArray, filename: String) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/Wiiwicket")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = contentResolver
        val uri = resolver.insert(
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            values
        ) ?: throw IllegalStateException("Could not create a gallery entry")

        try {
            resolver.openOutputStream(uri, "w")?.use { it.write(bytes) }
                ?: throw IllegalStateException("Could not open the gallery image")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    private fun saveLegacyImage(bytes: ByteArray, filename: String) {
        if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            throw IllegalStateException("storage permission was not granted")
        }
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "Wiiwicket"
        )
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Could not create the Pictures folder")
        }
        FileOutputStream(File(directory, filename)).use { it.write(bytes) }
        sendBroadcast(Intent(
            Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
            Uri.fromFile(File(directory, filename))
        ))
    }

    private fun shareImageToApp(dataUrl: String, filename: String): String {
        return try {
            val bytes = decodeImage(dataUrl)
            val directory = File(cacheDir, "shared-images")
            if (!directory.exists() && !directory.mkdirs()) {
                throw IllegalStateException("Could not create the share folder")
            }
            val file = File(directory, safeFilename(filename))
            FileOutputStream(file).use { it.write(bytes) }
            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Mii QR code")
                clipData = ClipData.newRawUri("Mii QR code", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runOnUiThread {
                try {
                    startActivity(Intent.createChooser(shareIntent, "Share Mii QR code"))
                } catch (error: Exception) {
                    showToast("No sharing app is available: ${error.message}")
                }
            }
            "ok"
        } catch (error: Exception) {
            "error:${error.message ?: "unknown error"}"
        }
    }

    private fun fetchImageFromNetwork(url: String): String {
        var connection: HttpURLConnection? = null
        return try {
            val parsed = URI(url)
            require(parsed.scheme == "https" || parsed.scheme == "http") {
                "Only http(s) image URLs are supported"
            }
            require(parsed.userInfo == null) {
                "URLs containing credentials are not supported"
            }
            connection = parsed.toURL().openConnection() as HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "image/*")
            val status = connection.responseCode
            if (status !in 200..299) {
                throw IllegalStateException("Image server returned $status")
            }
            val mime = connection.contentType?.substringBefore(';')?.trim()
                ?: "image/png"
            if (!mime.startsWith("image/")) {
                throw IllegalStateException("The URL did not return an image")
            }
            val bytes = connection.inputStream.use { input ->
                readLimited(input, 20 * 1024 * 1024)
            }
            if (bytes.isEmpty()) throw IllegalStateException("The image is empty")
            "data:$mime;base64,${Base64.encodeToString(bytes, Base64.NO_WRAP)}"
        } catch (error: Exception) {
            "error:${error.message ?: "download failed"}"
        } finally {
            connection?.disconnect()
        }
    }

    private fun readLimited(input: InputStream, maxBytes: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > maxBytes) {
                throw IllegalStateException("The online image is too large (20 MB maximum)")
            }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun decodeImage(dataUrl: String): ByteArray {
        val comma = dataUrl.indexOf(',')
        require(comma > 0 && dataUrl.startsWith("data:image/")) {
            "Invalid image data"
        }
        return decodeDataUrl(dataUrl)
    }

    private fun decodeDataUrl(dataUrl: String): ByteArray {
        val comma = dataUrl.indexOf(',')
        require(comma > 0 && dataUrl.startsWith("data:")) {
            "Invalid file data"
        }
        val bytes = Base64.decode(dataUrl.substring(comma + 1), Base64.DEFAULT)
        require(bytes.isNotEmpty()) { "The file is empty" }
        return bytes
    }

    private fun extensionForMime(mime: String): String {
        return when (mime.substringBefore(';').lowercase()) {
            "application/json" -> ".json"
            "image/png" -> ".png"
            "image/jpeg" -> ".jpg"
            "application/octet-stream" -> ".bin"
            else -> ""
        }
    }

    private fun safeFilename(filename: String, defaultExtension: String = ".png"): String {
        val cleaned = filename.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "download" }
        val hasExtension = cleaned.substringAfterLast('.', "").isNotEmpty() &&
            cleaned.contains('.')
        val withExtension = if (hasExtension) cleaned else "$cleaned$defaultExtension"
        return withExtension.take(120)
    }

    private fun showToast(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        pendingCameraRequest?.deny()
        pendingCameraRequest = null
        if (::webView.isInitialized) {
            webView.removeJavascriptInterface("WiiwicketNative")
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val APP_URL =
            "https://appassets.androidplatform.net/assets/mii-creator/index.html"
    }
}
