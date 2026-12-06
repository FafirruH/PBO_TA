import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.sql.SQLException;
import java.util.function.Supplier;
import java.util.regex.Pattern;

// Halaman buat ngatur stok barang
public class ManajemenStok extends JFrame {

    // Kotak-kotak isian
    JPanel panel = new JPanel(null); // null = posisi komponen kita atur sendiri
    JTextField txtId = new JTextField();
    JTextField txtKode = new JTextField();
    JTextField txtNama = new JTextField();
    JTextField txtHarga = new JTextField();
    JTextField txtStok = new JTextField();
    JTextField txtCari = new JTextField();
    JComboBox<String> cmbFilter = new JComboBox<>(
            new String[] { "Kode Barang", "Nama Barang", "Kategori" });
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
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    int barisDiedit = -1; // -1 artinya lagi nggak ngedit apa-apa

    public ManajemenStok() {
        setTitle("Manajemen Stok - Sumber Lancar");
        setSize(700, 520);
        setResizable(false); // ukuran jendela dikunci
        setLocationRelativeTo(null); // muncul di tengah layar
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(panel);

        // Kolom kiri
        txtId.setEditable(false); // ID otomatis, nggak boleh diketik
        txtStok.setEditable(false);
        txtStok.setToolTipText("Stok berubah melalui transaksi pembelian/penjualan.");
        tambahInput("ID", 20, 15, txtId);
        tambahInput("Kode Barang", 20, 65, txtKode);
        tambahInput("Nama Barang", 20, 115, txtNama);
        // Kolom kanan
        tambahInput("Kategori", 355, 15, cmbKategori);
        tambahInput("Harga", 355, 65, txtHarga);
        tambahInput("Stok (otomatis)", 355, 115, txtStok);
        InputFilters.productCode(txtKode);
        InputFilters.productText(txtNama, 100);
        InputFilters.digits(txtHarga, 9);

        // Pasang "pengintai" biar dicek langsung pas ngetik
        liveCheck(txtKode, 65, 20, () -> cekKode());
        liveCheck(txtNama, 115, 20, () -> cekWajib(txtNama));
        liveCheck(txtHarga, 65, 355, () -> cekAngka(txtHarga));

        // Edit dan Update ditaruh di tempat yang sama, gantian munculnya
        tambahTombol(btnTambah, 20);
        tambahTombol(btnEdit, 240);
        tambahTombol(btnUpdate, 240);
        tambahTombol(btnStatus, 460);

        JLabel lblCari = new JLabel("Cari:");
        lblCari.setBounds(20, 208, 45, 28);
        panel.add(lblCari);
        cmbFilter.setBounds(65, 208, 135, 28);
        panel.add(cmbFilter);
        txtCari.setBounds(210, 208, 455, 28);
        panel.add(txtCari);
        InputFilters.productText(txtCari, 100);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { filterTabel(); }
            public void removeUpdate(DocumentEvent event) { filterTabel(); }
            public void changedUpdate(DocumentEvent event) { filterTabel(); }
        });
        cmbFilter.addActionListener(event -> filterTabel());

        // Tabel, dibungkus JScrollPane biar bisa di-scroll
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 245, 645, 220);
        panel.add(scroll);
        tabel.setRowSorter(sorter);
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
            if (barisDiedit != -1 && baris != -1
                    && tabel.convertRowIndexToModel(baris) != barisDiedit) {
                resetForm();
                if (baris < tabel.getRowCount()) {
                    tabel.setRowSelectionInterval(baris, baris);
                }
            }
            aturTombolStatus();
        });

        resetForm();
        muatData();
    }

    void filterTabel() {
        String query = txtCari.getText().trim();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        int column = cmbFilter.getSelectedIndex() + 1;
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query), column));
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
        String value = kotak.getText().trim();
        return value.isEmpty() ? "Wajib diisi"
                : value.length() > 100 ? "Maksimal 100 karakter" : "";
    }

    String cekKode() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) {
            return "Wajib diisi";
        }
        if (kode.length() > 30) {
            return "Maksimal 30 karakter";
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
        String[] hasil = { cekKode(), cekWajib(txtNama), cekAngka(txtHarga) };
        String[] namaKotak = { "Kode Barang", "Nama Barang", "Harga" };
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
        try {
            BengkelApp.createProduct(txtKode.getText(), txtNama.getText(),
                    cmbKategori.getSelectedItem().toString(), Integer.parseInt(txtHarga.getText().trim()));
            muatData();
            resetForm();
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan barang", ex);
        }
    }

    void updateBarang() {
        if (barisDiedit < 0 || !formValid()) {
            return;
        }
        try {
            int id = Integer.parseInt(txtId.getText());
            BengkelApp.updateProduct(id, txtKode.getText(), txtNama.getText(),
                    cmbKategori.getSelectedItem().toString(), Integer.parseInt(txtHarga.getText().trim()));
            muatData();
            resetForm();
        } catch (SQLException ex) {
            tampilkanError("Gagal memperbarui barang", ex);
        }
    }

    // Kebalikannya: pindahin isi tabel ke form
    void editBarang() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu!");
            return;
        }
        baris = tabel.convertRowIndexToModel(baris);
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
        if (baris == -1) {
            return;
        }
        baris = tabel.convertRowIndexToModel(baris);
        boolean aktif = model.getValueAt(baris, 6).equals("Aktif");
        int id = Integer.parseInt(model.getValueAt(baris, 0).toString());
        try {
            BengkelApp.setProductActive(id, !aktif);
            muatData();
            aturTombolStatus();
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah status barang", ex);
        }
    }

    // Tulisan tombol ngikutin status barang yang dipilih
    void aturTombolStatus() {
        int baris = tabel.getSelectedRow();
        if (baris != -1) {
            baris = tabel.convertRowIndexToModel(baris);
        }
        btnStatus.setEnabled(baris != -1); // mati kalau belum pilih barang
        boolean nonaktif = baris != -1 && model.getValueAt(baris, 6).equals("Nonaktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

    // Balikin semuanya ke kondisi awal
    void resetForm() {
        barisDiedit = -1;
        txtId.setText("");
        for (JTextField kotak : new JTextField[] { txtKode, txtNama, txtHarga }) {
            kotak.setText("");
        }
        txtStok.setText("");
        cmbKategori.setSelectedIndex(0);
        btnTambah.setEnabled(true);
        btnEdit.setVisible(true);
        btnUpdate.setVisible(false);
        tabel.clearSelection();
        aturTombolStatus();
    }

    void muatData() {
        model.setRowCount(0);
        try {
            for (BengkelApp.Product product : BengkelApp.getProducts()) {
                model.addRow(new Object[] { product.id, product.code, product.name, product.category,
                        product.price, product.stock, product.active ? "Aktif" : "Nonaktif" });
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat barang", ex);
        }
    }

    void tampilkanError(String judul, SQLException error) {
        JOptionPane.showMessageDialog(this, error.getMessage(), judul, JOptionPane.ERROR_MESSAGE);
    }

    // Program mulai jalan dari sini
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}