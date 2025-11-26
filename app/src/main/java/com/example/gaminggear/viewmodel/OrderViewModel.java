package com.example.gaminggear.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.gaminggear.model.Order;
import com.example.gaminggear.repository.OrderRepository;

import java.util.List;

public class OrderViewModel extends ViewModel {
    private OrderRepository orderRepository;

    public OrderViewModel() {
        orderRepository = new OrderRepository();
    }

    public LiveData<String> createOrder(Order order) {
        return orderRepository.createOrder(order);
    }

    public LiveData<List<Order>> getUserOrders(String userId) {
        return orderRepository.getUserOrders(userId);
    }

    public LiveData<Order> getOrderById(String orderId) {
        return orderRepository.getOrderById(orderId);
    }

    public LiveData<String> cancelOrder(String orderId, String cancelReason) {
        return orderRepository.cancelOrder(orderId, cancelReason);
    }
}
