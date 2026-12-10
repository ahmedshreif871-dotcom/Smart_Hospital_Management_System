import pharmacy.gui.PharmacyStorage;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Test launcher for the pharmacy module only.
 * In the real project the shared MainFrame will add PharmacyStorage as one of its cards.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        // SwingUtilities.invokeLater(() -> {
        //     JFrame frame = new JFrame("Pharmacy Test");
        //     try {
        //         frame.setContentPane(new PharmacyStorage());
        //     } catch (IOException ex) {
        //         System.getLogger(Main.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        //     }
        //     frame.pack();
        //     frame.setLocationRelativeTo(null);
        //     frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //     frame.setVisible(true);
        // });

        new MainFrame() ;
    }
}
