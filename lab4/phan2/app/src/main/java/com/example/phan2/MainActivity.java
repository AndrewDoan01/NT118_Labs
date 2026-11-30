package com.example.phan2;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String DATABASE_NAME = "qlsv.db";
    private static final String TAG = "Lab04_Phan2";

    private SQLiteDatabase database;

    private ListView lv;
    private ArrayList<String> mylist;
    private ArrayAdapter<String> myadapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Khởi tạo ListView
        lv = findViewById(R.id.lv);

        mylist = new ArrayList<>();

        myadapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                mylist
        );

        lv.setAdapter(myadapter);

        try {
            // 2. Sao chép Database từ assets
            processCopy();

            // 3. Mở Database
            database = SQLiteDatabase.openDatabase(
                    getDatabasePath(DATABASE_NAME).getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READONLY
            );

            // 4. Truy vấn và hiển thị dữ liệu
            loadData();

        } catch (Exception e) {

            Log.e(TAG, "Database error", e);

            Toast.makeText(
                    this,
                    "Lỗi: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Kiểm tra Database đã được sao chép chưa
    private void processCopy() throws IOException {

        File dbFile = getDatabasePath(DATABASE_NAME);

        if (!dbFile.exists()) {

            copyDatabaseFromAssets();

            Toast.makeText(
                    this,
                    "Copy Database thành công",
                    Toast.LENGTH_SHORT
            ).show();

            Log.d(TAG, "Database copied successfully");
        } else {
            Log.d(TAG, "Database already exists");
        }
    }

    // Sao chép Database từ assets vào bộ nhớ ứng dụng
    private void copyDatabaseFromAssets() throws IOException {

        File dbFile = getDatabasePath(DATABASE_NAME);

        File dbDirectory = dbFile.getParentFile();

        // Tạo thư mục databases nếu chưa tồn tại
        if (dbDirectory != null && !dbDirectory.exists()) {
            if (!dbDirectory.mkdirs()) {
                throw new IOException(
                        "Không thể tạo thư mục databases"
                );
            }
        }

        try (
                InputStream input =
                        getAssets().open(DATABASE_NAME);

                OutputStream output =
                        new FileOutputStream(dbFile)
        ) {

            byte[] buffer = new byte[4096];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }

            output.flush();

        } catch (IOException e) {
            dbFile.delete();
            throw e;
        }

        Log.d(TAG, "Database path: " + dbFile.getAbsolutePath());
    }

    // Đọc danh sách sinh viên từ Database
    private void loadData() {

        mylist.clear();

        String sql = "SELECT MSSV, Lop, Hoten FROM qlsv";

        try (Cursor cursor = database.rawQuery(sql, null)) {

            while (cursor.moveToNext()) {

                String mssv = cursor.getString(0);
                String lop = cursor.getString(1);
                String hoten = cursor.getString(2);

                String data = mssv
                        + " - " + hoten
                        + "\nLớp: " + lop;

                mylist.add(data);

                Log.d(TAG,
                        "MSSV: " + mssv
                                + ", Ho ten: " + hoten
                                + ", Lop: " + lop
                );
            }
        }

        // Cập nhật ListView
        myadapter.notifyDataSetChanged();

        Toast.makeText(
                this,
                "Số sinh viên: " + mylist.size(),
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {

        if (database != null && database.isOpen()) {
            database.close();
        }

        super.onDestroy();
    }
}
