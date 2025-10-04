package org.example.service;

import org.example.entities.Order;
import org.example.entities.Trade;
import org.example.enums.OrderStatus;
import org.example.enums.OrderType;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

public class OrderManager {
    private TreeMap<Double, Deque<Order>> buyOrders = new TreeMap<>(Comparator.reverseOrder());
    private TreeMap<Double, Deque<Order>> sellOrders = new TreeMap<>();
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Map<Long, Order> currentOrders = new HashMap<>();
    private String symbol;
    private final Consumer<Trade> tradeConsumer;

    public OrderManager(String symbol, Consumer<Trade> tradeConsumer) {
        this.symbol = symbol;
        this.tradeConsumer = tradeConsumer;
    }

    public void placeOrder(Order order) {
        lock.lock();
        try {
            order.setStatus(OrderStatus.OPEN);
            order.setUpdatedAt((new Date()).getTime());
            currentOrders.put(order.getOrderId(), order);
            Map<Double, Deque<Order>> orders = (order.getOrderType() == OrderType.BUY) ? buyOrders : sellOrders;
            Deque<Order> dq = orders.computeIfAbsent(order.getPrice(), k -> new ArrayDeque<>());
            dq.addLast(order);
            // Try matching immediately
            matchOrder();
        } finally {
            lock.unlock();
        }
    }

    Optional<Order> getOrder(long orderId) {
        lock.lock();
        try {
            return Optional.ofNullable(currentOrders.get(orderId));
        } finally {
            lock.unlock();
        }
    }

    public boolean cancelOrder(long orderId) {
        lock.lock();
        try {
            Order o = currentOrders.get(orderId);
            if (o == null) return false;
            if (o.getStatus() == OrderStatus.CANCELED || o.getStatus() == OrderStatus.EXECUTED) return false;
            Map<Double, Deque<Order>> orders = (o.getOrderType() == OrderType.BUY) ? buyOrders : sellOrders;
            Deque<Order> dq = orders.get(o.getPrice());
            if (dq != null) {
                dq.removeIf(x -> x.getOrderId().equals(orderId));
                if (dq.isEmpty()) orders.remove(o.getPrice());
            }
            o.setStatus(OrderStatus.CANCELED);
            o.setUpdatedAt((new Date()).getTime());
            currentOrders.remove(orderId);
            return true;
        } finally {
            lock.unlock();
        }
    }

    public boolean modifyOrder(Long orderId, Double newPrice, Long newQty) {
        lock.lock();
        try {
            Order o = currentOrders.get(orderId);
            if (o == null) return false;
            if (o.getStatus() == OrderStatus.CANCELED || o.getStatus() == OrderStatus.EXECUTED) return false;
            Map<Double, Deque<Order>> orders = (o.getOrderType() == OrderType.BUY) ? buyOrders : sellOrders;
            Deque<Order> dq = orders.get(o.getPrice());
            if (dq != null) {
                dq.removeIf(x -> x.getOrderId().equals(orderId));
                if (dq.isEmpty()) orders.remove(o.getPrice());
            }

            o.setPrice( newPrice);
            o.setQuantity(newQty);
            o.setOriginalQuantity(newQty);
            o.setUpdatedAt((new Date()).getTime());
            o.setStatus(OrderStatus.OPEN);


            Map<Double, Deque<Order>> newLevels = (o.getOrderType() == OrderType.BUY) ? buyOrders: sellOrders;
            Deque<Order> queue= newLevels.computeIfAbsent(newPrice, p -> new ArrayDeque<>());
            queue.addLast(o);

            matchOrder();
            return true;
        } finally {
            lock.unlock();
        }
    }


    private void matchOrder() {
        while (true) {
            Map.Entry<Double, Deque<Order>> bestBuy = buyOrders.firstEntry();
            Map.Entry<Double, Deque<Order>> bestSell = sellOrders.firstEntry();
            if (bestBuy == null || bestSell == null) break;

            double buyPrice = bestBuy.getKey();
            double sellPrice = bestSell.getKey();

            if (Double.compare(buyPrice, sellPrice) != 0) break;

            Deque<Order> buyQueue = bestBuy.getValue();
            Deque<Order> sellQueue = bestSell.getValue();
            if (buyQueue.isEmpty()) { buyOrders.remove(buyPrice); continue; }
            if (sellQueue.isEmpty()) { sellOrders.remove(sellPrice); continue; }

            Order buyOrder = buyQueue.peekFirst();
            Order sellOrder = sellQueue.peekFirst();

            if (buyOrder == null || sellOrder == null) break;

            long quantity = Math.min(buyOrder.getQuantity(), sellOrder.getQuantity());
            double tradePrice = buyPrice;

            Trade trade = new Trade(buyOrder.getOrderId(), sellOrder.getOrderId() ,symbol,quantity,tradePrice);

            buyOrder.setQuantity(buyOrder.getQuantity() - quantity);
            sellOrder.setQuantity(sellOrder.getQuantity() - quantity);
            buyOrder.setUpdatedAt((new Date()).getTime());
            sellOrder.setUpdatedAt((new Date()).getTime());

            if(buyOrder.getQuantity() == 0) {
                buyOrder.setStatus(OrderStatus.EXECUTED);
                buyQueue.pollFirst();
            } else {
                buyOrder.setStatus(OrderStatus.PARTIAL_EXECUTED);
            }

            if(sellOrder.getQuantity() == 0) {
                buyOrder.setStatus(OrderStatus.EXECUTED);
                sellQueue.pollFirst();
            } else {
                sellOrder.setStatus(OrderStatus.PARTIAL_EXECUTED);
            }

            if (buyQueue.isEmpty()) buyOrders.remove(buyPrice);
            if (sellQueue.isEmpty()) sellOrders.remove(sellPrice);

            tradeConsumer.accept(trade);
        }
    }

}
