package com.example.luxevistaresort;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;


public class MyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(RemoteMessage message) {
        super.onMessageReceived(message);
        String title = message.getNotification() != null
                ? message.getNotification().getTitle() : "LuxeVista";
        String body  = message.getNotification() != null
                ? message.getNotification().getBody()  : "";
        NotificationHelper.showNotification(this, title, body);
    }
}