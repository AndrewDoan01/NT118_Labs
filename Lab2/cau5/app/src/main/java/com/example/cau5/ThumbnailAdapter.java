package com.example.cau5;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class ThumbnailAdapter extends ArrayAdapter<String> {

    private final int[] images;

    public ThumbnailAdapter(
            Context context,
            String[] names,
            int[] images) {
        super(context, R.layout.item_selected_thumbnail, names);
        this.images = images;
    }

    @Override
    public View getView(
            int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_selected_thumbnail,
                            parent, false);
        }

        TextView tv = (TextView) convertView;
        tv.setText(getItem(position));

        return convertView;
    }

    @Override
    public View getDropDownView(
            int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_thumbnail,
                            parent, false);
        }

        TextView tv = convertView.findViewById(
                R.id.tvThumbnail);
        ImageView img = convertView.findViewById(
                R.id.imgThumbnail);

        tv.setText(getItem(position));
        img.setImageResource(images[position]);

        return convertView;
    }
}
