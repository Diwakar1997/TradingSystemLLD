package org.example;

import org.example.entities.User;
import org.example.enums.OrderType;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Exchange exchange = new Exchange(trade -> {
            System.out.println("[ORDER EXECUTED] " + trade);
        });

        // create dummy users
        User u1 = new User(1L, "abc", "9999991111", "abc@gamil.com");
        User u2 = new User(2L, "xyx", "9999992222", "abc@gamil.com");
        User u3 = new User(3L, "xyz", "9999993333", "abc@gamil.com");
        exchange.registerUser(u1); exchange.registerUser(u2); exchange.registerUser(u3);

        String symbol = "RELIANCE";

        long oid1 = exchange.placeOrder(u1.getId(), OrderType.BUY, symbol, 50, 100.0, 5000);
        System.out.println("u1 order id: " + oid1);

        long oid2= exchange.placeOrder(u2.getId(), OrderType.SELL, symbol, 20, 100.0, 5000);
        System.out.println("u2 order id: " + oid2);

        boolean isCancelled  = exchange.cancelOrder(1L, oid1);
        System.out.println("Cancelled order " + (isCancelled ? " YES": "NO"));

        long oid3 = exchange.placeOrder(u3.getId(), OrderType.BUY, symbol, 50, 100.0, 5000);
        System.out.println("u3 order id: " + oid3);

        isCancelled  = exchange.cancelOrder(3L, oid3);
        System.out.println("Cancelled order " + (isCancelled ? " YES": "NO"));

        exchange.queryOrder(1L, oid1);

    }
}