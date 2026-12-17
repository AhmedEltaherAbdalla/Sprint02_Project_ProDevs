package com.shahn.orders;

import java.util.Optional;

public class Inventory extends Repository<String,Product>{

    static class OutOfStockException extends RuntimeException{
        public OutOfStockException(String sku,int requestedQuantity,int stockQuantity){
            super("Out of stock: "+ sku+  " wants "+ requestedQuantity +", "+stockQuantity+" left");
        }
    }
    void take(String sku, int quantity){
        Optional<Product> optionalProduct=this.findById(sku);
        if(optionalProduct.isPresent()){
            Product product=optionalProduct.get();
           if(!product.stockAvailable(quantity))
               throw new OutOfStockException(product.sku(),quantity,product.stock());
           // Update the inventory record (have to create a new product record since records are immutable
           this.save(product.sku(),
                   new Product(product.sku(), product.name(), product.category(),product.price(), product.stock()-quantity));
        }
    }
}
