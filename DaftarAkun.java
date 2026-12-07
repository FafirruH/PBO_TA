import java.awt.Component;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class DaftarAkun extends JFrame {
    private final BengkelApp.User currentUser;
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTelepon = new JTextField();
    private final JTextField txtAlamat = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel noteUsername = new JLabel();
    private final JLabel noteNama = new JLabel();
    private final JLabel noteTelepon = new JLabel();
    private final JLabel noteAlamat = new JLabel();
    private final JLabel notePassword = new JLabel();
    private final JComboBox<String> cmbRole = new JComboBox<>(
            new String[] { "ADMIN", "MECHANIC", "CUSTOMER" });
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Username", "Nama", "No. Telepon", "Alamat", "Role", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JButton btnCreate = new JButton("Create");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnSave = new JButton("Update");
    private final JButton btnStatus = new JButton("Nonaktifkan");
    private int selectedUserId = -1;

    public DaftarAkun(BengkelApp.User currentUser) {
        this.currentUser = currentUser;
        setTitle("Manajemen Akun");
        setSize(700, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(null);
        add(panel);
        tambahInput(panel, "Username", 20, txtUsername);
        tambahInput(panel, "Nama Lengkap", 65, txtNama);
        tambahInput(panel, "No. Telepon", 110, txtTelepon);
        tambahInput(panel, "Alamat", 155, txtAlamat);
        tambahInput(panel, "Password", 200, txtPassword);
        tambahInput(panel, "Role", 245, cmbRole);
        tambahCatatan(panel, noteUsername, 48);
        tambahCatatan(panel, noteNama, 93);
        tambahCatatan(panel, noteTelepon, 138);
        tambahCatatan(panel, noteAlamat, 183);
        tambahCatatan(panel, notePassword, 228);
        JLabel passwordHint = new JLabel("Saat edit, kosongkan password jika tidak ingin menggantinya.");
        passwordHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        passwordHint.setBounds(170, 272, 500, 18);
        panel.add(passwordHint);

        btnCreate.setBounds(20, 300, 158, 32);
        btnEdit.setBounds(186, 300, 158, 32);
        btnSave.setBounds(352, 300, 158, 32);
        btnStatus.setBounds(518, 300, 162, 32);
        panel.add(btnCreate);
        panel.add(btnEdit);
        panel.add(btnSave);
        panel.add(btnStatus);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        TableColumn idColumn = tabel.getColumnModel().getColumn(0);
        idColumn.setMinWidth(0);
        idColumn.setMaxWidth(0);
        idColumn.setPreferredWidth(0);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 345, 660, 160);
        panel.add(scroll);

        btnSave.setVisible(false);
        btnStatus.setEnabled(false);
        btnCreate.addActionListener(event -> create());
        btnEdit.addActionListener(event -> edit());
        btnSave.addActionListener(event -> update());
        btnStatus.addActionListener(event -> toggleStatus());
        for (JTextField field : new JTextField[] {
                txtUsername, txtNama, txtTelepon, txtAlamat, txtPassword }) {
            pasangLiveCheck(field);
        }
        Validasi.pasangUsername(txtUsername);
        Validasi.pasangNama(txtNama);
        Validasi.pasangTelepon(txtTelepon);
        Validasi.pasangAlamat(txtAlamat);
        tabel.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateStatusButton();
            }
        });
        updateValidationNotes();
        loadUsers();
        setVisible(true);
    }

    private void tambahInput(JPanel panel, String text, int y, Component input) {
        JLabel label = new JLabel(text);
        label.setBounds(20, y, 140, 28);
        panel.add(label);
        input.setBounds(170, y, 500, 28);
        panel.add(input);
    }

    private void tambahCatatan(JPanel panel, JLabel note, int y) {
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setBounds(170, y, 500, 16);
        panel.add(note);
    }

    private void pasangLiveCheck(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateValidationNotes();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateValidationNotes();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateValidationNotes();
            }
        });
    }

    private String cekUsername() {
        String error = Validasi.cekUsername(txtUsername.getText());
        if (error.isEmpty() && selectedUserId < 0 && usernameSudahDipakai(txtUsername.getText().trim())) {
            return "Username sudah digunakan.";
        }
        return error;
    }

    private boolean usernameSudahDipakai(String username) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (username.equalsIgnoreCase(model.getValueAt(i, 1).toString())) {
                return true;
            }
        }
        return false;
    }

    private void updateValidationNotes() {
        boolean creating = selectedUserId < 0;
        Validasi.aturCatatan(noteUsername, txtUsername.getText().trim(), cekUsername(),
                "Wajib diisi, 3-50 huruf/angka tanpa spasi", "✓ Username tersedia");
        Validasi.aturCatatan(noteNama, txtNama.getText().trim(), Validasi.cekNama(txtNama.getText()),
                "Wajib diisi, 3-100 huruf", "✓ Nama valid");
        Validasi.aturCatatan(noteTelepon, txtTelepon.getText().trim(), Validasi.cekTelepon(txtTelepon.getText()),
                "Awali 08/62, panjang 10-15 digit", "✓ Telepon valid");
        Validasi.aturCatatan(noteAlamat, txtAlamat.getText().trim(), Validasi.cekAlamat(txtAlamat.getText()),
                "Opsional, maksimal 500 karakter", "✓ Alamat valid");
        Validasi.aturCatatan(notePassword, new String(txtPassword.getPassword()),
                Validasi.cekPassword(new String(txtPassword.getPassword()), creating),
                creating ? "Wajib diisi, minimal 8 karakter" : "Kosongkan jika tidak ingin mengganti password",
                "✓ Password valid");
    }

    private void loadUsers() {
        model.setRowCount(0);
        try {
            for (BengkelApp.User user : BengkelApp.getUsers()) {
                model.addRow(new Object[] { user.id, user.username, user.name, user.phone, user.address,
                        user.role, user.active ? "Aktif" : "Nonaktif" });
            }
        } catch (SQLException ex) {
            Validasi.showError(this, ex.getMessage(), "Gagal memuat akun");
        }
    }

    private boolean validateForm(boolean creating) {
        updateValidationNotes();
        String[] errors = {
                creating ? cekUsername() : "",
                Validasi.cekNama(txtNama.getText()),
                Validasi.cekTelepon(txtTelepon.getText()),
                Validasi.cekAlamat(txtAlamat.getText()),
                Validasi.cekPassword(new String(txtPassword.getPassword()), creating)
        };
        for (String error : errors) {
            if (!error.isEmpty()) {
                JOptionPane.showMessageDialog(this, error);
                return false;
            }
        }
        return true;
    }

    private void create() {
        if (!validateForm(true)) {
            return;
        }
        try {
            BengkelApp.createUser(txtUsername.getText(), txtNama.getText(), new String(txtPassword.getPassword()),
                    txtTelepon.getText(), txtAlamat.getText(),
                    cmbRole.getSelectedItem().toString());
            loadUsers();
            resetForm();
        } catch (SQLException ex) {
            Validasi.showError(this, ex.getMessage(), "Gagal membuat akun");
        }
    }

    private void edit() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih akun pada tabel terlebih dahulu.");
            return;
        }
        row = tabel.convertRowIndexToModel(row);
        selectedUserId = Integer.parseInt(model.getValueAt(row, 0).toString());
        txtUsername.setText(model.getValueAt(row, 1).toString());
        txtNama.setText(model.getValueAt(row, 2).toString());
        txtTelepon.setText(model.getValueAt(row, 3).toString());
        txtAlamat.setText(model.getValueAt(row, 4) == null ? "" : model.getValueAt(row, 4).toString());
        cmbRole.setSelectedItem(model.getValueAt(row, 5).toString());
        txtPassword.setText("");
        txtUsername.setEditable(false);
        cmbRole.setEnabled(selectedUserId != currentUser.id);
        updateValidationNotes();
        btnCreate.setEnabled(false);
        btnEdit.setEnabled(false);
        btnSave.setVisible(true);
    }

    private void update() {
        if (selectedUserId < 0 || !validateForm(false)) {
            return;
        }
        try {
            BengkelApp.updateUser(selectedUserId, txtNama.getText(), txtTelepon.getText(),
                    txtAlamat.getText(), cmbRole.getSelectedItem().toString(),
                    new String(txtPassword.getPassword()));
            loadUsers();
            resetForm();
        } catch (SQLException ex) {
            Validasi.showError(this, ex.getMessage(), "Gagal memperbarui akun");
        }
    }

    private void toggleStatus() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            return;
        }
        row = tabel.convertRowIndexToModel(row);
        int userId = Integer.parseInt(model.getValueAt(row, 0).toString());
        if (userId == currentUser.id) {
            JOptionPane.showMessageDialog(this, "Akun yang sedang digunakan tidak dapat dinonaktifkan.");
            return;
        }
        boolean active = "Aktif".equals(model.getValueAt(row, 6).toString());
        try {
            BengkelApp.setUserActive(userId, !active);
            loadUsers();
            updateStatusButton();
        } catch (SQLException ex) {
            Validasi.showError(this, ex.getMessage(), "Gagal mengubah status akun");
        }
    }

    private void updateStatusButton() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            btnStatus.setEnabled(false);
            return;
        }
        row = tabel.convertRowIndexToModel(row);
        boolean active = "Aktif".equals(model.getValueAt(row, 6).toString());
        btnStatus.setText(active ? "Nonaktifkan" : "Aktifkan");
        btnStatus.setEnabled(true);
    }

    private void resetForm() {
        selectedUserId = -1;
        txtUsername.setText("");
        txtNama.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
        txtPassword.setText("");
        txtUsername.setEditable(true);
        cmbRole.setEnabled(true);
        cmbRole.setSelectedItem("CUSTOMER");
        btnCreate.setEnabled(true);
        btnEdit.setEnabled(true);
        btnSave.setVisible(false);
        tabel.clearSelection();
        updateStatusButton();
        updateValidationNotes();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}
