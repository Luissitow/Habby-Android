package com.example.habby_app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.habby_app.Navigation.habbyNavGraph
import com.example.habby_app.ui.theme.habby_AppTheme
import com.example.habby_app.views.missions.DailyMissionsScreen
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint

/**

This class serves as the main entry point for the habby application and handles push notification setup

MainActivity initializes Firebase Cloud Messaging, requests notification permissions, and sets up the main UI navigation
*
 */

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    /**
    
    This function initializes the main activity and configures push notification services for the habby app
    
    onCreate sets up FCM subscription, requests notification permissions, and initializes the Compose UI navigation
    *
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // request notification permissions for Android 13+ devices to enable push notifications
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        // subscribe to "general" topic to receive push notifications from backend server
        FirebaseMessaging.getInstance().subscribeToTopic("general")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM", "SuscripciÃ³n exitosa al topic 'general'")
                } else {
                    Log.e("FCM", "Error al suscribirse al topic", task.exception)
                }
            }

        // retrieve FCM token for device identification and display it for testing push notifications
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }
            
            // FCM token successfully obtained
            val token = task.result
            Log.d("FCM", "Token: $token")
            Toast.makeText(baseContext, "Token: $token", Toast.LENGTH_SHORT).show()
        }

        enableEdgeToEdge()
        setContent {
            habby_AppTheme {
                habbyNavGraph()
            }
        }
    }
}

