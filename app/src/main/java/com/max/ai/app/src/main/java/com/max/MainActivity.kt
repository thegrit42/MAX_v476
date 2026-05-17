package com.max

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.max.ai.NexaEngine
import com.max.ai.ModelManager

class MainActivity : ComponentActivity() {
    
    private val tag = "MaxApp_Elite"
    private lateinit var engine: NexaEngine
    private lateinit var modelManager: ModelManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var hasStoragePermission by remember { mutableStateOf(Environment.isExternalStorageManager()) }

                    if (!hasStoragePermission) {
                        PermissionScreen(onRequestPermission = {
                            requestStoragePermission()
                        })
                    } else {
                        // Permission granted, initialize the engine!
                        InitializeMax()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // If the user returns from settings, trigger a UI recomposition
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (Environment.isExternalStorageManager()) {
                        InitializeMax()
                    } else {
                        PermissionScreen(onRequestPermission = { requestStoragePermission() })
                    }
                }
            }
        }
    }

    private fun requestStoragePermission() {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.addCategory("android.intent.category.DEFAULT")
            intent.data = Uri.parse(String.format("package:%s", applicationContext.packageName))
            startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
            startActivity(intent)
        }
    }

    @Composable
    private fun InitializeMax() {
        // Initialize the Singleton Engine safely
        engine = NexaEngine.getInstance(this)
        
        if (engine.isInitialized) {
            modelManager = ModelManager(engine)
            
            // Hardcode the absolute paths to your S25 Downloads folder
            val downloadsPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath
            modelManager.setModelPaths(
                generalPath = "$downloadsPath/general_model.gguf", // Change to your actual file name
                codePath = "$downloadsPath/code_model.gguf"        // Change to your actual file name
            )
            
            MainScreen()
        } else {
            ErrorScreen("Engine failed to initialize. Check C++ libraries.")
        }
    }
}

@Composable
fun PermissionScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Max requires raw file access to read AI models from storage.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRequestPermission) {
            Text("Grant Storage Permission")
        }
    }
}

@Composable
fun MainScreen() {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Text(text = "Storage Linked. Engine Active. AI Ready.", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun ErrorScreen(errorMessage: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("System Failure", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = errorMessage)
    }
}
