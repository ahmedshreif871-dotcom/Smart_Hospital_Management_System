/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pharmacy.files;

import pharmacy.Medicine;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 *
 * @author SDS Scholar
 */
public class MedicineTypesHandle {
   
    public static List<String>loadAllTypes() throws IOException{
        List<String > arr= new ArrayList<>();
        try (BufferedReader r =new BufferedReader(new FileReader(hospital.DataFiles.file("medicinetypes.txt").toString())))
        {
            String t;
            while((t=r.readLine())!=null)
               
                arr.add(t.trim());
            }
        return arr;  
    }
      
    public static void saveAllTypes(List<String> types) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(hospital.DataFiles.file("medicinetypes.txt").toString()))) 
        {
            for (String t : types) 
            {
                w.write(t.trim());
                w.newLine();
            }
        }
    }
   
    public static void addNewType(String newType) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(hospital.DataFiles.file("medicinetypes.txt").toString(), true))) {
            w.write(newType.trim());
            w.newLine();
        }
    }
    
    private static void changeAssTo(String oldType,String newType) throws IOException{
        List<Medicine> ms = MedicineHandle.loadStorage();
        for(Medicine m : ms){
            if(m.getType().equals(oldType))
                m.setType(newType.trim());
        }
         MedicineHandle.saveStorage(ms);
        
    }
    
    public static void renameType(String oldType,String newType) throws IOException{
        List<String> types = loadAllTypes();

        for (int i = 0; i < types.size(); i++) 
        {
            if (types.get(i).equals(oldType)) 
                types.set(i, newType.trim()); 
        }
        saveAllTypes(types);
        changeAssTo(oldType, newType);
        
    }
    
    public static void fillCombo(JComboBox<String> combo) throws IOException {
        List<String> types = loadAllTypes();
        combo.setModel(new DefaultComboBoxModel<>(types.toArray(new String[0])));
    }

     public static void fillComboNoFake(JComboBox<String> combo) throws IOException {
        List<String> types = loadAllTypes();
        types.remove(0);
        combo.setModel(new DefaultComboBoxModel<>(types.toArray(new String[0])));
    }

     
     public static boolean isExist(String name) throws IOException {
        List<String> types = loadAllTypes();

        for (String t : types) {
            if (t.equalsIgnoreCase(name.trim())) 
                return true;
        }
        return false;
    }


}
    
    
    

