
package com.example.phan4;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // Room Database
    private AppDatabase database;
    private ContactDao contactDao;

    // Các thành phần giao diện
    private EditText etName, etPhone;
    private Button btnAdd, btnUpdate, btnDeleteAll;
    private ListView lvContacts;
    private TextView tvCount;

    // Danh sách Contact
    private final List<Contact> contacts = new ArrayList<>();

    // Danh sách dùng để hiển thị
    private final ArrayList<String> displayList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    // Contact đang được chọn
    private int selectedId = -1;

    // Executor thực hiện database operations trên luồng phụ
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String TAG = "RoomDB";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Ánh xạ giao diện
        initViews();

        // 2. Khởi tạo Room Database
        database = AppDatabase.getInstance(this);
        contactDao = database.contactDao();

        // 3. Khởi tạo ListView
        setupListView();

        // 4. Quan sát dữ liệu bằng LiveData
        observeContacts();

        // 5. Xử lý sự kiện
        setupEvents();
    }

    // Ánh xạ các thành phần giao diện
    private void initViews() {

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);

        lvContacts = findViewById(R.id.lvContacts);
        tvCount = findViewById(R.id.tvCount);
    }

    // Khởi tạo Adapter và ListView
    private void setupListView() {

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        lvContacts.setAdapter(adapter);
    }

    // Quan sát thay đổi của Room Database
    private void observeContacts() {

        contactDao.getAllContacts().observe(this, contactList -> {

            contacts.clear();
            displayList.clear();

            if (contactList != null) {

                contacts.addAll(contactList);

                for (Contact contact : contactList) {

                    String item = contact.getName()
                            + "\n"
                            + contact.getPhoneNumber();

                    displayList.add(item);

                    Log.d(TAG,
                            "ID: " + contact.getId()
                                    + ", Name: " + contact.getName()
                                    + ", Phone: " + contact.getPhoneNumber()
                    );
                }
            }

            // Cập nhật giao diện
            adapter.notifyDataSetChanged();

            tvCount.setText(
                    "Số lượng Contact: " + contacts.size()
            );

            Log.d(TAG, "Total contacts: " + contacts.size());
        });
    }

    // Đăng ký các sự kiện
    private void setupEvents() {

        // Thêm Contact
        btnAdd.setOnClickListener(v -> addContact());

        // Cập nhật Contact
        btnUpdate.setOnClickListener(v -> updateContact());

        // Xóa tất cả Contact
        btnDeleteAll.setOnClickListener(v -> deleteAllContacts());

        // Nhấn vào một Contact để chọn
        lvContacts.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Contact contact = contacts.get(position);

                    selectedId = contact.getId();

                    etName.setText(contact.getName());
                    etPhone.setText(contact.getPhoneNumber());

                    Toast.makeText(
                            this,
                            "Đã chọn: " + contact.getName(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        // Nhấn giữ để xóa Contact
        lvContacts.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    Contact contact = contacts.get(position);

                    deleteContact(contact);

                    return true;
                }
        );
    }

    // CREATE - Thêm Contact mới
    private void addContact() {

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {

            Toast.makeText(
                    this,
                    "Vui lòng nhập đầy đủ thông tin",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Contact contact = new Contact(name, phone);

        executor.execute(() -> {

            contactDao.insert(contact);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) return;

                Toast.makeText(
                        this,
                        "Thêm Contact thành công",
                        Toast.LENGTH_SHORT
                ).show();

                clearForm();
            });
        });
    }

    // UPDATE - Cập nhật Contact
    private void updateContact() {

        if (selectedId == -1) {

            Toast.makeText(
                    this,
                    "Vui lòng chọn Contact cần sửa",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {

            Toast.makeText(
                    this,
                    "Vui lòng nhập đầy đủ thông tin",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Contact contact = new Contact(name, phone);
        contact.setId(selectedId);

        executor.execute(() -> {

            contactDao.update(contact);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) return;

                Toast.makeText(
                        this,
                        "Cập nhật Contact thành công",
                        Toast.LENGTH_SHORT
                ).show();

                clearForm();
            });
        });
    }

    // DELETE - Xóa một Contact
    private void deleteContact(Contact contact) {

        new AlertDialog.Builder(this)

                .setTitle("Xác nhận xóa")

                .setMessage(
                        "Bạn có muốn xóa "
                                + contact.getName() + " không?"
                )

                .setPositiveButton("Xóa", (dialog, which) -> {

                    executor.execute(() -> {

                        contactDao.delete(contact);

                        runOnUiThread(() -> {

                            if (isFinishing() || isDestroyed()) return;

                            Toast.makeText(
                                    this,
                                    "Đã xóa Contact",
                                    Toast.LENGTH_SHORT
                            ).show();

                            clearForm();
                        });
                    });
                })

                .setNegativeButton("Hủy", null)

                .show();
    }

    // DELETE ALL - Xóa tất cả Contact
    private void deleteAllContacts() {

        new AlertDialog.Builder(this)

                .setTitle("Xóa tất cả Contact")

                .setMessage(
                        "Bạn có chắc muốn xóa toàn bộ danh sách?"
                )

                .setPositiveButton("Xóa tất cả", (dialog, which) -> {

                    executor.execute(() -> {

                        contactDao.deleteAll();

                        runOnUiThread(() -> {

                            if (isFinishing() || isDestroyed()) return;

                            Toast.makeText(
                                    this,
                                    "Đã xóa toàn bộ Contact",
                                    Toast.LENGTH_SHORT
                            ).show();

                            clearForm();
                        });
                    });
                })

                .setNegativeButton("Hủy", null)

                .show();
    }

    // Xóa nội dung các ô nhập liệu
    private void clearForm() {

        etName.setText("");
        etPhone.setText("");

        selectedId = -1;

        etName.requestFocus();
    }

    @Override
    protected void onDestroy() {

        executor.shutdown();

        super.onDestroy();
    }
}
