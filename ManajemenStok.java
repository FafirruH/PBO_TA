import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.util.function.Supplier;

// Halaman buat ngatur stok barang
public class ManajemenStok extends JFrame {

    // Kotak-kotak isian
    JPanel panel = new JPanel(null); // null = posisi komponen kita atur sendiri
    JTextField txtId = new JTextField();
    JTextField txtKode = new JTextField();
    JTextField txtNama = new JTextField();
    JTextField txtHarga = new JTextField();
    JTextField txtStok = new JTextField();
    JComboBox<String> cmbKategori = new JComboBox<>(
            new String[] { "Oli", "Ban", "Aki", "Rem", "Busi", "Sparepart", "Aksesoris" });

    // Tombol-tombol
    JButton btnTambah = new JButton("Tambah");
    JButton btnEdit = new JButton("Edit");
    JButton btnUpdate = new JButton("Update");
    JButton btnStatus = new JButton("Nonaktifkan");

    // model = isi datanya, tabel = tampilannya
    DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Kode Barang", "Nama Barang", "Kategori", "Harga", "Stok", "Status" }, 0) {
        public boolean isCellEditable(int baris, int kolom) {
            return false; // tabel nggak bisa diketik langsung
        }
    };
    JTable tabel = new JTable(model);

    int idBerikutnya = 1; // nomor ID buat barang selanjutnya
    int barisDiedit = -1; // -1 artinya lagi nggak ngedit apa-apa

    public ManajemenStok() {
        setTitle("Manajemen Stok - Sumber Lancar");
        setSize(700, 520);
        setResizable(false); // ukuran jendela dikunci
        setLocationRelativeTo(null); // muncul di tengah layar
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(panel);

        // Kolom kiri
        txtId.setEditable(false); // ID otomatis, nggak boleh diketik
        tambahInput("ID", 20, 15, txtId);
        tambahInput("Kode Barang", 20, 65, txtKode);
        tambahInput("Nama Barang", 20, 115, txtNama);
        // Kolom kanan
        tambahInput("Kategori", 355, 15, cmbKategori);
        tambahInput("Harga", 355, 65, txtHarga);
        tambahInput("Stok", 355, 115, txtStok);

        // Pasang "pengintai" biar dicek langsung pas ngetik
        liveCheck(txtKode, 65, 20, () -> cekKode());
        liveCheck(txtNama, 115, 20, () -> cekWajib(txtNama));
        liveCheck(txtHarga, 65, 355, () -> cekAngka(txtHarga));
        liveCheck(txtStok, 115, 355, () -> cekAngka(txtStok));

        // Edit dan Update ditaruh di tempat yang sama, gantian munculnya
        tambahTombol(btnTambah, 20);
        tambahTombol(btnEdit, 240);
        tambahTombol(btnUpdate, 240);
        tambahTombol(btnStatus, 460);

        // Tabel, dibungkus JScrollPane biar bisa di-scroll
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 215, 645, 250);
        panel.add(scroll);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // cuma bisa pilih 1 baris
        tabel.getTableHeader().setReorderingAllowed(false); // kolom nggak bisa digeser
        tabel.getColumnModel().getColumn(2).setPreferredWidth(180); // kolom nama dilebarin

        // "Kalau tombol dipencet, jalankan method ini"
        btnTambah.addActionListener(e -> tambahBarang());
        btnEdit.addActionListener(e -> editBarang());
        btnUpdate.addActionListener(e -> updateBarang());
        btnStatus.addActionListener(e -> ubahStatus());

        // Jalan tiap kita klik baris lain di tabel
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            // Lagi ngedit tapi klik baris lain? Editnya dibatalin
            if (barisDiedit != -1 && baris != -1 && baris != barisDiedit) {
                resetForm();
                tabel.setRowSelectionInterval(baris, baris);
            }
            aturTombolStatus();
        });

        resetForm();
    }

    // Bikin tulisan + kotak isian. x = jarak dari kiri, y = jarak dari atas
    void tambahInput(String teks, int x, int y, JComponent input) {
        JLabel label = new JLabel(teks);
        label.setBounds(x, y, 95, 28); // (x, y, lebar, tinggi)
        panel.add(label);
        input.setBounds(x + 100, y, 210, 28);
        panel.add(input);
    }

    void tambahTombol(JButton tombol, int x) {
        tombol.setBounds(x, 170, 205, 32);
        panel.add(tombol);
    }

    // Bikin catatan kecil di bawah kotak, isinya berubah tiap kita ngetik
    // Supplier = method yang "dititipin", dipanggil pakai .get()
    void liveCheck(JTextField kotak, int y, int x, Supplier<String> cek) {
        JLabel catatan = new JLabel();
        catatan.setForeground(Color.RED);
        catatan.setBounds(x + 100, y + 29, 220, 16);
        panel.add(catatan);

        kotak.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { // pas ngetik
                catatan.setText(cek.get());
            }

            public void removeUpdate(DocumentEvent e) { // pas hapus
                // Kalau kotaknya kosong, catatannya ikut dikosongin
                catatan.setText(kotak.getText().isEmpty() ? "" : cek.get());
            }

            public void changedUpdate(DocumentEvent e) { // wajib ditulis, tapi nggak dipakai
            }
        });
    }

    // ===== ATURAN CEK =====
    // Kalau salah, balikin pesan error. Kalau aman, balikin teks kosong ""

    String cekWajib(JTextField kotak) {
        return kotak.getText().trim().isEmpty() ? "Wajib diisi" : "";
    }

    String cekKode() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) {
            return "Wajib diisi";
        }
        // Cek satu-satu, ada kode yang kembar nggak
        for (int i = 0; i < model.getRowCount(); i++) {
            // equalsIgnoreCase = huruf besar/kecil dianggap sama
            if (i != barisDiedit && kode.equalsIgnoreCase(model.getValueAt(i, 1).toString())) {
                return "Kode sudah dipakai";
            }
        }
        return "";
    }

    String cekAngka(JTextField kotak) {
        // \\d{1,9} = angka doang, 1 sampai 9 digit (jadi nggak bisa minus)
        return kotak.getText().trim().matches("\\d{1,9}") ? "" : "Isi angka bulat, maks 9 digit";
    }

    // true kalau semua isian aman. Kalau nggak, munculin popup
    boolean formValid() {
        String[] hasil = { cekKode(), cekWajib(txtNama), cekAngka(txtHarga), cekAngka(txtStok) };
        String[] namaKotak = { "Kode Barang", "Nama Barang", "Harga", "Stok" };
        for (int i = 0; i < hasil.length; i++) {
            if (!hasil[i].isEmpty()) {
                JOptionPane.showMessageDialog(this, namaKotak[i] + ": " + hasil[i]);
                return false;
            }
        }
        return true;
    }

    // ===== AKSI TOMBOL =====

    void tambahBarang() {
        if (!formValid()) {
            return; // berhenti, nggak jadi disimpan
        }
        // Bikin baris kosong dulu, baru diisi
        model.addRow(new Object[] { idBerikutnya++, "", "", "", "", "", "Aktif" });
        isiBaris(model.getRowCount() - 1);
        resetForm();
    }

    void updateBarang() {
        if (!formValid()) {
            return;
        }
        isiBaris(barisDiedit);
        resetForm();
    }

    // Pindahin isi form ke tabel (kolom 1 sampai 5)
    void isiBaris(int baris) {
        model.setValueAt(txtKode.getText().trim().toUpperCase(), baris, 1);
        model.setValueAt(txtNama.getText().trim(), baris, 2);
        model.setValueAt(cmbKategori.getSelectedItem(), baris, 3);
        model.setValueAt(txtHarga.getText().trim(), baris, 4);
        model.setValueAt(txtStok.getText().trim(), baris, 5);
    }

    // Kebalikannya: pindahin isi tabel ke form
    void editBarang() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu!");
            return;
        }
        barisDiedit = baris; // harus diisi duluan, biar kodenya sendiri nggak dianggap kembar
        txtId.setText(model.getValueAt(baris, 0).toString());
        txtKode.setText(model.getValueAt(baris, 1).toString());
        txtNama.setText(model.getValueAt(baris, 2).toString());
        cmbKategori.setSelectedItem(model.getValueAt(baris, 3));
        txtHarga.setText(model.getValueAt(baris, 4).toString());
        txtStok.setText(model.getValueAt(baris, 5).toString());

        btnTambah.setEnabled(false);
        btnEdit.setVisible(false);
        btnUpdate.setVisible(true);
    }

    // Aktif jadi Nonaktif, Nonaktif jadi Aktif
    void ubahStatus() {
        int baris = tabel.getSelectedRow();
        boolean aktif = model.getValueAt(baris, 6).equals("Aktif");
        model.setValueAt(aktif ? "Nonaktif" : "Aktif", baris, 6); // syarat ? kalauBenar : kalauSalah
        aturTombolStatus();
    }

    // Tulisan tombol ngikutin status barang yang dipilih
    void aturTombolStatus() {
        int baris = tabel.getSelectedRow();
        btnStatus.setEnabled(baris != -1); // mati kalau belum pilih barang
        boolean nonaktif = baris != -1 && model.getValueAt(baris, 6).equals("Nonaktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

    // Balikin semuanya ke kondisi awal
    void resetForm() {
        barisDiedit = -1;
        txtId.setText(String.valueOf(idBerikutnya));
        for (JTextField kotak : new JTextField[] { txtKode, txtNama, txtHarga, txtStok }) {
            kotak.setText("");
        }
        cmbKategori.setSelectedIndex(0);
        btnTambah.setEnabled(true);
        btnEdit.setVisible(true);
        btnUpdate.setVisible(false);
        tabel.clearSelection();
        aturTombolStatus();
    }

    // Program mulai jalan dari sini
    public static void main(String[] args) {
        new ManajemenStok().setVisible(true);
    }
}