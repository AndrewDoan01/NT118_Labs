package com.example.cau4;


import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;

import java.util.ArrayList;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etId = findViewById(R.id.etId);
        EditText etFullName = findViewById(R.id.etFullName);
        CheckBox cbManager = findViewById(R.id.cbManager);
        Button btnAdd = findViewById(R.id.btnAdd);
        ListView lvEmployee = findViewById(R.id.lvEmployee);

        ArrayList<Employee> employees = new ArrayList<>();

        EmployeeAdapter adapter =
                new EmployeeAdapter(this, employees);

        lvEmployee.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String id = etId.getText().toString().trim();
            String name =
                    etFullName.getText().toString().trim();

            if (id.isEmpty()) {
                etId.setError("Nhập ID");
                return;
            }

            if (name.isEmpty()) {
                etFullName.setError("Nhập họ tên");
                return;
            }

            Employee employee = new Employee(
                    id, name, cbManager.isChecked());

            employees.add(employee);
            adapter.notifyDataSetChanged();

            etId.setText("");
            etFullName.setText("");
            cbManager.setChecked(false);
        });
    }
}
