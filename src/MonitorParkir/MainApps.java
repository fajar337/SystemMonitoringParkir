package MonitorParkir;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MainApps extends javax.swing.JFrame {

    private Timer timer;

    public MainApps() {
        initComponents();
        setLocationRelativeTo(null);
        setMenuLogout();
        setTanggal();
        setJam();
        setLogo();
        setIdentitas();
        loadDashboard();
        startDashboardRefresh();
    }
private void startDashboardRefresh() {
    new Timer(5000, e -> loadDashboard()).start();
}

    // ================= MENU STATE =================
    private void setMenuLogin(String hakakses) {
        jMenuLogin.setVisible(false);
        jMenuLogout.setVisible(true);
        jMenuAdmin.setVisible(true);

        if ("Admin".equals(hakakses)) {
            jMenuInput.setVisible(true);
        } else {
            jMenuInput.setVisible(false);
        }
    }

    private void setMenuLogout() {
        jMenuLogin.setVisible(true);
        jMenuLogout.setVisible(false);
        jMenuAdmin.setVisible(false);
        jMenuInput.setVisible(false);
    }

    // ================= TANGGAL =================
    private void setTanggal() {
        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy");
        jLabelTanggal.setText(sdf.format(now));
    }

    // ================= JAM REALTIME =================
private void setJam() {
    // tampilkan jam langsung saat form dibuka
    Date now = new Date();
    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
    jLabelJam.setText(sdf.format(now));

    // update setiap 1 detik
    timer = new Timer(1000, new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            Date now = new Date();
            jLabelJam.setText(sdf.format(now));
        }
    });
    timer.start();
}


    // ================= LOGO (AUTO RESIZE) =================
    private void setLogo() {
        try {
            Image img = new ImageIcon(
                    getClass().getResource("/MonitorParkir/logo.png")
            ).getImage();

            Image imgScale = img.getScaledInstance(
                    jLabelLogo.getWidth(), 
                    jLabelLogo.getHeight(),
                    Image.SCALE_SMOOTH
            );

            jLabelLogo.setIcon(new ImageIcon(imgScale));
        } catch (Exception e) {
            System.out.println("Logo tidak ditemukan");
        }
    }

    // ================= IDENTITAS PEMBUAT =================
    private void setIdentitas() {
        jLabelIdentitas.setText(
            "<html>" +
            "<b>Identitas Pembuat</b><br><br>" +
            "Nama : Fajar Mustofa<br>" +
            "Jurusan : Rekayasa Perangkat Lunak<br>" +
            "Project : Sistem Monitoring Parkir<br>" +
            "Tahun : 2026" +
            "</html>"
        );
    }
    
