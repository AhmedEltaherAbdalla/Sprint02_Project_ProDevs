package com.shahn.orders;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class OrderImporter {

    static String importInventory(Inventory inv,String filePath){
        StringBuilder report=new StringBuilder();
        Path pathObj=Path.of(filePath);
        try(BufferedReader reader= Files.newBufferedReader(pathObj)){
            //Skip the first line
            reader.readLine();
            String line;
            long rowNumber=1; //Used for error reporting
            while((line=reader.readLine())!=null){
                rowNumber+=1;
                String[] productInfo=line.split(",",-1);
                if(line.isBlank())
                    continue;
                else if(productInfo.length!=5) {
                    report.append(String.format("Row %d: Expected 5 fields but got %d\n",rowNumber, productInfo.length));
                    continue;
                }
                String sku=productInfo[0].strip();
                String name=productInfo[1].strip();
                long price=0;
                int quantity=0;
                Category category;
                // Try and catch around each field for more granular error reporting
                try {
                    category = Category.valueOf(productInfo[2].strip().toUpperCase());
                } catch (IllegalArgumentException e) {
                    report.append(String.format("Row %d: Invalid category: %s\n",rowNumber,e.getMessage()));
                    continue;
                }
                try{
                    price=Long.parseLong(productInfo[3].strip());
                }catch (NumberFormatException e){
                    report.append(String.format("Row %d: Failed to parse price, should be a valid long: %s\n",rowNumber,e.getMessage()));
                    continue;
                }
                try{
                    quantity= Integer.parseInt(productInfo[4].strip());
                }catch (NumberFormatException e){
                    report.append(String.format("Row %d: Failed to parse quantity should be a valid int:%s\n",rowNumber,e.getMessage()));
                    continue;
                }
                try{
                    Product p=new Product(sku,name,category,price,quantity);
                    inv.save(sku,p);
                }catch (IllegalArgumentException e){
                    report.append(String.format("Row %d: Failed to create product: %s\n",rowNumber,e.getMessage()));
                    continue;
                }
            }

        }catch (IOException e){
            report.append(String.format("Failed to load up inventory file: %s\n", e.getMessage()));
        }
        return  report.toString();
    }

    static String importOrders(Repository<String,Order>orders,final Inventory inv,String filePath){
        Path pathObj=Path.of(filePath);
        StringBuilder report=new StringBuilder();
        long imported=0,problems=0;
        try(BufferedReader reader=Files.newBufferedReader(pathObj)){
            //Skip header
            Set<String> seenOrderIds=new HashSet<>();
            reader.readLine();
            String line;
            long rowNumber=1;
            while((line=reader.readLine())!=null){
                rowNumber+=1;
                String[] orderInfo= line.split(",",-1);
                if(line.isBlank())
                    continue;
                if(orderInfo.length!=6) {
                    report.append(String.format("line %d: Expected 6 fields but got %d\n", rowNumber,orderInfo.length));
                    problems+=1;
                    continue;
                }
                Customer customer;
                try{
                    customer=new Customer(orderInfo[2].strip(),orderInfo[1].strip());
                }catch (IllegalArgumentException e){
                    report.append(String.format("line %d: %s\n",rowNumber,e.getMessage()));
                    problems+=1;
                    continue;
                }
                Order order;
                String orderId=orderInfo[0].strip();
                String sku=orderInfo[3].strip();
                int quantity=0;
                try{
                    quantity= Integer.parseInt(orderInfo[4].strip());
                }catch (NumberFormatException e){
                    report.append(String.format("line %d: Quantity is not a number: %s\n",rowNumber,orderInfo[4].strip()));
                    problems+=1;
                    continue;
                }
                OrderStatus status;
                try{
                    status=OrderStatus.valueOf(orderInfo[5].strip().toUpperCase());
                }catch (IllegalArgumentException e){
                    report.append(String.format("line %d: Unknown status: %s\n",rowNumber,orderInfo[5].strip().toUpperCase()));
                    problems+=1;
                    continue;
                }
                try{
                    if(inv.findById(sku).isEmpty())
                        throw new IllegalArgumentException("Unknown product: "+sku);
                    Product product=inv.findById(sku).get();
                    order=new Order(orderId,customer,sku,quantity,status,product.price()*(long)quantity);
                } catch (IllegalArgumentException e){
                    report.append(String.format("line %d: %s\n",rowNumber,e.getMessage()));
                    problems+=1;
                    continue;
                }
                if(!seenOrderIds.contains(orderId)) {
                    if(status!=OrderStatus.CANCELLED){
                        try{
                            inv.take(sku,quantity);
                        }catch(OutOfStockException e){
                            problems+=1;
                            report.append(String.format("line %d: %s\n",rowNumber,e.getMessage()));
                            continue;
                        }
                    }
                    imported+=1;
                    orders.save(orderId, order);
                    seenOrderIds.add(orderId);
                }
                else {
                    problems+=1;
                    report.append(String.format("line %d: Duplicate order id: %s\n", rowNumber, orderId));
                }
            }
        }catch (IOException e){
            report.append(String.format("Failed to load up orders file: %s\n", e.getMessage()));
        }
        return String.format("%d orders imported and %d problems, in file order: ",imported,problems)+report.toString();
    }
}
