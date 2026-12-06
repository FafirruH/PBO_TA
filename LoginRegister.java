import java.awt.Color;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class LoginRegister {

    private static final Color WARNA_PETUNJUK = new Color(110, 110, 110);
    private static final Color WARNA_ERROR = new Color(200, 30, 30);
    private static final Color WARNA_VALID = new Color(25, 135, 84);

    private static String cekUsername(String value) {
        return value.trim().matches("[A-Za-z][A-Za-z0-9_.-]{2,49}")
                ? "" : "Username harus diawali huruf dan berisi 3-50 huruf, angka, titik, '_' atau '-'";
    }

    private static String cekNama(String value) {
        return value.trim().matches("[A-Za-z][A-Za-z .'-]{2,99}")
                ? "" : "Nama harus 3-100 karakter huruf";
    }

    private static String cekPassword(String value) {
        return value.length() >= 8 ? "" : "Password minimal 8 karakter";
    }

    private static String cekTelp(String value) {
        return value.trim().matches("(08|62)[0-9]{8,13}")
                ? "" : "Awali 08/62, panjang 10-15 digit";
    }

    private static String cekAlamat(String value) {
        return value.length() <= 500 ? "" : "Alamat maksimal 500 karakter";
    }

    private static boolean adaError(JFrame frame, String... messages) {
        for (String message : messages) {
            if (!message.isEmpty()) {
                JOptionPane.showMessageDialog(frame, message, "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                return true;
            }
        }
        return false;
    }

    private static void tambahInput(JPanel panel, String labelText, int y, JTextField input) {
        JLabel label = new JLabel(labelText);
        label.setBounds(100, y, 150, 25);
        panel.add(label);
        input.setBounds(260, y, 320, 25);
        panel.add(input);
    }

    private static JLabel tambahCatatan(JPanel panel, int y) {
        JLabel note = new JLabel();
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setBounds(260, y + 26, 380, 16);
        panel.add(note);
        return note;
    }

    private static void pasangLiveCheck(JTextField field, Runnable aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                aksi.run();
            }
        });
    }

    private static void aturCatatan(JLabel note, boolean kosong, boolean valid,
            String petunjuk, String salah, String benar) {
        note.setText(kosong ? petunjuk : valid ? benar : "* " + salah);
        note.setForeground(kosong ? WARNA_PETUNJUK : valid ? WARNA_VALID : WARNA_ERROR);
    }

    private static JButton tambahTombol(JPanel panel, String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 110, 30);
        panel.add(button);
        return button;
    }

    private static JFrame buatFrame(String title, int height) {
        JFrame frame = new JFrame(title);
        frame.setSize(700, height);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        return frame;
    }

    private static void tampilkanProfil(BengkelApp.User user) {
        JFrame frame = buatFrame("Profil Saya", 450);
        JPanel panel = new JPanel(null);
        frame.add(panel);

        JTextField txtUsername = new JTextField(user.username);
        txtUsername.setEditable(false);
        JTextField txtNama = new JTextField(user.name);
        JTextField txtTelp = new JTextField(user.phone);
        JTextField txtAlamat = new JTextField(user.address == null ? "" : user.address);
        JPasswordField txtPassword = new JPasswordField();
        InputFilters.personName(txtNama, 100);
        InputFilters.digits(txtTelp, 15);
        InputFilters.address(txtAlamat, 500);
        tambahInput(panel, "Username", 40, txtUsername);
        tambahInput(panel, "Nama Lengkap", 85, txtNama);
        tambahInput(panel, "No. WhatsApp", 130, txtTelp);
        tambahInput(panel, "Alamat", 175, txtAlamat);
        tambahInput(panel, "Password Baru", 220, txtPassword);

        JLabel info = new JLabel("(Kosongkan jika password tidak ingin diubah)");
        info.setBounds(260, 247, 350, 25);
        panel.add(info);
        JButton simpan = tambahTombol(panel, "Simpan", 260, 285);
        JButton logout = tambahTombol(panel, "Logout", 390, 285);

        simpan.addActionListener(event -> {
            String password = new String(txtPassword.getPassword());
            String address = txtAlamat.getText().trim();
            if (adaError(frame, cekNama(txtNama.getText()),
                    password.isEmpty() ? "" : cekPassword(password),
                    cekTelp(txtTelp.getText()), cekAlamat(address))) {
                return;
            }
            try {
                BengkelApp.updateProfile(user, txtNama.getText(), txtTelp.getText(), address, password);
                txtPassword.setText("");
                JOptionPane.showMessageDialog(frame, "Profil berhasil diperbarui.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Gagal menyimpan profil",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        logout.addActionListener(event -> {
            frame.dispose();
            tampilkan();
        });
        frame.setVisible(true);
    }

    public static void tampilkan() {
        JFrame frame = buatFrame("Login & Register", 520);
        JTabbedPane tabs = new JTabbedPane();

        JPanel loginPanel = new JPanel(null);
        JTextField txtLoginUser = new JTextField();
        JPasswordField txtLoginPass = new JPasswordField();
        InputFilters.username(txtLoginUser);
        tambahInput(loginPanel, "Username", 60, txtLoginUser);
        tambahInput(loginPanel, "Password", 110, txtLoginPass);
        JButton login = tambahTombol(loginPanel, "Login", 260, 170);

        JPanel registerPanel = new JPanel(null);
        JTextField txtUser = new JTextField();
        JTextField txtNama = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JPasswordField txtPass2 = new JPasswordField();
        JTextField txtTelp = new JTextField();
        JTextField txtAlamat = new JTextField();
        InputFilters.username(txtUser);
        InputFilters.personName(txtNama, 100);
        InputFilters.digits(txtTelp, 15);
        InputFilters.address(txtAlamat, 500);
        tambahInput(registerPanel, "Username", 30, txtUser);
        tambahInput(registerPanel, "Nama Lengkap", 85, txtNama);
        tambahInput(registerPanel, "Password", 140, txtPass);
        tambahInput(registerPanel, "Ulangi Password", 195, txtPass2);
        tambahInput(registerPanel, "No. WhatsApp", 250, txtTelp);
        tambahInput(registerPanel, "Alamat (opsional)", 305, txtAlamat);
        JLabel noteUsername = tambahCatatan(registerPanel, 30);
        JLabel noteNama = tambahCatatan(registerPanel, 85);
        JLabel notePassword = tambahCatatan(registerPanel, 140);
        JLabel notePassword2 = tambahCatatan(registerPanel, 195);
        JLabel noteTelp = tambahCatatan(registerPanel, 250);
        JLabel noteAlamat = tambahCatatan(registerPanel, 305);
        JButton daftar = tambahTombol(registerPanel, "Register", 260, 370);

        Runnable updateRegisterFeedback = () -> {
            String username = txtUser.getText().trim();
            String name = txtNama.getText().trim();
            String password = new String(txtPass.getPassword());
            String password2 = new String(txtPass2.getPassword());
            String phone = txtTelp.getText().trim();
            String address = txtAlamat.getText().trim();

            aturCatatan(noteUsername, username.isEmpty(), cekUsername(username).isEmpty(),
                    "3-50 karakter, diawali huruf", "Username harus diawali huruf; gunakan huruf, angka, titik, '_' atau '-'",
                    "✓ Username valid");
            aturCatatan(noteNama, name.isEmpty(), cekNama(name).isEmpty(),
                    "3-100 huruf", "Nama harus 3-100 huruf", "✓ Nama valid");
            aturCatatan(notePassword, password.isEmpty(), cekPassword(password).isEmpty(),
                    "Minimal 8 karakter", "Password minimal 8 karakter", "✓ Password valid");
            boolean passwordMatch = !password2.isEmpty() && password.equals(password2);
            aturCatatan(notePassword2, password2.isEmpty(), passwordMatch,
                    "Ulangi password", "Password tidak sama", "✓ Password sama");
            aturCatatan(noteTelp, phone.isEmpty(), cekTelp(phone).isEmpty(),
                    "Awali 08/62, panjang 10-15 digit", "Nomor harus diawali 08/62 dan terdiri dari 10-15 digit",
                    "✓ Nomor valid");
            aturCatatan(noteAlamat, address.isEmpty(), cekAlamat(address).isEmpty(),
                    "Opsional, maksimal 500 karakter", "Alamat maksimal 500 karakter", "✓ Alamat valid");
        };
        for (JTextField field : new JTextField[] { txtUser, txtNama, txtPass, txtPass2, txtTelp, txtAlamat }) {
            pasangLiveCheck(field, updateRegisterFeedback);
        }
        updateRegisterFeedback.run();

        tabs.addTab("Login", loginPanel);
        tabs.addTab("Register", registerPanel);
        frame.add(tabs);

        login.addActionListener(event -> {
            String username = txtLoginUser.getText().trim();
            String password = new String(txtLoginPass.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Username dan password wajib diisi.");
                return;
            }
            try {
                BengkelApp.User user = BengkelApp.authenticate(
                        username, password);
                if (user == null) {
                    JOptionPane.showMessageDialog(frame, "Username atau password salah, atau akun tidak aktif.");
                    txtLoginPass.setText("");
                    return;
                }
                frame.dispose();
                if ("CUSTOMER".equals(user.role)) {
                    tampilkanProfil(user);
                } else {
                    BengkelApp.tampilkanMenu(user);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Login gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        daftar.addActionListener(event -> {
            String username = txtUser.getText().trim().toLowerCase();
            String password = new String(txtPass.getPassword());
            String address = txtAlamat.getText().trim();
            String passwordMatch = password.equals(new String(txtPass2.getPassword()))
                    ? "" : "Password tidak sama";
            if (adaError(frame, cekUsername(username), cekNama(txtNama.getText()), cekPassword(password),
                    passwordMatch, cekTelp(txtTelp.getText()), cekAlamat(address))) {
                if (!cekUsername(username).isEmpty()) {
                    txtUser.requestFocusInWindow();
                }
                return;
            }
            try {
                if (!BengkelApp.isUsernameAvailable(username, -1)) {
                    JOptionPane.showMessageDialog(frame, "Username sudah digunakan. Silakan pilih username lain.",
                            "Username tidak tersedia", JOptionPane.WARNING_MESSAGE);
                    txtUser.requestFocusInWindow();
                    txtUser.selectAll();
                    return;
                }
                BengkelApp.createUser(username, txtNama.getText(), password, txtTelp.getText(),
                        address, "CUSTOMER");
                JOptionPane.showMessageDialog(frame, "Akun berhasil dibuat. Silakan login.");
                txtLoginUser.setText(username);
                txtUser.setText("");
                txtNama.setText("");
                txtPass.setText("");
                txtPass2.setText("");
                txtTelp.setText("");
                txtAlamat.setText("");
                tabs.setSelectedIndex(0);
            } catch (SQLException ex) {
                boolean duplicate = "23505".equals(ex.getSQLState());
                JOptionPane.showMessageDialog(frame, ex.getMessage(),
                        duplicate ? "Username tidak tersedia" : "Gagal membuat akun",
                        duplicate ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
                if (duplicate) {
                    txtUser.requestFocusInWindow();
                    txtUser.selectAll();
                }
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try (java.sql.Connection connection = BengkelApp.getConnection()) {
                if (!connection.isValid(3)) {
                    throw new SQLException("Koneksi PostgreSQL tidak valid.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Koneksi Database Gagal",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            tampilkan();
        });
    }
}
