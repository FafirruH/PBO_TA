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

public class ManajemenStok extends JFrame {

    private final JTextField txtId = new JTextField();
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbKategori = new JComboBox<>(
            new String[] { "Oli", "Ban", "Aki", "Rem", "Busi", "Sparepart", "Aksesoris" });
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnStatus = new JButton("Nonaktifkan");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Kode Barang", "Nama Barang", "Kategori", "Harga", "Stok", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private int idBerikutnya = 1;
    private int barisDiedit = -1;

    public ManajemenStok() {
        setTitle("Manajemen Stok - Sumber Lancar");
        setSize(700, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(null);
        add(panel);

        txtId.setEditable(false);
        tambahInput(panel, "ID", 20, 20, txtId);
        tambahInput(panel, "Kode Barang", 20, 60, txtKode);
        tambahInput(panel, "Nama Barang", 20, 100, txtNama);
        tambahInput(panel, "Kategori", 355, 20, cmbKategori);
        tambahInput(panel, "Harga", 355, 60, txtHarga);
        tambahInput(panel, "Stok", 355, 100, txtStok);

        // Tombol Edit dan Update menempati posisi yang sama
        btnTambah.setBounds(20, 150, 205, 32);
        btnEdit.setBounds(240, 150, 205, 32);
        btnUpdate.setBounds(240, 150, 205, 32);
        btnStatus.setBounds(460, 150, 205, 32);
        panel.add(btnTambah);
        panel.add(btnEdit);
        panel.add(btnUpdate);
        panel.add(btnStatus);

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

        btnTambah.addActionListener(e -> tambahBarang());
        btnEdit.addActionListener(e -> editBarang());
        btnUpdate.addActionListener(e -> updateBarang());
        btnStatus.addActionListener(e -> ubahStatus());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                // Pindah baris saat sedang edit = batalkan edit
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

    private void tambahInput(JPanel panel, String teks, int x, int y, JComponent input) {
        JLabel label = new JLabel(teks);
        label.setBounds(x, y, 95, 28);
        panel.add(label);
        input.setBounds(x + 100, y, 210, 28);
        panel.add(input);
    }

    // Mengembalikan data satu baris, atau null jika input tidak valid
    private Object[] bacaForm() {
        String kode = txtKode.getText().trim().toUpperCase();
        String nama = txtNama.getText().trim();

        if (kode.isEmpty() || nama.isEmpty()) {
            pesan("Kode Barang dan Nama Barang wajib diisi!");
            return null;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (i != barisDiedit && model.getValueAt(i, 1).equals(kode)) {
                pesan("Kode Barang sudah dipakai!");
                return null;
            }
        }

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

    private void tambahBarang() {
        Object[] data = bacaForm();
        if (data == null) {
            return;
        }
        model.addRow(data);
        idBerikutnya++;
        resetForm();
    }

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

    private void updateBarang() {
        Object[] data = bacaForm();
        if (data == null) {
            return;
        }
        // Kolom 6 (Status) tidak ikut diubah, diatur lewat tombol Aktifkan/Nonaktifkan
        for (int kolom = 1; kolom <= 5; kolom++) {
            model.setValueAt(data[kolom], barisDiedit, kolom);
        }
        resetForm();
    }

    private void ubahStatus() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            return;
        }
        boolean aktif = model.getValueAt(row, 6).equals("Aktif");
        model.setValueAt(aktif ? "Nonaktif" : "Aktif", row, 6);
        perbaruiTombolStatus();
    }

    private void perbaruiTombolStatus() {
        int row = tabel.getSelectedRow();
        btnStatus.setEnabled(row != -1);
        boolean nonaktif = row != -1 && model.getValueAt(row, 6).equals("Nonaktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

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

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManajemenStok().setVisible(true));
    }
}