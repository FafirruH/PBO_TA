import java.util.ArrayList;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class LoginRegister {

    // Ini cetakan buat akun. Tiap akun punya data-data ini
    static class User {
        String username, nama, password, telp, alamat, role;

        User(String username, String nama, String password, String telp, String alamat, String role) {
            this.username = username.toLowerCase(); // biar huruf besar/kecil dianggap sama
            this.nama = nama;
            this.password = password;
            this.telp = telp;
            this.alamat = alamat;
            this.role = role;
        }
    }

    // Tempat nyimpen semua akun. Belum pakai database, jadi hilang kalau program ditutup
    static ArrayList<User> daftarUser = new ArrayList<>();

    // Akun bawaan, biar bisa langsung dicoba login
    static {
        daftarUser.add(new User("admin", "Administrator Bengkel", "admin123", "081234567890", "Bengkel Sumber Lancar", "ADMIN"));
        daftarUser.add(new User("budi", "Budi Santoso", "budi12345", "081298765432", "Jl. Merdeka No. 10, Malang", "CUSTOMER"));
    }

    // Nyari akun berdasarkan username. Kalau nggak ketemu hasilnya null (kosong)
    static User cariUser(String username) {
        for (User u : daftarUser) {
            if (u.username.equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    // ===== ATURAN CEK INPUT =====
    // Kalau salah, balikin pesan error. Kalau aman, balikin teks kosong ""
    // matches(...) itu buat ngecek pola. [A-Za-z] = huruf, \\d = angka, {3,50} = panjangnya 3 sampai 50

    static String cekUsername(String s) {
        return s.trim().matches("[A-Za-z]{3,50}") ? "" : "Username harus 3-50 huruf, tanpa spasi";
    }

    static String cekNama(String s) {
        return s.trim().matches("[A-Za-z ]{3,100}") ? "" : "Nama harus 3-100 huruf";
    }

    static String cekPassword(String s) {
        return s.length() >= 8 ? "" : "Password minimal 8 karakter";
    }

    static String cekTelp(String s) {
        // Buang dulu spasi, strip, titik, kurung, dan tanda plus
        String angka = s.replaceAll("[\\s\\-().+]", "");
        return angka.matches("(08|62)\\d{8,13}") ? "" : "Awali 08/62, panjang 10-15 digit";
    }

    static String cekAlamat(String s) {
        return s.length() <= 500 ? "" : "Alamat maksimal 500 karakter";
    }

    // Kalau ada pesan error, tampilkan popup lalu balikin true
    static boolean adaError(JFrame frame, String... daftarPesan) {
        for (String pesan : daftarPesan) {
            if (!pesan.isEmpty()) {
                JOptionPane.showMessageDialog(frame, pesan);
                return true;
            }
        }
        return false;
    }

    // ===== BANTUAN BUAT TAMPILAN =====

    // Bikin tulisan di kiri dan kotak isian di kanan. y = posisi dari atas
    static void tambahInput(JPanel panel, String teks, int y, JComponent input) {
        JLabel label = new JLabel(teks);
        label.setBounds(100, y, 150, 25); // (x, y, lebar, tinggi)
        panel.add(label);
        input.setBounds(260, y, 320, 25);
        panel.add(input);
    }

    // Sama kayak di atas, tapi ditambah catatan error yang muncul langsung pas ngetik
    static void tambahInput(JPanel panel, String teks, int y, JTextField input, Function<String, String> aturan) {
        tambahInput(panel, teks, y, input);

        JLabel catatan = new JLabel();
        catatan.setBounds(260, y + 26, 320, 15);
        panel.add(catatan);

        // "Pengintai": tiap isi kotak berubah, langsung dicek pakai aturannya
        input.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { // pas ngetik
                catatan.setText(aturan.apply(input.getText()));
            }

            public void removeUpdate(DocumentEvent e) { // pas hapus
                // Kalau kotaknya kosong, catatannya ikut dikosongin
                catatan.setText(input.getText().isEmpty() ? "" : aturan.apply(input.getText()));
            }

            public void changedUpdate(DocumentEvent e) { // wajib ditulis, tapi nggak dipakai
            }
        });
    }

    // Bikin tombol sekaligus naruh di panel
    static JButton tambahTombol(JPanel panel, String teks, int x, int y) {
        JButton tombol = new JButton(teks);
        tombol.setBounds(x, y, 110, 30);
        panel.add(tombol);
        return tombol;
    }

    // Bikin jendela baru
    static JFrame buatFrame(String judul, int tinggi) {
        JFrame frame = new JFrame(judul);
        frame.setSize(700, tinggi);
        frame.setLocationRelativeTo(null); // muncul di tengah layar
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        return frame;
    }

    // ===== HALAMAN ADMIN: bisa tambah, lihat, ubah, hapus akun =====
    static void tampilkanDashboard(User login) {
        JFrame frame = buatFrame("Data Akun - " + login.nama, 600);
        JPanel p = new JPanel(null); // null = posisi komponen kita atur sendiri
        frame.add(p);

        JTextField txtUser = new JTextField();
        JTextField txtNama = new JTextField();
        JPasswordField txtPass = new JPasswordField(); // ketikannya disamarkan
        JTextField txtTelp = new JTextField();
        JTextField txtAlamat = new JTextField();
        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "CUSTOMER", "ADMIN" });

        tambahInput(p, "Username", 20, txtUser, LoginRegister::cekUsername);
        tambahInput(p, "Nama Lengkap", 60, txtNama, LoginRegister::cekNama);
        tambahInput(p, "Password", 100, txtPass, LoginRegister::cekPassword);
        tambahInput(p, "No. WhatsApp", 140, txtTelp, LoginRegister::cekTelp);
        tambahInput(p, "Alamat", 180, txtAlamat, LoginRegister::cekAlamat);
        tambahInput(p, "Role", 220, cmbRole);

        JButton btnCreate = tambahTombol(p, "Create", 30, 270);
        JButton btnUpdate = tambahTombol(p, "Update", 150, 270);
        JButton btnDelete = tambahTombol(p, "Delete", 270, 270);
        JButton btnReset = tambahTombol(p, "Reset", 390, 270);
        JButton btnEdit = tambahTombol(p, "Edit", 30, 510);
        JButton btnView = tambahTombol(p, "View", 150, 510);
        JButton btnLogout = tambahTombol(p, "Logout", 540, 510);

        // Update dan Delete baru bisa dipencet setelah pencet Edit
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        // model = isi datanya, tabel = tampilannya
        String[] kolom = { "Username", "Nama Lengkap", "No. WhatsApp", "Alamat", "Role" };
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int baris, int kol) {
                return false; // tabel nggak bisa diketik langsung
            }
        };
        JTable tabel = new JTable(model);
        JScrollPane scroll = new JScrollPane(tabel); // biar bisa di-scroll
        scroll.setBounds(30, 320, 620, 170);
        p.add(scroll);

        // Runnable = kumpulan perintah yang disimpan, dijalankan pakai .run()
        // Yang ini buat ngisi ulang tabel
        Runnable muatTabel = () -> {
            model.setRowCount(0); // kosongin dulu
            for (User u : daftarUser) {
                model.addRow(new Object[] { u.username, u.nama, u.telp, u.alamat, u.role });
            }
        };

        // Balikin form dan tombol ke kondisi awal
        Runnable resetForm = () -> {
            txtUser.setText("");
            txtNama.setText("");
            txtPass.setText("");
            txtTelp.setText("");
            txtAlamat.setText("");
            cmbRole.setSelectedIndex(0);
            txtUser.setEditable(true);
            tabel.clearSelection();
            btnCreate.setEnabled(true);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        };

        muatTabel.run();

        // addActionListener = "kalau tombol ini dipencet, lakukan ini"
        btnCreate.addActionListener(e -> {
            String username = txtUser.getText().trim(); // trim = buang spasi di ujung
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();

            if (adaError(frame, cekUsername(username), cekNama(txtNama.getText()), cekPassword(pass),
                    cekTelp(txtTelp.getText()), cekAlamat(alamat))) {
                return; // berhenti, nggak jadi disimpan
            }
            if (cariUser(username) != null) {
                JOptionPane.showMessageDialog(frame, "Username sudah dipakai!");
                return;
            }
            daftarUser.add(new User(username, txtNama.getText().trim(), pass, txtTelp.getText().trim(),
                    alamat.isEmpty() ? "-" : alamat, cmbRole.getSelectedItem().toString()));
            muatTabel.run();
            resetForm.run();
        });

        // Edit: pindahin data dari tabel ke form
        btnEdit.addActionListener(e -> {
            int baris = tabel.getSelectedRow(); // -1 artinya belum pilih apa-apa
            if (baris == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris di tabel dulu!");
                return;
            }
            User u = daftarUser.get(baris); // urutan tabel sama dengan urutan daftar
            txtUser.setText(u.username);
            txtNama.setText(u.nama);
            txtPass.setText(""); // kosong = password nggak diganti
            txtTelp.setText(u.telp);
            txtAlamat.setText(u.alamat);
            cmbRole.setSelectedItem(u.role);
            txtUser.setEditable(false); // username nggak boleh diganti
            btnCreate.setEnabled(false);
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);
        });

        btnView.addActionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris di tabel dulu!");
                return;
            }
            User u = daftarUser.get(baris);
            JOptionPane.showMessageDialog(frame, "Username : " + u.username + "\nNama : " + u.nama
                    + "\nWhatsApp : " + u.telp + "\nAlamat : " + u.alamat + "\nRole : " + u.role);
        });

        btnUpdate.addActionListener(e -> {
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();
            // Password cuma dicek kalau diisi
            String errorPass = pass.isEmpty() ? "" : cekPassword(pass);

            if (adaError(frame, cekNama(txtNama.getText()), errorPass,
                    cekTelp(txtTelp.getText()), cekAlamat(alamat))) {
                return;
            }
            User u = cariUser(txtUser.getText());
            u.nama = txtNama.getText().trim();
            u.telp = txtTelp.getText().trim();
            u.alamat = alamat.isEmpty() ? "-" : alamat;
            u.role = cmbRole.getSelectedItem().toString();
            if (!pass.isEmpty()) {
                u.password = pass;
            }
            muatTabel.run();
            resetForm.run();
        });

        btnDelete.addActionListener(e -> {
            User u = cariUser(txtUser.getText()); // akun yang lagi diedit
            if (u == login) {
                JOptionPane.showMessageDialog(frame, "Akun yang lagi login nggak bisa dihapus!");
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(frame, "Hapus akun '" + u.username + "'?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                daftarUser.remove(u);
                muatTabel.run();
                resetForm.run();
            }
        });

        btnReset.addActionListener(e -> resetForm.run());

        btnLogout.addActionListener(e -> {
            frame.dispose(); // tutup jendela ini
            tampilkan(); // balik ke login
        });

        frame.setVisible(true);
    }

    // ===== HALAMAN CUSTOMER: cuma bisa ubah profil sendiri =====
    static void tampilkanProfil(User login) {
        JFrame frame = buatFrame("Profil Saya", 520);
        JPanel p = new JPanel(null);
        frame.add(p);

        // Kotaknya langsung diisi data akun yang login
        JTextField txtUser = new JTextField(login.username);
        txtUser.setEditable(false);
        JTextField txtNama = new JTextField(login.nama);
        JTextField txtTelp = new JTextField(login.telp);
        JTextField txtAlamat = new JTextField(login.alamat);
        JPasswordField txtPass = new JPasswordField();

        tambahInput(p, "Username", 40, txtUser);
        tambahInput(p, "Nama Lengkap", 85, txtNama, LoginRegister::cekNama);
        tambahInput(p, "No. WhatsApp", 130, txtTelp, LoginRegister::cekTelp);
        tambahInput(p, "Alamat", 175, txtAlamat, LoginRegister::cekAlamat);
        tambahInput(p, "Password Baru", 220, txtPass, LoginRegister::cekPassword);

        JLabel info = new JLabel("(Kosongkan kalau password nggak mau diganti)");
        info.setBounds(260, 262, 320, 25);
        p.add(info);

        JButton btnSimpan = tambahTombol(p, "Simpan", 260, 305);
        JButton btnLogout = tambahTombol(p, "Logout", 390, 305);

        btnSimpan.addActionListener(e -> {
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();
            String errorPass = pass.isEmpty() ? "" : cekPassword(pass);

            if (adaError(frame, cekNama(txtNama.getText()), errorPass,
                    cekTelp(txtTelp.getText()), cekAlamat(alamat))) {
                return;
            }
            login.nama = txtNama.getText().trim();
            login.telp = txtTelp.getText().trim();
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

    // ===== HALAMAN AWAL: LOGIN DAN REGISTER =====
    // public biar bisa dipanggil dari file lain (misalnya menu utama)
    public static void tampilkan() {
        JFrame frame = buatFrame("Login & Register", 520);
        JTabbedPane tab = new JTabbedPane(); // tampilan pakai tab

        // --- Tab Login ---
        JPanel panelLogin = new JPanel(null);
        JTextField txtLoginUser = new JTextField();
        JPasswordField txtLoginPass = new JPasswordField();
        tambahInput(panelLogin, "Username", 60, txtLoginUser);
        tambahInput(panelLogin, "Password", 110, txtLoginPass);
        JButton btnLogin = tambahTombol(panelLogin, "Login", 260, 170);

        // --- Tab Register ---
        JPanel panelRegister = new JPanel(null);
        JTextField txtUser = new JTextField();
        JTextField txtNama = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JPasswordField txtPass2 = new JPasswordField();
        JTextField txtTelp = new JTextField();
        JTextField txtAlamat = new JTextField();
        tambahInput(panelRegister, "Username", 30, txtUser, LoginRegister::cekUsername);
        tambahInput(panelRegister, "Nama Lengkap", 85, txtNama, LoginRegister::cekNama);
        tambahInput(panelRegister, "Password", 140, txtPass, LoginRegister::cekPassword);
        tambahInput(panelRegister, "Ulangi Password", 195, txtPass2,
                s -> s.equals(new String(txtPass.getPassword())) ? "" : "Password tidak sama");
        tambahInput(panelRegister, "No. WhatsApp", 250, txtTelp, LoginRegister::cekTelp);
        tambahInput(panelRegister, "Alamat (opsional)", 305, txtAlamat, LoginRegister::cekAlamat);
        JButton btnRegister = tambahTombol(panelRegister, "Register", 260, 370);

        tab.addTab("Login", panelLogin);
        tab.addTab("Register", panelRegister);
        frame.add(tab);

        btnLogin.addActionListener(e -> {
            User u = cariUser(txtLoginUser.getText().trim());
            // Gagal kalau akunnya nggak ada ATAU passwordnya beda
            if (u == null || !u.password.equals(new String(txtLoginPass.getPassword()))) {
                JOptionPane.showMessageDialog(frame, "Username atau password salah!");
                txtLoginPass.setText("");
                return;
            }
            frame.dispose();
            // Halaman yang dibuka tergantung role-nya
            if (u.role.equals("ADMIN")) {
                tampilkanDashboard(u);
            } else {
                tampilkanProfil(u);
            }
        });

        btnRegister.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            String alamat = txtAlamat.getText().trim();
            String errorUlang = pass.equals(new String(txtPass2.getPassword())) ? "" : "Password tidak sama";

            if (adaError(frame, cekUsername(username), cekNama(txtNama.getText()), cekPassword(pass),
                    errorUlang, cekTelp(txtTelp.getText()), cekAlamat(alamat))) {
                return;
            }
            if (cariUser(username) != null) {
                JOptionPane.showMessageDialog(frame, "Username sudah dipakai!");
                return;
            }
            // Yang daftar sendiri otomatis jadi CUSTOMER
            daftarUser.add(new User(username, txtNama.getText().trim(), pass, txtTelp.getText().trim(),
                    alamat.isEmpty() ? "-" : alamat, "CUSTOMER"));
            JOptionPane.showMessageDialog(frame, "Akun berhasil dibuat. Silakan login!");

            for (JTextField kotak : new JTextField[] { txtUser, txtNama, txtPass, txtPass2, txtTelp, txtAlamat }) {
                kotak.setText("");
            }
            txtLoginUser.setText(username.toLowerCase());
            tab.setSelectedIndex(0); // pindah ke tab Login
        });

        frame.setVisible(true);
    }

    // Program mulai jalan dari sini
    public static void main(String[] args) {
        tampilkan();
    }
}
