package MonitorParkir;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.print.*;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;

public class DialogKeluar extends javax.swing.JDialog {

    public DialogKeluar(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);
        setTanggalJamKeluar();

        // Field tidak bisa diedit
        jTextLamaHari.setEditable(false);
        jTextLamaJam.setEditable(false);
        jTextTarif.setEditable(false);
        jTextBiaya.setEditable(false);
    }

    // ================= SET TANGGAL JAM SEKARANG =================
    private void setTanggalJamKeluar() {
        Date now = new Date();
        SimpleDateFormat tgl = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat jam = new SimpleDateFormat("HH:mm:ss");

        jTextTglKeluar.setText(tgl.format(now));
        jTextJamKeluar.setText(jam.format(now));
    }

    // ================= LOAD DATA KE TABLE =================
    private void loadDataParkir() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT nomortiket, nomorkendaraan, jeniskendaraan, tglkeluar, jamkeluar, biaya FROM parkirdb WHERE biaya > 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) jTableKeluar.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nomortiket"),
                    rs.getString("nomorkendaraan"),
                    rs.getString("jeniskendaraan"),
                    rs.getString("tglkeluar"),
                    rs.getString("jamkeluar"),
                    rs.getString("biaya")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage());
        }
    }

    // ================= CARI DATA KENDARAAN =================
    private void cariData() {
        try {
            Connection conn = koneksi.getConnection();

            String sql = "SELECT * FROM parkirdb WHERE nomorkendaraan=? AND biaya=0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, jTextNopol2.getText());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                jTextTiket2.setText(rs.getString("nomortiket"));
                jTextJenis.setText(rs.getString("jeniskendaraan"));
                jTextTglMasuk2.setText(rs.getString("tglmasuk"));
                jTextJamMasuk2.setText(rs.getString("jammasuk"));

                // Hitung durasi & biaya
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                Date masuk = sdf.parse(
                        rs.getString("tglmasuk") + " " + rs.getString("jammasuk")
                );

                Date keluar = new Date();

                int biaya = hitungBiayaDanDurasi(masuk, keluar, rs.getString("jeniskendaraan"));
                jTextBiaya.setText(String.valueOf(biaya));

            } else {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan atau sudah keluar");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cari data: " + e.getMessage());
        }
    }

    // ================= HITUNG DURASI & BIAYA =================
    private int hitungBiayaDanDurasi(Date masuk, Date keluar, String jenis) {

        long selisihMs = keluar.getTime() - masuk.getTime();

        long totalJam = (long) Math.ceil(selisihMs / (1000.0 * 60 * 60));
        if (totalJam <= 0) totalJam = 1;

        int hari = (int) (totalJam / 24);
        int jam = (int) (totalJam % 24);

        // tampilkan ke textfield
    jTextLamaHari.setText(hari + " hari");
    jTextLamaJam.setText(jam + " jam");

        int biaya;

        if (jenis.equalsIgnoreCase("Motor")) {
            biaya = 5000;
            if (totalJam > 1) biaya += (totalJam - 1) * 2000;
            jTextTarif.setText("2000");
        } else {
            biaya = 6000;
            if (totalJam > 1) biaya += (totalJam - 1) * 3000;
            jTextTarif.setText("3000");
        }

        return biaya;
    }

    // ================= SIMPAN KELUAR =================
    private void simpanKeluar() {
        try {
            Connection conn = koneksi.getConnection();

            String sql = "UPDATE parkirdb SET tglkeluar=?, jamkeluar=?, biaya=? WHERE nomorkendaraan=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, jTextTglKeluar.getText());
            ps.setString(2, jTextJamKeluar.getText());
            ps.setString(3, jTextBiaya.getText());
            ps.setString(4, jTextNopol2.getText());

            ps.executeUpdate();

            pilihPreviewStruk();

            JOptionPane.showMessageDialog(this, "Kendaraan berhasil keluar");
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage());
        }
    }

    // ================= PREVIEW STRUK =================
