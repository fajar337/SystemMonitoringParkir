package MonitorParkir;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;

public class DialogInput extends javax.swing.JDialog {

    public DialogInput(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);

        // JTable read only
        jTblInput.setDefaultEditor(Object.class, null);

        // UX kecil
        jTblInput.setSelectionBackground(new java.awt.Color(0, 153, 204));
        jTblInput.setSelectionForeground(java.awt.Color.WHITE);

        setTanggalJam();
        generateNoTiket();
        loadDataDalam();
            java.awt.EventQueue.invokeLater(new Runnable() {
        public void run() {
            jComboJenis.requestFocusInWindow();
        }
    });
    }

    // ================= SET TANGGAL & JAM =================
    private void setTanggalJam() {
        Date now = new Date();
        SimpleDateFormat jam = new SimpleDateFormat("HH:mm:ss");

        jDateMasuk.setDate(now);
        jTextJamMasuk.setText(jam.format(now));
    }

    // ================= LOAD DATA DALAM =================
    private void loadDataDalam() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT * FROM parkirdb WHERE biaya = 0 ORDER BY tglmasuk DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) jTblInput.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nomortiket"),
                    rs.getString("nomorkendaraan"),
                    rs.getString("jeniskendaraan"),
                    rs.getString("tglmasuk"),
                    rs.getString("jammasuk"),
                    rs.getString("biaya")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage());
        }
    }

    // ================= RESET FORM =================
    private void resetForm() {
        jTextNopol.setText("");
        jComboJenis.setSelectedIndex(0);
        setTanggalJam();
        generateNoTiket();
    }

    // ================= GENERATE NO TIKET =================
    private void generateNoTiket() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT MAX(nomortiket) AS lastTiket FROM parkirdb";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            String tiket = "TKT-0001";

            if (rs.next()) {
                String last = rs.getString("lastTiket");
                if (last != null) {
                    int no = Integer.parseInt(last.substring(4)) + 1;
                    tiket = String.format("TKT-%04d", no);
                }
            }

            jTextTiket.setText(tiket);
            jTextTiket.setEditable(false);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal generate tiket: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSpinner1 = new javax.swing.JSpinner();
        jPanel1 = new javax.swing.JPanel();
        jLabelTiket = new javax.swing.JLabel();
        jLabelJenis = new javax.swing.JLabel();
        jLabelNopol = new javax.swing.JLabel();
        jTextNopol = new javax.swing.JTextField();
        jTextTiket = new javax.swing.JTextField();
        jLabelTglMasuk = new javax.swing.JLabel();
        jComboJenis = new javax.swing.JComboBox<>();
        jLabelJamMasuk = new javax.swing.JLabel();
        jTextJamMasuk = new javax.swing.JTextField();
        jBtnSimpan = new javax.swing.JButton();
        jBtnDataDalam = new javax.swing.JButton();
        jBtnKendKeluar = new javax.swing.JButton();
        jDateMasuk = new com.toedter.calendar.JDateChooser();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTblInput = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabelTiket.setText("Nomor Tiket");

        jLabelJenis.setText("Jenis Kendaraan");

        jLabelNopol.setText("Nomor Kendaraan");

        jTextNopol.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextNopolActionPerformed(evt);
            }
        });

        jTextTiket.setEditable(false);
        jTextTiket.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextTiketActionPerformed(evt);
            }
        });

        jLabelTglMasuk.setText("Tanggal Masuk");

        jComboJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-Pilih Jenis Kendaraan-", "Motor", "Mobil" }));

        jLabelJamMasuk.setText("Jam Masuk");

        jTextJamMasuk.setEditable(false);

        jBtnSimpan.setText("Simpan");
        jBtnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnSimpanActionPerformed(evt);
            }
        });

        jBtnDataDalam.setText("Tampil Data Belum Keluar Parkir");
        jBtnDataDalam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnDataDalamActionPerformed(evt);
            }
        });

        jBtnKendKeluar.setText("Parkir Keluar");
        jBtnKendKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnKendKeluarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabelNopol)
                            .addComponent(jLabelJenis)
                            .addComponent(jLabelTiket))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jTextTiket)
                            .addComponent(jTextNopol)
                            .addComponent(jComboJenis, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(46, 46, 46)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabelTglMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabelJamMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jDateMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, 149, Short.MAX_VALUE)
                            .addComponent(jTextJamMasuk))
                        .addContainerGap(46, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jBtnSimpan)
                        .addGap(18, 18, 18)
                        .addComponent(jBtnDataDalam)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jBtnKendKeluar)
                        .addGap(19, 19, 19))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabelTiket)
                        .addComponent(jTextTiket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabelTglMasuk))
                    .addComponent(jDateMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelJenis)
                    .addComponent(jComboJenis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabelJamMasuk)
                    .addComponent(jTextJamMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelNopol)
                    .addComponent(jTextNopol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jBtnSimpan)
                    .addComponent(jBtnDataDalam)
                    .addComponent(jBtnKendKeluar))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("INPUT DATA KENDARAAN");

        jTblInput.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "No Tiket", "No Kendaraan", "Jenis Kendaraan", "Tanggal Masuk", "Jam Masuk"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTblInput);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextTiketActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextTiketActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextTiketActionPerformed

    private void jTextNopolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextNopolActionPerformed
    jBtnSimpan.doClick();
    }//GEN-LAST:event_jTextNopolActionPerformed

    private void jBtnDataDalamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDataDalamActionPerformed
    loadDataDalam();
    }//GEN-LAST:event_jBtnDataDalamActionPerformed

    private void jBtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSimpanActionPerformed
        try {
            // ===== VALIDASI =====
            if (jTextNopol.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor kendaraan wajib diisi!");
                jTextNopol.requestFocus();
                return;
            }

            if (jComboJenis.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Pilih jenis kendaraan!");
                jComboJenis.requestFocus();
                return;
            }

            if (jDateMasuk.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Tanggal masuk belum dipilih!");
                return;
            }

            Connection conn = koneksi.getConnection();

            String nopol = jTextNopol.getText().toUpperCase();

            // ===== CEK MASIH PARKIR =====
            String cekSql = "SELECT * FROM parkirdb WHERE nomorkendaraan=? AND biaya=0";
            PreparedStatement cekPs = conn.prepareStatement(cekSql);
            cekPs.setString(1, nopol);
            ResultSet cekRs = cekPs.executeQuery();

            if (cekRs.next()) {
                JOptionPane.showMessageDialog(this, "Kendaraan masih parkir!");
                return;
            }

            // ===== SIMPAN =====
            String sql = "INSERT INTO parkirdb (nomorkendaraan, nomortiket, jeniskendaraan, tglmasuk, jammasuk, biaya) VALUES (?,?,?,?,?,0)";
            PreparedStatement ps = conn.prepareStatement(sql);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String tanggalMasuk = sdf.format(jDateMasuk.getDate());

            ps.setString(1, nopol);
            ps.setString(2, jTextTiket.getText());
            ps.setString(3, jComboJenis.getSelectedItem().toString());
            ps.setString(4, tanggalMasuk);
            ps.setString(5, jTextJamMasuk.getText());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data kendaraan masuk berhasil disimpan");

            resetForm();
            loadDataDalam();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage());
        }
    }//GEN-LAST:event_jBtnSimpanActionPerformed

    private void jBtnKendKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnKendKeluarActionPerformed
        dispose();
        DialogKeluar keluar = new DialogKeluar((java.awt.Frame) getParent(), true);
        keluar.setVisible(true);
    }//GEN-LAST:event_jBtnKendKeluarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DialogInput.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogInput.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogInput.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogInput.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogInput dialog = new DialogInput(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBtnDataDalam;
    private javax.swing.JButton jBtnKendKeluar;
    private javax.swing.JButton jBtnSimpan;
    private javax.swing.JComboBox<String> jComboJenis;
    private com.toedter.calendar.JDateChooser jDateMasuk;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelJamMasuk;
    private javax.swing.JLabel jLabelJenis;
    private javax.swing.JLabel jLabelNopol;
    private javax.swing.JLabel jLabelTglMasuk;
    private javax.swing.JLabel jLabelTiket;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable jTblInput;
    private javax.swing.JTextField jTextJamMasuk;
    private javax.swing.JTextField jTextNopol;
    private javax.swing.JTextField jTextTiket;
    // End of variables declaration//GEN-END:variables
}
