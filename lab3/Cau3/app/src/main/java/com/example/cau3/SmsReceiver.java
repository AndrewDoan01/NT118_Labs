
package com.example.cau3;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;
import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class SmsReceiver extends BroadcastReceiver {

    public static final String SMS_FORWARD =
            "com.example.lab03_bai3.SMS_FORWARD";

    public static final String SMS_ADDRESSES =
            "sms_addresses";


    private static final String CHANNEL_ID =
            "emergency_sms_channel";

    private static final int NOTIFICATION_ID = 1001;

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager == null) return;

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Emergency SMS",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "Notifications for emergency SMS messages"
            );

            channel.enableVibration(true);

            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION
                .equals(intent.getAction())) {
            return;
        }

        SmsMessage[] messages =
                Telephony.Sms.Intents
                        .getMessagesFromIntent(intent);

        if (messages == null || messages.length == 0) {
            return;
        }

        // Ghép nội dung các phần SMS theo người gửi
        Map<String, StringBuilder> smsBySender =
                new LinkedHashMap<>();

        for (SmsMessage sms : messages) {

            String phone =
                    sms.getDisplayOriginatingAddress();

            String body =
                    sms.getDisplayMessageBody();

            if (phone == null || body == null) {
                continue;
            }

            if (!smsBySender.containsKey(phone)) {
                smsBySender.put(
                        phone, new StringBuilder());
            }

            smsBySender.get(phone).append(body);
        }

        ArrayList<String> addresses = new ArrayList<>();

        for (Map.Entry<String, StringBuilder> entry
                : smsBySender.entrySet()) {

            String phone = entry.getKey();

            String content = entry.getValue()
                    .toString().toLowerCase(
                            java.util.Locale.ROOT);

            if (!content.contains("are you ok?")) {
                continue;
            }

            Log.d("SMS_LAB",
                    "Emergency SMS from " + phone);

            addresses.add(phone);

            SmsHelper.addPending(context, phone);

            // Tự động phản hồi nếu được bật
            if (SmsHelper.isAutoResponse(context)
                    && !SmsHelper.hasAutoReplied(
                    context, phone)) {

                String response =
                        context.getString(
                                R.string.i_am_safe_and_well_worry_not);

                boolean accepted =
                        SmsHelper.sendSms(
                                context, phone, response);

                if (accepted) {
                    SmsHelper.markAutoReplied(
                            context, phone);
                    SmsHelper.removePending(
                            context, phone);
                }
            }
        }


        if (addresses.isEmpty()) {
            return;
        }

        Log.d("SMS_LAB",
                "SMS addresses: " + addresses);

        Log.d("SMS_LAB",
                "MainActivity.isRunning = "
                        + MainActivity.isRunning);

        if (!MainActivity.isRunning) {

            Log.d("SMS_LAB",
                    "Trying to launch MainActivity");

            Intent iMain = new Intent(
                    context,
                    MainActivity.class
            );

            iMain.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            iMain.putStringArrayListExtra(
                    SMS_ADDRESSES,
                    addresses
            );

            if (addresses.isEmpty()) {
                return;
            }

            Log.d("SMS_LAB",
                    "SMS addresses: " + addresses);

            if (MainActivity.isRunning) {

                Log.d("SMS_LAB",
                        "MainActivity running -> forward broadcast");

                Intent forward =
                        new Intent(SMS_FORWARD);

                forward.setPackage(
                        context.getPackageName()
                );

                forward.putStringArrayListExtra(
                        SMS_ADDRESSES,
                        addresses
                );

                context.sendBroadcast(forward);

            } else {

                Log.d("SMS_LAB",
                        "MainActivity stopped -> show heads-up notification");

                showEmergencyNotification(
                        context,
                        addresses
                );
            }

        } else {

            Log.d("SMS_LAB",
                    "Activity is running, forwarding broadcast");

            Intent forward = new Intent(SMS_FORWARD);

            forward.setPackage(context.getPackageName());

            forward.putStringArrayListExtra(
                    SMS_ADDRESSES,
                    addresses
            );

            context.sendBroadcast(forward);
        }
    }

    private void showEmergencyNotification(
            Context context,
            ArrayList<String> addresses) {

        createNotificationChannel(context);

        // Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            Log.d("SMS_LAB",
                    "POST_NOTIFICATIONS permission not granted");

            return;
        }

        // Intent mở MainActivity khi người dùng nhấn notification
        Intent openIntent =
                new Intent(context, MainActivity.class);

        openIntent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        // Truyền danh sách SĐT sang MainActivity
        openIntent.putStringArrayListExtra(
                SMS_ADDRESSES,
                addresses
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        100,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        String phoneText;

        if (addresses.size() == 1) {
            phoneText = addresses.get(0)
                    + " wants to know if you are OK";
        } else {
            phoneText = addresses.size()
                    + " people want to know if you are OK";
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_email
                        )
                        .setContentTitle(
                                "Emergency SMS received"
                        )
                        .setContentText(phoneText)

                        // High priority cho Android cũ
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )

                        // Khi click notification
                        .setContentIntent(pendingIntent)

                        // Click xong notification biến mất
                        .setAutoCancel(true)

                        // Hiển thị nội dung dài hơn nếu cần
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(phoneText)
                        );

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        manager.notify(
                NOTIFICATION_ID,
                builder.build()
        );

        Log.d("SMS_LAB",
                "Heads-up notification posted");
    }
}


