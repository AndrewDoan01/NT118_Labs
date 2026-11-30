package  com.example.cau5;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private final int[] images = {
            R.drawable.first_thumnail,
            R.drawable.second_thumnail,
            R.drawable.third_thumnail,
            R.drawable.fourth_thumnail
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etName = findViewById(R.id.etDishName);
        Spinner spinner = findViewById(R.id.spThumbnail);
        CheckBox cbPromotion = findViewById(R.id.cbPromotion);
        Button btnAdd = findViewById(R.id.btnAdd);
        GridView gridView = findViewById(R.id.gvDish);

        String[] thumbnailNames = {
                "Thumbnail 1",
                "Thumbnail 2",
                "Thumbnail 3",
                "Thumbnail 4"
        };

        ThumbnailAdapter thumbnailAdapter =
                new ThumbnailAdapter(
                        this, thumbnailNames, images);

        spinner.setAdapter(thumbnailAdapter);

        ArrayList<Dish> dishes = new ArrayList<>();
        DishAdapter dishAdapter =
                new DishAdapter(this, dishes);

        gridView.setAdapter(dishAdapter);

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText()
                    .toString().trim();

            if (name.isEmpty()) {
                etName.setError("Nhập tên món ăn");
                return;
            }

            int index = spinner.getSelectedItemPosition();

            Dish dish = new Dish(
                    name,
                    images[index],
                    cbPromotion.isChecked()
            );

            dishes.add(dish);
            dishAdapter.notifyDataSetChanged();

            etName.setText("");
            spinner.setSelection(0);
            cbPromotion.setChecked(false);

            Toast.makeText(
                    this,
                    "Added successfully",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}
