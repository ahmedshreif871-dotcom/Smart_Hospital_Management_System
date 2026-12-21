/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */


import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import users.HospitalUser;
import users.UserFactory;

/**
 *
 * @author SDS Scholar
 */
public class LoginScr extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginScr.class.getName());

    /**
     * Creates new form LoginScr
     */
    public LoginScr() {
        initComponents();
        applyTheme();
    }

    /**
     * Re-styles the form to match the main program (navy sidebar colour, light background,
     * blue accent, Segoe UI). It reuses the same components, so the login logic is untouched.
     */
    private void applyTheme() {
        Color pageBg = new Color(242, 245, 249);
        Color blue = new Color(41, 86, 138);
        Color blueHover = new Color(33, 70, 112);
        Color textDark = new Color(20, 42, 68);
        Color muted = new Color(90, 107, 125);
        Color border = new Color(195, 208, 224);

        setTitle("Smart Hospital System");
        setResizable(false);

        // ----- right: login card -----
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(textDark);

        JLabel headingSub = new JLabel("Sign in to continue");
        headingSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headingSub.setForeground(muted);

        styleFieldLabel(jLabel1, "Username", textDark);
        styleFieldLabel(jLabel2, "Password", textDark);
        styleInput(username, border);
        styleInput(password, border);

        msg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msg.setForeground(new Color(192, 57, 43));
        msg.setHorizontalAlignment(SwingConstants.LEFT);
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);
        msg.setPreferredSize(new Dimension(100, 20));
        msg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        jButton1.setText("Log in");
        jButton1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jButton1.setForeground(Color.WHITE);
        jButton1.setBackground(blue);
        jButton1.setOpaque(true);
        jButton1.setFocusPainted(false);
        jButton1.setBorderPainted(false);
        jButton1.setCursor(new Cursor(Cursor.HAND_CURSOR));
        jButton1.setAlignmentX(Component.LEFT_ALIGNMENT);
        jButton1.setPreferredSize(new Dimension(100, 42));
        jButton1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        jButton1.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { jButton1.setBackground(blueHover); }
            @Override public void mouseExited(MouseEvent e)  { jButton1.setBackground(blue); }
        });

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        headingSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(214, 224, 236), 1, true),
                new EmptyBorder(28, 32, 28, 32)));
        card.setPreferredSize(new Dimension(360, 380));
        card.add(heading);
        card.add(Box.createVerticalStrut(2));
        card.add(headingSub);
        card.add(Box.createVerticalStrut(22));
        card.add(jLabel1);
        card.add(Box.createVerticalStrut(5));
        card.add(username);
        card.add(Box.createVerticalStrut(14));
        card.add(jLabel2);
        card.add(Box.createVerticalStrut(5));
        card.add(password);
        card.add(Box.createVerticalStrut(10));
        card.add(msg);
        card.add(Box.createVerticalStrut(8));
        card.add(jButton1);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(pageBg);
        right.setPreferredSize(new Dimension(460, 440));
        right.add(card);

        // ----- put it together -----
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(right, BorderLayout.CENTER);
        getRootPane().setDefaultButton(jButton1);   // Enter key = Log in
        pack();
        setLocationRelativeTo(null);
    }

    private void styleFieldLabel(JLabel label, String text, Color color) {
        label.setText(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(color);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setPreferredSize(new Dimension(100, 20));
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
    }

    private void styleInput(JTextField field, Color borderColor) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setHorizontalAlignment(JTextField.LEFT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(100, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }
    
    private static String signIn(String userName,String passWord) throws FileNotFoundException, IOException{
            String answer = "";
        try (BufferedReader r =new BufferedReader(new FileReader(hospital.DataFiles.file("users.txt").toFile())))
        {
            String mf;
          
           
            while((mf=r.readLine())!=null)
            {
                 int progress = 0;
                String[]parts= mf.split("\\|");
                if (parts.length < 3) continue;   // skip blank or broken lines
                
                if(userName.equals(parts[0].trim()))
                    progress ++;
                if(passWord.equals(parts[1].trim()))
                    progress ++;
                
                if(progress != 2)
                    continue;
                else{
                    answer = parts[2].trim();
                    break;
                }
            }
        }
        
        return answer;
        
        
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        username = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        msg = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jButton1.setText("Log in!");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        username.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        username.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(102, 102, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Username");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Password");

        msg.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        msg.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(131, 131, 131)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(233, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(msg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(password))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(username)))
                .addGap(48, 48, 48))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(msg, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(username, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(password, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 74, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31))
        );

        pack();
    }// </editor-fold>                        

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // TODO add your handling code here:
        String user = username.getText().trim();
     
        String pass= new String(password.getPassword());
        pass = pass.trim();

        if(user.isBlank() || pass.isBlank()){
            msg.setText("Empty inputs try again !");
            return; 
        }
        
       try {
    String answer = signIn(user, pass);

    if (answer.equals("")) {
        msg.setText("Wrong username or password");
    } else {
        HospitalUser authenticatedUser = UserFactory.create(user, answer);
        MainFrame m = new MainFrame();
        m.deactivateButtons(authenticatedUser);
        dispose();
    }
} catch (Exception e) {
    e.printStackTrace();
    msg.setText("Cannot open main screen");
}
        
       
        
    }                                        

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.util.Locale.setDefault(java.util.Locale.US);   // same digits, dates and number formats on Arabic and English laptops
        // Default look and feel, same as MainFrame (Nimbus removed so colours match the program theme)

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new LoginScr().setVisible(true));
    }

    // Variables declaration - do not modify                     
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel msg;
    private javax.swing.JPasswordField password;
    private javax.swing.JTextField username;
    // End of variables declaration                   
}
