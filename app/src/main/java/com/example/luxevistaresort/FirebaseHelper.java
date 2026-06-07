package com.example.luxevistaresort;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseHelper {

    private static FirebaseHelper instance;
    private final FirebaseFirestore db;

    // Collection names
    public static final String COL_ROOMS       = "rooms";
    public static final String COL_USERS       = "users";
    public static final String COL_BOOKINGS    = "bookings";
    public static final String COL_SERVICES    = "services";

    private FirebaseHelper() {
        db = FirebaseFirestore.getInstance();
    }

    public static FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    public FirebaseFirestore getDb() {
        return db;
    }

    // ─── Callback Interfaces ───
    public interface OnRoomsLoadedListener {
        void onSuccess(List<RoomModel> rooms);
        void onFailure(String error);
    }

    public interface OnOperationListener {
        void onSuccess(String id);
        void onFailure(String error);
    }

    public interface OnDeleteListener {
        void onSuccess();
        void onFailure(String error);
    }

    // ─── ADD Room ───
    public void addRoom(String name, String type, double price,
                        String amenities, String description,
                        OnOperationListener listener) {

        Map<String, Object> room = new HashMap<>();
        room.put("name",        name.trim());
        room.put("type",        type.trim());
        room.put("price",       price);
        room.put("amenities",   amenities);
        room.put("description", description);
        room.put("imageUrl",    "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600");
        room.put("rating",      4.5);
        room.put("available",   true);

        db.collection(COL_ROOMS)
                .add(room)
                .addOnSuccessListener(ref -> listener.onSuccess(ref.getId()))
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── GET All Rooms ───
    public void getAllRooms(OnRoomsLoadedListener listener) {
        db.collection(COL_ROOMS)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<RoomModel> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        RoomModel room = documentToRoom(doc);
                        list.add(room);
                    }
                    listener.onSuccess(list);
                })
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── GET Rooms by Type ───
    public void getRoomsByType(String type, OnRoomsLoadedListener listener) {
        db.collection(COL_ROOMS)
                .whereEqualTo("type", type)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<RoomModel> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        list.add(documentToRoom(doc));
                    }
                    listener.onSuccess(list);
                })
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── DELETE Room ───
    public void deleteRoom(String roomId, OnDeleteListener listener) {
        db.collection(COL_ROOMS)
                .document(roomId)
                .delete()
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── Seed Sample Rooms (call once on first launch) ───
    public void seedRoomsIfEmpty() {
        db.collection(COL_ROOMS).limit(1).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        addSampleRoom("Ocean View Suite",   "OCEAN VIEW", 350.0,
                                "King Bed · Jacuzzi · Balcony",
                                "Experience breathtaking ocean views from your private balcony.",
                                "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600", 4.9);

                        addSampleRoom("Deluxe Room",        "DELUXE",     220.0,
                                "Queen Bed · Shower · TV",
                                "A comfortable and stylish room perfect for a relaxing stay.",
                                "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600", 4.7);

                        addSampleRoom("Presidential Suite", "PREMIUM",    680.0,
                                "King Bed · Private Pool · Butler",
                                "The ultimate luxury experience with a private pool and butler service.",
                                "https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=600", 4.9);

                        addSampleRoom("Garden Villa",       "VILLA",      450.0,
                                "Twin Beds · Garden · Terrace",
                                "A serene villa surrounded by lush tropical gardens.",
                                "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=600", 4.8);
                    }
                });
    }

    private void addSampleRoom(String name, String type, double price,
                                String amenities, String desc,
                                String imageUrl, double rating) {
        Map<String, Object> room = new HashMap<>();
        room.put("name",        name);
        room.put("type",        type);
        room.put("price",       price);
        room.put("amenities",   amenities);
        room.put("description", desc);
        room.put("imageUrl",    imageUrl);
        room.put("rating",      rating);
        room.put("available",   true);
        db.collection(COL_ROOMS).add(room);
    }

    // ─── Helper: convert Firestore doc to RoomModel ───
    private RoomModel documentToRoom(QueryDocumentSnapshot doc) {
        String id          = doc.getId();
        String name        = doc.getString("name") != null ? doc.getString("name") : "";
        String type        = doc.getString("type") != null ? doc.getString("type") : "";
        String amenities   = doc.getString("amenities") != null ? doc.getString("amenities") : "";
        String description = doc.getString("description") != null ? doc.getString("description") : "";
        String imageUrl    = doc.getString("imageUrl") != null ? doc.getString("imageUrl") : "";
        double price       = doc.getDouble("price") != null ? doc.getDouble("price") : 0;
        double rating      = doc.getDouble("rating") != null ? doc.getDouble("rating") : 4.5;
        String priceStr    = "$" + (int) price;

        return new RoomModel(id, name, type, priceStr,
                amenities, (float) rating, imageUrl, description);
    }
}
