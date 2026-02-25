package com.example.habby_app
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**

This service handles push notifications that come in using Firebase Cloud Messaging a Firebase "FCM" feature when the app is running

MyFirebaseMessagingService extends FirebaseMessagingService to process FCM messages and token updates
*
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    /**
    
    This function processes push notifications received from the backend when the app is in foreground
    
    onMessageReceived handles incoming FCM messages containing notification data or custom payload
    *
     */

    // called when an FCM message is received notification or data payload
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM", "Mensaje recibido de: ${remoteMessage.from}")

        // check if message contains data payload from backend
        remoteMessage.data.isNotEmpty().let {
            Log.d("FCM", "Datos: ${remoteMessage.data}")
        }

        // check if message contains notification payload to display
        remoteMessage.notification?.let {
            Log.d("FCM", "Notificación: ${it.body}")
        }
    }

    /**
    
    This function updates the FCM token when Firebase automatically refreshes device registration
    
    onNewToken receives the new FCM token and logs it for backend server synchronization
    *
     */
    // called when FCM token is generated or refreshed
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token FCM: $token")
            }
}
