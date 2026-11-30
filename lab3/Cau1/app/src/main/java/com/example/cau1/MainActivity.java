package com.example.cau1;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter filter;
    private TextView tvContent;

    private boolean isRegistered = false;

    private static final int SMS_PERMISSION_CODE = 100;

    // Xử lý khi có tin nhắn đến
    private void processReceive(
            Context context, Intent intent) {

        Toast.makeText(
                context,
                getString(R.string.you_have_a_new_message),
                Toast.LENGTH_LONG
        ).show();

        SmsMessage[] smsMessages =
                Telephony.Sms.Intents
                        .getMessagesFromIntent(intent);

        if (smsMessages == null ||
                smsMessages.length == 0) {
            return;
        }

        String sender =
                smsMessages[0].getDisplayOriginatingAddress();

        StringBuilder messageBody = new StringBuilder();

        for (SmsMessage sms : smsMessages) {
            messageBody.append(
                    sms.getDisplayMessageBody());
        }

        String content =
                "From: " + sender +
                        "\nMessage: " + messageBody;

        tvContent.setText(content);
    }

    // Khởi tạo BroadcastReceiver
    private void initBroadcastReceiver() {

        filter = new IntentFilter(
                Telephony.Sms.Intents.SMS_RECEIVED_ACTION
        );

        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(
                    Context context, Intent intent) {

                if (Telephony.Sms.Intents
                        .SMS_RECEIVED_ACTION
                        .equals(intent.getAction())) {

                    processReceive(context, intent);
                }
            }
        };
    }

    // Xin quyền nhận SMS
    private void requestSmsPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECEIVE_SMS
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.RECEIVE_SMS
                    },
                    SMS_PERMISSION_CODE
            );
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        tvContent = findViewById(R.id.tv_content);

        initBroadcastReceiver();
        requestSmsPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!isRegistered) {

            registerReceiver(
                    broadcastReceiver,
                    filter
            );

            isRegistered = true;
        }
    }

    @Override
    protected void onStop() {

        if (isRegistered) {

            unregisterReceiver(broadcastReceiver);
            isRegistered = false;
        }

        super.onStop();
    }
}
