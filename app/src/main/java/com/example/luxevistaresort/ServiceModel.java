package com.example.luxevistaresort;

public class ServiceModel {
    private String id;
    private String name;
    private String category;
    private String description;
    private String price;
    private String duration;
    private String imageUrl;
    private boolean available;

    public ServiceModel(String id, String name, String category,
                        String description, String price,
                        String duration, String imageUrl, boolean available) {
        this.id          = id;
        this.name        = name;
        this.category    = category;
        this.description = description;
        this.price       = price;
        this.duration    = duration;
        this.imageUrl    = imageUrl;
        this.available   = available;
    }

    public String  getId()          { return id; }
    public String  getName()        { return name; }
    public String  getCategory()    { return category; }
    public String  getDescription() { return description; }
    public String  getPrice()       { return price; }
    public String  getDuration()    { return duration; }
    public String  getImageUrl()    { return imageUrl; }
    public boolean isAvailable()    { return available; }
}
