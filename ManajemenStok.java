import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// Form untuk mengelola data stok barang (data disimpan di tabel, tanpa database)
public class ManajemenStok extends JFrame {

    // Komponen input pada form
    private final JTextField txtId = new JTextField();
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbKategori = new JComboBox<>(
            new String[] { "Oli", "Ban", "Aki", "Rem", "Busi", "Sparepart", "Aksesoris" });
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();

    // Tombol aksi
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnStatus = new JButton("Nonaktifkan");

    // Model tabel, isi sel tidak bisa diedit langsung
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Kode Barang", "Nama Barang", "Kategori", "Harga", "Stok", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    // Nomor ID otomatis untuk barang berikutnya
    private int idBerikutnya = 1;
    // Baris yang sedang diedit, -1 berarti tidak ada
    private int barisDiedit = -1;

    // Mengatur jendela, komponen, dan event
    public ManajemenStok() {
        setTitle("Manajemen Stok - Sumber Lancar");
        setSize(700, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Layout null agar posisi komponen diatur manual dengan setBounds
        JPanel panel = new JPanel(null);
        add(panel);

        // Input form: ID, Kode, Nama di kiri; Kategori, Harga, Stok di kanan
        txtId.setEditable(false);
        tambahInput(panel, "ID", 20, 20, txtId);
        tambahInput(panel, "Kode Barang", 20, 60, txtKode);
        tambahInput(panel, "Nama Barang", 20, 100, txtNama);
        tambahInput(panel, "Kategori", 355, 20, cmbKategori);
        tambahInput(panel, "Harga", 355, 60, txtHarga);
        tambahInput(panel, "Stok", 355, 100, txtStok);

        // Posisi tombol (Edit dan Update menempati tempat yang sama)
        btnTambah.setBounds(20, 150, 205, 32);
        btnEdit.setBounds(240, 150, 205, 32);
        btnUpdate.setBounds(240, 150, 205, 32);
        btnStatus.setBounds(460, 150, 205, 32);
        panel.add(btnTambah);
        panel.add(btnEdit);
        panel.add(btnUpdate);
        panel.add(btnStatus);

        // Pengaturan tabel dan lebar tiap kolom
        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        int[] lebar = { 40, 95, 180, 90, 100, 50, 80 };
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 198, 645, 262);
        panel.add(scroll);

        // Aksi saat tombol diklik atau baris tabel dipilih
        btnTambah.addActionListener(e -> tambahBarang());
        btnEdit.addActionListener(e -> editBarang());
        btnUpdate.addActionListener(e -> updateBarang());
        btnStatus.addActionListener(e -> ubahStatus());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                // Pindah baris saat sedang edit akan membatalkan edit
                if (barisDiedit != -1 && tabel.getSelectedRow() != barisDiedit && tabel.getSelectedRow() != -1) {
                    int barisBaru = tabel.getSelectedRow();
                    resetForm();
                    tabel.setRowSelectionInterval(barisBaru, barisBaru);
                }
                perbaruiTombolStatus();
            }
        });

        resetForm();
    }

    // Menambahkan satu pasang label dan input ke panel
    private void tambahInput(JPanel panel, String teks, int x, int y, JComponent input) {
        JLabel label = new JLabel(teks);
        label.setBounds(x, y, 95, 28);
        panel.add(label);
        input.setBounds(x + 100, y, 210, 28);
        panel.add(input);
    }

    // Membaca dan memvalidasi form, mengembalikan null jika tidak valid
    private Object[] bacaForm() {
        String kode = txtKode.getText().trim().toUpperCase();
        String nama = txtNama.getText().trim();

        if (kode.isEmpty() || nama.isEmpty()) {
            pesan("Kode Barang dan Nama Barang wajib diisi!");
            return null;
        }
        // Kode Barang tidak boleh sama dengan barang lain
        for (int i = 0; i < model.getRowCount(); i++) {
            if (i != barisDiedit && model.getValueAt(i, 1).equals(kode)) {
                pesan("Kode Barang sudah dipakai!");
                return null;
            }
        }

        // Harga dan Stok harus angka bulat dan tidak negatif
        int harga;
        int stok;
        try {
            harga = Integer.parseInt(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            pesan("Harga dan Stok harus berupa angka bulat (tanpa titik/koma)!");
            return null;
        }
        if (harga < 0 || stok < 0) {
            pesan("Harga dan Stok tidak boleh negatif!");
            return null;
        }

        return new Object[] { Integer.parseInt(txtId.getText()), kode, nama,
                cmbKategori.getSelectedItem(), harga, stok, "Aktif" };
    }

    // Menambahkan barang baru ke tabel
    private void tambahBarang() {
        Object[] data = bacaForm();
        if (data == null) {
            return;
        }
        model.addRow(data);
        idBerikutnya++;
        resetForm();
    }

    // Memindahkan data baris yang dipilih ke form
    private void editBarang() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            pesan("Pilih barang di tabel terlebih dahulu!");
            return;
        }
        barisDiedit = row;
        txtId.setText(model.getValueAt(row, 0).toString());
        txtKode.setText(model.getValueAt(row, 1).toString());
        txtNama.setText(model.getValueAt(row, 2).toString());
        cmbKategori.setSelectedItem(model.getValueAt(row, 3));
        txtHarga.setText(model.getValueAt(row, 4).toString());
        txtStok.setText(model.getValueAt(row, 5).toString());

        btnTambah.setEnabled(false);
        btnEdit.setVisible(false);
        btnUpdate.setVisible(true);
    }

    // Menyimpan perubahan ke baris yang sedang diedit
    private void updateBarang() {
        Object[] data = bacaForm();
        if (data == null) {
            return;
        }
        // Kolom Status tidak ikut diubah, diatur lewat tombol Aktifkan/Nonaktifkan
        for (int kolom = 1; kolom <= 5; kolom++) {
            model.setValueAt(data[kolom], barisDiedit, kolom);
        }
        resetForm();
    }

    // Mengganti status barang antara Aktif dan Nonaktif
    private void ubahStatus() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            return;
        }
        boolean aktif = model.getValueAt(row, 6).equals("Aktif");
        model.setValueAt(aktif ? "Nonaktif" : "Aktif", row, 6);
        perbaruiTombolStatus();
    }

    // Menyesuaikan teks tombol status dengan barang yang dipilih
    private void perbaruiTombolStatus() {
        int row = tabel.getSelectedRow();
        btnStatus.setEnabled(row != -1);
        boolean nonaktif = row != -1 && model.getValueAt(row, 6).equals("Nonaktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

    // Mengosongkan form dan mengembalikan tombol ke keadaan awal
    private void resetForm() {
        barisDiedit = -1;
        txtId.setText(String.valueOf(idBerikutnya));
        txtKode.setText("");
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        txtHarga.setText("");
        txtStok.setText("");

        btnTambah.setEnabled(true);
        btnEdit.setVisible(true);
        btnUpdate.setVisible(false);
        tabel.clearSelection();
        perbaruiTombolStatus();
    }

    // Menampilkan kotak pesan
    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    // Titik awal program
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManajemenStok().setVisible(true));
    }
}