package com.shahn.orders;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String sku,int requestedQuantity,int stockQuantity){
        super("Out of stock: "+ sku+  " wants "+ requestedQuantity +", "+stockQuantity+" left");
    }
}
