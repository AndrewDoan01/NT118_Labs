package com.example.cau5;


public class Dish {
    private final String name;
    private final int image;
    private final boolean promotion;

    public Dish(String name, int image, boolean promotion) {
        this.name = name;
        this.image = image;
        this.promotion = promotion;
    }

    public String getName() {
        return name;
    }

    public int getImage() {
        return image;
    }

    public boolean isPromotion() {
        return promotion;
    }
}
