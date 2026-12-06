import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class Transaksi extends JFrame {
    private static final Color WARNA_NORMAL = new Color(110, 110, 110);
    private static final Color WARNA_ERROR = new Color(200, 30, 30);
    private static final Color WARNA_VALID = new Color(25, 135, 84);

    private final BengkelApp.User actor;
    private final JComboBox<String> cmbTipe = new JComboBox<>(
            new String[] { "Penjualan (OUT)", "Pembelian (IN)" });
    private final JComboBox<String> cmbPihak = new JComboBox<>();
    private final JComboBox<BengkelApp.Product> cmbBarang = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JLabel noteJumlah = new JLabel("Angka bulat lebih dari 0");
    private final JLabel noteHarga = new JLabel("Angka bulat minimal 0");
    private final JLabel lblStok = new JLabel("Pilih barang");
    private final JLabel lblTotal = new JLabel("Total keseluruhan: 0");
    private final JButton btnTambah = new JButton("Tambah ke Keranjang");
    private final JButton btnHapus = new JButton("Hapus Item");
    private final JButton btnKosongkan = new JButton("Kosongkan Keranjang");
    private final JButton btnSimpan = new JButton("Simpan / Bayar Transaksi");
    private final JButton btnReset = new JButton("Reset Input");

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[] { "Kode", "Barang", "Stok", "Jumlah", "Harga Satuan", "Subtotal" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final List<BengkelApp.TransactionItem> cart = new ArrayList<>();

    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[] { "Tipe", "Pihak", "Barang", "Jumlah", "Harga", "Subtotal" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable historyTable = new JTable(historyModel);

    private int tipeTerakhir = 0;
    private boolean mengubahTipe;

    public Transaksi(BengkelApp.User actor) {
        this.actor = actor;
        setTitle("Manajemen Transaksi - Sumber Lancar");
        setSize(900, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        InputFilters.digits(txtJumlah, 9);
        InputFilters.digits(txtHarga, 10);
        lblStok.setForeground(WARNA_NORMAL);
        cmbBarang.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof BengkelApp.Product) {
                    BengkelApp.Product product = (BengkelApp.Product) value;
                    setText(product.code + " - " + product.name);
                } else {
                    setText("Pilih barang");
                }
                return this;
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        form.add(new JLabel("Tipe Transaksi"));
        form.add(cmbTipe);
        form.add(new JLabel("Pelanggan / Supplier"));
        form.add(cmbPihak);
        form.add(new JLabel("Barang"));
        JPanel productPanel = new JPanel(new BorderLayout(6, 0));
        productPanel.add(cmbBarang, BorderLayout.CENTER);
        JButton btnMuatUlang = new JButton("Muat Ulang");
        productPanel.add(btnMuatUlang, BorderLayout.EAST);
        form.add(productPanel);
        form.add(new JLabel("Stok tersedia"));
        form.add(lblStok);
        form.add(new JLabel("Jumlah"));
        form.add(buatInputDenganNote(txtJumlah, noteJumlah));
        form.add(new JLabel("Harga Satuan"));
        form.add(buatInputDenganNote(txtHarga, noteHarga));

        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setRowHeight(22);
        cartTable.setRowHeight(22);
        JPanel cartPanel = new JPanel(new BorderLayout(4, 4));
        cartPanel.add(new JLabel("Keranjang transaksi"), BorderLayout.NORTH);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        JPanel historyPanel = new JPanel(new BorderLayout(4, 4));
        historyPanel.add(new JLabel("Riwayat transaksi"), BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        javax.swing.JSplitPane tables = new javax.swing.JSplitPane(
                javax.swing.JSplitPane.VERTICAL_SPLIT, cartPanel, historyPanel);
        tables.setResizeWeight(0.55);
        tables.setDividerLocation(230);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnTambah);
        actions.add(btnHapus);
        actions.add(btnKosongkan);
        actions.add(btnReset);
        actions.add(btnSimpan);

        JPanel lower = new JPanel(new BorderLayout(6, 6));
        lower.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        lower.add(lblTotal, BorderLayout.NORTH);
        lower.add(tables, BorderLayout.CENTER);
        lower.add(actions, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(lower, BorderLayout.CENTER);

        pasangLiveCheck(txtHarga, this::cekHarga);
        cmbTipe.addActionListener(event -> tipeBerubah());
        cmbBarang.addActionListener(event -> barangDipilih());
        txtJumlah.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                cekJumlah();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                cekJumlah();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                cekJumlah();
            }
        });
        btnMuatUlang.addActionListener(event -> muatProduk());
        btnTambah.addActionListener(event -> tambahKeKeranjang());
        btnHapus.addActionListener(event -> hapusDariKeranjang());
        btnKosongkan.addActionListener(event -> kosongkanKeranjang());
        btnReset.addActionListener(event -> resetInput());
        btnSimpan.addActionListener(event -> simpanTransaksi());

        muatPilihanPihak();
        muatProduk();
        muatTransaksi();
    }

    private JPanel buatInputDenganNote(JTextField field, JLabel note) {
        JPanel inputPanel = new JPanel(new BorderLayout(0, 2));
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f));
        note.setForeground(WARNA_NORMAL);
        inputPanel.add(field, BorderLayout.CENTER);
        inputPanel.add(note, BorderLayout.SOUTH);
        return inputPanel;
    }

    private void pasangLiveCheck(JTextField field, Runnable aksi) {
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

    private void tipeBerubah() {
        if (mengubahTipe) {
            return;
        }
        if (!cart.isEmpty() && cmbTipe.getSelectedIndex() != tipeTerakhir) {
            mengubahTipe = true;
            cmbTipe.setSelectedIndex(tipeTerakhir);
            mengubahTipe = false;
            JOptionPane.showMessageDialog(this,
                    "Kosongkan keranjang sebelum mengganti tipe transaksi.",
                    "Keranjang masih berisi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tipeTerakhir = cmbTipe.getSelectedIndex();
        muatPilihanPihak();
        barangDipilih();
    }

    private void muatPilihanPihak() {
        cmbPihak.setEditable(false);
        cmbPihak.removeAllItems();
        if (cmbTipe.getSelectedIndex() == 1) {
            try {
                for (BengkelApp.Supplier supplier : BengkelApp.getSuppliers()) {
                    if (supplier.active) {
                        cmbPihak.addItem(supplier.name);
                    }
                }
                if (cmbPihak.getItemCount() == 0) {
                    cmbPihak.addItem("");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat supplier",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            cmbPihak.addItem("");
            if (!"CUSTOMER".equals(actor.role)) {
                cmbPihak.setEditable(true);
                Component editor = cmbPihak.getEditor().getEditorComponent();
                if (editor instanceof JTextField) {
                    InputFilters.personName((JTextField) editor, 100);
                }
            }
        }
        cekPihak(false);
    }

    private void muatProduk() {
        BengkelApp.Product selected = (BengkelApp.Product) cmbBarang.getSelectedItem();
        cmbBarang.removeAllItems();
        cmbBarang.addItem(null);
        try {
            for (BengkelApp.Product product : BengkelApp.getProductsForTransaction()) {
                if (product.active) {
                    cmbBarang.addItem(product);
                }
            }
            if (selected != null) {
                for (int i = 1; i < cmbBarang.getItemCount(); i++) {
                    if (cmbBarang.getItemAt(i).id == selected.id) {
                        cmbBarang.setSelectedIndex(i);
                        return;
                    }
                }
            }
            cmbBarang.setSelectedIndex(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat barang",
                    JOptionPane.ERROR_MESSAGE);
        }
        barangDipilih();
    }

    private void barangDipilih() {
        BengkelApp.Product product = (BengkelApp.Product) cmbBarang.getSelectedItem();
        if (product == null) {
            lblStok.setText("Pilih barang");
            lblStok.setForeground(WARNA_NORMAL);
            txtHarga.setText("");
            cekHarga();
            return;
        }
        lblStok.setText(product.stock + " unit tersedia");
        lblStok.setForeground(product.stock > 0 ? WARNA_VALID : WARNA_ERROR);
        txtHarga.setText(Integer.toString(cmbTipe.getSelectedIndex() == 1
                ? product.purchasePrice : product.price));
        cekHarga();
        cekJumlah();
    }

    private Object nilaiPihak() {
        return cmbPihak.isEditable() ? cmbPihak.getEditor().getItem() : cmbPihak.getSelectedItem();
    }

    private boolean cekPihak(boolean tampilkanError) {
        Object value = nilaiPihak();
        boolean valid = cmbTipe.getSelectedIndex() == 1
                ? value != null && !value.toString().trim().isEmpty()
                : "CUSTOMER".equals(actor.role)
                        || value != null && !value.toString().trim().isEmpty();
        if (valid) {
            cmbPihak.setBorder(BorderFactory.createLineBorder(WARNA_VALID));
        } else if (tampilkanError) {
            cmbPihak.setBorder(BorderFactory.createLineBorder(WARNA_ERROR, 2));
        } else {
            cmbPihak.setBorder(UIManager.getBorder("ComboBox.border"));
        }
        return valid;
    }

    private boolean cekJumlah() {
        String value = txtJumlah.getText().trim();
        if (value.isEmpty()) {
            setFeedback(txtJumlah, noteJumlah, true, false,
                    "Angka bulat lebih dari 0", "Jumlah wajib diisi", "");
            return false;
        }
        try {
            int quantity = Integer.parseInt(value);
            boolean valid = quantity > 0;
            BengkelApp.Product product = (BengkelApp.Product) cmbBarang.getSelectedItem();
            if (valid && product != null && cmbTipe.getSelectedIndex() == 0) {
                int alreadyAdded = jumlahDiKeranjang(product.id);
                valid = quantity + (long) alreadyAdded <= product.stock;
            }
            setFeedback(txtJumlah, noteJumlah, false, valid, "",
                    quantity <= 0 ? "Jumlah harus lebih dari 0"
                            : "Jumlah melebihi stok tersedia",
                    "✓ Jumlah valid");
            return valid;
        } catch (NumberFormatException ex) {
            setFeedback(txtJumlah, noteJumlah, false, false, "",
                    "Harus berupa angka bulat lebih dari 0", "");
            return false;
        }
    }

    private boolean cekHarga() {
        String value = txtHarga.getText().trim();
        if (value.isEmpty()) {
            setFeedback(txtHarga, noteHarga, true, false,
                    "Angka bulat minimal 0", "Harga wajib diisi", "");
            return false;
        }
        try {
            boolean valid = Integer.parseInt(value) >= 0;
            setFeedback(txtHarga, noteHarga, false, valid, "",
                    "Harga tidak boleh negatif", "✓ Harga valid");
            return valid;
        } catch (NumberFormatException ex) {
            setFeedback(txtHarga, noteHarga, false, false, "",
                    "Harus berupa angka bulat minimal 0", "");
            return false;
        }
    }

    private void setFeedback(JTextField field, JLabel note, boolean empty, boolean valid,
            String hint, String error, String success) {
        note.setText(empty ? hint : valid ? success : "* " + error);
        note.setForeground(empty ? WARNA_NORMAL : valid ? WARNA_VALID : WARNA_ERROR);
        field.setBorder(empty ? UIManager.getBorder("TextField.border")
                : BorderFactory.createLineBorder(valid ? WARNA_VALID : WARNA_ERROR));
    }

    private int jumlahDiKeranjang(int productId) {
        for (int i = 0; i < cart.size(); i++) {
            if (cart.get(i).product.id == productId) {
                return cart.get(i).quantity;
            }
        }
        return 0;
    }

    private void tambahKeKeranjang() {
        BengkelApp.Product product = (BengkelApp.Product) cmbBarang.getSelectedItem();
        if (product == null) {
            JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu.",
                    "Validasi transaksi", JOptionPane.WARNING_MESSAGE);
            cmbBarang.requestFocusInWindow();
            return;
        }
        boolean valid = cekJumlah();
        valid &= cekHarga();
        if (!valid) {
            return;
        }
        int quantity = Integer.parseInt(txtJumlah.getText().trim());
        int price = Integer.parseInt(txtHarga.getText().trim());
        int oldQuantity = jumlahDiKeranjang(product.id);
        long combinedQuantity = (long) oldQuantity + quantity;
        if (combinedQuantity > Integer.MAX_VALUE
                || combinedQuantity * price > Integer.MAX_VALUE) {
            JOptionPane.showMessageDialog(this,
                    "Subtotal barang melebihi batas nilai yang dapat disimpan.",
                    "Subtotal tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cmbTipe.getSelectedIndex() == 0 && combinedQuantity > product.stock) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah melebihi stok tersedia (" + product.stock + ").",
                    "Stok tidak cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean merged = false;
        for (int i = 0; i < cart.size(); i++) {
            BengkelApp.TransactionItem item = cart.get(i);
            if (item.product.id == product.id) {
                cart.set(i, new BengkelApp.TransactionItem(product,
                        (int) combinedQuantity, price));
                merged = true;
                break;
            }
        }
        if (!merged) {
            cart.add(new BengkelApp.TransactionItem(product, quantity, price));
        }
        refreshCart();
        cmbTipe.setEnabled(false);
        txtJumlah.setText("1");
        cekJumlah();
    }

    private void hapusDariKeranjang() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item pada keranjang terlebih dahulu.");
            return;
        }
        cart.remove(cartTable.convertRowIndexToModel(selectedRow));
        refreshCart();
        if (cart.isEmpty()) {
            cmbTipe.setEnabled(true);
        }
    }

    private void kosongkanKeranjang() {
        cart.clear();
        refreshCart();
        cmbTipe.setEnabled(true);
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        long total = 0;
        for (BengkelApp.TransactionItem item : cart) {
            long subtotal = (long) item.quantity * item.price;
            total += subtotal;
            cartModel.addRow(new Object[] { item.product.code, item.product.name,
                    item.product.stock, item.quantity, item.price, subtotal });
        }
        lblTotal.setText("Total keseluruhan: " + String.format("%,d", total));
    }

    private void simpanTransaksi() {
        if (!cekPihak(true)) {
            JOptionPane.showMessageDialog(this,
                    cmbTipe.getSelectedIndex() == 1
                            ? "Pilih supplier terlebih dahulu."
                            : "Nama pelanggan wajib diisi.",
                    "Validasi transaksi", JOptionPane.WARNING_MESSAGE);
            cmbPihak.requestFocusInWindow();
            return;
        }
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu barang ke keranjang.",
                    "Keranjang kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String type = cmbTipe.getSelectedIndex() == 1 ? "IN" : "OUT";
        Object partyValue = nilaiPihak();
        String party = partyValue == null ? "" : partyValue.toString().trim();
        List<BengkelApp.TransactionItem> items = new ArrayList<>(cart);
        try {
            String invoice = BengkelApp.createTransaction(actor, type, party, items);
            muatTransaksi();
            muatProduk();
            kosongkanKeranjang();
            resetInput();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan: " + invoice);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal menyimpan transaksi",
                    JOptionPane.ERROR_MESSAGE);
            muatProduk();
        }
    }

    private void resetInput() {
        if (cmbBarang.getItemCount() > 0) {
            cmbBarang.setSelectedIndex(0);
        }
        txtJumlah.setText("");
        txtHarga.setText("");
        cekJumlah();
        cekHarga();
        lblStok.setText("Pilih barang");
        lblStok.setForeground(WARNA_NORMAL);
    }

    private void muatTransaksi() {
        historyModel.setRowCount(0);
        try {
            for (Object[] row : BengkelApp.getTransactionRows()) {
                historyModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat transaksi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}
