package com.example.cau6;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HeroAdapter
        extends RecyclerView.Adapter<HeroAdapter.ViewHolder> {

    private final ArrayList<Hero> heroes;

    public HeroAdapter(ArrayList<Hero> heroes) {
        this.heroes = heroes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hero, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        Hero hero = heroes.get(position);

        holder.imageHero.setImageResource(hero.getImage());
        holder.textName.setText(hero.getName());
    }

    @Override
    public int getItemCount() {
        return heroes.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imageHero;
        TextView textName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imageHero = itemView.findViewById(
                    R.id.image_hero);

            textName = itemView.findViewById(
                    R.id.text_name);
        }
    }
}