private void pilihPreviewStruk() {
String[] opsi = {"Preview Chrome", "Printer Langsung", "Batal"};

int pilih = JOptionPane.showOptionDialog(
        this,
        "Pilih metode cetak struk",
        "Cetak Struk",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        opsi,
        opsi[0]
);

if (pilih == 0) {
    previewStrukChrome();
} else if (pilih == 1) {
    previewStrukPrinter(); // PrinterJob kamu
}
}

private void previewStrukPrinter() {

    String struk =
                "PARKFLOW SYSTEM\n" +
                "-----------------------\n" +
                "Tiket : " + jTextTiket2.getText() + "\n" +
                "Nopol : " + jTextNopol2.getText() + "\n" +
                "Jenis : " + jTextJenis.getText() + "\n" +
                "-----------------------\n" +
                "Masuk :\n" +
                jTextTglMasuk2.getText() + " " + jTextJamMasuk2.getText() + "\n\n" +
                "Keluar :\n" +
                jTextTglKeluar.getText() + " " + jTextJamKeluar.getText() + "\n" +
                "-----------------------\n" +
                "Durasi : " + jTextLamaHari.getText() +
                " " + jTextLamaJam.getText() + "\n" +
                "Biaya : Rp " + jTextBiaya.getText() + "\n" +
                "-----------------------\n" +
                "Terima Kasih";

    // Dialog 1 → Preview teks
    int pilih = JOptionPane.showConfirmDialog(
            this,
            struk + "\n\nPrint sekarang?",
            "Preview Struk",
            JOptionPane.YES_NO_OPTION
    );

    // Jika Yes → lanjut ke dialog printer
    if (pilih == JOptionPane.YES_OPTION) {
        printStruk(struk);
    }
}

private void printStruk(String text) {
    try {
        PrinterJob job = PrinterJob.getPrinterJob();

        job.setPrintable((g, pf, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            int x = 10;
            int y = 20;

            g.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 9));

            for (String line : text.split("\n")) {
                g.drawString(line, x, y);
                y += 15;
            }

            return Printable.PAGE_EXISTS;
        });

        // Dialog 2 → pilih printer
        if (job.printDialog()) {
            job.print();
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Print gagal: " + e.getMessage());
    }
}

