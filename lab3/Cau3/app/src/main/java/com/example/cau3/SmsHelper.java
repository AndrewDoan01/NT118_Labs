package com.example.cau3;



import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.telephony.SmsManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class SmsHelper {

    private static final String PREFS = "sms_settings";
    private static final String KEY_PENDING = "pending_numbers";
    private static final String KEY_AUTO = "auto_response";
    private static final String KEY_REPLIED = "auto_replied";

    public static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(
                PREFS, Context.MODE_PRIVATE);
    }

    // Đọc danh sách SĐT cần phản hồi
    public static ArrayList<String> getPending(Context context) {

        Set<String> saved = getPrefs(context)
                .getStringSet(KEY_PENDING, new HashSet<>());

        ArrayList<String> list =
                new ArrayList<>(saved);

        Collections.sort(list);
        return list;
    }

    // Thêm SĐT vào danh sách
    public static void addPending(
            Context context, String phone) {

        Set<String> numbers = new HashSet<>(
                getPending(context));

        numbers.add(phone);

        getPrefs(context).edit()
                .putStringSet(KEY_PENDING, numbers)
                .apply();
    }

    // Xóa SĐT đã phản hồi
    public static void removePending(
            Context context, String phone) {

        Set<String> numbers = new HashSet<>(
                getPending(context));

        numbers.remove(phone);

        getPrefs(context).edit()
                .putStringSet(KEY_PENDING, numbers)
                .apply();
    }

    // Lưu trạng thái Auto Response
    public static void setAutoResponse(
            Context context, boolean enabled) {

        getPrefs(context).edit()
                .putBoolean(KEY_AUTO, enabled)
                .apply();
    }

    public static boolean isAutoResponse(Context context) {
        return getPrefs(context)
                .getBoolean(KEY_AUTO, false);
    }

    // Tránh tự động trả lời lặp vô hạn cho một SĐT
    public static boolean hasAutoReplied(
            Context context, String phone) {

        return getPrefs(context)
                .getStringSet(KEY_REPLIED, new HashSet<>())
                .contains(phone);
    }

    public static void markAutoReplied(
            Context context, String phone) {

        Set<String> numbers = new HashSet<>(
                getPrefs(context)
                        .getStringSet(KEY_REPLIED, new HashSet<>()));

        numbers.add(phone);

        getPrefs(context).edit()
                .putStringSet(KEY_REPLIED, numbers)
                .apply();
    }

    // Gửi SMS
    public static boolean sendSms(
            Context context, String phone, String message) {

        if (context.checkSelfPermission(
                Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        try {
            SmsManager manager =
                    context.getSystemService(SmsManager.class);

            if (manager == null) {
                return false;
            }

            manager.sendTextMessage(
                    phone,
                    null,
                    message,
                    null,
                    null
            );

            return true;

        } catch (Exception e) {
            android.util.Log.e(
                    "SMS_LAB", "Cannot send SMS", e);
            return false;
        }
    }
}
