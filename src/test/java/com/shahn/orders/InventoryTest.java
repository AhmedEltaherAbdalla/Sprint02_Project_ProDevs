package com.shahn.orders;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

public class InventoryTest {

    @Test
    void zeroStockTake(){
        Product product=new Product("SH-203","Test Item",Category.AUDIO,50,1);
        Inventory inv=new Inventory();
        inv.save(product.sku(),product);

        //Take the last item
        inv.take(product.sku(),1);

        //Try to take 1 more from the stock
        Inventory.OutOfStockException exception= assertThrows(Inventory.OutOfStockException.class,()-> inv.take(product.sku(),1));
        assertEquals("Out of stock: SH-203 wants 1, 0 left",exception.getMessage());
    }

    @Test
    void immutableList(){
        Product product=new Product("SH-201","Test Item1",Category.AUDIO,50,1);
        Product product2=new Product("SH-203","Test Item2",Category.CASES,50,2);
        Inventory inv=new Inventory();
        inv.save(product.sku(),product);
        inv.save(product2.sku(),product2);

        List<Product> productList=inv.findAll();
        assertThrows(UnsupportedOperationException.class,()->{
            Product product3=new Product("SH-204","Test Item3",Category.CASES,50,5);
            productList.add(product3);
        });
    }
}
