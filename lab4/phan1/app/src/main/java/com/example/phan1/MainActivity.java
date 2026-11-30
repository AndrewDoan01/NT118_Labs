package com.example.phan1;

import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHandler db;
    private EditText etName, etPhone;
    private ListView lvContacts;
    private List<Contact> contacts;
    private int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHandler(this);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        lvContacts = findViewById(R.id.lvContacts);

        // Thêm 4 contact mẫu trong lần chạy đầu tiên
        if (!getPreferences(MODE_PRIVATE)
                .getBoolean("seeded", false)) {

            db.addContact(new Contact("Ravi", "9100000000"));
            db.addContact(new Contact("Srinivas", "9199999999"));
            db.addContact(new Contact("Tommy", "9522222222"));
            db.addContact(new Contact("Karthik", "9533333333"));

            getPreferences(MODE_PRIVATE).edit()
                    .putBoolean("seeded", true).apply();
        }

        // Thêm contact
        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Nhập đủ thông tin",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            db.addContact(new Contact(name, phone));
            clearForm();
            loadContacts();
        });

        // Chọn contact để sửa
        lvContacts.setOnItemClickListener((p, v, position, id) -> {
            Contact c = contacts.get(position);

            selectedId = c.getId();
            etName.setText(c.getName());
            etPhone.setText(c.getPhoneNumber());
        });

        // Cập nhật contact
        findViewById(R.id.btnUpdate).setOnClickListener(v -> {
            if (selectedId == -1) {
                Toast.makeText(this, "Hãy chọn Contact",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Nhập đủ thông tin",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            db.updateContact(
                    new Contact(selectedId, name, phone)
            );

            clearForm();
            loadContacts();
        });

        // Nhấn giữ để xóa
        lvContacts.setOnItemLongClickListener(
                (p, v, position, id) -> {

                    Contact c = contacts.get(position);

                    new AlertDialog.Builder(this)
                            .setTitle("Xóa Contact?")
                            .setMessage(c.getName())
                            .setPositiveButton("Xóa", (d, w) -> {
                                db.deleteContact(c);
                                clearForm();
                                loadContacts();
                            })
                            .setNegativeButton("Hủy", null)
                            .show();

                    return true;
                });

        loadContacts();
    }

    private void loadContacts() {
        contacts = db.getAllContacts();

        List<String> data = new ArrayList<>();

        for (Contact c : contacts) {
            data.add(c.getName() + " - " + c.getPhoneNumber());

            Log.d("Lab04Contacts",
                    "ID: " + c.getId() +
                            ", Name: " + c.getName() +
                            ", Phone: " + c.getPhoneNumber());
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        data
                );

        lvContacts.setAdapter(adapter);
    }

    private void clearForm() {
        selectedId = -1;
        etName.setText("");
        etPhone.setText("");
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}