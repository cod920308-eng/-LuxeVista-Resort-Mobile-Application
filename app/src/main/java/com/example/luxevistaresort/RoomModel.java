package com.example.luxevistaresort;

public class RoomModel {
    private String  id;
    private String  name;
    private String  type;
    private String  price;
    private String  amenities;
    private float   rating;
    private String  imageUrl;
    private String  description;
    private boolean available;

    public RoomModel(String id, String name, String type, String price,
                     String amenities, float rating, String imageUrl, String description) {
        this.id          = id;
        this.name        = name;
        this.type        = type;
        this.price       = price;
        this.amenities   = amenities;
        this.rating      = rating;
        this.imageUrl    = imageUrl;
        this.description = description;
        this.available   = true; // default all rooms available
    }

    public RoomModel(String name, String type, String price,
                     String amenities, float rating, String imageUrl) {
        this.id          = "";
        this.name        = name;
        this.type        = type;
        this.price       = price;
        this.amenities   = amenities;
        this.rating      = rating;
        this.imageUrl    = imageUrl;
        this.description = "";
        this.available   = true;
    }

    // Empty constructor for Firestore
    public RoomModel() { this.available = true; }

    public String  getId()          { return id; }
    public String  getName()        { return name; }
    public String  getType()        { return type; }
    public String  getPrice()       { return price; }
    public String  getAmenities()   { return amenities; }
    public float   getRating()      { return rating; }
    public String  getImageUrl()    { return imageUrl; }
    public String  getDescription() { return description; }
    public boolean isAvailable()    { return available; }
    public void    setAvailable(boolean available) { this.available = available; }
    public void    setId(String id) { this.id = id; }
}