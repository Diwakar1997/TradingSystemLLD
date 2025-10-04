package org.example.entities;

import org.example.enums.OrderStatus;
import org.example.enums.OrderType;

import java.util.Date;

public class Order implements Comparable<Order>{
    Long orderId;
    Long userId;
    OrderType orderType;
    String symbol;
    Long quantity;
    Long originalQuantity;
    Double price;
    Long createdAt;
    Long ttl;

    public Long getOrderId() {
        return orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public String getSymbol() {
        return symbol;
    }

    public Long getQuantity() {
        return quantity;
    }

    public Long getOriginalQuantity() {
        return originalQuantity;
    }

    public Double getPrice() {
        return price;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public Long getExpiryTime() {
        return expiryTime;
    }

    OrderStatus status;

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setExpiryTime(Long expiryTime) {
        this.expiryTime = expiryTime;
    }

    Long updatedAt;
    Long expiryTime;

    public void setStatus(OrderStatus o) {
        this.status = o;
    }

    public void setOriginalQuantity(Long originalQuantity) {
        this.originalQuantity = originalQuantity;
    }

    public Order(long orderId, long userId, OrderType type, String symbol, Long q, Double price, Long expiry) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderType = type;
        this.symbol = symbol;
        this.quantity = q;
        this.originalQuantity = q;
        this.price = price;
        this.createdAt = (new Date()).getTime();
        this.updatedAt = createdAt;
        this.status = OrderStatus.ACCEPTED;
        this.expiryTime = expiry;
    }

    @Override
    public int compareTo(Order o) {
        return (this.createdAt - o.createdAt) >= 0 ? 1 : -1;
    }
}
