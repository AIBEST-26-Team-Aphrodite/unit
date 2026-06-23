package fs.cty.aphrodite

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import fs.cty.aphrodite.core.shell.AppRootRoute
import fs.cty.aphrodite.core.ui.theme.AphroditeTheme
import fs.cty.aphrodite.core.utils.SnackbarManager
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinInternalApi
import org.koin.mp.KoinPlatform

class MainActivity : ComponentActivity() {
    @OptIn(KoinInternalApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var koinReady by mutableStateOf(false)

        lifecycleScope.launch {
            KoinPlatform.getKoin().let { koin ->
                koin.instanceRegistry.instances.entries
                    .sortedBy { it.key }
                    .forEach { (key, instance) ->
                        Log.d("KOIN_GRAPH", "[$key] -> ${instance.beanDefinition}")
                    }
            }

            koinReady = true
        }

        setContent {
            if (koinReady) {
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) {
                    SnackbarManager.messages.collect { event ->
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = event.duration
                        )
                    }
                }

                AphroditeTheme {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        AppRootRoute(
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

//        StrictMode.setThreadPolicy(
//            StrictMode.ThreadPolicy.Builder()
//                .detectAll()
//                .penaltyDeath()
//                .build()
//        )
}