private void loadDashboard() {
    try {
        Connection conn = koneksi.getConnection();

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        // Motor
        String sqlMotor = "SELECT COUNT(*) FROM parkirdb WHERE jeniskendaraan='Motor' AND tglmasuk=?";
        PreparedStatement psMotor = conn.prepareStatement(sqlMotor);
        psMotor.setString(1, today);
        ResultSet rsMotor = psMotor.executeQuery();
        rsMotor.next();
        int motor = rsMotor.getInt(1);

        // Mobil
        String sqlMobil = "SELECT COUNT(*) FROM parkirdb WHERE jeniskendaraan='Mobil' AND tglmasuk=?";
        PreparedStatement psMobil = conn.prepareStatement(sqlMobil);
        psMobil.setString(1, today);
        ResultSet rsMobil = psMobil.executeQuery();
        rsMobil.next();
        int mobil = rsMobil.getInt(1);

        int total = motor + mobil;

        // Pendapatan
        String sqlUang = "SELECT SUM(biaya) FROM parkirdb WHERE tglkeluar=?";
        PreparedStatement psUang = conn.prepareStatement(sqlUang);
        psUang.setString(1, today);
        ResultSet rsUang = psUang.executeQuery();
        rsUang.next();
        int uang = rsUang.getInt(1);

        // Set ke label
        jLabelMotorHariIni.setText("Motor : " + motor);
        jLabelMobilHariIni.setText("Mobil : " + mobil);
        jLabelTotalHariIni.setText("Total : " + total);
        jLabelPendapatanHariIni.setText("Pendapatan : Rp " + uang);

    } catch (Exception e) {
        System.out.println("Dashboard error: " + e.getMessage());
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabelLogo = new javax.swing.JLabel();
        jLabelIdentitas = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabelJam = new javax.swing.JLabel();
        jLabelTanggal = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabelMotorHariIni = new javax.swing.JLabel();
        jLabelMobilHariIni = new javax.swing.JLabel();
        jLabelTotalHariIni = new javax.swing.JLabel();
        jLabelPendapatanHariIni = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuLogin = new javax.swing.JMenuItem();
        jMenuLogout = new javax.swing.JMenuItem();
        jMenuInput = new javax.swing.JMenuItem();
        jMenuAdmin = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuTentang = new javax.swing.JMenuItem();

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabelLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/MonitorParkir/logo.png"))); // NOI18N
        jLabelLogo.setText("Logo");
        jLabelLogo.setPreferredSize(new java.awt.Dimension(250, 200));

        jLabelIdentitas.setText("Identitas pembuat");
        jLabelIdentitas.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        jPanel2.setBackground(new java.awt.Color(30, 64, 175));
        jPanel2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("System Monitor Parkir");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(145, 145, 145)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel1)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(15, 118, 110));
        jPanel3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabelJam.setBackground(new java.awt.Color(0, 204, 0));
        jLabelJam.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelJam.setForeground(new java.awt.Color(255, 255, 255));
        jLabelJam.setText("Jam");

        jLabelTanggal.setBackground(new java.awt.Color(255, 51, 51));
        jLabelTanggal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelTanggal.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTanggal.setText("Tanggal");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabelJam, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelJam)
                    .addComponent(jLabelTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 6, Short.MAX_VALUE))
        );

        jLabelMotorHariIni.setText("Motor : 0");

        jLabelMobilHariIni.setText("Mobil : 0");

        jLabelTotalHariIni.setText("Total : 0");

        jLabelPendapatanHariIni.setText("Pendapatan : Rp 0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabelPendapatanHariIni, javax.swing.GroupLayout.DEFAULT_SIZE, 191, Short.MAX_VALUE)
                    .addComponent(jLabelTotalHariIni, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabelMobilHariIni, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabelMotorHariIni, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(223, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelMotorHariIni)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabelMobilHariIni)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabelTotalHariIni)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabelPendapatanHariIni)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        jMenu1.setText("Monitor Parkir");

        jMenuLogin.setText("Login");
        jMenuLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuLoginActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuLogin);

        jMenuLogout.setText("Logout");
        jMenuLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuLogoutActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuLogout);

        jMenuInput.setText("Input Kendaraan");
        jMenuInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuInputActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuInput);

        jMenuAdmin.setText("Administrator");
        jMenuAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuAdminActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuAdmin);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Bantuan");

        jMenuTentang.setText("Tentang Pembuat");
        jMenuTentang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuTentangActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuTentang);

        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabelLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabelIdentitas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabelLogo, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabelIdentitas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuLoginActionPerformed
    DialogLogin login = new DialogLogin(this, true);
login.setVisible(true);


String hakakses = login.getHakAkses();
if (hakakses != null) {
setMenuLogin(hakakses);
}
    }//GEN-LAST:event_jMenuLoginActionPerformed

    private void jMenuLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuLogoutActionPerformed
    setMenuLogout();
javax.swing.JOptionPane.showMessageDialog(this, "Anda telah logout");
    }//GEN-LAST:event_jMenuLogoutActionPerformed

    private void jMenuAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuAdminActionPerformed
    DialogAdmin admin = new DialogAdmin(this, true);
admin.setVisible(true);
    }//GEN-LAST:event_jMenuAdminActionPerformed

    private void jMenuInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuInputActionPerformed
    DialogInput input = new DialogInput(this, true);
input.setVisible(true);
    }//GEN-LAST:event_jMenuInputActionPerformed

    private void jMenuTentangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuTentangActionPerformed
    DialogTentang tentang = new DialogTentang(this, true);
tentang.setVisible(true);
    }//GEN-LAST:event_jMenuTentangActionPerformed

public static void main(String args[]) {
    try {
        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                javax.swing.UIManager.setLookAndFeel(info.getClassName());
                break;
            }
        }
    } catch (Exception ex) {
        java.util.logging.Logger.getLogger(MainApps.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
    }

    java.awt.EventQueue.invokeLater(() -> {

        // 🔹 CEK KONEKSI DATABASE DULU
        java.sql.Connection testConn = MonitorParkir.koneksi.getConnection();
        if (testConn == null) {
            javax.swing.JOptionPane.showMessageDialog(null, "Database tidak terhubung!");
        }

        // 🔹 BARU TAMPILKAN FORM UTAMA
        new MainApps().setVisible(true);
    });
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelIdentitas;
    private javax.swing.JLabel jLabelJam;
    private javax.swing.JLabel jLabelLogo;
    private javax.swing.JLabel jLabelMobilHariIni;
    private javax.swing.JLabel jLabelMotorHariIni;
    private javax.swing.JLabel jLabelPendapatanHariIni;
    private javax.swing.JLabel jLabelTanggal;
    private javax.swing.JLabel jLabelTotalHariIni;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuItem jMenuAdmin;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuInput;
    private javax.swing.JMenuItem jMenuLogin;
    private javax.swing.JMenuItem jMenuLogout;
    private javax.swing.JMenuItem jMenuTentang;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    // End of variables declaration//GEN-END:variables
}
