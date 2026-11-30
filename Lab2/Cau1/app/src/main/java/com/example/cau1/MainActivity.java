package com.example.cau1;
import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

public class MainActivity extends Activity {

    ListView lvPerson;
    TextView tvSelection;

    String[] names = {"Teo", "Ty", "Bin", "Bo"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lvPerson = findViewById(R.id.lvPerson);
        tvSelection = findViewById(R.id.tvSelection);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        names
                );

        lvPerson.setAdapter(adapter);

        lvPerson.setOnItemClickListener(
                (parent, view, position, id) -> {
                    tvSelection.setText(
                            "Position: " + position +
                                    " ; Value: " + names[position]
                    );
                }
        );
    }
}
