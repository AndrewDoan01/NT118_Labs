package com.example.cau2;
import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    EditText etName;
    Button btnSubmit;
    ListView lvPerson;
    TextView tvSelection;

    ArrayList<String> names;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        btnSubmit = findViewById(R.id.btnSubmit);
        lvPerson = findViewById(R.id.lvPerson);
        tvSelection = findViewById(R.id.tvSelection);

        names = new ArrayList<>();
        names.add("Teo");
        names.add("Ty");

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                names
        );

        lvPerson.setAdapter(adapter);

        // Thêm phần tử
        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Vui lòng nhập tên");
                return;
            }

            names.add(name);
            adapter.notifyDataSetChanged();
            etName.setText("");

            Toast.makeText(
                    this,
                    "Đã thêm " + name,
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Chọn phần tử
        lvPerson.setOnItemClickListener(
                (parent, view, position, id) -> {
                    tvSelection.setText(
                            "Position: " + position +
                                    " ; Value: " + names.get(position)
                    );
                }
        );

        // Nhấn giữ để xóa
        lvPerson.setOnItemLongClickListener(
                (parent, view, position, id) -> {
                    String removed = names.remove(position);
                    adapter.notifyDataSetChanged();
                    tvSelection.setText("Chưa chọn phần tử");

                    Toast.makeText(
                            this,
                            "Đã xóa " + removed,
                            Toast.LENGTH_SHORT
                    ).show();

                    return true;
                }
        );
    }
}
