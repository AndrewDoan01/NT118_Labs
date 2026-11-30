
package com.example.cau3;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private Switch swAutoResponse;
    private LinearLayout llButtons;
    private Button btnSafe, btnMayday;
    private ListView lvMessages;

    private ArrayList<String> requesters;
    private ArrayAdapter<String> adapter;

    private BroadcastReceiver broadcastReceiver;
    private boolean receiverRegistered = false;

    public static boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        findViewsByIds();
        initVariables();
        initBroadcastReceiver();
        handleOnClickListener();
        requestPermissionsIfNeeded();

        handleIncomingIntent(getIntent());
    }

    // 1. Ánh xạ các View
    private void findViewsByIds() {

        swAutoResponse =
                findViewById(R.id.sw_auto_response);

        llButtons =
                findViewById(R.id.ll_buttons);

        lvMessages =
                findViewById(R.id.lv_messages);

        btnSafe =
                findViewById(R.id.btn_safe);

        btnMayday =
                findViewById(R.id.btn_mayday);
    }

    // 2. Khởi tạo các biến
    private void initVariables() {

        requesters = SmsHelper.getPending(this);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                requesters
        );

        lvMessages.setAdapter(adapter);

        boolean autoResponse =
                SmsHelper.isAutoResponse(this);

        swAutoResponse.setChecked(autoResponse);

        updateButtons(autoResponse);
    }

    // 3. Hiển thị lại danh sách người gửi
    private void refreshList() {

        requesters.clear();

        requesters.addAll(
                SmsHelper.getPending(this));

        adapter.notifyDataSetChanged();
    }

    // 4. Xử lý danh sách SĐT nhận được
    private void processReceiveAddresses(
            ArrayList<String> addresses) {

        if (addresses == null) return;

        // SmsReceiver đã lưu dữ liệu.
        // Chỉ cần cập nhật ListView.
        refreshList();
    }

    // 5. Khởi tạo BroadcastReceiver thứ hai
    private void initBroadcastReceiver() {

        broadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(
                    Context context, Intent intent) {

                ArrayList<String> addresses =
                        intent.getStringArrayListExtra(
                                SmsReceiver.SMS_ADDRESSES);

                processReceiveAddresses(addresses);
            }
        };
    }

    // 6. Xử lý Button và Switch
    private void handleOnClickListener() {

        btnSafe.setOnClickListener(v -> {
            confirmReply(true);
        });

        btnMayday.setOnClickListener(v -> {
            confirmReply(false);
        });

        swAutoResponse.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {

                    @Override
                    public void onCheckedChanged(
                            CompoundButton buttonView,
                            boolean isChecked) {

                        SmsHelper.setAutoResponse(
                                MainActivity.this,
                                isChecked);

                        updateButtons(isChecked);
                    }
                });
    }

    // 7. Ẩn / hiện hai nút trả lời
    private void updateButtons(boolean autoResponse) {

        if (autoResponse) {
            llButtons.setVisibility(View.GONE);
        } else {
            llButtons.setVisibility(View.VISIBLE);
        }
    }

    // 8. Xác nhận trước khi gửi SMS
    private void confirmReply(boolean isSafe) {

        if (requesters.isEmpty()) {
            Toast.makeText(
                    this,
                    "No messages to reply",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm SMS")
                .setMessage(
                        "Send reply to " +
                                requesters.size() +
                                " phone number(s)?")
                .setPositiveButton(
                        "Send",
                        (dialog, which) -> respond(isSafe))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // 9. Trả lời danh sách SMS
    private void respond(boolean isSafe) {

        String response;

        if (isSafe) {
            response = getString(
                    R.string.i_am_safe_and_well_worry_not);
        } else {
            response = getString(
                    R.string.tell_my_mother_i_love_her);
        }

        int acceptedCount = 0;

        ArrayList<String> copy =
                new ArrayList<>(requesters);

        for (String phone : copy) {

            boolean accepted = SmsHelper.sendSms(
                    this, phone, response);

            if (accepted) {
                acceptedCount++;

                SmsHelper.removePending(
                        this, phone);
            }
        }

        refreshList();

        Toast.makeText(
                this,
                "SMS requests accepted: " +
                        acceptedCount,
                Toast.LENGTH_LONG
        ).show();
    }

    // 10. Xin các quyền cần thiết
    private void requestPermissionsIfNeeded() {

        ArrayList<String> permissions =
                new ArrayList<>();

        if (checkSelfPermission(
                Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            permissions.add(
                    Manifest.permission.RECEIVE_SMS);
        }

        if (checkSelfPermission(
                Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            permissions.add(
                    Manifest.permission.SEND_SMS);
        }

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            permissions.add(
                    Manifest.permission.POST_NOTIFICATIONS);
        }

        if (!permissions.isEmpty()) {

            requestPermissions(
                    permissions.toArray(new String[0]),
                    100);
        }
    }

    // 11. Nhận dữ liệu qua Intent
    private void handleIncomingIntent(Intent intent) {

        if (intent == null) return;

        ArrayList<String> addresses =
                intent.getStringArrayListExtra(
                        SmsReceiver.SMS_ADDRESSES);

        if (addresses != null) {
            processReceiveAddresses(addresses);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        setIntent(intent);
        handleIncomingIntent(intent);
    }

    // 12. Đăng ký BroadcastReceiver

    @Override
    protected void onResume() {
        super.onResume();

        isRunning = true;

        if (!receiverRegistered) {

            IntentFilter filter = new IntentFilter(
                    SmsReceiver.SMS_FORWARD
            );

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                registerReceiver(
                        broadcastReceiver,
                        filter,
                        Context.RECEIVER_NOT_EXPORTED
                );

            } else {

                registerReceiver(
                        broadcastReceiver,
                        filter,Context.RECEIVER_NOT_EXPORTED
                );
            }

            receiverRegistered = true;
        }

        refreshList();
    }


    // 13. Hủy đăng ký BroadcastReceiver
    @Override
    protected void onStop() {

        isRunning = false;

        if (receiverRegistered) {
            unregisterReceiver(broadcastReceiver);
            receiverRegistered = false;
        }

        super.onStop();
    }
}
