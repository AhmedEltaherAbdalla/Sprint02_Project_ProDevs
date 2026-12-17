package com.shahn.orders;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Shahn Store Order Service: the starting point.
 * Build the domain, the repository, the importer and the day report (see the project brief),
 * then run the import here and print the report.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        Shop shop = new Shop(new Inventory(), new Repository<>());

        // products first, because orders need them
        String productProblems = OrderImporter.importInventory(shop, "data/products.csv");
        String orderResult = OrderImporter.importOrders(shop, "data/orders_import.csv");

        DayReport report = new DayReport(shop.orders().findAll(), shop.inventory());


        System.out.print(productProblems);
        System.out.println(orderResult);
        System.out.println();
        System.out.println(report.format());
        Path reportPath=Path.of("report.txt");
        try(BufferedWriter writer= Files.newBufferedWriter(reportPath)){
                writer.write(orderResult+"\n"+report.format());
        }
    }
}