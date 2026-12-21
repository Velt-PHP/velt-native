package com.velt.nativeapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private var transport: NativePhpTransport? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rawDocument = intent.getStringExtra(DOCUMENT_INTENT_EXTRA) ?: loadEmbeddedDocument()
        if (rawDocument == null) {
            setContent {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Text("Aucun document VeltPHP n'a été fourni.")
                }
            }
            return
        }

        val document = UiProtocol.decode(rawDocument)
        setContent {
            VeltTheme(document.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    VeltDocument(document) { nodeId, event ->
                        val payload = JSONObject().put("node_id", nodeId).put("event", event).toString()
                        val activeTransport = try {
                            transport ?: JniNativePhpTransport().also { transport = it }
                        } catch (error: NativePhpTransportException) {
                            Log.e("VeltNative", "NativePHP transport is unavailable.", error)
                            return@VeltDocument
                        }
                        activeTransport.call(payload) { result ->
                            result.exceptionOrNull()?.let { Log.e("VeltNative", "PHP callback failed", it) }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        transport?.close()
        transport = null
        super.onDestroy()
    }

    private fun loadEmbeddedDocument(): String? {
        return try {
            assets.open(EMBEDDED_DOCUMENT_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: java.io.FileNotFoundException) {
            null
        } catch (error: java.io.IOException) {
            throw IllegalStateException(
                "Unable to read embedded VeltPHP UI document '$EMBEDDED_DOCUMENT_ASSET'.",
                error,
            )
        }
    }

    private companion object {
        const val DOCUMENT_INTENT_EXTRA = "velt.ui.document"
        const val EMBEDDED_DOCUMENT_ASSET = "velt-ui.json"
    }
}
