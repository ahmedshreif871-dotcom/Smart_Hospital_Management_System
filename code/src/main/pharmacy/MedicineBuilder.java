/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pharmacy;

import pharmacy.files.MedicineHandle;
import java.io.IOException;

/**
 *
 * @author SDS Scholar
 */
public class MedicineBuilder {

    private int id;
    private String name;
    private String type;
    private int price = 0;
    private int quantity = 0;

    public MedicineBuilder id(int id) {
        this.id = id;
        return this;
    }

    public MedicineBuilder name(String name) {
        this.name = name;
        return this;
    }

    public MedicineBuilder type(String type) {
        this.type = type;
        return this;
    }


    public MedicineBuilder price(int price) {
        this.price = price;
        return this;
    }

    public MedicineBuilder quantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public Medicine build() throws IOException {
        int x= id;
        if(x==0){
            x=MedicineHandle.getMax();
        }
        return new Medicine(x, name, type, price, quantity);
    }
}

