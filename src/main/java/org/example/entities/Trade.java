package org.example.entities;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;


public class Trade {
    Long tradeId;
    Long buyerOrderId;
    Long sellerOrderId;
    String symbol;
    Long quantity;
    Double price;
    Long timestamp;

    private static final AtomicLong nextId = new AtomicLong(0);

    public Trade(Long buyerOrderId, Long sellerOrderId, String symbol, Long q, Double price) {
        this.tradeId = nextId.incrementAndGet();
        this.buyerOrderId = buyerOrderId;
        this.sellerOrderId = sellerOrderId;
        this.symbol = symbol;
        this.quantity = q;
        this.price = price;
        this.timestamp = (new Date()).getTime();
    }
}
