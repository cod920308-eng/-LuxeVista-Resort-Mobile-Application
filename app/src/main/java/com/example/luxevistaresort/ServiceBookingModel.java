package com.example.luxevistaresort;

public class ServiceBookingModel {
    private String id;
    private String userId;
    private String userEmail;
    private String serviceId;
    private String serviceName;
    private String serviceCategory;
    private String servicePrice;
    private String serviceDuration;
    private String bookingDate;
    private String bookingTime;
    private String status;
    private long   createdAt;
    private String type; // always "SERVICE"

    public ServiceBookingModel() {}

    public ServiceBookingModel(String id, String userId, String userEmail,
                               String serviceId, String serviceName,
                               String serviceCategory, String servicePrice,
                               String serviceDuration, String bookingDate,
                               String bookingTime, String status, long createdAt) {
        this.id              = id;
        this.userId          = userId;
        this.userEmail       = userEmail;
        this.serviceId       = serviceId;
        this.serviceName     = serviceName;
        this.serviceCategory = serviceCategory;
        this.servicePrice    = servicePrice;
        this.serviceDuration = serviceDuration;
        this.bookingDate     = bookingDate;
        this.bookingTime     = bookingTime;
        this.status          = status;
        this.createdAt       = createdAt;
        this.type            = "SERVICE";
    }

    public void   setId(String id)            { this.id = id; }
    public String getId()                     { return id; }
    public String getUserId()                 { return userId; }
    public String getUserEmail()              { return userEmail; }
    public String getServiceId()              { return serviceId; }
    public String getServiceName()            { return serviceName; }
    public String getServiceCategory()        { return serviceCategory; }
    public String getServicePrice()           { return servicePrice; }
    public String getServiceDuration()        { return serviceDuration; }
    public String getBookingDate()            { return bookingDate; }
    public String getBookingTime()            { return bookingTime; }
    public String getStatus()                 { return status; }
    public long   getCreatedAt()              { return createdAt; }
    public String getType()                   { return type; }
}