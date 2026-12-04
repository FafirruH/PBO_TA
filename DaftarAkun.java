import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class DaftarAkun {
    private static int selectedRow = -1;

    private static boolean isValidNoWA(String noWA) {
        return noWA.matches("^(08|628)[0-9]{8,12}$");
    }

    private static boolean isValidTanggal(String tgl) {
        try {
            LocalDate.parse(tgl);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private static void pasangLiveCheck(JTextField field, Runnable aksi) {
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

    public DaftarAkun() {
        JFrame frame = new JFrame();
        frame.setSize(820, 665);
        frame.setTitle("Daftar Akun Pengguna");
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.setLayout(null);

        Font fontNote = new Font("SansSerif", Font.ITALIC, 11);
        Color warnaNormal = new Color(110, 110, 110);
        Color warnaError = new Color(200, 30, 30);
        Color warnaValid = new Color(25, 135, 84);

        JLabel lblNoWA = new JLabel("No WhatsApp");
        lblNoWA.setBounds(40, 20, 130, 28);
        frame.add(lblNoWA);

        JTextField txtNoWA = new JTextField();
        txtNoWA.setBounds(175, 20, 605, 28);
        frame.add(txtNoWA);

        JLabel noteNoWA = new JLabel("Awali dengan 08 atau 628 (10-14 digit angka, tanpa spasi/strip)");
        noteNoWA.setFont(fontNote);
        noteNoWA.setForeground(warnaNormal);
        noteNoWA.setBounds(175, 48, 605, 16);
        frame.add(noteNoWA);

        JLabel lblNama = new JLabel("Nama");
        lblNama.setBounds(40, 70, 130, 28);
        frame.add(lblNama);

        JTextField txtNama = new JTextField();
        txtNama.setBounds(175, 70, 605, 28);
        frame.add(txtNama);

        JLabel noteNama = new JLabel("Minimal 3 karakter");
        noteNama.setFont(fontNote);
        noteNama.setForeground(warnaNormal);
        noteNama.setBounds(175, 98, 605, 16);
        frame.add(noteNama);

        JLabel lblAlamat = new JLabel("Alamat");
        lblAlamat.setBounds(40, 120, 130, 28);
        frame.add(lblAlamat);

        JTextField txtAlamat = new JTextField();
        txtAlamat.setBounds(175, 120, 605, 28);
        frame.add(txtAlamat);

        JLabel noteAlamat = new JLabel("Wajib diisi alamat lengkap");
        noteAlamat.setFont(fontNote);
        noteAlamat.setForeground(warnaNormal);
        noteAlamat.setBounds(175, 148, 605, 16);
        frame.add(noteAlamat);

        JLabel lblRole = new JLabel("Role");
        lblRole.setBounds(40, 172, 130, 28);
        frame.add(lblRole);

        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "Admin", "Montir", "Pelanggan" });
        cmbRole.setSelectedItem("Pelanggan");
        cmbRole.setBounds(175, 172, 230, 28);
        frame.add(cmbRole);

        JLabel lblJmlTransaksi = new JLabel("Jumlah Transaksi");
        lblJmlTransaksi.setBounds(425, 172, 120, 28);
        frame.add(lblJmlTransaksi);

        JTextField txtJmlTransaksi = new JTextField("0");
        txtJmlTransaksi.setBounds(550, 172, 230, 28);
        frame.add(txtJmlTransaksi);

        JLabel noteJmlTransaksi = new JLabel("✓ Angka valid (>= 0)");
        noteJmlTransaksi.setFont(fontNote);
        noteJmlTransaksi.setForeground(warnaValid);
        noteJmlTransaksi.setBounds(550, 200, 230, 16);
        frame.add(noteJmlTransaksi);

        JLabel lblTglGabung = new JLabel("Tanggal Bergabung");
        lblTglGabung.setBounds(40, 224, 130, 28);
        frame.add(lblTglGabung);

        JTextField txtTglGabung = new JTextField(LocalDate.now().toString());
        txtTglGabung.setBounds(175, 224, 230, 28);
        frame.add(txtTglGabung);

        JLabel noteTglGabung = new JLabel("✓ Format tanggal valid (YYYY-MM-DD)");
        noteTglGabung.setFont(fontNote);
        noteTglGabung.setForeground(warnaValid);
        noteTglGabung.setBounds(175, 252, 235, 16);
        frame.add(noteTglGabung);

        JLabel lblStatus = new JLabel("Status");
        lblStatus.setBounds(425, 224, 120, 28);
        frame.add(lblStatus);

        JComboBox<String> cmbStatus = new JComboBox<>(new String[] { "Aktif", "Nonaktif" });
        cmbStatus.setBounds(550, 224, 230, 28);
        frame.add(cmbStatus);

        pasangLiveCheck(txtNoWA, () -> {
            String val = txtNoWA.getText().trim();
            if (val.isEmpty()) {
                noteNoWA.setText("Awali dengan 08 atau 628 (10-14 digit angka, tanpa spasi/strip)");
                noteNoWA.setForeground(warnaNormal);
            } else if (!isValidNoWA(val)) {
                noteNoWA.setText("* Tidak sesuai ketentuan! Harus diawali 08/628 dan terdiri dari 10-14 digit angka.");
                noteNoWA.setForeground(warnaError);
            } else {
                noteNoWA.setText("✓ Format No WhatsApp sesuai");
                noteNoWA.setForeground(warnaValid);
            }
        });

        pasangLiveCheck(txtNama, () -> {
            String val = txtNama.getText().trim();
            if (val.isEmpty()) {
                noteNama.setText("Minimal 3 karakter");
                noteNama.setForeground(warnaNormal);
            } else if (val.length() < 3) {
                noteNama.setText("* Nama terlalu pendek (minimal 3 karakter)");
                noteNama.setForeground(warnaError);
            } else {
                noteNama.setText("✓ Nama valid");
                noteNama.setForeground(warnaValid);
            }
        });

        pasangLiveCheck(txtAlamat, () -> {
            String val = txtAlamat.getText().trim();
            if (val.isEmpty()) {
                noteAlamat.setText("Wajib diisi alamat lengkap");
                noteAlamat.setForeground(warnaNormal);
            } else {
                noteAlamat.setText("✓ Alamat terisi");
                noteAlamat.setForeground(warnaValid);
            }
        });

        pasangLiveCheck(txtJmlTransaksi, () -> {
            String val = txtJmlTransaksi.getText().trim();
            if (val.isEmpty()) {
                noteJmlTransaksi.setText("* Wajib diisi angka bulat (>= 0)");
                noteJmlTransaksi.setForeground(warnaError);
                return;
            }
            try {
                int angka = Integer.parseInt(val);
                if (angka < 0) {
                    noteJmlTransaksi.setText("* Tidak boleh angka negatif!");
                    noteJmlTransaksi.setForeground(warnaError);
                } else {
                    noteJmlTransaksi.setText("✓ Angka valid (>= 0)");
                    noteJmlTransaksi.setForeground(warnaValid);
                }
            } catch (NumberFormatException ex) {
                noteJmlTransaksi.setText("* Harus berupa angka bulat!");
                noteJmlTransaksi.setForeground(warnaError);
            }
        });

        pasangLiveCheck(txtTglGabung, () -> {
            String val = txtTglGabung.getText().trim();
            if (val.isEmpty() || !isValidTanggal(val)) {
                noteTglGabung.setText("* Format salah! Gunakan YYYY-MM-DD");
                noteTglGabung.setForeground(warnaError);
            } else {
                noteTglGabung.setText("✓ Format tanggal valid (YYYY-MM-DD)");
                noteTglGabung.setForeground(warnaValid);
            }
        });

        JButton btnCreate = new JButton("Create");
        JButton btnEdit = new JButton("Edit");
        JButton btnUpdate = new JButton("Update");
        JButton btnNonaktifkan = new JButton("Nonaktifkan");
        JButton btnAktifkan = new JButton("Aktifkan");

        btnEdit.setVisible(true);
        btnUpdate.setVisible(false);

        btnNonaktifkan.setVisible(true);
        btnNonaktifkan.setEnabled(false);
        btnAktifkan.setVisible(false);
        btnAktifkan.setEnabled(false);

        btnCreate.setBounds(40, 280, 235, 36);
        btnEdit.setBounds(292, 280, 236, 36);
        btnUpdate.setBounds(292, 280, 236, 36);
        btnNonaktifkan.setBounds(545, 280, 235, 36);
        btnAktifkan.setBounds(545, 280, 235, 36);

        frame.add(btnCreate);
        frame.add(btnEdit);
        frame.add(btnUpdate);
        frame.add(btnNonaktifkan);
        frame.add(btnAktifkan);

        String[] kolom = { "No WhatsApp", "Nama", "Alamat", "Role", "Transaksi", "Tgl Bergabung", "Status" };
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(115);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(185);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(65);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(95);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(70);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBounds(40, 335, 740, 270);
        frame.add(scrollPane);

        Runnable syncTombolStatus = () -> {
            int row = (selectedRow != -1) ? selectedRow : tabel.getSelectedRow();
            if (row == -1) {
                btnNonaktifkan.setVisible(true);
                btnNonaktifkan.setEnabled(false);
                btnAktifkan.setVisible(false);
                btnAktifkan.setEnabled(false);
                return;
            }
            String statusSaatIni = model.getValueAt(row, 6).toString();
            if (statusSaatIni.equalsIgnoreCase("Aktif")) {
                btnNonaktifkan.setVisible(true);
                btnNonaktifkan.setEnabled(true);
                btnAktifkan.setVisible(false);
                btnAktifkan.setEnabled(false);
            } else {
                btnNonaktifkan.setVisible(false);
                btnNonaktifkan.setEnabled(false);
                btnAktifkan.setVisible(true);
                btnAktifkan.setEnabled(true);
            }
        };

        Runnable resetForm = () -> {
            txtNoWA.setText("");
            txtNama.setText("");
            txtAlamat.setText("");
            cmbRole.setSelectedItem("Pelanggan");
            txtJmlTransaksi.setText("0");
            txtTglGabung.setText(LocalDate.now().toString());
            cmbStatus.setSelectedItem("Aktif");

            btnCreate.setEnabled(true);
            btnUpdate.setVisible(false);
            btnEdit.setVisible(true);
            selectedRow = -1;
            tabel.clearSelection();
            syncTombolStatus.run();
        };

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncTombolStatus.run();
            }
        });

        btnCreate.addActionListener(e -> {
            String noWA = txtNoWA.getText().trim();
            String nama = txtNama.getText().trim();
            String alamat = txtAlamat.getText().trim();
            String role = cmbRole.getSelectedItem().toString();
            String jmlStr = txtJmlTransaksi.getText().trim();
            String tglGabung = txtTglGabung.getText().trim();
            String status = cmbStatus.getSelectedItem().toString();

            if (noWA.isEmpty() || nama.length() < 3 || alamat.isEmpty() || !isValidNoWA(noWA) || !isValidTanggal(tglGabung)) {
                JOptionPane.showMessageDialog(frame, "Periksa kembali catatan merah pada form sebelum menyimpan!");
                return;
            }

            int jmlTransaksi;
            try {
                jmlTransaksi = Integer.parseInt(jmlStr);
                if (jmlTransaksi < 0) {
                    JOptionPane.showMessageDialog(frame, "Jumlah transaksi tidak boleh negatif!");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Jumlah transaksi harus berupa angka bulat!");
                return;
            }

            model.addRow(new Object[] { noWA, nama, alamat, role, jmlTransaksi, tglGabung, status });
            resetForm.run();
        });

        btnEdit.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris pada tabel terlebih dahulu!");
                return;
            }

            selectedRow = row;
            txtNoWA.setText(model.getValueAt(row, 0).toString());
            txtNama.setText(model.getValueAt(row, 1).toString());
            txtAlamat.setText(model.getValueAt(row, 2).toString());
            cmbRole.setSelectedItem(model.getValueAt(row, 3).toString());
            txtJmlTransaksi.setText(model.getValueAt(row, 4).toString());
            txtTglGabung.setText(model.getValueAt(row, 5).toString());
            cmbStatus.setSelectedItem(model.getValueAt(row, 6).toString());

            btnCreate.setEnabled(false);
            btnEdit.setVisible(false);
            btnUpdate.setVisible(true);
            syncTombolStatus.run();
        });

        btnUpdate.addActionListener(e -> {
            if (selectedRow == -1)
                return;

            String noWA = txtNoWA.getText().trim();
            String nama = txtNama.getText().trim();
            String alamat = txtAlamat.getText().trim();
            String role = cmbRole.getSelectedItem().toString();
            String jmlStr = txtJmlTransaksi.getText().trim();
            String tglGabung = txtTglGabung.getText().trim();
            String status = cmbStatus.getSelectedItem().toString();

            if (noWA.isEmpty() || nama.length() < 3 || alamat.isEmpty() || !isValidNoWA(noWA) || !isValidTanggal(tglGabung)) {
                JOptionPane.showMessageDialog(frame, "Periksa kembali catatan merah pada form sebelum memperbarui!");
                return;
            }

            int jmlTransaksi;
            try {
                jmlTransaksi = Integer.parseInt(jmlStr);
                if (jmlTransaksi < 0) {
                    JOptionPane.showMessageDialog(frame, "Jumlah transaksi tidak boleh negatif!");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Jumlah transaksi harus berupa angka bulat!");
                return;
            }

            model.setValueAt(noWA, selectedRow, 0);
            model.setValueAt(nama, selectedRow, 1);
            model.setValueAt(alamat, selectedRow, 2);
            model.setValueAt(role, selectedRow, 3);
            model.setValueAt(jmlTransaksi, selectedRow, 4);
            model.setValueAt(tglGabung, selectedRow, 5);
            model.setValueAt(status, selectedRow, 6);

            resetForm.run();
        });

        btnNonaktifkan.addActionListener(e -> {
            int row = (selectedRow != -1) ? selectedRow : tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris pada tabel terlebih dahulu!");
                return;
            }

            model.setValueAt("Nonaktif", row, 6);
            if (selectedRow != -1) {
                cmbStatus.setSelectedItem("Nonaktif");
            }
            syncTombolStatus.run();
        });

        btnAktifkan.addActionListener(e -> {
            int row = (selectedRow != -1) ? selectedRow : tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris pada tabel terlebih dahulu!");
                return;
            }

            model.setValueAt("Aktif", row, 6);
            if (selectedRow != -1) {
                cmbStatus.setSelectedItem("Aktif");
            }
            syncTombolStatus.run();
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new DaftarAkun();
    }
}