package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.model.Comment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private Context context;
    private List<Comment> commentList;
    private OnCommentActionListener listener;

    public interface OnCommentActionListener {
        void onReplyClick(Comment comment);
        void onDeleteClick(Comment comment);
    }

    public CommentAdapter(Context context, OnCommentActionListener listener) {
        this.context = context;
        this.commentList = new ArrayList<>();
        this.listener = listener;
    }

    public void setComments(List<Comment> comments) {
        this.commentList = comments;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        holder.bind(commentList.get(position));
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    class CommentViewHolder extends RecyclerView.ViewHolder {
        ImageView ivUserAvatar;
        TextView tvUserName, tvCommentTime, tvCommentText, tvReply, tvDelete, tvReplyCount;
        View replyIndicator;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            ivUserAvatar = itemView.findViewById(R.id.ivUserAvatar);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvCommentTime = itemView.findViewById(R.id.tvCommentTime);
            tvCommentText = itemView.findViewById(R.id.tvCommentText);
            tvReply = itemView.findViewById(R.id.tvReply);
            tvDelete = itemView.findViewById(R.id.tvDelete);
            tvReplyCount = itemView.findViewById(R.id.tvReplyCount);
            replyIndicator = itemView.findViewById(R.id.replyIndicator);
        }

        public void bind(Comment comment) {
            tvUserName.setText(comment.getUserName());
            tvCommentText.setText(comment.getText());

            // Format time
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            tvCommentTime.setText(sdf.format(comment.getCreatedAt()));

            // Load avatar
            if (comment.getUserAvatar() != null && !comment.getUserAvatar().isEmpty()) {
                Glide.with(context)
                    .load(comment.getUserAvatar())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .circleCrop()
                    .into(ivUserAvatar);
            } else {
                ivUserAvatar.setImageResource(R.drawable.ic_launcher_foreground);
            }

            // Show reply indicator for replies
            if (comment.isReply()) {
                replyIndicator.setVisibility(View.VISIBLE);
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) itemView.getLayoutParams();
                params.leftMargin = (int) (48 * context.getResources().getDisplayMetrics().density);
                itemView.setLayoutParams(params);
            } else {
                replyIndicator.setVisibility(View.GONE);
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) itemView.getLayoutParams();
                params.leftMargin = 0;
                itemView.setLayoutParams(params);
            }

            // Reply count
            if (comment.getReplyCount() > 0) {
                tvReplyCount.setVisibility(View.VISIBLE);
                tvReplyCount.setText(comment.getReplyCount() + " replies");
            } else {
                tvReplyCount.setVisibility(View.GONE);
            }

            // Reply button
            tvReply.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReplyClick(comment);
                }
            });

            // Delete button (only show for user's own comments)
            String currentUserId = com.example.gaminggear.utils.SharedPrefsManager.getInstance(context).getUserId();
            if (currentUserId != null && currentUserId.equals(comment.getUserId())) {
                tvDelete.setVisibility(View.VISIBLE);
                tvDelete.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onDeleteClick(comment);
                    }
                });
            } else {
                tvDelete.setVisibility(View.GONE);
            }
        }
    }
}
