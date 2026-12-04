import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class LoginRegister {

    static class User {
        String username, namaLengkap, password, noTelepon, alamat, role;

        User(String username, String namaLengkap, String password, String noTelepon, String alamat, String role) {
            this.username = username.toLowerCase();
            this.namaLengkap = namaLengkap;
            this.password = password;
            this.noTelepon = noTelepon;
            this.alamat = alamat;
            this.role = role;
        }
    }

    private static final List<User> daftarUser = new ArrayList<>();
    private static int selectedRow = -1;

    static {
        daftarUser.add(new User("admin", "Administrator Bengkel", "admin123", "081234567890", "Bengkel Sumber Lancar", "ADMIN"));
        daftarUser.add(new User("budi", "Budi Santoso", "budi12345", "081298765432", "Jl. Merdeka No. 10, Malang", "CUSTOMER"));
    }

    private static User cariUser(String username) {
        for (User u : daftarUser) {
            if (u.username.equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    private static String aturUsername(String s) {
        if (s.isEmpty()) return "";
        if (!s.matches("[A-Za-z]+")) return "Hanya huruf (tanpa angka, simbol, spasi)";
        if (s.length() < 3) return "Minimal 3 karakter";
        return "";
    }

    private static String aturNama(String s) {
        if (s.isEmpty()) return "";
        if (!s.matches("[A-Za-z ]+")) return "Hanya huruf (tanpa angka dan simbol)";
        if (s.trim().length() < 3) return "Minimal 3 karakter";
        return "";
    }

    private static String aturPass(String s) {
        return s.isEmpty() || s.length() >= 8 ? "" : "Minimal 8 karakter";
    }

    private static String aturTelp(String s) {
        String c = s.replaceAll("[\\s\\-().+]", "");
        if (c.isEmpty()) return "";
        if (!c.matches("\\d+")) return "Hanya angka";
        String awal = c.substring(0, Math.min(2, c.length()));
        if (!"08".startsWith(awal) && !"62".startsWith(awal)) return "Harus diawali 08 atau 62";
        if (c.length() < 10) return "Minimal 10 digit";
        if (c.length() > 15) return "Maksimal 15 digit";
        return "";
    }

    private static String aturAlamat(String s) {
        return s.length() > 500 ? "Maksimal 500 karakter" : "";
    }

    private static String validasi(String username, String nama, String pass, String pass2,
                                   String noTelp, String alamat, boolean passWajib) {
        if (!username.matches("^[A-Za-z]{3,50}$")) {
            return "Username hanya boleh huruf (tanpa simbol, angka, atau spasi), minimal 3 karakter!";
        }
        if (!nama.matches("^[A-Za-z ]{3,100}$") || nama.trim().length() < 3) {
            return "Nama lengkap hanya boleh huruf (tanpa simbol atau angka), minimal 3 karakter!";
        }
        if (passWajib || !pass.isEmpty()) {
            if (pass.length() < 8) {
                return "Password minimal 8 karakter!";
            }
            if (!pass.equals(pass2)) {
                return "Konfirmasi password tidak cocok!";
            }
        }
        if (!noTelp.replaceAll("[\\s\\-().+]", "").matches("^(08|62)\\d{8,13}$")) {
            return "Masukkan nomor WhatsApp yang valid, contoh: 081234567890!";
        }
        if (alamat.length() > 500) {
            return "Alamat maksimal 500 karakter!";
        }
        return null;
    }

    private static void tambah(JPanel p, String teks, int y, JComponent input, Function<String, String> aturan) {
        JLabel label = new JLabel(teks);
        label.setBounds(100, y, 150, 25);
        p.add(label);
        input.setBounds(260, y, 320, 25);
        p.add(input);

        JLabel pesan = new JLabel("");
        pesan.setBounds(260, y + 26, 320, 15);
        p.add(pesan);

        if (aturan != null && input instanceof JTextField) {
            JTextField field = (JTextField) input;
            Runnable cek = () -> {
                String isi = field instanceof JPasswordField
                    ? new String(((JPasswordField) field).getPassword()) : field.getText();
                pesan.setText(aturan.apply(isi));
            };
            field.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) { cek.run(); }
                @Override
                public void removeUpdate(DocumentEvent e) { cek.run(); }
                @Override
                public void changedUpdate(DocumentEvent e) { cek.run(); }
            });
        }
    }

    private static void tampilkanDashboard(User login) {
        JFrame frame = new JFrame("Data Akun - " + login.namaLengkap);
        frame.setSize(700, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(null);
        frame.add(p);

        JTextField txtUser = new JTextField();
        JTextField txtNama = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JTextField txtTelp = new JTextField();
        JTextField txtAlamat = new JTextField();
        JComboBox<String> cmbRole = new JComboBox<>(new String[] {"CUSTOMER", "ADMIN"});
        tambah(p, "Username", 20, txtUser, LoginRegister::aturUsername);
        tambah(p, "Nama Lengkap", 60, txtNama, LoginRegister::aturNama);
        tambah(p, "Password", 100, txtPass, LoginRegister::aturPass);
        tambah(p, "No. WhatsApp", 140, txtTelp, LoginRegister::aturTelp);
        tambah(p, "Alamat", 180, txtAlamat, LoginRegister::aturAlamat);
        tambah(p, "Role", 220, cmbRole, null);

        JButton btnCreate = new JButton("Create");
        btnCreate.setBounds(30, 270, 110, 30);
        p.add(btnCreate);
        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(150, 270, 110, 30);
        p.add(btnUpdate);
        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(270, 270, 110, 30);
        p.add(btnDelete);
        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(390, 270, 110, 30);
        p.add(btnReset);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        String[] kolom = {"Username", "Nama Lengkap", "No. WhatsApp", "Alamat", "Role"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBounds(30, 320, 620, 170);
        p.add(scrollPane);

        JButton btnEdit = new JButton("Edit");
        btnEdit.setBounds(30, 510, 110, 30);
        p.add(btnEdit);
        JButton btnView = new JButton("View");
        btnView.setBounds(150, 510, 110, 30);
        p.add(btnView);
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(540, 510, 110, 30);
        p.add(btnLogout);

        Runnable muatTabel = () -> {
            model.setRowCount(0);
            for (User u : daftarUser) {
                model.addRow(new Object[] {u.username, u.namaLengkap, u.noTelepon, u.alamat, u.role});
            }
        };

        Runnable resetForm = () -> {
            txtUser.setText("");
            txtNama.setText("");
            txtPass.setText("");
            txtTelp.setText("");
            txtAlamat.setText("");
            cmbRole.setSelectedIndex(0);
            txtUser.setEditable(true);
            selectedRow = -1;
            tabel.clearSelection();
            btnCreate.setEnabled(true);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        };

        muatTabel.run();

        btnCreate.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();

            String error = validasi(username, txtNama.getText().trim(), pass, pass,
                txtTelp.getText().trim(), alamat, true);
            if (error == null && cariUser(username) != null) {
                error = "Username sudah dipakai!";
            }
            if (error != null) {
                JOptionPane.showMessageDialog(frame, error);
                return;
            }
            daftarUser.add(new User(username, txtNama.getText().trim(), pass, txtTelp.getText().trim(),
                alamat.isEmpty() ? "-" : alamat, cmbRole.getSelectedItem().toString()));
            muatTabel.run();
            resetForm.run();
        });

        btnEdit.addActionListener(e -> {
            selectedRow = tabel.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris di tabel terlebih dahulu!");
                return;
            }
            txtUser.setText(model.getValueAt(selectedRow, 0).toString());
            txtNama.setText(model.getValueAt(selectedRow, 1).toString());
            txtTelp.setText(model.getValueAt(selectedRow, 2).toString());
            txtAlamat.setText(model.getValueAt(selectedRow, 3).toString());
            cmbRole.setSelectedItem(model.getValueAt(selectedRow, 4).toString());
            txtPass.setText("");
            txtUser.setEditable(false);
            btnCreate.setEnabled(false);
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);
        });

        btnView.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris di tabel terlebih dahulu!");
                return;
            }
            JOptionPane.showMessageDialog(frame,
                "Username : " + model.getValueAt(row, 0) + "\n" +
                "Nama     : " + model.getValueAt(row, 1) + "\n" +
                "WhatsApp : " + model.getValueAt(row, 2) + "\n" +
                "Alamat   : " + model.getValueAt(row, 3) + "\n" +
                "Role     : " + model.getValueAt(row, 4),
                "Detail Data", JOptionPane.INFORMATION_MESSAGE);
        });

        btnUpdate.addActionListener(e -> {
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();

            String error = validasi(txtUser.getText().trim(), txtNama.getText().trim(), pass, pass,
                txtTelp.getText().trim(), alamat, false);
            if (error != null) {
                JOptionPane.showMessageDialog(frame, error);
                return;
            }
            User u = cariUser(txtUser.getText().trim());
            u.namaLengkap = txtNama.getText().trim();
            u.noTelepon = txtTelp.getText().trim();
            u.alamat = alamat.isEmpty() ? "-" : alamat;
            u.role = cmbRole.getSelectedItem().toString();
            if (!pass.isEmpty()) {
                u.password = pass;
            }
            muatTabel.run();
            resetForm.run();
        });

        btnDelete.addActionListener(e -> {
            User u = cariUser(model.getValueAt(selectedRow, 0).toString());
            if (u == login) {
                JOptionPane.showMessageDialog(frame, "Akun yang sedang login tidak bisa dihapus!");
                return;
            }
            if (JOptionPane.showConfirmDialog(frame, "Hapus akun '" + u.username + "'?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            daftarUser.remove(u);
            muatTabel.run();
            resetForm.run();
        });

        btnReset.addActionListener(e -> resetForm.run());

        btnLogout.addActionListener(e -> {
            frame.dispose();
            tampilkan();
        });

        frame.setVisible(true);
    }

    private static void tampilkanProfil(User login) {
        JFrame frame = new JFrame("Profil Saya");
        frame.setSize(700, 520);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(null);
        frame.add(p);

        JTextField txtUser = new JTextField(login.username);
        txtUser.setEditable(false);
        JTextField txtNama = new JTextField(login.namaLengkap);
        JTextField txtTelp = new JTextField(login.noTelepon);
        JTextField txtAlamat = new JTextField(login.alamat);
        JPasswordField txtPass = new JPasswordField();
        tambah(p, "Username", 40, txtUser, null);
        tambah(p, "Nama Lengkap", 85, txtNama, LoginRegister::aturNama);
        tambah(p, "No. WhatsApp", 130, txtTelp, LoginRegister::aturTelp);
        tambah(p, "Alamat", 175, txtAlamat, LoginRegister::aturAlamat);
        tambah(p, "Password Baru", 220, txtPass, LoginRegister::aturPass);

        JLabel info = new JLabel("(Password baru dikosongkan jika tidak diubah)");
        info.setBounds(260, 262, 320, 25);
        p.add(info);

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(260, 305, 150, 35);
        p.add(btnSimpan);
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(430, 305, 150, 35);
        p.add(btnLogout);

        btnSimpan.addActionListener(e -> {
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();

            String error = validasi(login.username, txtNama.getText().trim(), pass, pass,
                txtTelp.getText().trim(), alamat, false);
            if (error != null) {
                JOptionPane.showMessageDialog(frame, error);
                return;
            }
            login.namaLengkap = txtNama.getText().trim();
            login.noTelepon = txtTelp.getText().trim();
            login.alamat = alamat.isEmpty() ? "-" : alamat;
            if (!pass.isEmpty()) {
                login.password = pass;
            }
            txtPass.setText("");
            JOptionPane.showMessageDialog(frame, "Profil berhasil diperbarui!");
        });

        btnLogout.addActionListener(e -> {
            frame.dispose();
            tampilkan();
        });

        frame.setVisible(true);
    }

    public static void tampilkan() {
        JFrame frame = new JFrame();
        frame.setSize(700, 520);
        frame.setTitle("Login & Register");
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel panelLogin = new JPanel(null);
        JTextField txtLoginUser = new JTextField();
        JPasswordField txtLoginPass = new JPasswordField();
        tambah(panelLogin, "Username", 60, txtLoginUser, LoginRegister::aturUsername);
        tambah(panelLogin, "Password", 110, txtLoginPass, LoginRegister::aturPass);
        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(260, 170, 150, 35);
        panelLogin.add(btnLogin);

        JPanel panelRegister = new JPanel(null);
        JTextField txtRegUser = new JTextField();
        JTextField txtRegNama = new JTextField();
        JPasswordField txtRegPass = new JPasswordField();
        JPasswordField txtRegPass2 = new JPasswordField();
        JTextField txtRegTelp = new JTextField();
        JTextField txtRegAlamat = new JTextField();
        tambah(panelRegister, "Username", 30, txtRegUser, LoginRegister::aturUsername);
        tambah(panelRegister, "Nama Lengkap", 85, txtRegNama, LoginRegister::aturNama);
        tambah(panelRegister, "Password", 140, txtRegPass, LoginRegister::aturPass);
        tambah(panelRegister, "Ulangi Password", 195, txtRegPass2,
            s -> s.isEmpty() || s.equals(new String(txtRegPass.getPassword())) ? "" : "Password tidak sama");
        tambah(panelRegister, "No. WhatsApp", 250, txtRegTelp, LoginRegister::aturTelp);
        tambah(panelRegister, "Alamat (opsional)", 305, txtRegAlamat, LoginRegister::aturAlamat);
        JButton btnRegister = new JButton("Register");
        btnRegister.setBounds(260, 370, 150, 35);
        panelRegister.add(btnRegister);

        tabbedPane.addTab("Login", panelLogin);
        tabbedPane.addTab("Register", panelRegister);
        frame.add(tabbedPane);

        btnLogin.addActionListener(e -> {
            String username = txtLoginUser.getText().trim();
            String password = new String(txtLoginPass.getPassword());

            User ditemukan = cariUser(username);
            if (ditemukan == null || !ditemukan.password.equals(password)) {
                JOptionPane.showMessageDialog(frame, "Username atau password salah!");
                txtLoginPass.setText("");
                return;
            }
            frame.dispose();
            if (ditemukan.role.equals("ADMIN")) {
                tampilkanDashboard(ditemukan);
            } else {
                tampilkanProfil(ditemukan);
            }
        });

        btnRegister.addActionListener(e -> {
            String username = txtRegUser.getText().trim();
            String pass = new String(txtRegPass.getPassword());
            String alamat = txtRegAlamat.getText().trim();

            String error = validasi(username, txtRegNama.getText().trim(), pass,
                new String(txtRegPass2.getPassword()), txtRegTelp.getText().trim(), alamat, true);
            if (error == null && cariUser(username) != null) {
                error = "Username sudah dipakai!";
            }
            if (error != null) {
                JOptionPane.showMessageDialog(frame, error);
                return;
            }
            daftarUser.add(new User(username, txtRegNama.getText().trim(), pass,
                txtRegTelp.getText().trim(), alamat.isEmpty() ? "-" : alamat, "CUSTOMER"));
            JOptionPane.showMessageDialog(frame, "Akun berhasil dibuat. Silakan masuk!");

            txtRegUser.setText("");
            txtRegNama.setText("");
            txtRegPass.setText("");
            txtRegPass2.setText("");
            txtRegTelp.setText("");
            txtRegAlamat.setText("");
            txtLoginUser.setText(username.toLowerCase());
            tabbedPane.setSelectedIndex(0);
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        tampilkan();
    }
}