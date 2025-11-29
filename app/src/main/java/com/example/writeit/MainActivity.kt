package com.example.writeit

import android.app.Activity
import android.app.ComponentCaller
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.writeit.model.util.ZipUtil
import com.example.writeit.ui.theme.WriteItTheme
import com.example.writeit.ui.view.NavigationView
import com.example.writeit.viewmodel.MainViewModel
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class MainActivity : FragmentActivity() {
    companion object {
        private const val REQUEST_CODE_AUTHENTICATE = 0
    }

    private val saveFileLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
            uri?.let { itUri ->
                val tmpFile = File(this.cacheDir, "tmp.zip")
                runCatching {
                    this.contentResolver.openOutputStream(uri)?.let { itOs ->
                        itOs.write(FileInputStream(tmpFile).let {
                            val ba = ByteArray(it.available())
                            it.read(ba)
                            it.close()
                            ba
                        })
                        itOs.close()
                    }
                }
            }
        }

    private val loadFileLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { itUri ->
                val tmpFile = File(this.cacheDir, "tmp.zip")
                runCatching {
                    this.contentResolver.openInputStream(uri)?.let { itOs ->
                        val ba = ByteArray(itOs.available())
                        itOs.read(ba)
                        itOs.close()
                        FileOutputStream(tmpFile).apply {
                            write(ba)
                            close()
                        }
                    }
                    ZipUtil.importCipheredZip(
                        this,
                        tmpFile
                    ) { mainViewModel.updateMessagesList(this) }
                }.onFailure {
                    ZipUtil.cancelImportCipheredZip()
                }
            } ?: run {
                ZipUtil.cancelImportCipheredZip()
            }
        }

    val biometricCallback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            println("Auth error")
            finish()
            super.onAuthenticationError(errorCode, errString)
        }

        override fun onAuthenticationFailed() {
            println("Auth failed")
            finish()
            super.onAuthenticationFailed()
        }

        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            println("Auth succeed")
            super.onAuthenticationSucceeded(result)

        }
    }

    var entered = false

    val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }

        window?.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        mainViewModel.updateUiState { itState ->
            itState.copy(
                onSaveZip = { password ->
                    val tmpFile = File(this.cacheDir, "tmp.zip")
                    ZipUtil.createCipheredZipOfFilesInDir(this, tmpFile, password)
                    saveFileLauncher.launch("notes.zip")
                },
                onOpenZip = { password ->
                    ZipUtil.sendPasswordForDecipher(password)
                    loadFileLauncher.launch(arrayOf("application/zip"))
                }
            )
        }

        // enableEdgeToEdge()
        setContent {
            WriteItTheme {
                val enteredStateValue =
                    mainViewModel.enteredState.collectAsStateWithLifecycle().value
                NavigationView(
                    mainViewModel
                )
                if (!enteredStateValue) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize(),
                        color = Color.Black
                    ) { }
                }
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        caller: ComponentCaller
    ) {
        super.onActivityResult(requestCode, resultCode, data, caller)
        when (requestCode) {
            REQUEST_CODE_AUTHENTICATE -> {
                if (resultCode != Activity.RESULT_OK) {
                    finish()
                } else {
                    entered = true
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        mainViewModel.showHideActivitySurface(hasFocus)
        if (!hasFocus) mainViewModel.cipherAllData() else mainViewModel.decipherAllData()
        super.onWindowFocusChanged(hasFocus)
    }

    override fun onPause() {
        entered = false
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (!entered) requestAuthentication()
    }

    private fun createBiometricPrompt(): BiometricPrompt {
        val executor = ContextCompat.getMainExecutor(this@MainActivity)
        val biometricPrompt = BiometricPrompt (this@MainActivity, executor, biometricCallback)
        return biometricPrompt
    }

    private fun requestAuthentication() {
        runCatching {
            val wat = createBiometricPrompt()
            wat.authenticate(BiometricPrompt.PromptInfo.Builder()
                .setAllowedAuthenticators(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .setConfirmationRequired(true)
                .setTitle("Authentication required")
                .setSubtitle("Prove you are this mobile phone owner")
                // .setDescription("Rollazo total")
                //.setNegativeButtonText("Nenaza")
                .build())
        }.onFailure {
            println("requestAuthentication - Error: ")
            it.printStackTrace()
        }
    }
}