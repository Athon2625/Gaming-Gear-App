package com.example.gaminggear.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.data.MockDataSource;
import com.example.gaminggear.model.Comment;
import com.example.gaminggear.utils.AppConfig;
import com.example.gaminggear.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CommentRepository {
    private static final String TAG = "CommentRepository";
    private static final boolean USE_MOCK_DATA = !AppConfig.USE_FIREBASE; // Use AppConfig
    
    private FirebaseFirestore firestore;
    private List<Comment> mockComments;

    public CommentRepository() {
        if (!USE_MOCK_DATA) {
            try {
                firestore = FirebaseFirestore.getInstance();
            } catch (Exception e) {
                Log.e(TAG, "Firestore init failed: " + e.getMessage());
                firestore = null;
            }
        }
        
        // Initialize mock comments
        mockComments = new ArrayList<>();
    }

    public LiveData<String> addComment(Comment comment) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            comment.setId("comment_" + System.currentTimeMillis());
            mockComments.add(comment);
            
            // Update parent reply count if this is a reply
            if (comment.getParentCommentId() != null) {
                // Find parent in mockComments and increment reply count
                for (Comment c : mockComments) {
                    if (c.getId().equals(comment.getParentCommentId())) {
                        c.setReplyCount(c.getReplyCount() + 1);
                        break;
                    }
                }
            }
            
            result.setValue("success");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        String commentId = firestore.collection(Constants.COLLECTION_COMMENTS).document().getId();
        comment.setId(commentId);
        
        firestore.collection(Constants.COLLECTION_COMMENTS)
            .document(commentId)
            .set(comment)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Comment added successfully");
                
                // Update parent comment reply count if this is a reply
                if (comment.getParentCommentId() != null) {
                    updateReplyCount(comment.getParentCommentId(), 1);
                }
                
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error adding comment: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    public LiveData<List<Comment>> getProductComments(String productId) {
        MutableLiveData<List<Comment>> commentsData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Get mock data from MockDataSource
            List<Comment> mockData = MockDataSource.getInstance().getCommentsForProduct(productId);
            
            // Merge with newly added comments from mockComments list
            List<Comment> allComments = new ArrayList<>(mockData);
            for (Comment c : mockComments) {
                if (c.getProductId().equals(productId)) {
                    allComments.add(c);
                }
            }
            
            // Sort to show parent comments first, then their replies
            List<Comment> sorted = sortCommentsWithReplies(allComments);
            commentsData.setValue(sorted);
            return commentsData;
        }
        
        if (firestore == null) {
            commentsData.setValue(new ArrayList<>());
            return commentsData;
        }
        
        firestore.collection(Constants.COLLECTION_COMMENTS)
            .whereEqualTo("productId", productId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Comment> comments = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Comment comment = document.toObject(Comment.class);
                    comments.add(comment);
                }
                
                // Sort to show parent comments first, then their replies
                List<Comment> sorted = sortCommentsWithReplies(comments);
                commentsData.setValue(sorted);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading comments: " + e.getMessage());
                commentsData.setValue(new ArrayList<>());
            });
        
        return commentsData;
    }

    public LiveData<String> deleteComment(String commentId) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Remove from mockComments (newly added)
            mockComments.removeIf(c -> c.getId().equals(commentId));
            
            // Also need to handle mock data from MockDataSource
            // Since MockDataSource is static, we just confirm deletion
            result.setValue("success");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        firestore.collection(Constants.COLLECTION_COMMENTS)
            .document(commentId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Comment deleted successfully");
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error deleting comment: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    private void updateReplyCount(String parentCommentId, int increment) {
        if (firestore == null) return;
        
        firestore.collection(Constants.COLLECTION_COMMENTS)
            .document(parentCommentId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    Comment parent = documentSnapshot.toObject(Comment.class);
                    if (parent != null) {
                        parent.setReplyCount(parent.getReplyCount() + increment);
                        firestore.collection(Constants.COLLECTION_COMMENTS)
                            .document(parentCommentId)
                            .update("replyCount", parent.getReplyCount());
                    }
                }
            });
    }

    private List<Comment> sortCommentsWithReplies(List<Comment> comments) {
        List<Comment> sorted = new ArrayList<>();
        List<Comment> parents = new ArrayList<>();
        List<Comment> replies = new ArrayList<>();
        
        // Separate parents and replies
        for (Comment c : comments) {
            if (c.isReply()) {
                replies.add(c);
            } else {
                parents.add(c);
            }
        }
        
        // Add parents and their replies
        for (Comment parent : parents) {
            sorted.add(parent);
            for (Comment reply : replies) {
                if (parent.getId().equals(reply.getParentCommentId())) {
                    sorted.add(reply);
                }
            }
        }
        
        return sorted;
    }
}
