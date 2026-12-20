import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        java.util.Locale.setDefault(java.util.Locale.US);   // same digits, dates and number formats on Arabic and English laptops

      //  new MainFrame();

        new LoginScr().setVisible(true); ;
    }
}
