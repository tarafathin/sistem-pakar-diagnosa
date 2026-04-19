/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         SISTEM PAKAR DIAGNOSA PENYAKIT                      ║
 * ║  Metode 1 : Rule Based (IF-THEN)                            ║
 * ║  Metode 2 : Sistem Bobot / Persentase                       ║
 * ║                                                              ║
 * ║  Penyakit Infeksi     : Influenza, Demam Berdarah           ║
 * ║  Penyakit Non-Infeksi : Diabetes, Hipertensi                ║
 * ║                                                              ║
 * ║  Mata Kuliah : Kecerdasan Buatan                            ║
 * ╚══════════════════════════════════════════════════════════════╝
 */

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class SistemPakarDiagnosa extends JFrame {

    // ================================================================
    // BAGIAN A — DATA GEJALA
    // 16 gejala, index 0–15
    // ================================================================
    private static final String[] NAMA_GEJALA = {
        "Demam",                     // [0]
        "Batuk",                     // [1]
        "Pilek",                     // [2]
        "Sakit Tenggorokan",         // [3]
        "Nyeri Sendi / Otot",        // [4]
        "Mual / Muntah",             // [5]
        "Ruam Merah / Bintik Merah", // [6]
        "Sering Haus",               // [7]
        "Sering Buang Air Kecil",    // [8]
        "Mudah Lelah",               // [9]
        "Luka Sulit Sembuh",         // [10]
        "Sakit Kepala",              // [11]
        "Pusing",                    // [12]
        "Penglihatan Kabur",         // [13]
        "Tekanan Darah Tinggi",      // [14]
        "Mimisan"                    // [15]
    };

    // ================================================================
    // BAGIAN B — DATA PENYAKIT
    // ================================================================
    private static final String[] NAMA_PENYAKIT   = {
        "Influenza", "Demam Berdarah", "Diabetes", "Hipertensi"
    };

    private static final String[] KATEGORI_PENYAKIT = {
        "Infeksi", "Infeksi", "Non-Infeksi", "Non-Infeksi"
    };

    // ================================================================
    // BAGIAN C — TABEL BOBOT
    // bobot[penyakit][gejala]
    // Penyakit : 0=Influenza | 1=Demam Berdarah | 2=Diabetes | 3=Hipertensi
    // Nilai    : 0 = tidak relevan
    //            1 = sedikit relevan
    //            2 = cukup relevan
    //            3 = relevan
    //            4 = sangat relevan (gejala utama)
    // ================================================================
    private static final int[][] BOBOT = {
        //       [0] [1] [2] [3] [4] [5] [6] [7] [8] [9][10][11][12][13][14][15]
        //       Dmm Btk Plk SgT NyS Mul Ram SHs SBK MdL LkS SkK Psg PnK TDT Mms
        /* Flu*/ { 4,  4,  4,  4,  2,  1,  0,  0,  0,  2,  0,  2,  1,  0,  0,  0 },
        /* DBD*/ { 4,  1,  0,  0,  4,  4,  4,  0,  0,  2,  0,  3,  2,  0,  0,  3 },
        /* Dia*/ { 0,  0,  0,  0,  0,  2,  0,  4,  4,  4,  4,  1,  1,  3,  0,  0 },
        /* Hpr*/ { 0,  0,  0,  0,  0,  0,  0,  0,  0,  2,  0,  4,  4,  3,  4,  2 }
    };

    // Total bobot maksimal tiap penyakit
    // (jumlahkan semua angka per baris di tabel BOBOT)
    private static final int[] TOTAL_MAKS = { 24, 27, 23, 19 };

    // ================================================================
    // BAGIAN D — KOMPONEN GUI
    // ================================================================
    private JCheckBox[]  cbGejala  = new JCheckBox[16];
    private JTextArea    txtHasil;
    private JButton      btnRuleBased, btnBobot, btnKeduanya, btnReset;
    private JLabel       lblStatusBar;

    // ================================================================
    // KONSTRUKTOR — Merakit seluruh tampilan
    // ================================================================
    public SistemPakarDiagnosa() {
        setTitle("Sistem Pakar Diagnosa Penyakit — Kecerdasan Buatan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 800);
        setMinimumSize(new Dimension(800, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        add(buatPanelHeader(),  BorderLayout.NORTH);
        add(buatPanelTengah(), BorderLayout.CENTER);
        add(buatStatusBar(),   BorderLayout.SOUTH);

        setVisible(true);
    }

    // ================================================================
    // PANEL HEADER — Judul atas berwarna biru
    // ================================================================
    private JPanel buatPanelHeader() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 3));
        panel.setBackground(new Color(13, 71, 161));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lbl1 = buatLabel("SISTEM PAKAR DIAGNOSA PENYAKIT", 20, Font.BOLD, Color.WHITE);
        JLabel lbl2 = buatLabel("Metode Rule Based (IF-THEN)  &  Sistem Bobot / Persentase", 12, Font.PLAIN, new Color(187, 222, 251));
        JLabel lbl3 = buatLabel("Penyakit: Influenza | Demam Berdarah | Diabetes | Hipertensi", 12, Font.ITALIC, new Color(144, 202, 249));

        panel.add(lbl1);
        panel.add(lbl2);
        panel.add(lbl3);
        return panel;
    }

    // ================================================================
    // PANEL TENGAH — Panel kiri (gejala) + panel kanan (hasil)
    // ================================================================
    private JSplitPane buatPanelTengah() {
        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            buatPanelKiri(),
            buatPanelKanan()
        );
        split.setDividerLocation(370);
        split.setDividerSize(6);
        split.setResizeWeight(0.4);
        return split;
    }

    // ================================================================
    // PANEL KIRI — Daftar checkbox gejala + tombol aksi
    // ================================================================
    private JPanel buatPanelKiri() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(new Color(227, 242, 253));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 6));

        // --- Judul panel kiri ---
        JLabel lblJudul = buatLabel("  Pilih Gejala Pasien:", 14, Font.BOLD, new Color(13, 71, 161));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        panel.add(lblJudul, BorderLayout.NORTH);

        // --- Grid checkbox 8 baris x 2 kolom ---
        JPanel gridCB = new JPanel(new GridLayout(8, 2, 6, 6));
        gridCB.setBackground(Color.WHITE);
        gridCB.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(100, 181, 246), 1, true),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        for (int i = 0; i < NAMA_GEJALA.length; i++) {
            cbGejala[i] = new JCheckBox(NAMA_GEJALA[i]);
            cbGejala[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            cbGejala[i].setBackground(Color.WHITE);
            cbGejala[i].setFocusPainted(false);
            cbGejala[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            gridCB.add(cbGejala[i]);
        }
        panel.add(gridCB, BorderLayout.CENTER);

        // --- Panel tombol aksi ---
        panel.add(buatPanelTombol(), BorderLayout.SOUTH);
        return panel;
    }

    // ================================================================
    // PANEL TOMBOL — 3 tombol proses + 1 tombol reset
    // ================================================================
    private JPanel buatPanelTombol() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 6));
        panel.setBackground(new Color(227, 242, 253));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));

        // Tombol 1: Proses Rule Based
        btnRuleBased = buatTombol(
            "Proses Rule Based (IF-THEN)",
            new Color(21, 101, 192),
            Color.WHITE
        );
        btnRuleBased.addActionListener(e -> prosesRuleBased());

        // Tombol 2: Proses Bobot
        btnBobot = buatTombol(
            "Proses Bobot / Persentase",
            new Color(2, 119, 189),
            Color.WHITE
        );
        btnBobot.addActionListener(e -> prosesBobot());

        // Tombol 3: Proses Keduanya
        btnKeduanya = buatTombol(
            "Proses KEDUANYA + Perbandingan",
            new Color(0, 105, 92),
            Color.WHITE
        );
        btnKeduanya.addActionListener(e -> prosesKeduanya());

        // Tombol 4: Reset
        btnReset = buatTombol(
            "Reset / Hapus Semua",
            new Color(183, 28, 28),
            Color.WHITE
        );
        btnReset.addActionListener(e -> resetForm());

        panel.add(btnRuleBased);
        panel.add(btnBobot);
        panel.add(btnKeduanya);
        panel.add(btnReset);
        return panel;
    }

    // ================================================================
    // PANEL KANAN — Area hasil diagnosa
    // ================================================================
    private JPanel buatPanelKanan() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(new Color(232, 245, 233));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 6, 12, 12));

        JLabel lblJudul = buatLabel("  Hasil Diagnosa:", 14, Font.BOLD, new Color(27, 94, 32));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        panel.add(lblJudul, BorderLayout.NORTH);

        txtHasil = new JTextArea();
        txtHasil.setEditable(false);
        txtHasil.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtHasil.setBackground(new Color(249, 255, 249));
        txtHasil.setForeground(new Color(30, 70, 32));
        txtHasil.setLineWrap(false);
        txtHasil.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        txtHasil.setText(pesanAwal());

        JScrollPane scroll = new JScrollPane(txtHasil);
        scroll.setBorder(new LineBorder(new Color(129, 199, 132), 2, true));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ================================================================
    // STATUS BAR — Baris informasi paling bawah
    // ================================================================
    private JPanel buatStatusBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        panel.setBackground(new Color(13, 71, 161));

        lblStatusBar = new JLabel("  Siap. Pilih gejala lalu tekan tombol proses.");
        lblStatusBar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatusBar.setForeground(new Color(187, 222, 251));
        panel.add(lblStatusBar);
        return panel;
    }

    // ================================================================
    // HELPER — Membuat JLabel dengan parameter ringkas
    // ================================================================
    private JLabel buatLabel(String teks, int ukuran, int style, Color warna) {
        JLabel lbl = new JLabel(teks, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", style, ukuran));
        lbl.setForeground(warna);
        return lbl;
    }

    // ================================================================
    // HELPER — Membuat JButton seragam
    // ================================================================
    private JButton buatTombol(String teks, Color bgColor, Color fgColor) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return btn;
    }

    // ================================================================
    // VALIDASI — Cek apakah minimal 1 gejala dipilih
    // Kembalikan array boolean gejala, atau null jika tidak ada
    // ================================================================
    private boolean[] ambilGejalaTerpilih() {
        boolean[] gejala = new boolean[16];
        int jumlah = 0;
        for (int i = 0; i < cbGejala.length; i++) {
            gejala[i] = cbGejala[i].isSelected();
            if (gejala[i]) jumlah++;
        }
        if (jumlah == 0) {
            JOptionPane.showMessageDialog(this,
                "Belum ada gejala yang dipilih!\n" +
                "Silakan centang minimal 1 gejala terlebih dahulu.",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return gejala;
    }

    // ================================================================
    // METODE 1 — RULE BASED (IF-THEN)
    //
    // Setiap penyakit memiliki:
    //   - Aturan UTAMA  : semua gejala kunci harus ada (AND)
    //   - Aturan TAMBAHAN: sebagian gejala kunci (fleksibel)
    //
    // Kembalikan nama penyakit hasil diagnosa
    // ================================================================
    private String hitungRuleBased(boolean[] g) {

        // ---- INFLUENZA ----
        // Utama   : demam + batuk + pilek + sakit tenggorokan
        boolean flu_utama = g[0] && g[1] && g[2] && g[3];
        // Tambahan: demam + (batuk ATAU pilek) + (nyeri sendi ATAU mudah lelah)
        boolean flu_alt   = g[0] && (g[1] || g[2]) && (g[4] || g[9]);

        // ---- DEMAM BERDARAH ----
        // Utama   : demam + nyeri sendi + ruam merah + mual
        boolean dbd_utama = g[0] && g[4] && g[6] && g[5];
        // Tambahan: demam + ruam merah + (mimisan ATAU sakit kepala)
        boolean dbd_alt   = g[0] && g[6] && (g[15] || g[11]);

        // ---- DIABETES ----
        // Utama   : sering haus + sering BAK + mudah lelah + luka sulit sembuh
        boolean dia_utama = g[7] && g[8] && g[9] && g[10];
        // Tambahan: (sering haus ATAU sering BAK) + (mudah lelah ATAU penglihatan kabur)
        boolean dia_alt   = (g[7] || g[8]) && (g[9] || g[13]);

        // ---- HIPERTENSI ----
        // Utama   : tekanan darah tinggi + sakit kepala + pusing + penglihatan kabur
        boolean hpr_utama = g[14] && g[11] && g[12] && g[13];
        // Tambahan: tekanan darah tinggi + (sakit kepala ATAU pusing)
        boolean hpr_alt   = g[14] && (g[11] || g[12]);

        // Prioritas: cek aturan utama dulu, lalu tambahan
        // Urutan prioritas: DBD > Flu > Hipertensi > Diabetes
        // (DBD paling spesifik karena ada ruam merah)
        if (dbd_utama || dbd_alt)  return "Demam Berdarah";
        if (flu_utama || flu_alt)  return "Influenza";
        if (hpr_utama || hpr_alt)  return "Hipertensi";
        if (dia_utama || dia_alt)  return "Diabetes";

        return "Tidak Teridentifikasi";
    }

    // ================================================================
    // METODE 2 — BOBOT / PERSENTASE
    //
    // Untuk setiap penyakit, jumlahkan bobot gejala yang dipilih.
    // Hitung persentase = skor / skor_maks * 100
    // Penyakit dengan persentase tertinggi = hasil diagnosa.
    //
    // Kembalikan array double[4] berisi persentase tiap penyakit
    // ================================================================
    private double[] hitungBobot(boolean[] g) {
        double[] persen = new double[4];
        for (int p = 0; p < 4; p++) {
            int skor = 0;
            for (int i = 0; i < 16; i++) {
                if (g[i]) skor += BOBOT[p][i];
            }
            persen[p] = (double) skor / TOTAL_MAKS[p] * 100.0;
        }
        return persen;
    }

    // ================================================================
    // Helper — Temukan index penyakit dengan persentase tertinggi
    // ================================================================
    private int indexTertinggi(double[] persen) {
        int idx = 0;
        for (int i = 1; i < 4; i++) {
            if (persen[i] > persen[idx]) idx = i;
        }
        return idx;
    }

    // ================================================================
    // TOMBOL 1 — Proses Rule Based saja
    // ================================================================
    private void prosesRuleBased() {
        boolean[] g = ambilGejalaTerpilih();
        if (g == null) return;

        String hasilPenyakit = hitungRuleBased(g);
        String kategori      = cariKategori(hasilPenyakit);

        StringBuilder sb = new StringBuilder();
        sb.append(garis('═', 58)).append("\n");
        sb.append("   HASIL DIAGNOSA — METODE RULE BASED (IF-THEN)\n");
        sb.append(garis('═', 58)).append("\n\n");
        sb.append(daftarGejala(g));
        sb.append(garis('─', 58)).append("\n");
        sb.append("   ATURAN IF-THEN YANG BERLAKU:\n\n");
        sb.append(penjelasanRule(g)).append("\n");
        sb.append(garis('─', 58)).append("\n");
        sb.append("   HASIL    : ").append(hasilPenyakit).append("\n");
        sb.append("   KATEGORI : ").append(kategori).append("\n");
        sb.append(keteranganKategori(kategori));
        sb.append(garis('═', 58)).append("\n");

        txtHasil.setText(sb.toString());
        setStatus("Proses Rule Based selesai → " + hasilPenyakit);
    }

    // ================================================================
    // TOMBOL 2 — Proses Bobot saja
    // ================================================================
    private void prosesBobot() {
        boolean[] g = ambilGejalaTerpilih();
        if (g == null) return;

        double[] persen = hitungBobot(g);
        int idx         = indexTertinggi(persen);
        String hasilPenyakit = NAMA_PENYAKIT[idx];
        String kategori      = KATEGORI_PENYAKIT[idx];

        StringBuilder sb = new StringBuilder();
        sb.append(garis('═', 58)).append("\n");
        sb.append("   HASIL DIAGNOSA — METODE BOBOT / PERSENTASE\n");
        sb.append(garis('═', 58)).append("\n\n");
        sb.append(daftarGejala(g));
        sb.append(garis('─', 58)).append("\n");
        sb.append("   SKOR KEMIRIPAN TIAP PENYAKIT:\n\n");

        for (int p = 0; p < 4; p++) {
            String mark = (p == idx) ? " ← TERTINGGI" : "";
            sb.append(String.format("   %-18s : %s  %5.1f%%%s\n",
                NAMA_PENYAKIT[p],
                progressBar(persen[p]),
                persen[p],
                mark
            ));
        }

        sb.append("\n").append(garis('─', 58)).append("\n");
        sb.append("   HASIL    : ").append(hasilPenyakit).append("\n");
        sb.append("   KATEGORI : ").append(kategori).append("\n");
        sb.append("   SKOR     : ").append(String.format("%.1f%%", persen[idx])).append("\n");
        sb.append(keteranganKategori(kategori));
        sb.append(garis('═', 58)).append("\n");

        txtHasil.setText(sb.toString());
        setStatus("Proses Bobot selesai → " + hasilPenyakit +
                  " (" + String.format("%.1f", persen[idx]) + "%)");
    }

    // ================================================================
    // TOMBOL 3 — Proses KEDUANYA + Perbandingan
    // ================================================================
    private void prosesKeduanya() {
        boolean[] g = ambilGejalaTerpilih();
        if (g == null) return;

        // Hitung kedua metode
        String hasilRule     = hitungRuleBased(g);
        double[] persen      = hitungBobot(g);
        int idx              = indexTertinggi(persen);
        String hasilBobotStr = NAMA_PENYAKIT[idx];

        // Tentukan kesimpulan akhir
        String kesimpulan, statusKesimpulan;
        if (hasilRule.equals(hasilBobotStr)) {
            kesimpulan      = hasilRule;
            statusKesimpulan = "[KEDUA METODE SEPAKAT — Keyakinan Tinggi]";
        } else if (!hasilRule.equals("Tidak Teridentifikasi")) {
            kesimpulan      = hasilRule;
            statusKesimpulan = "[Menggunakan Rule Based — lebih spesifik]";
        } else {
            kesimpulan      = hasilBobotStr;
            statusKesimpulan = "[Menggunakan Bobot — Rule Based tidak teridentifikasi]";
        }
        String kategoriAkhir = cariKategori(kesimpulan);

        // Susun output
        StringBuilder sb = new StringBuilder();
        sb.append(garis('═', 58)).append("\n");
        sb.append("    DIAGNOSA LENGKAP — RULE BASED & BOBOT\n");
        sb.append(garis('═', 58)).append("\n\n");
        sb.append(daftarGejala(g));

        // -- Bagian Rule Based --
        sb.append(garis('─', 58)).append("\n");
        sb.append("   [1] METODE RULE BASED (IF-THEN)\n");
        sb.append(garis('─', 58)).append("\n");
        sb.append(penjelasanRule(g)).append("\n");
        sb.append("   Hasil  : ").append(hasilRule).append("\n");
        sb.append("   Kateg. : ").append(cariKategori(hasilRule)).append("\n\n");

        // -- Bagian Bobot --
        sb.append(garis('─', 58)).append("\n");
        sb.append("   [2] METODE BOBOT / PERSENTASE\n");
        sb.append(garis('─', 58)).append("\n");
        for (int p = 0; p < 4; p++) {
            String mark = (p == idx) ? " ← TERTINGGI" : "";
            sb.append(String.format("   %-18s : %s %5.1f%%%s\n",
                NAMA_PENYAKIT[p], progressBar(persen[p]), persen[p], mark));
        }
        sb.append("\n   Hasil  : ").append(hasilBobotStr).append("\n");
        sb.append("   Kateg. : ").append(KATEGORI_PENYAKIT[idx]).append("\n");
        sb.append("   Skor   : ").append(String.format("%.1f%%", persen[idx])).append("\n\n");

        // -- Perbandingan --
        sb.append(garis('─', 58)).append("\n");
        sb.append("   [3] PERBANDINGAN HASIL KEDUA METODE\n");
        sb.append(garis('─', 58)).append("\n");
        sb.append(String.format("   %-20s : %s\n", "Rule Based", hasilRule));
        sb.append(String.format("   %-20s : %s (%.1f%%)\n", "Bobot/Persentase",
                hasilBobotStr, persen[idx]));
        sb.append(String.format("   %-20s : %s\n", "Konsistensi",
                hasilRule.equals(hasilBobotStr) ? "KONSISTEN" : "BERBEDA"));

        // -- Kesimpulan Akhir --
        sb.append("\n").append(garis('═', 58)).append("\n");
        sb.append("   KESIMPULAN AKHIR\n");
        sb.append(garis('═', 58)).append("\n");
        sb.append("   Penyakit : ").append(kesimpulan).append("\n");
        sb.append("   Kategori : ").append(kategoriAkhir).append("\n");
        sb.append("   Status   : ").append(statusKesimpulan).append("\n");
        sb.append(keteranganKategori(kategoriAkhir));
        sb.append("   Skor Bobot Akhir : ")
          .append(String.format("%.1f%%\n", persen[indexTertinggi(persen)]));
        sb.append("\n   Catatan: Bukan pengganti diagnosis dokter.\n");
        sb.append(garis('═', 58)).append("\n");

        txtHasil.setText(sb.toString());
        setStatus("Proses Keduanya selesai → " + kesimpulan + " " + statusKesimpulan);
    }

    // ================================================================
    // RESET — Kosongkan semua checkbox dan area hasil
    // ================================================================
    private void resetForm() {
        for (JCheckBox cb : cbGejala) cb.setSelected(false);
        txtHasil.setText(pesanAwal());
        setStatus("Form direset. Silakan pilih gejala baru.");
    }

    // ================================================================
    // HELPER — Buat daftar gejala yang dipilih (untuk output)
    // ================================================================
    private String daftarGejala(boolean[] g) {
        StringBuilder sb = new StringBuilder();
        int jumlah = 0;
        for (boolean b : g) if (b) jumlah++;
        sb.append("   GEJALA DIPILIH (").append(jumlah).append(" gejala):\n");
        for (int i = 0; i < 16; i++) {
            if (g[i]) sb.append("     [v] ").append(NAMA_GEJALA[i]).append("\n");
        }
        sb.append("\n");
        return sb.toString();
    }

    // ================================================================
    // HELPER — Penjelasan aturan IF-THEN yang terpenuhi
    // ================================================================
    private String penjelasanRule(boolean[] g) {
        StringBuilder sb = new StringBuilder();

        // Cek setiap aturan dan tampilkan statusnya
        boolean flu_utama = g[0] && g[1] && g[2] && g[3];
        boolean flu_alt   = g[0] && (g[1] || g[2]) && (g[4] || g[9]);
        boolean dbd_utama = g[0] && g[4] && g[6] && g[5];
        boolean dbd_alt   = g[0] && g[6] && (g[15] || g[11]);
        boolean dia_utama = g[7] && g[8] && g[9] && g[10];
        boolean dia_alt   = (g[7] || g[8]) && (g[9] || g[13]);
        boolean hpr_utama = g[14] && g[11] && g[12] && g[13];
        boolean hpr_alt   = g[14] && (g[11] || g[12]);

        sb.append("   IF Demam+Batuk+Pilek+SakitTengg  => Influenza    : ")
          .append(flu_utama ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF Demam+(Btk/Plk)+(NyriSnd/Llh) => Influenza    : ")
          .append(flu_alt ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF Demam+NyeriSnd+Ruam+Mual       => Demam Brd    : ")
          .append(dbd_utama ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF Demam+Ruam+(Mimisn/SkpKep)     => Demam Brd    : ")
          .append(dbd_alt ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF SrHaus+SrBAK+MdLlh+LkSmbh      => Diabetes     : ")
          .append(dia_utama ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF (SrHaus/SrBAK)+(MdLlh/PnKbr)   => Diabetes     : ")
          .append(dia_alt ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF TDTinggi+SkpKep+Pusing+PnKbr   => Hipertensi   : ")
          .append(hpr_utama ? "TERPENUHI" : "tidak").append("\n");
        sb.append("   IF TDTinggi+(SkpKep/Pusing)        => Hipertensi   : ")
          .append(hpr_alt ? "TERPENUHI" : "tidak").append("\n");
        return sb.toString();
    }

    // ================================================================
    // HELPER — Progress bar teks sederhana
    // Setiap 5% = 1 blok (total 20 blok = 100%)
    // ================================================================
    private String progressBar(double persen) {
        int isi = (int)(persen / 5);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) bar.append(i < isi ? "█" : "░");
        bar.append("]");
        return bar.toString();
    }

    // ================================================================
    // HELPER — Cari kategori berdasarkan nama penyakit
    // ================================================================
    private String cariKategori(String namaPenyakit) {
        for (int i = 0; i < NAMA_PENYAKIT.length; i++) {
            if (NAMA_PENYAKIT[i].equals(namaPenyakit))
                return KATEGORI_PENYAKIT[i];
        }
        return "-";
    }

    // ================================================================
    // HELPER — Keterangan singkat berdasarkan kategori
    // ================================================================
    private String keteranganKategori(String kategori) {
        if (kategori.equals("Infeksi"))
            return "   Info    : Penyakit menular, segera konsultasi dokter.\n";
        else if (kategori.equals("Non-Infeksi"))
            return "   Info    : Penyakit tidak menular, perlu kontrol rutin.\n";
        return "";
    }

    // ================================================================
    // HELPER — Membuat garis pemisah
    // ================================================================
    private String garis(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder("   ");
        for (int i = 0; i < panjang; i++) sb.append(karakter);
        return sb.toString();
    }

    // ================================================================
    // HELPER — Pesan awal di area hasil
    // ================================================================
    private String pesanAwal() {
        return
            "   ╔══════════════════════════════════════════════╗\n" +
            "   ║     SISTEM PAKAR DIAGNOSA PENYAKIT          ║\n" +
            "   ╠══════════════════════════════════════════════╣\n" +
            "   ║                                              ║\n" +
            "   ║  Petunjuk:                                   ║\n" +
            "   ║  1. Centang gejala yang dirasakan pasien     ║\n" +
            "   ║  2. Pilih salah satu tombol proses:          ║\n" +
            "   ║     • Rule Based  → diagnosa IF-THEN         ║\n" +
            "   ║     • Bobot       → diagnosa persentase      ║\n" +
            "   ║     • Keduanya    → perbandingan lengkap     ║\n" +
            "   ║  3. Hasil akan tampil di area ini            ║\n" +
            "   ║                                              ║\n" +
            "   ║  Penyakit yang dideteksi:                    ║\n" +
            "   ║     [Infeksi]     Influenza                  ║\n" +
            "   ║                  Demam Berdarah              ║\n" +
            "   ║     [Non-Infeksi] Diabetes                   ║\n" +
            "   ║                  Hipertensi                  ║\n" +
            "   ║                                              ║\n" +
            "   ╚══════════════════════════════════════════════╝\n";
    }

    // ================================================================
    // HELPER — Update status bar bawah
    // ================================================================
    private void setStatus(String pesan) {
        lblStatusBar.setText("  " + pesan);
    }

    // ================================================================
    // MAIN — Titik masuk program
    // ================================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Lanjutkan dengan tampilan default jika gagal
        }
        SwingUtilities.invokeLater(SistemPakarDiagnosa::new);
    }
}