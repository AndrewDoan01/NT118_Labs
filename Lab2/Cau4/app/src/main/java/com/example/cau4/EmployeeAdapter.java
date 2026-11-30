package com.example.cau4;


import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class EmployeeAdapter
        extends ArrayAdapter<Employee> {

    private final Activity context;

    public EmployeeAdapter(
            Activity context, List<Employee> employees) {
        super(context, R.layout.item_employee, employees);
        this.context = context;
    }

    @Override
    public View getView(
            int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_employee,
                            parent, false);
        }

        Employee employee = getItem(position);

        TextView tvName = convertView.findViewById(
                R.id.item_employee_tv_fullname);

        TextView tvPosition = convertView.findViewById(
                R.id.item_employee_tv_position);

        ImageView ivManager = convertView.findViewById(
                R.id.item_employee_iv_manager);

        LinearLayout llParent = convertView.findViewById(
                R.id.item_employee_ll_parent);

        if (employee != null) {
            tvName.setText(employee.getFullName());

            if (employee.isManager()) {
                ivManager.setVisibility(View.VISIBLE);
                tvPosition.setVisibility(View.GONE);
            } else {
                ivManager.setVisibility(View.GONE);
                tvPosition.setVisibility(View.VISIBLE);
                tvPosition.setText("Staff");
            }
        }

        if (position % 2 == 0) {
            llParent.setBackgroundColor(0xFFFFFFFF);
        } else {
            llParent.setBackgroundColor(0xFFCCCCFF);
        }

        return convertView;
    }
}
