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
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class DaftarAkun extends JFrame {
    private final BengkelApp.User currentUser;
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTelepon = new JTextField();
    private final JTextField txtAlamat = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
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
        setSize(900, 650);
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
        InputFilters.username(txtUsername);
        InputFilters.personName(txtNama, 100);
        InputFilters.digits(txtTelepon, 15);
        InputFilters.address(txtAlamat, 500);
        JLabel passwordHint = new JLabel("Saat edit, kosongkan password jika tidak ingin menggantinya.");
        passwordHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        passwordHint.setBounds(170, 272, 520, 18);
        panel.add(passwordHint);

        btnCreate.setBounds(20, 300, 150, 32);
        btnEdit.setBounds(180, 300, 150, 32);
        btnSave.setBounds(340, 300, 150, 32);
        btnStatus.setBounds(500, 300, 165, 32);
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
        scroll.setBounds(20, 350, 845, 245);
        panel.add(scroll);

        btnSave.setVisible(false);
        btnStatus.setEnabled(false);
        btnCreate.addActionListener(event -> create());
        btnEdit.addActionListener(event -> edit());
        btnSave.addActionListener(event -> update());
        btnStatus.addActionListener(event -> toggleStatus());
        tabel.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateStatusButton();
            }
        });
        loadUsers();
        setVisible(true);
    }

    private void tambahInput(JPanel panel, String text, int y, java.awt.Component input) {
        JLabel label = new JLabel(text);
        label.setBounds(20, y, 140, 28);
        panel.add(label);
        input.setBounds(170, y, 520, 28);
        panel.add(input);
    }

    private void loadUsers() {
        model.setRowCount(0);
        try {
            for (BengkelApp.User user : BengkelApp.getUsers()) {
                model.addRow(new Object[] { user.id, user.username, user.name, user.phone, user.address,
                        user.role, user.active ? "Aktif" : "Nonaktif" });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat akun", ex);
        }
    }

    private boolean validateForm(boolean creating) {
        String username = txtUsername.getText().trim();
        String name = txtNama.getText().trim();
        String phone = txtTelepon.getText().trim();
        String address = txtAlamat.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (!username.matches("[A-Za-z][A-Za-z0-9_.-]{2,49}")) {
            JOptionPane.showMessageDialog(this,
                    "Username harus diawali huruf dan berisi 3-50 huruf, angka, titik, '_' atau '-'.",
                    "Validasi username", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocusInWindow();
            return false;
        }
        if (!name.matches("[A-Za-z][A-Za-z .'-]{2,99}")) {
            JOptionPane.showMessageDialog(this, "Nama harus 3-100 karakter huruf.");
            return false;
        }
        if (!phone.matches("(08|62)[0-9]{8,13}")) {
            JOptionPane.showMessageDialog(this, "No. telepon harus diawali 08/62 dan terdiri dari 10-15 digit.");
            return false;
        }
        if (address.length() > 500) {
            JOptionPane.showMessageDialog(this, "Alamat maksimal 500 karakter.");
            return false;
        }
        if ((creating || !password.isEmpty()) && password.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password minimal 8 karakter.");
            return false;
        }
        try {
            if (!BengkelApp.isUsernameAvailable(username, creating ? -1 : selectedUserId)) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan. Silakan pilih username lain.",
                        "Username tidak tersedia", JOptionPane.WARNING_MESSAGE);
                txtUsername.requestFocusInWindow();
                txtUsername.selectAll();
                return false;
            }
        } catch (SQLException ex) {
            showError("Gagal memeriksa username", ex);
            txtUsername.requestFocusInWindow();
            return false;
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
            showError("Gagal membuat akun", ex);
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
        txtTelepon.setText(model.getValueAt(row, 3).toString().replaceAll("[^0-9]", ""));
        txtAlamat.setText(model.getValueAt(row, 4) == null ? "" : model.getValueAt(row, 4).toString());
        cmbRole.setSelectedItem(model.getValueAt(row, 5).toString());
        txtPassword.setText("");
        txtUsername.setEditable(true);
        cmbRole.setEnabled(selectedUserId != currentUser.id);
        btnCreate.setEnabled(false);
        btnEdit.setEnabled(false);
        btnSave.setVisible(true);
    }

    private void update() {
        if (selectedUserId < 0 || !validateForm(false)) {
            return;
        }
        try {
            BengkelApp.updateUser(selectedUserId, txtUsername.getText(), txtNama.getText(), txtTelepon.getText(),
                    txtAlamat.getText(), cmbRole.getSelectedItem().toString(),
                    new String(txtPassword.getPassword()));
            loadUsers();
            resetForm();
        } catch (SQLException ex) {
            showError("Gagal memperbarui akun", ex);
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
            showError("Gagal mengubah status akun", ex);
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
    }

    private void showError(String title, SQLException error) {
        boolean duplicate = "23505".equals(error.getSQLState());
        JOptionPane.showMessageDialog(this, error.getMessage(),
                duplicate ? "Username tidak tersedia" : title,
                duplicate ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
        if (duplicate) {
            txtUsername.requestFocusInWindow();
            txtUsername.selectAll();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}
