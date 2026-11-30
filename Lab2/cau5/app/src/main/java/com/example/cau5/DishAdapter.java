package com.example.cau5;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class DishAdapter extends ArrayAdapter<Dish> {

    public DishAdapter(Context context, List<Dish> dishes) {
        super(context, R.layout.item_dish, dishes);
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_dish, parent, false);
        }

        Dish dish = getItem(position);

        ImageView imgDish = convertView.findViewById(
                R.id.imgDish);
        ImageView imgPromotion = convertView.findViewById(
                R.id.imgPromotion);
        TextView tvDishName = convertView.findViewById(
                R.id.tvDishName);

        if (dish != null) {
            imgDish.setImageResource(dish.getImage());
            tvDishName.setText(dish.getName());
            tvDishName.setSelected(true);

            imgPromotion.setVisibility(
                    dish.isPromotion()
                            ? View.VISIBLE
                            : View.GONE);
        }

        return convertView;
    }
}
