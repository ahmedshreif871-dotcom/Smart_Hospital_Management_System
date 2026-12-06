/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pharmacy;

import java.io.IOException;

/**
 *
 * @author SDS Scholar
 */
public class Medicine {
    private String name;
    private int id;
    private String type;
    private String storageCase;
    private int price;
    private int quantity;
    
    
    public Medicine (int id,String name, String type,int price, int quantity ) {
        this.name=name.trim();
        this.type=type.trim();
        this.id=id;
        this.price = price;
        this.quantity = quantity;
        this.updateStorageCase();
    }
    
    public String getName(){
        return name;
    }
    
    public void setName(String name){
        this.name=name;
    }
    
    public int getID(){
        return id;
    }
    
    public String getType() {
    return type;
}

    public void setType(String type) {
        this.type = type;
    }

    
    public static String getStorageCase(int quantity){
        if(quantity==0)
            return"Out Of Stock";
        
        if(quantity < 20)
            return"Low Stock";
        
        return"In Stock";
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.updateStorageCase();
    }
    
    
    public String getStorageCase(){
        return this.storageCase;
    }
    
    public void updateStorageCase(){
        this.storageCase=Medicine.getStorageCase(this.getQuantity());
    }
    
    public String toStringF(){
        return id+","+name+","+type+","+price+","+quantity;
    }
    
}
