package com.example.rentalofinal;

public interface FirestoreCallback {
    void onUserExists(boolean exists, String userId, String userRole);
    void onUserRegistered(boolean success);
    void onFailure(Exception e);
}