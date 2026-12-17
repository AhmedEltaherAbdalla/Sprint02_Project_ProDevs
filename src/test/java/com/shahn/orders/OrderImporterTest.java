package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderImporterTest {

    @ParameterizedTest
    @CsvSource({
            "'SO-1001,01012345678,Aya Hassan,SH-101,1', 'Expected 6 fields but got 5'",
            "'SO-1001,01012345678,Aya Hassan,SH-101,five,DELIVERED', 'Quantity is not a number: five'",
            "'SO-1001,01012345678,Aya Hassan,SH-101,0,DELIVERED', 'Quantity must be positive: 0'",
            "'SO-1001,010123456,Aya Hassan,SH-101,2,DELIVERED', 'Phone must be 11 digits: 010123456'",
            "'SO-1001,01012345678,Aya Hassan,SH-102,1,DELIVERED', 'Unknown product: SH-102'",
            "'SO-1001,01012345678,Aya Hassan,SH-101,2,DELIVERED', 'Out of stock: SH-101 wants 2, 1 left'",
            "'SO-1001,01012345678,Aya Hassan,SH-101,2,ACQUIRED', 'Unknown status: ACQUIRED'"
    })
    void badLinesReasonTest(String row, String expectedReason, @TempDir Path tempDir) throws IOException{
        Path csvFile=tempDir.resolve("mock_order.csv");
        // Add the file
        Files.writeString(csvFile,
                "orderId,customerPhone,customerName,sku,quantity,status\n"+row+"\n");

        Shop shop=new Shop(new Inventory(),new Repository<>());
        Product product=new Product("SH-101","TEST ITEM", Category.AUDIO,50_000,1);
        shop.inventory().save(product.sku(),product);
        String report=OrderImporter.importOrders(shop, csvFile.toString());
        assertTrue(report.contains("line 2: "+expectedReason));
        //Make sure the orders list hasn't been added to
        assertTrue(shop.orders().findAll().isEmpty());
    }

    @Test
    void duplicateOrderTest(@TempDir Path tempDir)throws IOException{
        Path csvFile=tempDir.resolve("mock_orders");
        Files.writeString(csvFile,
                """
                        orderId,customerPhone,customerName,sku,quantity,status
                        SO-1001,01012345678,Aya Hassan,SH-101,1,DELIVERED
                        SO-1001,01012345678,Mohamed Hassan,SH-101,1,DELIVERED
                        """);
        Shop shop=new Shop(new Inventory(),new Repository<>());
        Product product=new Product("SH-101","TEST ITEM", Category.AUDIO,50_000,1);
        shop.inventory().save(product.sku(),product);
        String report=OrderImporter.importOrders(shop, csvFile.toString());
        assertTrue(report.contains("line 3: Duplicate order id: SO-1001"));
        //Make sure the orders list hasn't been added to
        assertEquals(1, shop.orders().findAll().size());
    }

}
