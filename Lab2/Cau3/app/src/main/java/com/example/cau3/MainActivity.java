package com.example.cau3;
import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;

import java.util.ArrayList;

public class MainActivity extends Activity {

    EditText etId, etName;
    RadioGroup rgType;
    Button btnAdd;
    ListView lvEmployee;

    ArrayList<Employee> employees;
    ArrayAdapter<Employee> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etId = findViewById(R.id.etId);
        etName = findViewById(R.id.etName);
        rgType = findViewById(R.id.rgType);
        btnAdd = findViewById(R.id.btnAdd);
        lvEmployee = findViewById(R.id.lvEmployee);

        employees = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                employees
        );

        lvEmployee.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addNewEmployee());
    }

    private void addNewEmployee() {
        String id = etId.getText().toString().trim();
        String name = etName.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty()) {
            if (id.isEmpty()) etId.setError("Nhập mã");
            if (name.isEmpty()) etName.setError("Nhập tên");
            return;
        }

        Employee employee;

        if (rgType.getCheckedRadioButtonId()
                == R.id.rdFullTime) {
            employee = new EmployeeFullTime();
        } else {
            employee = new EmployeePartTime();
        }

        employee.setId(id);
        employee.setName(name);

        employees.add(employee);
        adapter.notifyDataSetChanged();

        etId.setText("");
        etName.setText("");
    }
}
