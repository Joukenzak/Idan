package com.mycompany.idan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.print.PrinterException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.mycompany.idan.config.AppContext;
import com.mycompany.idan.dao.PesananDao;
import com.mycompany.idan.model.Akun;
import com.mycompany.idan.model.CleanBuild;
import com.mycompany.idan.model.Decal;
import com.mycompany.idan.model.Layanan;
import com.mycompany.idan.model.PanelLine;
import com.mycompany.idan.model.Pelanggan;
import com.mycompany.idan.model.Pesanan;
import com.mycompany.idan.model.TopCoat;

/**
 * Halaman utama setelah login: memesan jasa dan melihat pesanan
 * milik akun yang sedang login beserta struknya.
 */
public class PemesananFrame extends JFrame {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID);
    private static final int LEBAR_STRUK = 36;

    // Daftar harga. Urutan mengikuti GRADE: SD, HG, RG, MG, PG.
    // Ubah angkanya di sini kalau harga jasa berubah.
    private static final String[] GRADE = {"SD", "HG", "RG", "MG", "PG"};
    private static final double[] HARGA_PANEL_LINE = {15000, 20000, 30000, 40000, 70000};
    private static final double[] HARGA_TOP_COAT   = {20000, 25000, 35000, 50000, 80000};
    private static final double[] HARGA_DECAL      = {10000, 15000, 20000, 25000, 40000};

    private final Akun akun;
    private final PesananDao pesananDao = AppContext.pesananDao();
    private Pelanggan pelanggan;                       // null kalau belum pernah memesan
    private List<Pesanan> daftarPesanan = new ArrayList<>();

    private final JTabbedPane tab = new JTabbedPane();

    // Tab "Buat Pesanan"
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtEmail = new JTextField(24);
    private final JTextField txtTelepon = new JTextField(24);
    private final JTextField txtGunpla = new JTextField(24);
    private final JComboBox<String> cmbGrade = new JComboBox<>(GRADE);
    private final JCheckBox chkCleanBuild = new JCheckBox("", true);
    private final JCheckBox chkPanelLine = new JCheckBox();
    private final JCheckBox chkTopCoat = new JCheckBox();
    private final JCheckBox chkDecal = new JCheckBox();
    private final JLabel lblTotal = new JLabel();

    // Tab "Pesanan Saya"
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"No. Pesanan", "Gunpla", "Tanggal", "Status", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JTextArea areaStruk = new JTextArea();

    public PemesananFrame(Akun akun) {
        super("IdanMerakit - Pemesanan Jasa");
        this.akun = akun;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(buatHeader(), BorderLayout.NORTH);

        tab.addTab("Buat Pesanan", buatTabPesan());
        tab.addTab("Pesanan Saya", buatTabPesananSaya());
        add(tab, BorderLayout.CENTER);

        muatDataPelanggan();
        muatPesanan();
        perbaruiRingkasan();

        setMinimumSize(new Dimension(780, 580));
        pack();
        setLocationRelativeTo(null);
    }

    // ===================== Susunan tampilan =====================

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x1F2A44));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel judul = new JLabel("IdanMerakit");
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));

        JLabel sapa = new JLabel("Halo, " + akun.getUsername() + "   ");
        sapa.setForeground(Color.WHITE);

        JButton btnKeluar = new JButton("Keluar");
        btnKeluar.addActionListener(e -> keluar());

        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.add(sapa);
        kanan.add(btnKeluar);

        header.add(judul, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatTabPesan() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JPanel panelLayanan = new JPanel();
        panelLayanan.setLayout(new BoxLayout(panelLayanan, BoxLayout.Y_AXIS));
        panelLayanan.add(chkCleanBuild);
        panelLayanan.add(chkPanelLine);
        panelLayanan.add(chkTopCoat);
        panelLayanan.add(chkDecal);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 20f));

        int r = 0;
        r = judulBagian(form, r, "Data Pemesan");
        r = baris(form, r, "Nama", txtNama);
        r = baris(form, r, "Email", txtEmail);
        r = baris(form, r, "No. Telepon", txtTelepon);
        r = judulBagian(form, r, "Detail Pesanan");
        r = baris(form, r, "Nama Gunpla", txtGunpla);
        r = baris(form, r, "Grade", cmbGrade);
        r = baris(form, r, "Layanan", panelLayanan);
        baris(form, r, "Total Biaya", lblTotal);

        cmbGrade.addActionListener(e -> perbaruiRingkasan());
        chkCleanBuild.addActionListener(e -> perbaruiRingkasan());
        chkPanelLine.addActionListener(e -> perbaruiRingkasan());
        chkTopCoat.addActionListener(e -> perbaruiRingkasan());
        chkDecal.addActionListener(e -> perbaruiRingkasan());

        JButton btnPesan = new JButton("Pesan Sekarang");
        btnPesan.addActionListener(e -> pesan());
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(0, 20, 16, 20));
        bawah.add(btnPesan, BorderLayout.EAST);

        JPanel luar = new JPanel(new BorderLayout());
        luar.add(form, BorderLayout.NORTH);
        luar.add(bawah, BorderLayout.SOUTH);
        return luar;
    }

    private JPanel buatTabPesananSaya() {
        tabel.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int baris = tabel.getSelectedRow();
            if (baris >= 0 && baris < daftarPesanan.size()) {
                areaStruk.setText(buatStruk(daftarPesanan.get(baris)));
                areaStruk.setCaretPosition(0);
            }
        });

        areaStruk.setEditable(false);
        areaStruk.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaStruk.setMargin(new Insets(10, 14, 10, 14));

        JScrollPane scrollTabel = new JScrollPane(tabel);
        scrollTabel.setBorder(BorderFactory.createTitledBorder("Daftar pesanan saya"));
        JScrollPane scrollStruk = new JScrollPane(areaStruk);
        scrollStruk.setBorder(BorderFactory.createTitledBorder("Struk"));

        JSplitPane pembagi = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT, scrollTabel, scrollStruk);
        pembagi.setResizeWeight(0.4);
        pembagi.setBorder(null);

        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muatPesanan());
        JButton btnCetak = new JButton("Cetak Struk");
        btnCetak.addActionListener(e -> cetakStruk());
        JPanel tombol = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        tombol.add(btnMuat);
        tombol.add(btnCetak);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        panel.add(pembagi, BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private int judulBagian(JPanel p, int baris, String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(baris == 0 ? 0 : 16, 0, 6, 0);
        p.add(label, c);
        return baris + 1;
    }

    private int baris(JPanel p, int baris, String teks, JComponent isi) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = baris;

        c.gridx = 0;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 0, 4, 16);
        p.add(new JLabel(teks), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        p.add(isi, c);
        return baris + 1;
    }

    // ===================== Logika =====================

    private void muatDataPelanggan() {
        try {
            pelanggan = pesananDao.cariPelangganByAkunId(akun.getId());
        } catch (Exception e) {
            tampilkanError("Gagal memuat data pemesan", e);
        }
        if (pelanggan != null) {
            txtNama.setText(pelanggan.getNama());
            txtEmail.setText(pelanggan.getEmail());
            txtTelepon.setText(pelanggan.getNomorTelepon());
        }
    }

    private void muatPesanan() {
        try {
            daftarPesanan = pesananDao.cariPesananByAkunId(akun.getId());
        } catch (Exception e) {
            tampilkanError("Gagal memuat pesanan", e);
            daftarPesanan = new ArrayList<>();
        }

        modelTabel.setRowCount(0);
        for (Pesanan p : daftarPesanan) {
            modelTabel.addRow(new Object[]{
                p.getNomorPesanan(),
                p.getNamaGunpla(),
                tanggal(p.getTanggalPesanan()),
                p.getStatus(),
                rupiah(p.hitungTotal())
            });
        }

        if (daftarPesanan.isEmpty()) {
            areaStruk.setText("Belum ada pesanan.\nBuat pesanan di tab \"Buat Pesanan\".");
        } else {
            tabel.setRowSelectionInterval(0, 0);   // pesanan terbaru
        }
    }

    private List<Layanan> susunLayanan() {
        int i = cmbGrade.getSelectedIndex();
        List<Layanan> hasil = new ArrayList<>();
        if (chkCleanBuild.isSelected()) {
            hasil.add(new CleanBuild(GRADE[i]));
        }
        if (chkPanelLine.isSelected()) {
            hasil.add(new PanelLine(HARGA_PANEL_LINE[i]));
        }
        if (chkTopCoat.isSelected()) {
            hasil.add(new TopCoat(HARGA_TOP_COAT[i]));
        }
        if (chkDecal.isSelected()) {
            hasil.add(new Decal(HARGA_DECAL[i]));
        }
        return hasil;
    }

    private void perbaruiRingkasan() {
        int i = cmbGrade.getSelectedIndex();
        chkCleanBuild.setText("Clean Build  -  "
                + rupiah(new CleanBuild(GRADE[i]).hitungBiaya()));
        chkPanelLine.setText("Panel Line  -  " + rupiah(HARGA_PANEL_LINE[i]));
        chkTopCoat.setText("Top Coat  -  " + rupiah(HARGA_TOP_COAT[i]));
        chkDecal.setText("Decal  -  " + rupiah(HARGA_DECAL[i]));

        double total = 0;
        for (Layanan layanan : susunLayanan()) {
            total += layanan.hitungBiaya();
        }
        lblTotal.setText(rupiah(total));
    }

    private void pesan() {
        try {
            List<Layanan> layanan = susunLayanan();
            if (layanan.isEmpty()) {
                info("Pilih minimal satu layanan.");
                return;
            }

            String gunpla = txtGunpla.getText().trim();
            if (gunpla.isEmpty()) {
                info("Nama Gunpla wajib diisi.");
                return;
            }

            String nama = txtNama.getText().trim();
            String email = txtEmail.getText().trim();
            String telepon = txtTelepon.getText().trim();

            Pelanggan p = pelanggan;
            if (p == null) {
                p = new Pelanggan(nama, email, telepon);   // nama kosong -> error
                p.setAkun(akun);
            } else {
                p.setNama(nama);
                p.setEmail(email);
                p.setNomorTelepon(telepon);
            }

            Pesanan pesanan = new Pesanan(buatNomorPesanan(), p, gunpla);
            for (Layanan l : layanan) {
                pesanan.tambahLayanan(l);
            }

            pesananDao.simpanPesanan(pesanan);
            pelanggan = pesanan.getPelanggan();

            txtGunpla.setText("");
            muatPesanan();
            tab.setSelectedIndex(1);

            JOptionPane.showMessageDialog(this,
                    "Pesanan berhasil dibuat!\nNomor pesanan: "
                    + pesanan.getNomorPesanan());

        } catch (IllegalArgumentException e) {
            info(e.getMessage());
        } catch (Exception e) {
            tampilkanError("Gagal menyimpan pesanan", e);
        }
    }

    private void cetakStruk() {
        if (tabel.getSelectedRow() < 0) {
            info("Pilih pesanan terlebih dahulu.");
            return;
        }
        try {
            areaStruk.print();
        } catch (PrinterException e) {
            tampilkanError("Gagal mencetak struk", e);
        }
    }

    private void keluar() {
        JFrame frame = new JFrame("Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new LoginForm());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        dispose();
    }

    // ===================== Pembantu =====================

    private static String buatNomorPesanan() {
        return "IM-" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    private static String buatStruk(Pesanan p) {
        String garis = "=".repeat(LEBAR_STRUK);
        String strip = "-".repeat(LEBAR_STRUK);

        StringBuilder sb = new StringBuilder();
        sb.append(garis).append('\n');
        sb.append(tengah("IDANMERAKIT")).append('\n');
        sb.append(tengah("STRUK PESANAN JASA")).append('\n');
        sb.append(garis).append('\n');
        sb.append(String.format("%-10s: %s\n", "Nomor", p.getNomorPesanan()));
        sb.append(String.format("%-10s: %s\n", "Pelanggan", p.getPelanggan().getNama()));
        sb.append(String.format("%-10s: %s\n", "Gunpla", p.getNamaGunpla()));
        sb.append(String.format("%-10s: %s\n", "Tanggal", tanggal(p.getTanggalPesanan())));
        sb.append(String.format("%-10s: %s\n", "Status", p.getStatus()));
        sb.append(strip).append('\n');

        for (Layanan l : p.getDaftarLayanan()) {
            String nama = l.getNamaLayanan();
            if (l instanceof CleanBuild cb) {
                nama += " (" + cb.getGrade() + ")";
            }
            sb.append(String.format("%-22s%14s\n", nama, rupiah(l.hitungBiaya())));
        }

        sb.append(strip).append('\n');
        sb.append(String.format("%-22s%14s\n", "TOTAL BIAYA", rupiah(p.hitungTotal())));
        sb.append(garis).append('\n');
        sb.append(tengah("Terima kasih!")).append('\n');
        return sb.toString();
    }

    private static String tengah(String teks) {
        return " ".repeat(Math.max(0, (LEBAR_STRUK - teks.length()) / 2)) + teks;
    }

    private static String rupiah(double nilai) {
        return String.format(ID, "Rp%,.0f", nilai);
    }

    private static String tanggal(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_TANGGAL);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }

    private void tampilkanError(String judul, Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, judul + ": " + e.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
