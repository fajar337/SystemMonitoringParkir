package MonitorParkir;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import javax.swing.JFileChooser;
import java.io.File;
import javax.swing.table.DefaultTableModel;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;

public class DialogAdmin extends javax.swing.JDialog {
private TableRowSorter<DefaultTableModel> sorter;
    public DialogAdmin(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);
        loadDataParkir();
        sorter = new TableRowSorter<>((DefaultTableModel) jTableParkir.getModel());
jTableParkir.setRowSorter(sorter);

jTextSearch.getDocument().addDocumentListener(new DocumentListener() {
    public void insertUpdate(DocumentEvent e) {
        filter();
    }

    public void removeUpdate(DocumentEvent e) {
        filter();
    }

    public void changedUpdate(DocumentEvent e) {
        filter();
    }
});
        loadDataUser();
    }

    // ================= LOGIKA PARKIR =================
private void exportPDF() {
    try {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setDialogTitle("Simpan PDF");

        int userSelection = chooser.showSaveDialog(this);

        // Kalau user cancel → stop
        if (userSelection != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = chooser.getSelectedFile();

        // Tambah ekstensi kalau belum ada
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new java.io.File(file.getAbsolutePath() + ".pdf");
        }

        // ===== iText =====
        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        com.itextpdf.text.pdf.PdfWriter.getInstance(
                document,
                new java.io.FileOutputStream(file)
        );

        document.open();

        // Judul
        document.add(new com.itextpdf.text.Paragraph("LAPORAN DATA PARKIR"));
        document.add(new com.itextpdf.text.Paragraph("Tanggal: " + new java.util.Date()));
        document.add(new com.itextpdf.text.Paragraph(" "));

        // Ambil tabel
        DefaultTableModel model = (DefaultTableModel) jTableParkir.getModel();

        com.itextpdf.text.pdf.PdfPTable pdfTable =
                new com.itextpdf.text.pdf.PdfPTable(model.getColumnCount());

        // Header
        for (int i = 0; i < model.getColumnCount(); i++) {
            pdfTable.addCell(model.getColumnName(i));
        }

        // Data
        for (int rows = 0; rows < model.getRowCount(); rows++) {
            for (int cols = 0; cols < model.getColumnCount(); cols++) {
                Object value = model.getValueAt(rows, cols);
                pdfTable.addCell(value == null ? "" : value.toString());
            }
        }

        document.add(pdfTable);
        document.close();

        JOptionPane.showMessageDialog(this, "Export PDF berhasil!");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Export PDF gagal: " + e.getMessage());
        e.printStackTrace(); // supaya kelihatan di Output
    }
}


private void exportExcelXLSX() {
    try {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setDialogTitle("Simpan Excel");
        chooser.setSelectedFile(new java.io.File("DataParkir.xlsx"));

        int userSelection = chooser.showSaveDialog(this);

        // Jika user cancel
        if (userSelection != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = chooser.getSelectedFile();

        // Pastikan ekstensi .xlsx
        if (!file.getName().endsWith(".xlsx")) {
            file = new java.io.File(file.getAbsolutePath() + ".xlsx");
        }

        org.apache.poi.xssf.usermodel.XSSFWorkbook workbook =
                new org.apache.poi.xssf.usermodel.XSSFWorkbook();

        org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Data Parkir");

        javax.swing.table.DefaultTableModel model =
                (javax.swing.table.DefaultTableModel) jTableParkir.getModel();

        // Header
        org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
        for (int i = 0; i < model.getColumnCount(); i++) {
            headerRow.createCell(i).setCellValue(model.getColumnName(i));
        }

        // Data
        for (int row = 0; row < model.getRowCount(); row++) {
            org.apache.poi.ss.usermodel.Row excelRow = sheet.createRow(row + 1);

            for (int col = 0; col < model.getColumnCount(); col++) {
                Object value = model.getValueAt(row, col);
                excelRow.createCell(col).setCellValue(value == null ? "" : value.toString());
            }
        }

        // Auto size column
        for (int i = 0; i < model.getColumnCount(); i++) {
            sheet.autoSizeColumn(i);
        }

        // Save file
        java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
        workbook.write(fos);
        fos.close();
        workbook.close();

        javax.swing.JOptionPane.showMessageDialog(this, "Export Excel berhasil!");

    } catch (Exception e) {
        e.printStackTrace(); // penting untuk debug
        javax.swing.JOptionPane.showMessageDialog(this,
                "Export gagal:\n" + e.toString());
    }
}


private void filter() {
    String text = jTextSearch.getText();

    if (text.trim().length() == 0) {
        sorter.setRowFilter(null);
    } else {
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
    }
}

    private void loadDataParkir() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT * FROM parkirdb";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) jTableParkir.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nomortiket"),
                    rs.getString("jeniskendaraan"),
                    rs.getString("nomorkendaraan"),
                    rs.getString("tglmasuk"),
                    rs.getString("jammasuk"),
                    rs.getString("tglkeluar"),
                    rs.getString("jamkeluar"),
                    rs.getString("biaya")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data parkir: " + e.getMessage());
        }
    }

    private void loadDataKeluar() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT * FROM parkirdb WHERE biaya <> 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) jTableParkir.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nomortiket"),
                    rs.getString("jeniskendaraan"),
                    rs.getString("nomorkendaraan"),
                    rs.getString("tglmasuk"),
                    rs.getString("jammasuk"),
                    rs.getString("tglkeluar"),
                    rs.getString("jamkeluar"),
                    rs.getString("biaya")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data keluar: " + e.getMessage());
        }
    }

    private void loadDataBelumKeluar() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT * FROM parkirdb WHERE biaya = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) jTableParkir.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nomortiket"),
                    rs.getString("jeniskendaraan"),
                    rs.getString("nomorkendaraan"),
                    rs.getString("tglmasuk"),
                    rs.getString("jammasuk"),
                    rs.getString("tglkeluar"),
                    rs.getString("jamkeluar"),
                    rs.getString("biaya")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data belum keluar: " + e.getMessage());
        }
    }

    private void hapusParkir() {
        try {
            int row = jTableParkir.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data dulu!");
                return;
            }

            String nopol = jTableParkir.getValueAt(row, 2).toString();

            Connection conn = koneksi.getConnection();
            String sql = "DELETE FROM parkirdb WHERE nomorkendaraan=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nopol);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data parkir berhasil dihapus");
            loadDataParkir();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus parkir: " + e.getMessage());
        }
    }

    // ================= LOGIKA USER =================

