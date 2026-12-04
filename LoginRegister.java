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

public class LoginRegister {

    private static String cekUsername(String value) {
        return value.trim().matches("[A-Za-z]{3,50}") ? "" : "Username harus 3-50 huruf, tanpa spasi";
    }

    private static String cekNama(String value) {
        return value.trim().matches("[A-Za-z ]{3,100}") ? "" : "Nama harus 3-100 huruf";
    }

    private static String cekPassword(String value) {
        return value.length() >= 8 ? "" : "Password minimal 8 karakter";
    }

    private static String cekTelp(String value) {
        String angka = value.replaceAll("[\\s\\-().+]", "");
        return angka.matches("(08|62)\\d{8,13}") ? "" : "Awali 08/62, panjang 10-15 digit";
    }

    private static String cekAlamat(String value) {
        return value.length() <= 500 ? "" : "Alamat maksimal 500 karakter";
    }

    private static boolean adaError(JFrame frame, String... messages) {
        for (String message : messages) {
            if (!message.isEmpty()) {
                JOptionPane.showMessageDialog(frame, message);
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
        tambahInput(registerPanel, "Username", 30, txtUser);
        tambahInput(registerPanel, "Nama Lengkap", 85, txtNama);
        tambahInput(registerPanel, "Password", 140, txtPass);
        tambahInput(registerPanel, "Ulangi Password", 195, txtPass2);
        tambahInput(registerPanel, "No. WhatsApp", 250, txtTelp);
        tambahInput(registerPanel, "Alamat (opsional)", 305, txtAlamat);
        JButton daftar = tambahTombol(registerPanel, "Register", 260, 370);

        tabs.addTab("Login", loginPanel);
        tabs.addTab("Register", registerPanel);
        frame.add(tabs);

        login.addActionListener(event -> {
            try {
                BengkelApp.User user = BengkelApp.authenticate(
                        txtLoginUser.getText(), new String(txtLoginPass.getPassword()));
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
                return;
            }
            try {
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
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Gagal membuat akun",
                        JOptionPane.ERROR_MESSAGE);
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
