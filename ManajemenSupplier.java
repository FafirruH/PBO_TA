import java.awt.Color;
import java.awt.Font;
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

    private int idBerikutnya = 1;
    private int barisDiedit = -1;

    public ManajemenSupplier() {
        setTitle("Manajemen Supplier - Sumber Lancar");
        setSize(700, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(null);
        add(panel);

        txtId.setEditable(false);
        tambahInput(panel, "ID", 15, txtId, null);
        tambahInput(panel, "Nama Supplier", 55, txtNama, noteNama);
        tambahInput(panel, "No Telp", 105, txtTelp, noteTelp);
        tambahInput(panel, "Alamat", 155, txtAlamat, noteAlamat);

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
                    tabel.setRowSelectionInterval(row, row);
                }
                perbaruiTombolStatus();
            }
        });

        resetForm();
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
        return tampilkanNote(noteNama, nama, nama.length() >= 3,
                "Minimal 3 karakter", "* Nama Supplier minimal 3 karakter", "✓ Nama valid");
    }

    private boolean cekTelp() {
        String telp = txtTelp.getText().trim();
        return tampilkanNote(noteTelp, telp, telp.matches("[0-9]{11,13}"),
                "Harus 11 - 13 digit angka", "* Tidak sesuai! Harus 11 - 13 digit angka tanpa spasi/simbol",
                "✓ No Telp valid");
    }

    private boolean cekAlamat() {
        String alamat = txtAlamat.getText().trim();
        return tampilkanNote(noteAlamat, alamat, !alamat.isEmpty(),
                "Wajib diisi", "* Alamat wajib diisi", "✓ Alamat terisi");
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
        model.addRow(new Object[] { idBerikutnya++, txtNama.getText().trim(),
                txtTelp.getText().trim(), txtAlamat.getText().trim(), "Aktif" });
        resetForm();
    }

    private void edit() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih supplier di tabel terlebih dahulu!");
            return;
        }
        barisDiedit = row;
        txtId.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        txtTelp.setText(model.getValueAt(row, 2).toString());
        txtAlamat.setText(model.getValueAt(row, 3).toString());
        btnCreate.setEnabled(false);
        btnEdit.setVisible(false);
        btnUpdate.setVisible(true);
    }

    private void update() {
        if (!formValid()) {
            return;
        }
        model.setValueAt(txtNama.getText().trim(), barisDiedit, 1);
        model.setValueAt(txtTelp.getText().trim(), barisDiedit, 2);
        model.setValueAt(txtAlamat.getText().trim(), barisDiedit, 3);
        resetForm();
    }

    private void ubahStatus() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            return;
        }
        boolean aktif = model.getValueAt(row, 4).equals("Aktif");
        model.setValueAt(aktif ? "Non-Aktif" : "Aktif", row, 4);
        perbaruiTombolStatus();
    }

    private void perbaruiTombolStatus() {
        int row = tabel.getSelectedRow();
        btnStatus.setEnabled(row != -1);
        boolean nonaktif = row != -1 && model.getValueAt(row, 4).equals("Non-Aktif");
        btnStatus.setText(nonaktif ? "Aktifkan" : "Nonaktifkan");
    }

    private void resetForm() {
        barisDiedit = -1;
        txtId.setText(String.valueOf(idBerikutnya));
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManajemenSupplier().setVisible(true));
    }
}