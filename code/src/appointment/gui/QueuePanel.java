/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package appointment.gui;

import appointment.model.QueueEntry;
import appointment.model.QueueEntry.Status;
import appointment.service.QueueService;
import appointment.service.QueueOrderingStrategy;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ahmed
 */
public class QueuePanel extends javax.swing.JPanel {

    private static final String ALL_DOCTORS = "All Doctors";

    private final QueueService queueService;
    private final Supplier<List<String>> doctorIdsSupplier;
    private boolean reloadingDoctors = false;
    private final Function<String, String> patientNameResolver;
    private final Function<String, String> doctorNameResolver;

    /**
     * Creates the queue screen. The QueueService must be the SAME instance
     * used by AppointmentPanel, so a check-in there shows up here.
     */
    public QueuePanel(QueueService queueService,
                      Supplier<List<String>> doctorIdsSupplier,
                      Function<String, String> patientNameResolver,
                      Function<String, String> doctorNameResolver) {
        this.queueService = queueService;
        this.doctorIdsSupplier = doctorIdsSupplier;
        this.patientNameResolver = patientNameResolver != null ? patientNameResolver : id -> id;
        this.doctorNameResolver = doctorNameResolver != null ? doctorNameResolver : id -> id;

        initComponents();
        setupPanelLogic();
    }

    private void setupPanelLogic() {
        doctors_comboBox.addActionListener(e -> { if (!reloadingDoctors) refresh(); });
        ordering_comboBox.setSelectedItem(QueueOrderingStrategy.PRIORITY_FIRST);
        ordering_comboBox.setToolTipText("Choose how waiting patients are ordered");
        ordering_comboBox.addActionListener(e -> {
            Object selected = ordering_comboBox.getSelectedItem();
            if (selected instanceof QueueOrderingStrategy strategy) {
                queueService.setOrderingStrategy(strategy);
            }
        });
        queueService.addListener(() -> javax.swing.SwingUtilities.invokeLater(this::refresh));
        configureResponsiveLayout();
        reloadDoctors();

        queuetable.setDefaultEditor(Object.class, null);   // read-only table
        queuetable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setupButtons();
        refresh();
    }

