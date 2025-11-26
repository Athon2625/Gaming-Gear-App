package com.example.gaminggear.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.gaminggear.model.User;
import com.example.gaminggear.repository.AuthRepository;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {
    private AuthRepository authRepository;

    public AuthViewModel() {
        authRepository = new AuthRepository();
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        return authRepository.getCurrentUser();
    }

    public LiveData<String> register(String email, String password, String name) {
        return authRepository.register(email, password, name);
    }

    public LiveData<String> login(String email, String password) {
        return authRepository.login(email, password);
    }

    public void logout() {
        authRepository.logout();
    }

    public LiveData<User> getUserData(String userId) {
        return authRepository.getUserData(userId);
    }

    public LiveData<String> updateUserProfile(User user) {
        return authRepository.updateUserProfile(user);
    }
    
    public String getCurrentUserId() {
        return authRepository.getCurrentUserId();
    }
}
