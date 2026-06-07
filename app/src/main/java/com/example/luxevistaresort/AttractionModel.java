package com.example.luxevistaresort;

public class AttractionModel {
    private String name;
    private String category;
    private String distance;
    private String imageUrl;

    public AttractionModel(String name, String category,
                           String distance, String imageUrl) {
        this.name     = name;
        this.category = category;
        this.distance = distance;
        this.imageUrl = imageUrl;
    }

    public String getName()     { return name; }
    public String getCategory() { return category; }
    public String getDistance() { return distance; }
    public String getImageUrl() { return imageUrl; }
}