    /** Replaces the generated fixed-gap layout with one that fits the available window width. */
    private void configureResponsiveLayout() {
        java.awt.Color pageBackground = new java.awt.Color(238, 239, 241);
        setBackground(pageBackground);
        setLayout(new java.awt.BorderLayout(0, 14));
        removeAll();

        javax.swing.JPanel statistics = new javax.swing.JPanel(new java.awt.GridLayout(1, 4, 20, 0));
        statistics.setOpaque(false);
        statistics.add(jPanel2);
        statistics.add(jPanel3);
        statistics.add(jPanel5);
        statistics.add(jPanel4);
        statistics.setPreferredSize(new java.awt.Dimension(0, 116));
        styleStatisticCard(jPanel2, jLabel3, waiting_no);
        styleStatisticCard(jPanel3, jLabel4, called_no);
        styleStatisticCard(jPanel5, jLabel5, consultation_no);
        styleStatisticCard(jPanel4, jLabel6, avg_wait_no);

        javax.swing.JPanel content = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(statistics, java.awt.BorderLayout.NORTH);

        jPanel6.removeAll();
        jPanel6.setLayout(new java.awt.BorderLayout(0, 10));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));

        javax.swing.JPanel controls = new javax.swing.JPanel();
        controls.setOpaque(false);
        controls.setLayout(new javax.swing.BoxLayout(controls, javax.swing.BoxLayout.Y_AXIS));

        javax.swing.JPanel orderingRow = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 2));
        orderingRow.setOpaque(false);
        orderingRow.add(orderingLabel);
        orderingRow.add(ordering_comboBox);

        javax.swing.JPanel actionRow = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 2));
        actionRow.setOpaque(false);
        actionRow.add(doctors_comboBox);
        actionRow.add(call_next_btn);
        actionRow.add(start_btn);
        actionRow.add(NoResponse_btn);
        controls.add(orderingRow);
        controls.add(actionRow);

        javax.swing.JPanel toolbar = new javax.swing.JPanel(new java.awt.BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(jLabel11, java.awt.BorderLayout.WEST);
        toolbar.add(controls, java.awt.BorderLayout.CENTER);

        jPanel6.add(toolbar, java.awt.BorderLayout.NORTH);
        jPanel6.add(jScrollPane1, java.awt.BorderLayout.CENTER);
        content.add(jPanel6, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.NORTH);
        add(content, java.awt.BorderLayout.CENTER);
    }

    private void styleStatisticCard(javax.swing.JPanel card, javax.swing.JLabel title, javax.swing.JLabel value) {
        card.removeAll();
        card.setOpaque(true);
        card.setBackground(java.awt.Color.WHITE);
        card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
        title.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        value.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        card.add(javax.swing.Box.createVerticalGlue());
        card.add(title);
        card.add(javax.swing.Box.createVerticalStrut(18));
        card.add(value);
        card.add(javax.swing.Box.createVerticalGlue());
    }

    /** Colors the buttons like the rest of the program and shows the row buttons only when a row is selected. */
    private void setupButtons() {
        ButtonStyle.apply(call_next_btn, ButtonStyle.SUCCESS, 12);
        ButtonStyle.apply(start_btn, ButtonStyle.PRIMARY, 12);
        ButtonStyle.apply(NoResponse_btn, ButtonStyle.DANGER, 12);

        // keep the buttons' places in the layout while hidden, so the others do not move
        if (jPanel6.getLayout() instanceof javax.swing.GroupLayout gl) {
            gl.setHonorsVisibility(start_btn, Boolean.FALSE);
            gl.setHonorsVisibility(NoResponse_btn, Boolean.FALSE);
        }
        queuetable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateRowButtons();
        });
        updateRowButtons();
    }

    private void updateRowButtons() {
        boolean selected = queuetable.getSelectedRow() >= 0;
        start_btn.setVisible(selected);
        NoResponse_btn.setVisible(selected);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        waiting_no = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        called_no = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        avg_wait_no = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        consultation_no = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        orderingLabel = new javax.swing.JLabel("Order by");
        ordering_comboBox = new javax.swing.JComboBox<>(QueueOrderingStrategy.values());
        call_next_btn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        queuetable = new javax.swing.JTable();
        doctors_comboBox = new javax.swing.JComboBox<>();
        start_btn = new javax.swing.JButton();
        NoResponse_btn = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 153));
        jLabel1.setText("Patient Queue");

        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 153, 51));
        jLabel2.setText("online");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE)
                    .addComponent(jLabel2))
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 153));
        jLabel3.setText("waiting");

        waiting_no.setFont(new java.awt.Font("Segoe UI Black", 1, 20)); // NOI18N
        waiting_no.setText("12");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(51, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(waiting_no, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(55, 55, 55))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(waiting_no)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 153));
        jLabel4.setText("called");

        called_no.setFont(new java.awt.Font("Segoe UI Black", 1, 20)); // NOI18N
        called_no.setText("12");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(58, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4)
                    .addComponent(called_no, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addComponent(called_no)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 153));
        jLabel6.setText("Avg wait");

        avg_wait_no.setFont(new java.awt.Font("Segoe UI Black", 1, 20)); // NOI18N
        avg_wait_no.setText("12");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(43, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addGap(55, 55, 55))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(69, 69, 69)
                .addComponent(avg_wait_no, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(avg_wait_no)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 153));
        jLabel5.setText("in consultation");

        consultation_no.setFont(new java.awt.Font("Segoe UI Black", 1, 20)); // NOI18N
        consultation_no.setText("12");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(jLabel5))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addComponent(consultation_no, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(consultation_no)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel11.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 153));
        jLabel11.setText("Live patient queue");

        call_next_btn.setBackground(new java.awt.Color(0, 153, 51));
        call_next_btn.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        call_next_btn.setForeground(new java.awt.Color(255, 255, 255));
        call_next_btn.setText("Call next");
        call_next_btn.addActionListener(this::call_next_btnActionPerformed);

        queuetable.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        queuetable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Token", "Patient", "Doctor", "Priority", "wait", "Status"
            }
        ));
        jScrollPane1.setViewportView(queuetable);

        doctors_comboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        start_btn.setBackground(new java.awt.Color(0, 0, 255));
        start_btn.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        start_btn.setForeground(new java.awt.Color(255, 255, 255));
        start_btn.setText("Start Consultation");
        start_btn.addActionListener(this::start_btnActionPerformed);

        NoResponse_btn.setBackground(new java.awt.Color(255, 51, 51));
        NoResponse_btn.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        NoResponse_btn.setForeground(new java.awt.Color(255, 255, 255));
        NoResponse_btn.setText("No response");
        NoResponse_btn.addActionListener(this::NoResponse_btnActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(start_btn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(NoResponse_btn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(orderingLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ordering_comboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(doctors_comboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(call_next_btn)
                        .addGap(27, 27, 27))))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(call_next_btn)
                    .addComponent(doctors_comboBox)
                    .addComponent(start_btn)
                    .addComponent(NoResponse_btn)
                    .addComponent(orderingLabel)
                    .addComponent(ordering_comboBox))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(56, 56, 56)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 65, Short.MAX_VALUE)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(84, 84, 84)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void call_next_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_call_next_btnActionPerformed
        String doctorId = selectedDoctorId();
        if (doctorId == null) {
            showError("Please choose a doctor first.");
            return;
        }
        Optional<QueueEntry> next = queueService.callNext(doctorId);
        refresh();
        if (next.isPresent()) {
            QueueEntry e = next.get();
            JOptionPane.showMessageDialog(this,
                    "Now calling " + e.getToken() + " - " + patientNameResolver.apply(e.getPatientId()),
                    "Call Next", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "No waiting patients for this doctor.",
                    "Call Next", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_call_next_btnActionPerformed

    private void start_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_start_btnActionPerformed
        String token = selectedToken();
        if (token == null) return;
        showResult(queueService.startConsultation(token), "Consultation started for " + token + ".");
    }//GEN-LAST:event_start_btnActionPerformed

    private void NoResponse_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NoResponse_btnActionPerformed
        String token = selectedToken();
        if (token == null) return;
        showResult(queueService.markNoResponse(token), token + " was removed from the queue (no response).");
    }//GEN-LAST:event_NoResponse_btnActionPerformed


    private String doctorLabel(String doctorId) {
        String name = doctorNameResolver.apply(doctorId);
        return (name == null || name.equals(doctorId)) ? doctorId : doctorId + " - " + name;
    }

    private static String doctorIdOf(Object label) {
        String text = label.toString();
        int i = text.indexOf(" - ");
        return i < 0 ? text : text.substring(0, i);
    }

    /** Re-reads the active doctors so doctors added in the Doctors screen appear here. */
    public void reloadDoctors() {
        Object previous = doctors_comboBox.getSelectedItem();
        String previousId = (previous == null || ALL_DOCTORS.equals(previous)) ? null : doctorIdOf(previous);
        List<String> items = new ArrayList<>();
        items.add(ALL_DOCTORS);
        List<String> ids = doctorIdsSupplier != null ? doctorIdsSupplier.get() : List.of();
        String selected = ALL_DOCTORS;
        for (String id : ids) {
            String label = doctorLabel(id);
            items.add(label);
            if (id.equals(previousId)) selected = label;
        }
        reloadingDoctors = true;
        try {
            doctors_comboBox.setModel(new DefaultComboBoxModel<>(items.toArray(new String[0])));
            doctors_comboBox.setSelectedItem(selected);
        } finally {
            reloadingDoctors = false;
        }
    }

    /** Reloads the table and the four number cards from the QueueService. */
    public void refresh() {
        String doctorId = selectedDoctorId();   // null means all doctors
        DefaultTableModel model = (DefaultTableModel) queuetable.getModel();
        model.setRowCount(0);

        int waiting = 0, called = 0, inConsultation = 0, waitingMinutes = 0;
        for (QueueEntry e : queueService.getActiveQueue()) {
            if (doctorId != null && !doctorId.equals(e.getDoctorId())) continue;

            int wait = minutesSince(e.getCheckInTime());
            model.addRow(new Object[]{
                e.getToken(),
                patientNameResolver.apply(e.getPatientId()),
                doctorNameResolver.apply(e.getDoctorId()),
                e.getPriority(),
                wait + " min",
                e.getStatus()
            });

            if (e.getStatus() == Status.WAITING) {
                waiting++;
                waitingMinutes += wait;
            } else if (e.getStatus() == Status.CALLED) {
                called++;
            } else if (e.getStatus() == Status.IN_CONSULTATION) {
                inConsultation++;
            }
        }
        waiting_no.setText(String.valueOf(waiting));
        called_no.setText(String.valueOf(called));
        consultation_no.setText(String.valueOf(inConsultation));
        avg_wait_no.setText(String.valueOf(waiting == 0 ? 0 : waitingMinutes / waiting));   // minutes
    }

    private int minutesSince(LocalTime time) {
        return (int) Math.max(0, Duration.between(time, LocalTime.now()).toMinutes());
    }

    /** Returns the chosen doctor id, or null when "All Doctors" is selected. */
    private String selectedDoctorId() {
        Object item = doctors_comboBox.getSelectedItem();
        if (item == null || ALL_DOCTORS.equals(item)) return null;
        return doctorIdOf(item);
    }

    /** Returns the token of the selected row, or null (with a message) if nothing is selected. */
    private String selectedToken() {
        int row = queuetable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient from the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return queuetable.getValueAt(row, 0).toString();
    }

    private void showResult(String result, String successMessage) {
        refresh();
        if ("OK".equals(result)) {
            JOptionPane.showMessageDialog(this, successMessage, "Queue", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showError(result);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Queue", JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton NoResponse_btn;
    private javax.swing.JLabel avg_wait_no;
    private javax.swing.JButton call_next_btn;
    private javax.swing.JLabel called_no;
    private javax.swing.JLabel consultation_no;
    private javax.swing.JComboBox<String> doctors_comboBox;
    private javax.swing.JComboBox<QueueOrderingStrategy> ordering_comboBox;
    private javax.swing.JLabel orderingLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable queuetable;
    private javax.swing.JButton start_btn;
    private javax.swing.JLabel waiting_no;
    // End of variables declaration//GEN-END:variables
}