private void previewStrukChrome() {
    try {
        String logoPath = new File("src/MonitorParkir/logo.png").getAbsolutePath();

        String html =
            "<html><head>" +
            "<meta charset='UTF-8'>" +
            "<style>" +

            "@page { size: 58mm auto; margin: 0; }" +

            "body{" +
            "font-family: monospace;" +
            "font-size:12px;" +
            "display:flex;" +
            "justify-content:center;" +
            "margin-top:20px;" +
            "}" +

            ".struk{" +
            "width:220px;" +
            "text-align:center;" +
            "}" +

            "hr{border:0;border-top:1px dashed #000;}" +

            "img{width:70px;margin-bottom:5px;}" +

            ".left{text-align:left;}" +

            ".btn-print{" +
            "margin-top:10px;" +
            "padding:6px 12px;" +
            "font-size:12px;" +
            "cursor:pointer;" +
            "}" +

            "@media print {" +
            ".btn-print{display:none;}" +
            "body{margin:0;}" +
            "}" +

            "</style>" +

            "<script>" +
            "function printStruk(){ window.print(); }" +
            "</script>" +

            "</head><body>" +

            "<div class='struk'>" +

            "<img src='file:///" + logoPath.replace("\\", "/") + "'><br>" +
            "<b>PARKFLOW SYSTEM</b>" +
            "<hr>" +

            "<div class='left'>" +
            "Tiket : " + jTextTiket2.getText() + "<br>" +
            "Nopol : " + jTextNopol2.getText() + "<br>" +
            "Jenis : " + jTextJenis.getText() + "<br>" +
            "</div>" +

            "<hr>" +

            "<div class='left'>" +
            "Masuk :<br>" +
            jTextTglMasuk2.getText() + " " + jTextJamMasuk2.getText() + "<br><br>" +

            "Keluar :<br>" +
            jTextTglKeluar.getText() + " " + jTextJamKeluar.getText() + "<br>" +
            "</div>" +

            "<hr>" +

            "<div class='left'>" +
            "Durasi : " + jTextLamaHari.getText() + " " + jTextLamaJam.getText() + "<br>" +
            "<b>Biaya : Rp " + jTextBiaya.getText() + "</b>" +
            "</div>" +

            "<hr>" +
            "<center>Terima Kasih</center>" +

            "<button class='btn-print' onclick='printStruk()'>Print</button>" +

            "</div>" +
            "</body></html>";

        File file = new File("struk.html");
        FileWriter fw = new FileWriter(file);
        fw.write(html);
        fw.close();

        Desktop.getDesktop().browse(file.toURI());

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Preview gagal: " + e.getMessage());
    }
}


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSpinner1 = new javax.swing.JSpinner();
        jPanel1 = new javax.swing.JPanel();
        jLabelTiket = new javax.swing.JLabel();
        jTextTiket2 = new javax.swing.JTextField();
        jLabelTglMasuk = new javax.swing.JLabel();
        jLabelJamMasuk = new javax.swing.JLabel();
        jTextTglMasuk2 = new javax.swing.JTextField();
        jTextJamMasuk2 = new javax.swing.JTextField();
        jBtnSimpan2 = new javax.swing.JButton();
        jBtnBackInput = new javax.swing.JButton();
        jLabelNopol2 = new javax.swing.JLabel();
        jTextNopol2 = new javax.swing.JTextField();
        jBtnCari = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jTextJamKeluar = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextTglKeluar = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jTextJenis = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextLamaHari = new javax.swing.JTextField();
        jTextLamaJam = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jTextTarif = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jTextBiaya = new javax.swing.JTextField();
        jBtnDataParkir = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTableKeluar = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabelTiket.setText("Nomor Tiket");

        jTextTiket2.setEditable(false);
        jTextTiket2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextTiket2ActionPerformed(evt);
            }
        });

        jLabelTglMasuk.setText("Tanggal Masuk");

        jLabelJamMasuk.setText("Jam Masuk");

        jTextTglMasuk2.setEditable(false);
        jTextTglMasuk2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextTglMasuk2ActionPerformed(evt);
            }
        });

        jTextJamMasuk2.setEditable(false);

        jBtnSimpan2.setText("Simpan");
        jBtnSimpan2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnSimpan2ActionPerformed(evt);
            }
        });

        jBtnBackInput.setText("Input Data Masuk");
        jBtnBackInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnBackInputActionPerformed(evt);
            }
        });

        jLabelNopol2.setText("Nomer Polisi");

        jTextNopol2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextNopol2ActionPerformed(evt);
            }
        });

        jBtnCari.setText("Cari");
        jBtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnCariActionPerformed(evt);
            }
        });

        jLabel3.setText("Jenis Kendaraan");

        jTextJamKeluar.setEditable(false);
        jTextJamKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextJamKeluarActionPerformed(evt);
            }
        });

        jLabel4.setText("Tanggal keluar");

        jTextTglKeluar.setEditable(false);

        jLabel5.setText("Jam Keluar");

        jTextJenis.setEditable(false);
        jTextJenis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextJenisActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Lama Parkir");

        jTextLamaHari.setEditable(false);
        jTextLamaHari.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jTextLamaHari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextLamaHariActionPerformed(evt);
            }
        });

        jTextLamaJam.setEditable(false);
        jTextLamaJam.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jTextLamaJam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextLamaJamActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Tarif/ Jam");

        jTextTarif.setEditable(false);
        jTextTarif.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextTarifActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Biaya (Rp)");

        jTextBiaya.setEditable(false);

        jBtnDataParkir.setText("Tampilkan Data Parkir");
        jBtnDataParkir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnDataParkirActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabelTiket)
                        .addGap(18, 18, 18)
                        .addComponent(jTextTiket2, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(85, 85, 85)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextJenis))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabelNopol2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(jTextNopol2, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(jBtnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jBtnSimpan2)
                                .addGap(49, 49, 49)
                                .addComponent(jBtnBackInput))
                            .addComponent(jBtnDataParkir)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabelTglMasuk)
                                    .addComponent(jLabelJamMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(4, 4, 4)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextJamMasuk2, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextTglMasuk2, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(85, 85, 85)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jTextJamKeluar)
                            .addComponent(jTextTglKeluar)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jTextLamaHari, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jTextLamaJam, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jTextTarif)
                            .addComponent(jTextBiaya))))
                .addContainerGap(37, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabelNopol2)
                            .addComponent(jTextNopol2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jBtnCari))
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabelTiket)
                                .addComponent(jTextTiket2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel3)
                                .addComponent(jTextJenis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabelTglMasuk)
                                .addComponent(jTextTglMasuk2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel4)
                                .addComponent(jTextTglKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(3, 3, 3)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(3, 3, 3)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabelJamMasuk)
                                    .addComponent(jTextJamMasuk2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel5)
                                .addComponent(jTextJamKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jBtnSimpan2)
                            .addComponent(jBtnBackInput)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jTextLamaHari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextLamaJam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jTextTarif, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jTextBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBtnDataParkir))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("INPUT KENDARAAN KELUAR");

        jTableKeluar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Nomor Tiket", "Nomor Polisi", "Jenis Kendaraan", "Tgl. Keluar", "Jam Keluar", "Biaya"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTableKeluar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addComponent(jScrollPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 201, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextTiket2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextTiket2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextTiket2ActionPerformed

    private void jBtnBackInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnBackInputActionPerformed
        dispose(); // tutup dialog keluar

    // buka kembali dialog input
    DialogInput input = new DialogInput((java.awt.Frame) getParent(), true);
    input.setVisible(true);
    }//GEN-LAST:event_jBtnBackInputActionPerformed

    private void jTextTglMasuk2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextTglMasuk2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextTglMasuk2ActionPerformed

    private void jBtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnCariActionPerformed
    cariData();
    }//GEN-LAST:event_jBtnCariActionPerformed

    private void jTextJamKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextJamKeluarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextJamKeluarActionPerformed

    private void jTextJenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextJenisActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextJenisActionPerformed

    private void jTextLamaHariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextLamaHariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextLamaHariActionPerformed

    private void jTextLamaJamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextLamaJamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextLamaJamActionPerformed

    private void jTextTarifActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextTarifActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextTarifActionPerformed

    private void jTextNopol2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextNopol2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextNopol2ActionPerformed

    private void jBtnSimpan2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSimpan2ActionPerformed
    simpanKeluar();
    }//GEN-LAST:event_jBtnSimpan2ActionPerformed

    private void jBtnDataParkirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDataParkirActionPerformed
    loadDataParkir();
    }//GEN-LAST:event_jBtnDataParkirActionPerformed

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
            java.util.logging.Logger.getLogger(DialogKeluar.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogKeluar.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogKeluar.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogKeluar.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogKeluar dialog = new DialogKeluar(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton jBtnBackInput;
    private javax.swing.JButton jBtnCari;
    private javax.swing.JButton jBtnDataParkir;
    private javax.swing.JButton jBtnSimpan2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabelJamMasuk;
    private javax.swing.JLabel jLabelNopol2;
    private javax.swing.JLabel jLabelTglMasuk;
    private javax.swing.JLabel jLabelTiket;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable jTableKeluar;
    private javax.swing.JTextField jTextBiaya;
    private javax.swing.JTextField jTextJamKeluar;
    private javax.swing.JTextField jTextJamMasuk2;
    private javax.swing.JTextField jTextJenis;
    private javax.swing.JTextField jTextLamaHari;
    private javax.swing.JTextField jTextLamaJam;
    private javax.swing.JTextField jTextNopol2;
    private javax.swing.JTextField jTextTarif;
    private javax.swing.JTextField jTextTglKeluar;
    private javax.swing.JTextField jTextTglMasuk2;
    private javax.swing.JTextField jTextTiket2;
    // End of variables declaration//GEN-END:variables
}
