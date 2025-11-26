package com.example.gaminggear.features.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gaminggear.R;
import com.example.gaminggear.adapter.admin.AdminUserAdapter;
import com.example.gaminggear.databinding.FragmentAdminUsersBinding;
import com.example.gaminggear.model.User;
import com.example.gaminggear.model.admin.UserStatus;
import com.example.gaminggear.repository.admin.AdminUserRepository;
import com.example.gaminggear.utils.AuthManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminUsersFragment extends Fragment {

    private FragmentAdminUsersBinding binding;
    private AdminUserAdapter userAdapter;
    private AdminUserRepository userRepository;
    private List<User> allUsers;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUsersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userRepository = AdminUserRepository.getInstance();
        allUsers = new ArrayList<>();

        setupRecyclerView();
        loadUsers();
    }

    private void setupRecyclerView() {
        userAdapter = new AdminUserAdapter(requireContext(), new AdminUserAdapter.OnUserActionListener() {
            @Override
            public void onLockUser(User user, UserStatus status) {
                String adminEmail = AuthManager.getAdminEmail(requireContext());
                if (userRepository.lockUser(user.getUid(), "Locked by admin", adminEmail)) {
                    Toast.makeText(requireContext(), "User locked", Toast.LENGTH_SHORT).show();
                    loadUsers();
                }
            }

            @Override
            public void onUnlockUser(User user, UserStatus status) {
                if (userRepository.unlockUser(user.getUid())) {
                    Toast.makeText(requireContext(), "User unlocked", Toast.LENGTH_SHORT).show();
                    loadUsers();
                }
            }

            @Override
            public void onResetPassword(User user) {
                Toast.makeText(requireContext(), "Password reset for " + user.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onViewDetails(User user, UserStatus status) {
                if (status != null) {
                    String details = "Type: " + status.getUserType() + "\\nOrders: " + status.getTotalOrders();
                    Toast.makeText(requireContext(), details, Toast.LENGTH_LONG).show();
                }
            }
        });
        binding.rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvUsers.setAdapter(userAdapter);
    }

    private void loadUsers() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        allUsers = userRepository.getAllUsers();
        
        binding.progressBar.setVisibility(View.GONE);
        
        if (allUsers != null && !allUsers.isEmpty()) {
            userAdapter.setUsers(allUsers);
            binding.tvUserCount.setText("Total: " + allUsers.size() + " users");
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvUsers.setVisibility(View.VISIBLE);
        } else {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvUsers.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