private void loadDataUser() {
    try {
        Connection conn = koneksi.getConnection();
        String sql = "SELECT * FROM userdb";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        DefaultTableModel model = (DefaultTableModel) jTableUser.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("userid"),
                rs.getString("nama"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("hakakses")
            });
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal load user: " + e.getMessage());
    }
}


private void tambahUser() {
    try {
        Connection conn = koneksi.getConnection();
        String sql = "INSERT INTO userdb(userid,nama,username,password,hakakses) VALUES (?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, jTextUserID.getText());
        ps.setString(2, jTextNama.getText());
        ps.setString(3, jTextUsername.getText());
        ps.setString(4, jTextPassword.getText());
        ps.setString(5, jComboHakAkses.getSelectedItem().toString());

        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "User berhasil ditambahkan");
        loadDataUser();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal tambah user: " + e.getMessage());
    }
}


private void ubahUser() {
    try {
        Connection conn = koneksi.getConnection();
        String sql = "UPDATE userdb SET nama=?, username=?, password=?, hakakses=? WHERE userid=?";
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, jTextNama.getText());
        ps.setString(2, jTextUsername.getText());
        ps.setString(3, jTextPassword.getText());
        ps.setString(4, jComboHakAkses.getSelectedItem().toString());
        ps.setString(5, jTextUserID.getText());

        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "User berhasil diubah");
        loadDataUser();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal ubah user: " + e.getMessage());
    }
}


    private void hapusUser() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "DELETE FROM userdb WHERE userid=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, jTextUserID.getText());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "User berhasil dihapus");
            loadDataUser();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus user: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPaneAdmin = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jBtnDataKeluar = new javax.swing.JButton();
        jBtnDataBelumKeluar = new javax.swing.JButton();
        jBtnHapusParkir = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jTextSearch = new javax.swing.JTextField();
        jBtnExportExcel = new javax.swing.JButton();
        jBtnExportPDF = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTableParkir = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jTextUserID = new javax.swing.JTextField();
        jTextNama = new javax.swing.JTextField();
        jTextUsername = new javax.swing.JTextField();
        jTextPassword = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jBtnTambahUser = new javax.swing.JButton();
        jBtnUbahUser = new javax.swing.JButton();
        jBtnHapusUser = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jComboHakAkses = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableUser = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jBtnDataKeluar.setText("Data Keluar");
        jBtnDataKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnDataKeluarActionPerformed(evt);
            }
        });

        jBtnDataBelumKeluar.setText("Data Belum Keluar");
        jBtnDataBelumKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnDataBelumKeluarActionPerformed(evt);
            }
        });

        jBtnHapusParkir.setText("Hapus");
        jBtnHapusParkir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnHapusParkirActionPerformed(evt);
            }
        });

        jLabel5.setText("Cari");

        jTextSearch.setToolTipText("Cari No Polisi/No Tiket/Jenis Kendaraan");

        jBtnExportExcel.setText("Export Excel");
        jBtnExportExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnExportExcelActionPerformed(evt);
            }
        });

        jBtnExportPDF.setText("Export pdf");
        jBtnExportPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnExportPDFActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jBtnDataKeluar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jBtnDataBelumKeluar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jBtnExportExcel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jBtnExportPDF)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jBtnHapusParkir)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jBtnDataKeluar)
                    .addComponent(jBtnDataBelumKeluar)
                    .addComponent(jBtnHapusParkir)
                    .addComponent(jLabel5)
                    .addComponent(jTextSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBtnExportExcel)
                    .addComponent(jBtnExportPDF))
                .addContainerGap())
        );

        jTableParkir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Nomor Tiket", "Jenis Kendaraan", "Nomor Polisi", "Tanggal Masuk", "Jam Masuk", "Tanggal Keluar", "Jam Keluar", "Biaya"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTableParkir);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 753, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        jTabbedPaneAdmin.addTab("Data Parkir", jPanel1);

        jPanel4.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel1.setText("User ID");

        jLabel2.setText("Nama");

        jLabel3.setText("Username");

        jLabel4.setText("Password");

        jTextUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextUsernameActionPerformed(evt);
            }
        });

        jButton1.setText("Cari");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jBtnTambahUser.setText("Tambah");
        jBtnTambahUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnTambahUserActionPerformed(evt);
            }
        });

        jBtnUbahUser.setText("Ubah");
        jBtnUbahUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnUbahUserActionPerformed(evt);
            }
        });

        jBtnHapusUser.setText("Hapus");
        jBtnHapusUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnHapusUserActionPerformed(evt);
            }
        });

        jLabel6.setText("Hak Akses");

        jComboHakAkses.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "User" }));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel4Layout.createSequentialGroup()
                                    .addComponent(jTextUserID, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jButton1))
                                .addComponent(jTextNama)
                                .addComponent(jTextUsername)
                                .addComponent(jTextPassword)))
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addComponent(jBtnTambahUser)
                            .addGap(27, 27, 27)
                            .addComponent(jBtnUbahUser)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jBtnHapusUser)))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboHakAkses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(76, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jTextUserID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jTextUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jTextPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jComboHakAkses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jBtnTambahUser)
                    .addComponent(jBtnUbahUser)
                    .addComponent(jBtnHapusUser))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jTableUser.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "User ID", "Nama", "Username", "Password", "Hak Akses"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTableUser.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTableUserMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(jTableUser);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(416, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPaneAdmin.addTab("Data Pengguna", jPanel3);
        jPanel3.getAccessibleContext().setAccessibleName("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPaneAdmin)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPaneAdmin)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jBtnDataKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDataKeluarActionPerformed
    loadDataKeluar();
    }//GEN-LAST:event_jBtnDataKeluarActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jTextUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextUsernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextUsernameActionPerformed

    private void jBtnDataBelumKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDataBelumKeluarActionPerformed
    loadDataBelumKeluar();
    }//GEN-LAST:event_jBtnDataBelumKeluarActionPerformed

    private void jBtnHapusParkirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnHapusParkirActionPerformed
    hapusParkir();
    }//GEN-LAST:event_jBtnHapusParkirActionPerformed

    private void jBtnTambahUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnTambahUserActionPerformed
    tambahUser();
    }//GEN-LAST:event_jBtnTambahUserActionPerformed

    private void jBtnUbahUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnUbahUserActionPerformed
    ubahUser();
    }//GEN-LAST:event_jBtnUbahUserActionPerformed

    private void jBtnHapusUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnHapusUserActionPerformed
    hapusUser();
    }//GEN-LAST:event_jBtnHapusUserActionPerformed

    private void jBtnExportExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnExportExcelActionPerformed
    exportExcelXLSX();
    }//GEN-LAST:event_jBtnExportExcelActionPerformed

    private void jBtnExportPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnExportPDFActionPerformed
    exportPDF();
    }//GEN-LAST:event_jBtnExportPDFActionPerformed

    private void jTableUserMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTableUserMouseClicked
    int row = jTableUser.getSelectedRow();

    jTextUserID.setText(jTableUser.getValueAt(row, 0).toString());
    jTextNama.setText(jTableUser.getValueAt(row, 1).toString());
    jTextUsername.setText(jTableUser.getValueAt(row, 2).toString());
    jTextPassword.setText(jTableUser.getValueAt(row, 3).toString());
    jComboHakAkses.setSelectedItem(jTableUser.getValueAt(row, 4).toString());
    }//GEN-LAST:event_jTableUserMouseClicked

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
            java.util.logging.Logger.getLogger(DialogAdmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogAdmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogAdmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogAdmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogAdmin dialog = new DialogAdmin(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton jBtnDataBelumKeluar;
    private javax.swing.JButton jBtnDataKeluar;
    private javax.swing.JButton jBtnExportExcel;
    private javax.swing.JButton jBtnExportPDF;
    private javax.swing.JButton jBtnHapusParkir;
    private javax.swing.JButton jBtnHapusUser;
    private javax.swing.JButton jBtnTambahUser;
    private javax.swing.JButton jBtnUbahUser;
    private javax.swing.JButton jButton1;
    private javax.swing.JComboBox<String> jComboHakAkses;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPaneAdmin;
    private javax.swing.JTable jTableParkir;
    private javax.swing.JTable jTableUser;
    private javax.swing.JTextField jTextNama;
    private javax.swing.JTextField jTextPassword;
    private javax.swing.JTextField jTextSearch;
    private javax.swing.JTextField jTextUserID;
    private javax.swing.JTextField jTextUsername;
    // End of variables declaration//GEN-END:variables
}
