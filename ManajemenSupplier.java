import java.awt.Color;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ManajemenSupplier extends JFrame {

    private static final Color ABU = new Color(110, 110, 110);
    private static final Color MERAH = new Color(200, 30, 30);
    private static final Color HIJAU = new Color(25, 135, 84);

    private final JTextField txtId = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTelp = new JTextField();
    private final JTextField txtAlamat = new JTextField();

    private final JLabel noteNama = new JLabel();
    private final JLabel noteTelp = new JLabel();
    private final JLabel noteAlamat = new JLabel();

    private final JButton btnCreate = new JButton("Create");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnStatus = new JButton("Nonaktifkan");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Nama Supplier", "No Telp", "Alamat", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private int barisDiedit = -1;

    public ManajemenSupplier() {
        setTitle("Manajemen Supplier - Sumber Lancar");
        setSize(700, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(null);
        add(panel);

        txtId.setEditable(false);
        tambahInput(panel, "ID", 15, txtId, null);
        tambahInput(panel, "Nama Supplier", 55, txtNama, noteNama);
        tambahInput(panel, "No Telp", 105, txtTelp, noteTelp);
        tambahInput(panel, "Alamat", 155, txtAlamat, noteAlamat);
        InputFilters.personName(txtNama, 100);
        InputFilters.digits(txtTelp, 15);
        InputFilters.address(txtAlamat, 500);

        btnCreate.setBounds(20, 210, 205, 32);
        btnEdit.setBounds(240, 210, 205, 32);
        btnUpdate.setBounds(240, 210, 205, 32);
        btnStatus.setBounds(460, 210, 205, 32);
        panel.add(btnCreate);
        panel.add(btnEdit);
        panel.add(btnUpdate);
        panel.add(btnStatus);

        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        int[] lebar = { 40, 170, 120, 235, 80 };
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(0);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 257, 645, 208);
        panel.add(scroll);

        // Validasi langsung saat mengetik
        pasangLiveCheck(txtNama, this::cekNama);
        pasangLiveCheck(txtTelp, this::cekTelp);
        pasangLiveCheck(txtAlamat, this::cekAlamat);

        btnCreate.addActionListener(e -> create());
        btnEdit.addActionListener(e -> edit());
        btnUpdate.addActionListener(e -> update());
        btnStatus.addActionListener(e -> ubahStatus());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabel.getSelectedRow();
                // Pindah baris saat sedang edit = batalkan edit
                if (barisDiedit != -1 && row != -1 && row != barisDiedit) {
                    resetForm();
                    muatData();
                    tabel.setRowSelectionInterval(row, row);
                }
                perbaruiTombolStatus();
            }
        });

        resetForm();
        muatData();
    }

    private void tambahInput(JPanel panel, String teks, int y, JTextField input, JLabel note) {
        JLabel label = new JLabel(teks);
        label.setBounds(20, y, 120, 28);
        panel.add(label);
        input.setBounds(145, y, 520, 28);
        panel.add(input);
        if (note != null) {
            note.setFont(new Font("SansSerif", Font.ITALIC, 11));
            note.setBounds(145, y + 28, 520, 16);
            panel.add(note);
        }
    }

    private void pasangLiveCheck(JTextField field, Runnable aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        });
    }

    private boolean cekNama() {
        String nama = txtNama.getText().trim();
        return tampilkanNote(noteNama, nama, nama.length() >= 3 && nama.length() <= 100,
                "Minimal 3, maksimal 100 karakter",
                "* Nama Supplier harus 3-100 karakter",
                "✓ Nama valid");
    }

    private boolean cekTelp() {
        String telp = txtTelp.getText().trim();
        boolean valid = telp.matches("(08|62)[0-9]{8,13}");
        return tampilkanNote(noteTelp, telp, valid,
                "Awali 08/62, panjang 10-15 digit",
                "* Tidak sesuai! Masukkan 10-15 digit tanpa spasi/simbol",
                "✓ No Telp valid");
    }

    private boolean cekAlamat() {
        String alamat = txtAlamat.getText().trim();
        return tampilkanNote(noteAlamat, alamat, !alamat.isEmpty() && alamat.length() <= 500,
                "Wajib diisi, maksimal 500 karakter",
                alamat.isEmpty() ? "* Alamat wajib diisi" : "* Alamat maksimal 500 karakter",
                "✓ Alamat terisi");
    }

    // Abu-abu jika kosong, merah jika salah, hijau jika benar
    private boolean tampilkanNote(JLabel note, String isi, boolean valid,
            String petunjuk, String salah, String benar) {
        note.setText(isi.isEmpty() ? petunjuk : valid ? benar : salah);
        note.setForeground(isi.isEmpty() ? ABU : valid ? HIJAU : MERAH);
        return valid;
    }

    private boolean formValid() {
        // & (bukan &&) supaya semua note diperbarui
        boolean valid = cekNama() & cekTelp() & cekAlamat();
        if (!valid) {
            JOptionPane.showMessageDialog(this, "Periksa kembali data yang belum sesuai ketentuan!");
        }
        return valid;
    }

    private void create() {
        if (!formValid()) {
            return;
        }
        try {
            BengkelApp.createSupplier(txtNama.getText(), txtTelp.getText(), txtAlamat.getText());
            muatData();
            resetForm();
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan supplier", ex);
        }
    }

    private void edit() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih supplier di tabel terlebih dahulu!");
            return;
        }
        row = tabel.convertRowIndexToModel(row);
        barisDiedit = row;
        txtId.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        txtTelp.setText(model.getValueAt(row, 2).toString().replaceAll("[^0-9]", ""));
        txtAlamat.setText(model.getValueAt(row, 3).toString());
        btnCreate.setEnabled(false);
        btnEdit.setVisible(false);
        btnUpdate.setVisible(true);
    }

    private void update() {
        if (barisDiedit < 0 || !formValid()) {
            return;
        }
        try {
            int id = Integer.parseInt(model.getValueAt(barisDiedit, 0).toString());
            BengkelApp.updateSupplier(id, txtNama.getText(), txtTelp.getText(), txtAlamat.getText());
            muatData();
            resetForm();
        } catch (SQLException ex) {
            tampilkanError("Gagal memperbarui supplier", ex);
        }
    }

    private void ubahStatus() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            return;
        }
        row = tabel.convertRowIndexToModel(row);
        boolean aktif = model.getValueAt(row, 4).equals("Aktif");
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        try {
            BengkelApp.setSupplierActive(id, !aktif);
            muatData();
            perbaruiTombolStatus();
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah status supplier", ex);
        }
    }

    private void perbaruiTombolStatus() {
        int row = tabel.getSelectedRow();
        btnStatus.setEnabled(row != -1);
        if (row != -1) {
            row = tabel.convertRowIndexToModel(row);
        }
        boolean nonaktif = row != -1 && model.getValueAt(row, 4).equals("Nonaktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

    private void resetForm() {
        barisDiedit = -1;
        txtId.setText("");
        txtNama.setText("");
        txtTelp.setText("");
        txtAlamat.setText("");
        cekNama();
        cekTelp();
        cekAlamat();
        btnCreate.setEnabled(true);
        btnEdit.setVisible(true);
        btnUpdate.setVisible(false);
        tabel.clearSelection();
        perbaruiTombolStatus();
    }

    private void muatData() {
        model.setRowCount(0);
        try {
            for (BengkelApp.Supplier supplier : BengkelApp.getSuppliers()) {
                model.addRow(new Object[] { supplier.id, supplier.name, supplier.phone, supplier.address,
                        supplier.active ? "Aktif" : "Nonaktif" });
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat supplier", ex);
        }
    }

    private void tampilkanError(String judul, SQLException error) {
        JOptionPane.showMessageDialog(this, error.getMessage(), judul, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}