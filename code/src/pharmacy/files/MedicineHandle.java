/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pharmacy.files;

import pharmacy.Medicine;
import static pharmacy.files.MedicineTypesHandle.loadAllTypes;
import static pharmacy.files.MedicineTypesHandle.saveAllTypes;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;

/**
 *
 * @author SDS Scholar
 */
public class MedicineHandle {
    
    
    private static void setMax(int max) throws IOException{
        
        try (BufferedWriter w =new BufferedWriter(new FileWriter(hospital.DataFiles.file("medecinemax.txt").toString())))
           {w.write(Integer.toString(max));}
    }
    
    public static int getMax() throws IOException{
        String x;
      try (BufferedReader r =new BufferedReader(new FileReader(hospital.DataFiles.file("medecinemax.txt").toString())))
           { x=r.readLine();}
       
      return Integer.parseInt(x);
    }
    
    public static void incrMax() throws IOException{
        int max=getMax();
        setMax(max+1);
    }
    
    public static synchronized List<Medicine>loadStorage() throws IOException{
        List<Medicine> arr= new ArrayList<>();
        try (BufferedReader r =new BufferedReader(new FileReader(hospital.DataFiles.file("pharmacystorage.txt").toString())))
        {
            String mf;
            while((mf=r.readLine())!=null)
            {
                
                String[]parts= mf.split(",");
                int id= Integer.parseInt(parts[0]);
                String name= parts[1];
                String type= parts[2];
                int price=Integer.parseInt(parts[3]);
                int quantity= Integer.parseInt(parts[4]);
                
                arr.add(new Medicine(id,name,type,price,quantity));
            }
        }
      
      return arr;  
    }
    
    public static synchronized void saveStorage(List<Medicine>arr) throws IOException{
        
        try (BufferedWriter w =new BufferedWriter(new FileWriter(hospital.DataFiles.file("pharmacystorage.txt").toString())))
           {
               for(Medicine m:arr)
               {
                   w.write(m.toStringF());
                   w.newLine();
               }
           }
    }
    
    public static synchronized boolean addNewMedicine(Medicine m) throws IOException{
        if(m==null)
            return false;
       
        try (BufferedWriter w = new BufferedWriter(new FileWriter(hospital.DataFiles.file("pharmacystorage.txt").toString(), true))) 
        {
         w.write(m.toStringF());
         w.newLine();
         incrMax();
        }
        return true;
    }
    
    
    public static boolean isExist(String name) throws IOException {
        List<Medicine> ms = loadStorage();

        for (Medicine m : ms) {
            if (m.getName().equalsIgnoreCase(name.trim())) 
                return true;
            
        }
        return false;
    }
    
    public static synchronized void rename(int id, String newName) throws IOException {
    List<Medicine> ms = loadStorage();

        for (int i = 0; i < ms.size(); i++) 
        {
            if (ms.get(i).getID()==id) 
                ms.get(i).setName(newName); 
        }
        saveStorage(ms);
        

    
    }
    
    public static synchronized void reType(int id, String newType) throws IOException {
    List<Medicine> ms = loadStorage();

        for (int i = 0; i < ms.size(); i++) 
        { 
            if (ms.get(i).getID()==id) 
                ms.get(i).setType(newType);
        }
        saveStorage(ms);
        
   }
    
    public static synchronized void rePrice(int id, int newPrice) throws IOException {
    List<Medicine> ms = loadStorage();

        for (int i = 0; i < ms.size(); i++) 
        { 
            if (ms.get(i).getID()==id) 
                ms.get(i).setPrice(newPrice);
        }
        saveStorage(ms);
        
   }
    
    
    public static synchronized void reStorage(int id, int newQuantity) throws IOException {
    List<Medicine> ms = loadStorage();

        for (int i = 0; i < ms.size(); i++) 
        { 
            if (ms.get(i).getID()==id) 
                ms.get(i).setQuantity(newQuantity);
        }
        saveStorage(ms);
        
   }

}
