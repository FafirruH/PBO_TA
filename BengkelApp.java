import java.awt.Window;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
    }

    static final class Product {
        final int id;
        final String code;
        final String name;
        final String category;
        final int price;
        final int purchasePrice;
        final int stock;
        final boolean active;

        Product(int id, String code, String name, String category, int price,
                int purchasePrice, int stock, boolean active) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.category = category;
            this.price = price;
            this.purchasePrice = purchasePrice;
            this.stock = stock;
            this.active = active;
        }
    }

    static final class TransactionItem {
        final Product product;
        final int quantity;
        final int price;

        TransactionItem(Product product, int quantity, int price) {
            this.product = product;
            this.quantity = quantity;
            this.price = price;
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
        if (!username.trim().matches("[A-Za-z][A-Za-z0-9_.-]{2,49}") ||
                !name.trim().matches("[A-Za-z][A-Za-z .'-]{2,99}") ||
                password.length() < 8 ||
                !phone.trim().matches("(08|62)[0-9]{8,13}") ||
                address.trim().length() > 500) {
            throw new SQLException("Data akun tidak memenuhi aturan validasi.");
        }
        String sql = "INSERT INTO users (nama_pengguna, kata_sandi_hash, nama_lengkap, no_telepon, alamat, peran) "
                + "VALUES (lower(?), crypt(?, gen_salt('bf', 12)), ?, ?, ?, ?)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!usernameAvailable(connection, username, -1)) {
                throw new SQLException("Username sudah digunakan. Silakan pilih username lain.", "23505");
            }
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
                    throw new SQLException("Username sudah digunakan. Silakan pilih username lain.",
                            ex.getSQLState(), ex);
                }
                throw ex;
            }
        }
    }

    static boolean isUsernameAvailable(String username, int excludedUserId) throws SQLException {
        try (Connection connection = getConnection()) {
            return usernameAvailable(connection, username, excludedUserId);
        }
    }

    private static boolean usernameAvailable(Connection connection, String username, int excludedUserId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE nama_pengguna = lower(?) AND id <> ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setInt(2, excludedUserId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1) == 0;
            }
        }
    }

    static void updateUser(int id, String username, String name, String phone, String address, String role,
            String newPassword) throws SQLException {
        if (!username.trim().matches("[A-Za-z][A-Za-z0-9_.-]{2,49}") ||
                !name.trim().matches("[A-Za-z][A-Za-z .'-]{2,99}") ||
                !phone.trim().matches("(08|62)[0-9]{8,13}") ||
                address.trim().length() > 500 ||
                (newPassword != null && !newPassword.isEmpty() && newPassword.length() < 8)) {
            throw new SQLException("Data akun tidak memenuhi aturan validasi.");
        }
        boolean changePassword = newPassword != null && !newPassword.isEmpty();
        String sql = changePassword
                ? "UPDATE users SET nama_pengguna = lower(?), nama_lengkap = ?, no_telepon = ?, alamat = ?, peran = ?, "
                        + "kata_sandi_hash = crypt(?, gen_salt('bf', 12)) WHERE id = ?"
                : "UPDATE users SET nama_pengguna = lower(?), nama_lengkap = ?, no_telepon = ?, alamat = ?, peran = ? "
                        + "WHERE id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!usernameAvailable(connection, username, id)) {
                throw new SQLException("Username sudah digunakan. Silakan pilih username lain.", "23505");
            }
            statement.setString(1, username.trim());
            statement.setString(2, name.trim());
            statement.setString(3, phone.trim());
            statement.setString(4, address.trim().isEmpty() ? null : address.trim());
            statement.setString(5, role);
            if (changePassword) {
                statement.setString(6, newPassword);
                statement.setInt(7, id);
            } else {
                statement.setInt(6, id);
            }
            try {
                statement.executeUpdate();
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    throw new SQLException("Username sudah digunakan. Silakan pilih username lain.",
                            ex.getSQLState(), ex);
                }
                throw ex;
            }
        }
    }

    static void updateProfile(User user, String name, String phone, String address, String newPassword)
            throws SQLException {
        updateUser(user.id, user.username, name, phone, address, user.role, newPassword);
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
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, kode_barang, nama_barang, jenis_barang, harga_jual_default, harga_beli_default, "
                + "stok, aktif "
                + "FROM products ORDER BY id";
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

    static List<Product> getProductsForTransaction() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.id, p.kode_barang, p.nama_barang, p.jenis_barang, "
                + "p.harga_jual_default, p.harga_beli_default, "
                + "GREATEST(p.stok - COALESCE(r.tertahan, 0), 0) AS stok, p.aktif "
                + "FROM products p LEFT JOIN ("
                + "SELECT d.id_barang, SUM(d.jumlah) AS tertahan "
                + "FROM transaction_details d JOIN transactions t ON t.id = d.id_transaksi "
                + "WHERE t.tipe_transaksi = 'OUT' AND t.status = 'PENDING' "
                + "AND t.kedaluwarsa_pada > now() GROUP BY d.id_barang"
                + ") r ON r.id_barang = p.id ORDER BY p.id";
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

    static void createProduct(String code, String name, String category, int price) throws SQLException {
        if (!code.trim().matches("[A-Za-z0-9_-]{1,30}") ||
                name.trim().isEmpty() || name.trim().length() > 100 || price < 0) {
            throw new SQLException("Data barang tidak memenuhi aturan validasi.");
        }
        String sql = "INSERT INTO products (kode_barang, nama_barang, jenis_barang, harga_jual_default) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code.trim().toUpperCase());
            statement.setString(2, name.trim());
            statement.setString(3, category);
            statement.setInt(4, price);
            statement.executeUpdate();
        }
    }

    static void updateProduct(int id, String code, String name, String category, int price) throws SQLException {
        if (!code.trim().matches("[A-Za-z0-9_-]{1,30}") ||
                name.trim().isEmpty() || name.trim().length() > 100 || price < 0) {
            throw new SQLException("Data barang tidak memenuhi aturan validasi.");
        }
        String sql = "UPDATE products SET kode_barang = ?, nama_barang = ?, jenis_barang = ?, "
                + "harga_jual_default = ?, diperbarui_pada = now() WHERE id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code.trim().toUpperCase());
            statement.setString(2, name.trim());
            statement.setString(3, category);
            statement.setInt(4, price);
            statement.setInt(5, id);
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

    static Product findProduct(String search) throws SQLException {
        String sql = "SELECT id, kode_barang, nama_barang, jenis_barang, harga_jual_default, harga_beli_default, "
                + "stok, aktif "
                + "FROM products WHERE aktif AND (upper(kode_barang) = upper(?) OR lower(nama_barang) = lower(?))";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, search.trim());
            statement.setString(2, search.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Product product = new Product(result.getInt("id"), result.getString("kode_barang"),
                        result.getString("nama_barang"), result.getString("jenis_barang"),
                        result.getInt("harga_jual_default"), result.getInt("harga_beli_default"),
                        result.getInt("stok"), result.getBoolean("aktif"));
                if (result.next()) {
                    throw new SQLException("Nama barang tidak unik; gunakan kode barang.");
                }
                return product;
            }
        }
    }

    static List<Supplier> getSuppliers() throws SQLException {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT id, nama_supplier, no_telepon, alamat, aktif FROM suppliers ORDER BY nama_supplier";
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
                !phone.trim().matches("(08|62)[0-9]{8,13}") ||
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
                !phone.trim().matches("(08|62)[0-9]{8,13}") ||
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

    static String createTransaction(User actor, String type, String party,
            List<TransactionItem> items) throws SQLException {
        if (!"IN".equals(type) && !"OUT".equals(type)) {
            throw new SQLException("Tipe transaksi tidak valid.");
        }
        if (items == null || items.isEmpty()) {
            throw new SQLException("Tambahkan minimal satu barang ke keranjang.");
        }
        if ("OUT".equals(type) && !"CUSTOMER".equals(actor.role)
                && (party == null || party.trim().isEmpty())) {
            throw new SQLException("Nama pelanggan wajib diisi.");
        }
        if ("IN".equals(type) && (party == null || party.trim().isEmpty())) {
            throw new SQLException("Supplier wajib dipilih.");
        }
        String insertSql = "INSERT INTO transactions "
                + "(tipe_transaksi, id_pelanggan, nama_pelanggan, id_supplier, dicatat_oleh, metode_bayar) "
                + "VALUES (?, ?, ?, ?, ?, 'TUNAI') RETURNING id, no_faktur";
        String detailSql = "INSERT INTO transaction_details "
                + "(id_transaksi, id_barang, jumlah, harga_satuan_real) VALUES (?, ?, ?, ?)";
        String completeSql = "UPDATE transactions SET status = 'COMPLETED', diselesaikan_oleh = ? WHERE id = ?";

        List<TransactionItem> orderedItems = new ArrayList<>(items);
        for (TransactionItem item : orderedItems) {
            if (item == null || item.product == null) {
                throw new SQLException("Item keranjang tidak valid.");
            }
        }
        orderedItems.sort(Comparator.comparingInt(item -> item.product.id));
        Set<Integer> productIds = new HashSet<>();
        for (TransactionItem item : orderedItems) {
            if (item.quantity <= 0 || item.price < 0
                    || (long) item.quantity * item.price > Integer.MAX_VALUE) {
                throw new SQLException("Jumlah, harga, atau subtotal barang tidak valid.");
            }
            if (!productIds.add(item.product.id)) {
                throw new SQLException("Barang yang sama hanya boleh muncul satu kali di keranjang.");
            }
        }

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                int transactionId;
                String invoice;
                try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                    insert.setString(1, type);
                    if ("OUT".equals(type) && "CUSTOMER".equals(actor.role)) {
                        insert.setInt(2, actor.id);
                        insert.setNull(3, java.sql.Types.VARCHAR);
                    } else if ("OUT".equals(type)) {
                        insert.setNull(2, java.sql.Types.INTEGER);
                        insert.setString(3, party.trim());
                    } else {
                        insert.setNull(2, java.sql.Types.INTEGER);
                        insert.setNull(3, java.sql.Types.VARCHAR);
                    }
                    if ("IN".equals(type)) {
                        int supplierId = findSupplierIdOnConnection(connection, party);
                        if (supplierId < 0) {
                            throw new SQLException("Supplier aktif tidak ditemukan.");
                        }
                        insert.setInt(4, supplierId);
                    } else {
                        insert.setNull(4, java.sql.Types.INTEGER);
                    }
                    insert.setInt(5, actor.id);
                    try (ResultSet result = insert.executeQuery()) {
                        result.next();
                        transactionId = result.getInt("id");
                        invoice = result.getString("no_faktur");
                    }
                }
                try (PreparedStatement detail = connection.prepareStatement(detailSql)) {
                    for (TransactionItem item : orderedItems) {
                        detail.setInt(1, transactionId);
                        detail.setInt(2, item.product.id);
                        detail.setInt(3, item.quantity);
                        detail.setInt(4, item.price);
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
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    private static int findSupplierIdOnConnection(Connection connection, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM suppliers WHERE nama_supplier = ? AND aktif")) {
            statement.setString(1, name.trim());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("id") : -1;
            }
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
        frame.setSize(420, 280);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 8, 8));
        if ("ADMIN".equals(user.role)) {
            JButton akun = new JButton("Manajemen Akun");
            akun.addActionListener(event -> new DaftarAkun(user));
            panel.add(akun);
        }
        if ("ADMIN".equals(user.role) || "MECHANIC".equals(user.role)) {
            JButton stok = new JButton("Manajemen Stok");
            stok.addActionListener(event -> new ManajemenStok().setVisible(true));
            JButton supplier = new JButton("Manajemen Supplier");
            supplier.addActionListener(event -> new ManajemenSupplier().setVisible(true));
            JButton transaksi = new JButton("Transaksi");
            transaksi.addActionListener(event -> new Transaksi(user).setVisible(true));
            panel.add(stok);
            panel.add(supplier);
            panel.add(transaksi);
        }
        JButton logout = new JButton("Keluar");
        logout.addActionListener(event -> keluarAplikasi());
        panel.add(logout);
        frame.add(panel);
        frame.setVisible(true);
    }

    private static void keluarAplikasi() {
        for (Window window : Window.getWindows()) {
            window.dispose();
        }
        System.exit(0);
    }
}
