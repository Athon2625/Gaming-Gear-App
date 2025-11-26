package com.example.gaminggear.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.gaminggear.model.Comment;
import com.example.gaminggear.repository.CommentRepository;

import java.util.List;

public class CommentViewModel extends ViewModel {
    private CommentRepository commentRepository;

    public CommentViewModel() {
        commentRepository = new CommentRepository();
    }

    public LiveData<String> addComment(Comment comment) {
        return commentRepository.addComment(comment);
    }

    public LiveData<List<Comment>> getProductComments(String productId) {
        return commentRepository.getProductComments(productId);
    }

    public LiveData<String> deleteComment(String commentId) {
        return commentRepository.deleteComment(commentId);
    }
}
