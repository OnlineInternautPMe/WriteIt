package com.example.writeit

import android.app.Activity
import android.app.ComponentCaller
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.writeit.model.util.ZipUtil
import com.example.writeit.ui.theme.WriteItTheme
import com.example.writeit.ui.view.MainView
import com.example.writeit.ui.view.NavigationView
import com.example.writeit.viewmodel.MainViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    companion object {
        private const val REQUEST_CODE_AUTHENTICATE = 0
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

        ZipUtil.createCipheredZipOfFilesInDir(this)

        // enableEdgeToEdge()
        setContent {
            WriteItTheme {
                val enteredStateValue = mainViewModel.enteredState.collectAsStateWithLifecycle().value
                NavigationView(
                    mainViewModel
                )
                if(!enteredStateValue) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize(),
                        color = Color.Black
                    ) {  }
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?, caller: ComponentCaller) {
        super.onActivityResult(requestCode, resultCode, data, caller)
        when(requestCode) {
            REQUEST_CODE_AUTHENTICATE -> {
                if(resultCode != Activity.RESULT_OK) {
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
        if(!entered) requestAuthentication()
    }

    private fun requestAuthentication() {
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val requestIntent = keyguardManager.createConfirmDeviceCredentialIntent("Authenticate yourself", "Prove you are the owner of this phone")
        startActivityForResult(requestIntent, REQUEST_CODE_AUTHENTICATE)
    }
}