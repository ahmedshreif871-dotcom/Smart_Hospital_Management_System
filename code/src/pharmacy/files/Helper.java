
package pharmacy.files;

/**
 *
 * @author SDS Scholar
 */
public class Helper {
    
    public static void zzz(Runnable action) {
        javax.swing.Timer t = new javax.swing.Timer(2000, e -> action.run());
        t.setRepeats(false);
        t.start();
    }
    
    
    public static String isGoodName(String name){
        if(name.isBlank())
              return "Empty name input";
            
        if (!name.matches("[a-zA-Z0-9 ]+"))
              return "Name can only contains letters , numbers or spaces ";
        
        return "ok";
    }
    
}
/*

        
        
        
*/