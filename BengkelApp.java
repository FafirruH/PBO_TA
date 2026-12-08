import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class BengkelApp {
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/bengkel2";

    private BengkelApp() {
    }

    static final class User {
        final int id;
        final String username;
        final String name;
        final String phone;
        final String address;
        final String role;
        final boolean active;

        User(int id, String username, String name, String phone, String address, String role, boolean active) {
            this.id = id;
            this.username = username;
            this.name = name;
            this.phone = phone;
            this.address = address;
            this.role = role;
            this.active = active;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    static final class Product {
        final int id;
        final String code;
        final String name;
        final String category;
        final int price;
        final int buyPrice;
        final int stock;
        final boolean active;

        Product(int id, String code, String name, String category, int price, int buyPrice,
                int stock, boolean active) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.category = category;
            this.price = price;
            this.buyPrice = buyPrice;
            this.stock = stock;
            this.active = active;
        }

        @Override
        public String toString() {
            return code + " - " + name;
        }
    }

    static final class Supplier {
        final int id;
        final String name;
        final String phone;
        final String address;
        final boolean active;

        Supplier(int id, String name, String phone, String address, boolean active) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.address = address;
            this.active = active;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    static final class ItemTransaksi {
        final int productId;
        final int jumlah;

        ItemTransaksi(int productId, int jumlah) {
            this.productId = productId;
            this.jumlah = jumlah;
        }
    }

    static Connection getConnection() throws SQLException {
        String password = System.getenv("BENGKEL_DB_PASSWORD");
        if (password == null || password.isEmpty()) {
            throw new SQLException("Environment variable BENGKEL_DB_PASSWORD belum diatur.");
        }
        String url = System.getenv("BENGKEL_DB_URL");
        String username = System.getenv("BENGKEL_DB_USER");
        return DriverManager.getConnection(
                url == null || url.isEmpty() ? DEFAULT_URL : url,
                username == null || username.isEmpty() ? "postgres" : username,
                password);
    }

    static User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, nama_pengguna, nama_lengkap, no_telepon, alamat, peran, aktif "
                + "FROM users WHERE nama_pengguna = lower(?) AND aktif "
                + "AND kata_sandi_hash = crypt(?, kata_sandi_hash)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readUser(result) : null;
            }
        }
    }

    static List<User> getUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, nama_pengguna, nama_lengkap, no_telepon, alamat, peran, aktif "
                + "FROM users ORDER BY id";
        try (Connection connection = getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                users.add(readUser(result));
            }
        }
        return users;
    }

    private static User readUser(ResultSet result) throws SQLException {
        return new User(result.getInt("id"), result.getString("nama_pengguna"),
                result.getString("nama_lengkap"), result.getString("no_telepon"),
                result.getString("alamat"), result.getString("peran"), result.getBoolean("aktif"));
    }

    static void createUser(String username, String name, String password, String phone,
            String address, String role) throws SQLException {
        if (!username.trim().matches("(?i)[A-Za-z0-9]{3,50}") ||
                !name.trim().matches("[A-Za-z ]{3,100}") ||
                password.length() < 8 ||
                !phone.trim().replaceAll("[\\s\\-().+]", "").matches("(08|62)[0-9]{8,13}") ||
                address.trim().length() > 500) {
            throw new SQLException("Data akun tidak memenuhi aturan validasi.");
        }
        if (usernameDipakai(username)) {
            throw new SQLException("Username sudah digunakan. Silakan pilih username lain.");
        }
        String sql = "INSERT INTO users (nama_pengguna, kata_sandi_hash, nama_lengkap, no_telepon, alamat, peran) "
                + "VALUES (lower(?), crypt(?, gen_salt('bf', 12)), ?, ?, ?, ?)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setString(2, password);
            statement.setString(3, name.trim());
            statement.setString(4, phone.trim());
            statement.setString(5, address.trim().isEmpty() ? null : address.trim());
            statement.setString(6, role);
            try {
                statement.executeUpdate();
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    throw new SQLException("Username sudah digunakan. Silakan pilih username lain.");
                }
                throw ex;
            }
        }
    }

    static boolean usernameDipakai(String username) throws SQLException {
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM users WHERE nama_pengguna = lower(?)")) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    static void updateUser(int id, String name, String phone, String address, String role,
            String newPassword) throws SQLException {
        if (!name.trim().matches("[A-Za-z ]{3,100}") ||
                !phone.trim().replaceAll("[\\s\\-().+]", "").matches("(08|62)[0-9]{8,13}") ||
                address.trim().length() > 500 ||
                (newPassword != null && !newPassword.isEmpty() && newPassword.length() < 8)) {
            throw new SQLException("Data akun tidak memenuhi aturan validasi.");
        }
        boolean changePassword = newPassword != null && !newPassword.isEmpty();
        String sql = changePassword
                ? "UPDATE users SET nama_lengkap = ?, no_telepon = ?, alamat = ?, peran = ?, "
                        + "kata_sandi_hash = crypt(?, gen_salt('bf', 12)) WHERE id = ?"
                : "UPDATE users SET nama_lengkap = ?, no_telepon = ?, alamat = ?, peran = ? WHERE id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, phone.trim());
            statement.setString(3, address.trim().isEmpty() ? null : address.trim());
            statement.setString(4, role);
            if (changePassword) {
                statement.setString(5, newPassword);
                statement.setInt(6, id);
            } else {
                statement.setInt(5, id);
            }
            statement.executeUpdate();
        }
    }

    static void updateProfile(User user, String name, String phone, String address, String newPassword)
            throws SQLException {
        updateUser(user.id, name, phone, address, user.role, newPassword);
    }

    static void setUserActive(int id, boolean active) throws SQLException {
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement("UPDATE users SET aktif = ? WHERE id = ?")) {
            statement.setBoolean(1, active);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    static List<Product> getProducts() throws SQLException {
        return queryProducts(null);
    }

    static List<Product> getActiveProducts() throws SQLException {
        return queryProducts("WHERE aktif");
    }

    private static List<Product> queryProducts(String where) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, kode_barang, nama_barang, jenis_barang, harga_jual_default, "
                + "harga_beli_default, stok, aktif FROM products "
                + (where == null ? "" : where + " ") + "ORDER BY id";
        try (Connection connection = getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                products.add(new Product(result.getInt("id"), result.getString("kode_barang"),
                        result.getString("nama_barang"), result.getString("jenis_barang"),
                        result.getInt("harga_jual_default"), result.getInt("harga_beli_default"),
                        result.getInt("stok"), result.getBoolean("aktif")));
            }
        }
        return products;
    }

    static void createProduct(String name, String category, int price) throws SQLException {
        if (name.trim().length() < 3 || name.trim().length() > 100
                || !name.trim().matches(".*[A-Za-z].*")
                || category == null || category.trim().isEmpty() || price < 0) {
            throw new SQLException("Data barang tidak memenuhi aturan validasi.");
        }
        String sql = "INSERT INTO products (kode_barang, nama_barang, jenis_barang, harga_jual_default) "
                + "VALUES ('BRG-' || lpad((COALESCE((SELECT MAX(id) FROM products), 0) + 1)::text, 4, '0'), ?, ?, ?)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, category);
            statement.setInt(3, price);
            statement.executeUpdate();
        }
    }

    static void updateProduct(int id, String name, String category, int price) throws SQLException {
        if (name.trim().length() < 3 || name.trim().length() > 100
                || !name.trim().matches(".*[A-Za-z].*")
                || category == null || category.trim().isEmpty() || price < 0) {
            throw new SQLException("Data barang tidak memenuhi aturan validasi.");
        }
        String sql = "UPDATE products SET nama_barang = ?, jenis_barang = ?, "
                + "harga_jual_default = ?, diperbarui_pada = now() WHERE id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, category);
            statement.setInt(3, price);
            statement.setInt(4, id);
            statement.executeUpdate();
        }
    }

    static void setProductActive(int id, boolean active) throws SQLException {
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE products SET aktif = ?, diperbarui_pada = now() WHERE id = ?")) {
            statement.setBoolean(1, active);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    static String createTransaction(User actor, String type, int partyId, List<ItemTransaksi> items)
            throws SQLException {
        if (!"IN".equals(type) && !"OUT".equals(type)) {
            throw new SQLException("Tipe transaksi tidak valid.");
        }
        if (items == null || items.isEmpty()) {
            throw new SQLException("Keranjang masih kosong.");
        }
        int customerId = -1;
        int supplierId = -1;
        if ("IN".equals(type)) {
            if ("CUSTOMER".equals(actor.role)) {
                throw new SQLException("Pelanggan tidak boleh mencatat pembelian.");
            }
            if (partyId <= 0) {
                throw new SQLException("Supplier wajib dipilih.");
            }
            supplierId = partyId;
        } else if ("CUSTOMER".equals(actor.role)) {
            customerId = actor.id;
        } else {
            if (partyId <= 0) {
                throw new SQLException("Nama pelanggan wajib diisi.");
            }
            customerId = partyId;
        }
        String insertSql = "INSERT INTO transactions "
                + "(tipe_transaksi, id_pelanggan, id_supplier, dicatat_oleh, metode_bayar) "
                + "VALUES (?, ?, ?, ?, 'TUNAI') RETURNING id, no_faktur";
        String detailSql = "INSERT INTO transaction_details "
                + "(id_transaksi, id_barang, jumlah) VALUES (?, ?, ?)";
        String completeSql = "UPDATE transactions SET status = 'COMPLETED', diselesaikan_oleh = ? WHERE id = ?";

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                int transactionId;
                String invoice;
                if (supplierId > 0 && !supplierAktif(connection, supplierId)) {
                    throw new SQLException("Supplier aktif tidak ditemukan.");
                }
                if (customerId > 0 && !pelangganAktif(connection, customerId)) {
                    throw new SQLException("Pelanggan aktif tidak ditemukan.");
                }
                try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                    insert.setString(1, type);
                    if (customerId > 0) {
                        insert.setInt(2, customerId);
                    } else {
                        insert.setNull(2, java.sql.Types.INTEGER);
                    }
                    if (supplierId > 0) {
                        insert.setInt(3, supplierId);
                    } else {
                        insert.setNull(3, java.sql.Types.INTEGER);
                    }
                    insert.setInt(4, actor.id);
                    try (ResultSet result = insert.executeQuery()) {
                        result.next();
                        transactionId = result.getInt("id");
                        invoice = result.getString("no_faktur");
                    }
                }
                try (PreparedStatement detail = connection.prepareStatement(detailSql)) {
                    for (ItemTransaksi item : items) {
                        if (item.jumlah <= 0) {
                            throw new SQLException("Jumlah barang harus lebih dari 0.");
                        }
                        Product product = findActiveProductOnConnection(connection, item.productId);
                        if (product == null) {
                            throw new SQLException("Barang aktif tidak ditemukan.");
                        }
                        if ("OUT".equals(type) && item.jumlah > product.stock) {
                            throw new SQLException("Stok barang \"" + product.name + "\" tidak cukup. Stok tersedia: "
                                    + product.stock);
                        }
                        detail.setInt(1, transactionId);
                        detail.setInt(2, product.id);
                        detail.setInt(3, item.jumlah);
                        detail.executeUpdate();
                    }
                }
                try (PreparedStatement complete = connection.prepareStatement(completeSql)) {
                    complete.setInt(1, actor.id);
                    complete.setInt(2, transactionId);
                    complete.executeUpdate();
                }
                connection.commit();
                return invoice;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static boolean supplierAktif(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM suppliers WHERE id = ? AND aktif")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static boolean pelangganAktif(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM users WHERE id = ? AND aktif AND peran = 'CUSTOMER'")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static Product findActiveProductOnConnection(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id, kode_barang, nama_barang, jenis_barang, harga_jual_default, "
                        + "harga_beli_default, stok, aktif FROM products WHERE id = ? AND aktif")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new Product(result.getInt("id"), result.getString("kode_barang"),
                        result.getString("nama_barang"), result.getString("jenis_barang"),
                        result.getInt("harga_jual_default"), result.getInt("harga_beli_default"),
                        result.getInt("stok"), result.getBoolean("aktif"));
            }
        }
    }

    static List<Supplier> getSuppliers() throws SQLException {
        return querySuppliers(false);
    }

    static List<Supplier> getActiveSuppliers() throws SQLException {
        return querySuppliers(true);
    }

    private static List<Supplier> querySuppliers(boolean hanyaAktif) throws SQLException {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT id, nama_supplier, no_telepon, alamat, aktif FROM suppliers "
                + (hanyaAktif ? "WHERE aktif " : "") + "ORDER BY nama_supplier";
        try (Connection connection = getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                suppliers.add(new Supplier(result.getInt("id"), result.getString("nama_supplier"),
                        result.getString("no_telepon"), result.getString("alamat"), result.getBoolean("aktif")));
            }
        }
        return suppliers;
    }

    static void createSupplier(String name, String phone, String address) throws SQLException {
        if (name.trim().length() < 3 || name.trim().length() > 100 ||
                !phone.trim().replaceAll("[\\s\\-().+]", "").matches("(08|62)[0-9]{8,13}") ||
                address.trim().length() > 500) {
            throw new SQLException("Data supplier tidak memenuhi aturan validasi.");
        }
        String sql = "INSERT INTO suppliers (nama_supplier, no_telepon, alamat) VALUES (?, ?, ?)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, phone.trim());
            statement.setString(3, address.trim().isEmpty() ? null : address.trim());
            statement.executeUpdate();
        }
    }

    static void updateSupplier(int id, String name, String phone, String address) throws SQLException {
        if (name.trim().length() < 3 || name.trim().length() > 100 ||
                !phone.trim().replaceAll("[\\s\\-().+]", "").matches("(08|62)[0-9]{8,13}") ||
                address.trim().length() > 500) {
            throw new SQLException("Data supplier tidak memenuhi aturan validasi.");
        }
        String sql = "UPDATE suppliers SET nama_supplier = ?, no_telepon = ?, alamat = ? WHERE id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, phone.trim());
            statement.setString(3, address.trim().isEmpty() ? null : address.trim());
            statement.setInt(4, id);
            statement.executeUpdate();
        }
    }

    static void setSupplierActive(int id, boolean active) throws SQLException {
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE suppliers SET aktif = ? WHERE id = ?")) {
            statement.setBoolean(1, active);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    static List<Object[]> getTransactionRows() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT t.tipe_transaksi, COALESCE(s.nama_supplier, c.nama_lengkap, t.nama_pelanggan) AS pihak, "
                + "p.nama_barang, d.jumlah, d.harga_satuan_real, d.subtotal "
                + "FROM transactions t JOIN transaction_details d ON d.id_transaksi = t.id "
                + "JOIN products p ON p.id = d.id_barang "
                + "LEFT JOIN suppliers s ON s.id = t.id_supplier "
                + "LEFT JOIN users c ON c.id = t.id_pelanggan "
                + "WHERE t.status = 'COMPLETED' ORDER BY t.id DESC";
        try (Connection connection = getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                String type = result.getString("tipe_transaksi");
                rows.add(new Object[] {
                        "IN".equals(type) ? "Pembelian (IN)" : "Penjualan (OUT)",
                        result.getString("pihak"),
                        result.getString("nama_barang"),
                        result.getInt("jumlah"),
                        result.getInt("harga_satuan_real"),
                        result.getLong("subtotal")
                });
            }
        }
        return rows;
    }

    static void showDatabaseError(Throwable error) {
        JOptionPane.showMessageDialog(null, error.getMessage(), "Koneksi Database Gagal",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try (Connection connection = getConnection()) {
                if (!connection.isValid(3)) {
                    throw new SQLException("Koneksi PostgreSQL tidak valid.");
                }
            } catch (SQLException ex) {
                showDatabaseError(ex);
                return;
            }
            LoginRegister.tampilkan();
        });
    }

    static void tampilkanMenu(User user) {
        JFrame frame = new JFrame("Bengkel Sumber Lancar - " + user.name);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 36, 24, 36));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JLabel judul = new JLabel("Menu Utama", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));
        c.gridy = 0;
        c.insets = new Insets(0, 0, 18, 0);
        panel.add(judul, c);

        JPanel isi = new JPanel(new GridLayout(0, 1, 0, 12));
        isi.setOpaque(false);
        if ("ADMIN".equals(user.role)) {
            JButton akun = new JButton("Manajemen Akun");
            akun.addActionListener(event -> new DaftarAkun(user));
            isi.add(akun);
        }
        if ("ADMIN".equals(user.role) || "MECHANIC".equals(user.role)) {
            JButton stok = new JButton("Manajemen Stok");
            stok.addActionListener(event -> new ManajemenStok().setVisible(true));
            JButton supplier = new JButton("Manajemen Supplier");
            supplier.addActionListener(event -> new ManajemenSupplier().setVisible(true));
            JButton transaksi = new JButton("Transaksi");
            transaksi.addActionListener(event -> new Transaksi(user).setVisible(true));
            isi.add(stok);
            isi.add(supplier);
            isi.add(transaksi);
        }
        JButton logout = new JButton("Keluar");
        logout.addActionListener(event -> keluarAplikasi());
        isi.add(logout);

        for (Component tombol : isi.getComponents()) {
            tombol.setPreferredSize(new Dimension(260, 40));
        }
        c.gridy = 1;
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(isi, c);

        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void keluarAplikasi() {
        for (Window window : Window.getWindows()) {
            window.dispose();
        }
        System.exit(0);
    }
}
