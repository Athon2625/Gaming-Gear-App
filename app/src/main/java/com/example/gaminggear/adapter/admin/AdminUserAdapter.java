package com.example.gaminggear.adapter.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gaminggear.R;
import com.example.gaminggear.model.User;
import com.example.gaminggear.model.admin.UserStatus;
import com.example.gaminggear.repository.admin.AdminUserRepository;

import java.util.ArrayList;
import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {
    private Context context;
    private List<User> users;
    private AdminUserRepository userRepository;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onLockUser(User user, UserStatus status);
        void onUnlockUser(User user, UserStatus status);
        void onResetPassword(User user);
        void onViewDetails(User user, UserStatus status);
    }

    public AdminUserAdapter(Context context, OnUserActionListener listener) {
        this.context = context;
        this.users = new ArrayList<>();
        this.userRepository = AdminUserRepository.getInstance();
        this.listener = listener;
    }

    public void setUsers(List<User> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        UserStatus status = userRepository.getUserStatus(user.getUid());

        holder.tvUserName.setText(user.getName());
        holder.tvUserEmail.setText(user.getEmail());
        holder.tvUserId.setText("ID: " + user.getUid());
        
        if (status != null) {
            holder.tvUserType.setText(status.getUserType());
            holder.tvOrderStats.setText(status.getTotalOrders() + " orders");
            
            // User type badge color
            switch (status.getUserType()) {
                case "VIP":
                    holder.tvUserType.setTextColor(context.getColor(R.color.neon_purple));
                    break;
                case "LOYAL":
                    holder.tvUserType.setTextColor(context.getColor(R.color.neon_cyan));
                    break;
                case "NEW":
                    holder.tvUserType.setTextColor(context.getColor(R.color.neon_yellow));
                    break;
                default:
                    holder.tvUserType.setTextColor(context.getColor(R.color.white));
            }
            
            // Lock status
            if (status.isLocked()) {
                holder.tvLockStatus.setText("LOCKED");
                holder.tvLockStatus.setTextColor(android.graphics.Color.parseColor("#FF6B6B"));
                holder.btnLock.setText("Unlock");
            } else {
                holder.tvLockStatus.setText("Active");
                holder.tvLockStatus.setTextColor(context.getColor(R.color.neon_cyan));
                holder.btnLock.setText("Lock");
            }
        }

        holder.btnLock.setOnClickListener(v -> {
            if (status != null && status.isLocked()) {
                listener.onUnlockUser(user, status);
            } else {
                listener.onLockUser(user, status);
            }
        });
        
        holder.btnResetPassword.setOnClickListener(v -> listener.onResetPassword(user));
        holder.cardUser.setOnClickListener(v -> listener.onViewDetails(user, status));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardUser;
        TextView tvUserName, tvUserEmail, tvUserId, tvUserType, tvOrderStats, tvLockStatus;
        Button btnLock, btnResetPassword;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardUser = itemView.findViewById(R.id.cardUser);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserId = itemView.findViewById(R.id.tvUserId);
            tvUserType = itemView.findViewById(R.id.tvUserType);
            tvOrderStats = itemView.findViewById(R.id.tvOrderStats);
            tvLockStatus = itemView.findViewById(R.id.tvLockStatus);
            btnLock = itemView.findViewById(R.id.btnLock);
            btnResetPassword = itemView.findViewById(R.id.btnResetPassword);
        }
    }
}
