package com.example.cau6;


import android.app.Activity;
import android.os.Bundle;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private ArrayList<Hero> heroes;
    private RecyclerView recyclerHero;
    private HeroAdapter heroAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerHero = findViewById(R.id.recyclerHero);

        heroes = new ArrayList<>();
        createHeroList();

        heroAdapter = new HeroAdapter(heroes);

        // recyclerHero.setLayoutManager(
        //        new LinearLayoutManager(this));

        recyclerHero.setLayoutManager(
                new GridLayoutManager(this, 2));

        recyclerHero.setAdapter(heroAdapter);
    }

    private void createHeroList() {
        heroes.add(new Hero(
                "Thor", R.drawable.image_thor));

        heroes.add(new Hero(
                "Iron Man", R.drawable.image_ironman));

        heroes.add(new Hero(
                "Hulk", R.drawable.image_hulk));

        heroes.add(new Hero(
                "Spider-Man", R.drawable.image_spiderman));

        heroes.add(new Hero(
                "Thor", R.drawable.image_thor));

        heroes.add(new Hero(
                "Iron Man", R.drawable.image_ironman));
    }
}
