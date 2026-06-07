package com.example.luxevistaresort;

public class BookingModel {
    private String id;
    private String userId;
    private String userEmail;
    private String roomId;
    private String roomName;
    private String roomType;
    private String pricePerNight;
    private String checkIn;
    private String checkOut;
    private int    nights;
    private long   totalLKR;
    private String status;
    private long   createdAt;

    // Required empty constructor for Firestore deserialization
    public BookingModel() {}

    public BookingModel(String id, String userId, String userEmail,
                        String roomId, String roomName, String roomType,
                        String pricePerNight, String checkIn, String checkOut,
                        int nights, long totalLKR, String status, long createdAt) {
        this.id            = id;
        this.userId        = userId;
        this.userEmail     = userEmail;
        this.roomId        = roomId;
        this.roomName      = roomName;
        this.roomType      = roomType;
        this.pricePerNight = pricePerNight;
        this.checkIn       = checkIn;
        this.checkOut      = checkOut;
        this.nights        = nights;
        this.totalLKR      = totalLKR;
        this.status        = status;
        this.createdAt     = createdAt;
    }

    public void   setId(String id)       { this.id = id; }
    public String getId()                { return id; }
    public String getUserId()            { return userId; }
    public String getUserEmail()         { return userEmail; }
    public String getRoomId()            { return roomId; }
    public String getRoomName()          { return roomName; }
    public String getRoomType()          { return roomType; }
    public String getPricePerNight()     { return pricePerNight; }
    public String getCheckIn()           { return checkIn; }
    public String getCheckOut()          { return checkOut; }
    public int    getNights()            { return nights; }
    public long   getTotalLKR()          { return totalLKR; }
    public String getStatus()            { return status; }
    public long   getCreatedAt()         { return createdAt; }
}