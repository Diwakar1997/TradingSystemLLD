package org.example;

import org.example.entities.Order;
import org.example.entities.Trade;
import org.example.entities.User;
import org.example.enums.OrderType;
import org.example.service.OrderManager;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class Exchange {
    private final ConcurrentMap<String, OrderManager> ordersManagers = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, User> users = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, Order> allOrders = new ConcurrentHashMap<>();

    private final ExecutorService tradeExecutor = Executors.newCachedThreadPool();

    private static final AtomicLong nextId = new AtomicLong(0);

    private final Consumer<Trade> onTrade;

    Exchange(Consumer<Trade> onTrade) {
        this.onTrade = onTrade;
    }

    void registerUser(User u) { users.put(u.getId(), u); }


    long placeOrder(long userId, OrderType type, String symbol, long qty, double price, long exp) {
        if (!users.containsKey(userId)) throw new IllegalArgumentException("Unknown user " + userId);
        if (qty <= 0 || price <= 0.0) throw new IllegalArgumentException("Invalid qty/price");

        long oid = nextId.incrementAndGet();
        Order o = new Order(oid, userId, type, symbol, qty, price, exp);
        allOrders.put(oid, o);
        OrderManager om = ordersManagers.computeIfAbsent(symbol, s -> new OrderManager(s, this::publishTrade));
        om.placeOrder(o);

        return oid;
    }

    public Order queryOrder(long userId, long orderId) {
        Order o = allOrders.get(orderId);
        if (o == null) return null;
        if (o.getUserId() != userId) throw new SecurityException("User doesn't own order");
        return o;
    }

    boolean cancelOrder(long userId, long orderId) {
        Order o = allOrders.get(orderId);
        if (o == null) return false;
        if (o.getUserId() != userId) throw new SecurityException("User doesn't own order");
        OrderManager b = ordersManagers.get(o.getSymbol());
        boolean res = b.cancelOrder(orderId);
        if (res) allOrders.remove(orderId);
        return res;
    }


    private void publishTrade(Trade trade) {
        tradeExecutor.execute(() -> {
            onTrade.accept(trade);
        });
    }
}
