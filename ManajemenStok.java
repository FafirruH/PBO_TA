import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import java.sql.SQLException;

public class ManajemenStok extends JFrame {

    private static final String PETUNJUK_KODE = "Dibuat otomatis oleh database";
    private static final String PETUNJUK_NAMA = "Wajib diisi, 3-100 karakter";
    private static final String PETUNJUK_HARGA = "Angka bulat, maksimal 9 digit";
    private static final String BENAR_NAMA = "✓ Nama valid";
    private static final String BENAR_HARGA = "✓ Harga valid";

    JPanel panel = new JPanel(null);
    JTextField txtId = new JTextField();
    JTextField txtKode = new JTextField();
    JTextField txtNama = new JTextField();
    JTextField txtHarga = new JTextField();
    JTextField txtStok = new JTextField();
    JComboBox<String> cmbKategori = new JComboBox<>(
            new String[] { "Oli", "Ban", "Aki", "Rem", "Busi", "Sparepart", "Aksesoris" });

    JLabel noteKode = new JLabel();
    JLabel noteNama = new JLabel();
    JLabel noteHarga = new JLabel();

    JButton btnTambah = new JButton("Tambah");
    JButton btnEdit = new JButton("Edit");
    JButton btnUpdate = new JButton("Update");
    JButton btnStatus = new JButton("Nonaktifkan");

    DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Kode Barang", "Nama Barang", "Kategori", "Harga", "Stok", "Status" }, 0) {
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    JTable tabel = new JTable(model);

    int barisDiedit = -1;

    public ManajemenStok() {
        setTitle("Manajemen Stok - Sumber Lancar");
        setSize(700, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(panel);

        txtId.setEditable(false);
        txtStok.setEditable(false);
        txtStok.setToolTipText("Stok berubah melalui transaksi pembelian/penjualan.");
        txtKode.setEditable(false);
        txtKode.setFocusable(false);
        txtKode.setBackground(new Color(238, 238, 238));
        txtKode.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));
        tambahInput("ID", 20, 15, txtId);
        tambahInput("Kode Barang", 20, 65, txtKode);
        tambahInput("Nama Barang", 20, 115, txtNama);
        tambahInput("Kategori", 355, 15, cmbKategori);
        tambahInput("Harga", 355, 65, txtHarga);
        tambahInput("Stok (otomatis)", 355, 115, txtStok);

        noteKode.setText(PETUNJUK_KODE);
        noteKode.setForeground(Validasi.WARNA_PETUNJUK);
        tambahCatatan(noteKode, 65, 20);
        tambahCatatan(noteNama, 115, 20);
        tambahCatatan(noteHarga, 65, 355);

        liveCheck(txtNama, this::cekNamaBarang);
        liveCheck(txtHarga, this::cekHarga);

        Validasi.pasangHarga(txtHarga);
        Validasi.pasangTeks(txtNama);

        tambahTombol(btnTambah, 20);
        tambahTombol(btnEdit, 240);
        tambahTombol(btnUpdate, 240);
        tambahTombol(btnStatus, 460);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 215, 645, 250);
        panel.add(scroll);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(180);

        btnTambah.addActionListener(e -> tambahBarang());
        btnEdit.addActionListener(e -> editBarang());
        btnUpdate.addActionListener(e -> updateBarang());
        btnStatus.addActionListener(e -> ubahStatus());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (barisDiedit != -1 && baris != -1 && baris != barisDiedit) {
                resetForm();
                tabel.setRowSelectionInterval(baris, baris);
            }
            aturTombolStatus();
        });

        resetForm();
        muatData();
    }

    void tambahInput(String teks, int x, int y, JComponent input) {
        JLabel label = new JLabel(teks);
        label.setBounds(x, y, 95, 28);
        panel.add(label);
        input.setBounds(x + 100, y, 210, 28);
        panel.add(input);
    }

    void tambahTombol(JButton tombol, int x) {
        tombol.setBounds(x, 170, 205, 32);
        panel.add(tombol);
    }

    void tambahCatatan(JLabel note, int y, int x) {
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setBounds(x + 100, y + 29, 220, 16);
        panel.add(note);
    }

    void liveCheck(JTextField kotak, Runnable cek) {
        kotak.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                cek.run();
            }

            public void removeUpdate(DocumentEvent e) {
                cek.run();
            }

            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    boolean cekNamaBarang() {
        String nama = txtNama.getText().trim();
        String error = Validasi.cekNamaBarang(txtNama.getText());
        return Validasi.tampilkanNote(noteNama, nama, error, PETUNJUK_NAMA, error, BENAR_NAMA);
    }

    boolean cekHarga() {
        String harga = txtHarga.getText().trim();
        String error = Validasi.cekHarga(txtHarga.getText());
        return Validasi.tampilkanNote(noteHarga, harga, error, PETUNJUK_HARGA, error, BENAR_HARGA);
    }

    boolean formValid() {
        boolean valid = cekNamaBarang() & cekHarga();
        if (!valid) {
            JOptionPane.showMessageDialog(this, "Periksa kembali data yang belum sesuai ketentuan!");
        }
        return valid;
    }

    void tambahBarang() {
        if (!formValid()) {
            return;
        }
        try {
            BengkelApp.createProduct(txtNama.getText(),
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
            BengkelApp.updateProduct(id, txtNama.getText(),
                    cmbKategori.getSelectedItem().toString(), Integer.parseInt(txtHarga.getText().trim()));
            muatData();
            resetForm();
        } catch (SQLException ex) {
            tampilkanError("Gagal memperbarui barang", ex);
        }
    }

    void editBarang() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu!");
            return;
        }
        baris = tabel.convertRowIndexToModel(baris);
        barisDiedit = baris;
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

    void aturTombolStatus() {
        int baris = tabel.getSelectedRow();
        if (baris != -1) {
            baris = tabel.convertRowIndexToModel(baris);
        }
        btnStatus.setEnabled(baris != -1);
        boolean nonaktif = baris != -1 && model.getValueAt(baris, 6).equals("Nonaktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

    void resetForm() {
        barisDiedit = -1;
        txtId.setText("");
        txtKode.setText("Otomatis");
        for (JTextField kotak : new JTextField[] { txtNama, txtHarga }) {
            kotak.setText("");
        }
        txtStok.setText("");
        cmbKategori.setSelectedIndex(0);
        cekNamaBarang();
        cekHarga();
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
        Validasi.showError(this, error.getMessage(), judul);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}
