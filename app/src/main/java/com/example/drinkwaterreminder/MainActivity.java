package com.example.drinkwaterreminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.Manifest;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    // קבועים לזיהוי הערוץ וההתראה
    private static final String CHANNEL_ID = "water_reminder_channel";
    private static final int NOTIFICATION_ID = 1;

    // משתנה לניהול בקשת הרשאה
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // שלב 1: יצירת ערוץ ההתראות
        createNotificationChannel();

        // שלב 2: הגדרת מנגנון בקשת הרשאה
        setupPermissionLauncher();

        // שלב 3: חיבור הכפתור
        Button btnSend = findViewById(R.id.btnSendNotification);
        btnSend.setOnClickListener(v -> checkPermissionAndNotify());
    }

    /**
     * יצירת ערוץ התראות (Notification Channel)
     * חובה ב-Android 8.0 ומעלה!
     */
    private void createNotificationChannel() {
        // הגדרת פרטי הערוץ
        String name = "תזכורות מים";
        String description = "התראות להזכיר לך לשתות מים";
        int importance = NotificationManager.IMPORTANCE_DEFAULT;

        // יצירת הערוץ
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,  // מזהה ייחודי
                name,        // שם שיוצג למשתמש בהגדרות
                importance   // רמת חשיבות
        );
        channel.setDescription(description);

        // רישום הערוץ במערכת
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }

    /**
     * הגדרת מנגנון לטיפול בתשובת המשתמש לבקשת ההרשאה
     */
    private void setupPermissionLauncher() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        // ההרשאה אושרה - שולחים התראה
                        sendNotification();
                    } else {
                        // ההרשאה נדחתה
                        Toast.makeText(this,
                                "לא ניתן לשלוח התראות ללא הרשאה",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    /**
     * בדיקת הרשאה ושליחת התראה
     */
    private void checkPermissionAndNotify() {
        // בדיקה אם צריך לבקש הרשאה (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                // יש הרשאה - שולחים
                sendNotification();
            } else {
                // אין הרשאה - מבקשים
                requestPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            // גרסה ישנה - לא צריך הרשאה מפורשת
            sendNotification();
        }
    }

    /**
     * שליחת ההתראה בפועל
     */
    private void sendNotification() {
        // בניית ההתראה
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_water_drop)   // אייקון קטן (חובה!)
                .setContentTitle("💧 הגיע הזמן לשתות!")    // כותרת
                .setContentText("שתייה מספיקה חשובה לבריאות שלך")  // טקסט
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)  // עדיפות
                .setAutoCancel(true);  // להיעלם בלחיצה

        // שליחת ההתראה
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(NOTIFICATION_ID, builder.build());

        // הודעה למשתמש
        Toast.makeText(this, "התראה נשלחה! בדוק את שורת ההתראות",
                Toast.LENGTH_SHORT).show();
    }
}