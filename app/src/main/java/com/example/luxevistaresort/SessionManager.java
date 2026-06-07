package com.example.luxevistaresort;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SessionManager {

    private static final String ADMIN_EMAIL = "thushanAdmin@gmail.com";

    // ─── Check if user is logged in ───
    public static boolean isLoggedIn() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null;
    }

    // ─── Check if logged in user is admin ───
    public static boolean isAdmin() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return false;
        return ADMIN_EMAIL.equalsIgnoreCase(user.getEmail());
    }

    // ─── Get current user email ───
    public static String getCurrentEmail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null ? user.getEmail() : "";
    }

    // ─── Get current user ID ───
    public static String getCurrentUserId() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null ? user.getUid() : "";
    }

    // ─── Get current user display name ───
    public static String getCurrentDisplayName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null && user.getDisplayName() != null
                ? user.getDisplayName() : "Guest";
    }

    // ─── Logout ───
    public static void logout() {
        FirebaseAuth.getInstance().signOut();
    }
}
