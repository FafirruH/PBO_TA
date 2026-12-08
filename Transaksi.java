import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Transaksi extends JFrame {

    private static final Color WARNA_NORMAL = new Color(110, 110, 110);
    private static final Color WARNA_ERROR = new Color(200, 30, 30);
    private static final Color WARNA_VALID = new Color(25, 135, 84);

    private final JComboBox<String> cmbTipe = new JComboBox<>(
            new String[] { "Penjualan (OUT)", "Pembelian (IN)" });
    private final JComboBox<Object> cmbPihak = new JComboBox<>();
    private final JComboBox<BengkelApp.Product> cmbBarang = new JComboBox<>();
    private final JSpinner spinJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));

    private final JLabel lblHarga = new JLabel("-");
    private final JLabel lblStok = new JLabel("-");
    private final JLabel notePihak = new JLabel();
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    private static final class BarisKeranjang {
        final BengkelApp.Product product;
        int jumlah;

        BarisKeranjang(BengkelApp.Product product, int jumlah) {
            this.product = product;
            this.jumlah = jumlah;
        }

        int harga(boolean pembelian) {
            return pembelian ? product.buyPrice : product.price;
        }

        int subtotal(boolean pembelian) {
            return harga(pembelian) * jumlah;
        }
    }

    private final List<BarisKeranjang> keranjang = new ArrayList<>();
    private boolean memuatPilihanPihak;
    private Object pihakTerakhir;
    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new String[] { "Kode", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal" }, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabelKeranjang = new JTable(modelKeranjang);

    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
            new String[] { "Tipe", "Pihak", "Barang", "Jumlah", "Harga", "Total" }, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabelRiwayat = new JTable(modelRiwayat);

    private final BengkelApp.User actor;

    public Transaksi(BengkelApp.User actor) {
        this.actor = actor;
        setTitle("Manajemen Transaksi - Sumber Lancar");
        setSize(860, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        panel.add(buatPanelInput(), BorderLayout.NORTH);
        panel.add(buatPanelTengah(), BorderLayout.CENTER);
        panel.add(buatPanelTombol(), BorderLayout.SOUTH);

        add(panel);

        cmbTipe.addActionListener(e -> {
            keranjang.clear();
            spinJumlah.setValue(1);
            muatPilihanPihak();
            perbaruiKeranjang();
        });
        cmbPihak.addActionListener(e -> pihakDipilihBerubah());
        cmbBarang.addActionListener(e -> perbaruiInfoBarang());
        cmbPihak.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof BengkelApp.User) {
                    BengkelApp.User user = (BengkelApp.User) value;
                    setText(user.name + " (" + user.username + ")");
                } else if (value != null) {
                    setText(value.toString());
                }
                return this;
            }
        });

        muatPilihanPihak();
        muatBarang();
        perbaruiInfoBarang();
        muatRiwayat();

        setVisible(true);
    }

    private JPanel buatPanelInput() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));

        panel.add(new JLabel("Tipe Transaksi"));
        panel.add(cmbTipe);

        panel.add(new JLabel("Pelanggan / Supplier"));
        JPanel pihakPanel = new JPanel(new BorderLayout(0, 2));
        notePihak.setFont(notePihak.getFont().deriveFont(Font.ITALIC, 11f));
        notePihak.setForeground(WARNA_NORMAL);
        pihakPanel.add(cmbPihak, BorderLayout.CENTER);
        pihakPanel.add(notePihak, BorderLayout.SOUTH);
        panel.add(pihakPanel);

        panel.add(new JLabel("Barang"));
        panel.add(cmbBarang);

        panel.add(new JLabel("Stok Tersedia"));
        lblStok.setFont(lblStok.getFont().deriveFont(Font.BOLD));
        panel.add(lblStok);

        panel.add(new JLabel("Harga Satuan (dari database)"));
        lblHarga.setFont(lblHarga.getFont().deriveFont(Font.BOLD));
        panel.add(lblHarga);

        panel.add(new JLabel("Jumlah"));
        panel.add(spinJumlah);

        return panel;
    }

    private JPanel buatPanelTengah() {
        JPanel tengah = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.weightx = 1;

        JPanel keranjangPanel = new JPanel(new BorderLayout(0, 4));
        keranjangPanel.setBorder(BorderFactory.createTitledBorder("Keranjang Barang (bisa beberapa barang)"));
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKeranjang.getTableHeader().setReorderingAllowed(false);
        keranjangPanel.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);

        JPanel aksiKeranjang = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnTambahBaris = new JButton("Tambah Barang ke Keranjang");
        JButton btnHapusBaris = new JButton("Hapus Barang Terpilih");
        aksiKeranjang.add(btnTambahBaris);
        aksiKeranjang.add(btnHapusBaris);
        aksiKeranjang.add(lblTotal);
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        keranjangPanel.add(aksiKeranjang, BorderLayout.SOUTH);

        c.gridy = 0;
        c.weighty = 1.2;
        tengah.add(keranjangPanel, c);

        JPanel riwayatPanel = new JPanel(new BorderLayout(0, 4));
        riwayatPanel.setBorder(BorderFactory.createTitledBorder("Riwayat Transaksi Tersimpan"));
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRiwayat.getTableHeader().setReorderingAllowed(false);
        riwayatPanel.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        c.gridy = 1;
        c.weighty = 1;
        tengah.add(riwayatPanel, c);

        btnTambahBaris.addActionListener(e -> tambahKeKeranjang());
        btnHapusBaris.addActionListener(e -> hapusDariKeranjang());

        return tengah;
    }

    private JPanel buatPanelTombol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnBuat = new JButton("Buat Transaksi");
        JButton btnKosongkan = new JButton("Kosongkan Keranjang");
        panel.add(btnKosongkan);
        panel.add(btnBuat);
        btnKosongkan.addActionListener(e -> kosongkanKeranjang());
        btnBuat.addActionListener(e -> simpanTransaksi());
        return panel;
    }

    private boolean pembelian() {
        return cmbTipe.getSelectedIndex() == 1;
    }

    private void muatPilihanPihak() {
        memuatPilihanPihak = true;
        try {
            cmbPihak.removeAllItems();
            cmbPihak.addItem("");
            try {
                if (pembelian()) {
                    for (BengkelApp.Supplier supplier : BengkelApp.getActiveSuppliers()) {
                        cmbPihak.addItem(supplier);
                    }
                } else {
                    for (BengkelApp.User user : BengkelApp.getUsers()) {
                        if (user.active && "CUSTOMER".equals(user.role)) {
                            cmbPihak.addItem(user);
                        }
                    }
                }
            } catch (SQLException ex) {
                pesanError(ex.getMessage(), "Gagal memuat data pihak");
            }

            cmbPihak.setSelectedIndex(0);

            boolean diriSendiri = !pembelian() && "CUSTOMER".equals(actor.role);
            cmbPihak.setEnabled(!diriSendiri);
            if (diriSendiri) {
                for (int i = 0; i < cmbPihak.getItemCount(); i++) {
                    Object item = cmbPihak.getItemAt(i);
                    if (item instanceof BengkelApp.User && ((BengkelApp.User) item).id == actor.id) {
                        cmbPihak.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } finally {
            pihakTerakhir = cmbPihak.getSelectedItem();
            memuatPilihanPihak = false;
        }
        cekPihak();
    }

    private void pihakDipilihBerubah() {
        if (memuatPilihanPihak) {
            return;
        }
        Object pihakBaru = cmbPihak.getSelectedItem();
        if (pihakTerakhir != pihakBaru && (pihakTerakhir instanceof BengkelApp.User
                || pihakTerakhir instanceof BengkelApp.Supplier)) {
            keranjang.clear();
            spinJumlah.setValue(1);
            perbaruiKeranjang();
        }
        pihakTerakhir = pihakBaru;
        cekPihak();
    }

    private void muatBarang() {
        BengkelApp.Product terpilih = barangTerpilih();
        cmbBarang.removeAllItems();
        try {
            for (BengkelApp.Product product : BengkelApp.getActiveProducts()) {
                cmbBarang.addItem(product);
                if (terpilih != null && product.id == terpilih.id) {
                    cmbBarang.setSelectedItem(product);
                }
            }
        } catch (SQLException ex) {
            pesanError(ex.getMessage(), "Gagal memuat barang");
        }
    }

    private BengkelApp.Product barangTerpilih() {
        return (BengkelApp.Product) cmbBarang.getSelectedItem();
    }

    private int idPihakTerpilih() {
        Object value = cmbPihak.getSelectedItem();
        if (value instanceof BengkelApp.Supplier) {
            return ((BengkelApp.Supplier) value).id;
        }
        if (value instanceof BengkelApp.User) {
            return ((BengkelApp.User) value).id;
        }
        return -1;
    }

    private void perbaruiInfoBarang() {
        BengkelApp.Product product = barangTerpilih();
        if (product == null) {
            lblStok.setText("-");
            lblHarga.setText("-");
            return;
        }
        boolean adaDiKeranjang = cariBaris(product.id) != null;
        int terjual = adaDiKeranjang ? cariBaris(product.id).jumlah : 0;
        lblStok.setText(product.stock + " unit" + (terjual > 0 ? " (" + terjual + " di keranjang)" : ""));
        lblHarga.setText("Rp " + (pembelian() ? product.buyPrice : product.price));
    }

    private BarisKeranjang cariBaris(int productId) {
        for (BarisKeranjang baris : keranjang) {
            if (baris.product.id == productId) {
                return baris;
            }
        }
        return null;
    }

    private void tambahKeKeranjang() {
        BengkelApp.Product product = barangTerpilih();
        int jumlah = (Integer) spinJumlah.getValue();

        if (product == null) {
            pesanError("Pilih barang dari database terlebih dahulu.", "Data belum lengkap");
            return;
        }
        BarisKeranjang baris = cariBaris(product.id);
        int totalDiminta = (baris == null ? 0 : baris.jumlah) + jumlah;

        if (!pembelian() && totalDiminta > product.stock) {
            pesanError("Stok \"" + product.name + "\" tidak cukup. Stok tersedia: " + product.stock
                    + (baris != null ? ", sudah di keranjang: " + baris.jumlah : ""),
                    "Stok tidak cukup");
            return;
        }

        if (baris == null) {
            keranjang.add(new BarisKeranjang(product, jumlah));
        } else {
            baris.jumlah = totalDiminta;
        }
        perbaruiKeranjang();
        spinJumlah.setValue(1);
    }

    private void hapusDariKeranjang() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) {
            pesanError("Pilih barang di keranjang yang ingin dihapus.", "Belum ada yang dipilih");
            return;
        }
        keranjang.remove(baris);
        perbaruiKeranjang();
    }

    private void kosongkanKeranjang() {
        keranjang.clear();
        perbaruiKeranjang();
    }

    private void perbaruiKeranjang() {
        modelKeranjang.setRowCount(0);
        int total = 0;
        for (BarisKeranjang baris : keranjang) {
            modelKeranjang.addRow(new Object[] {
                    baris.product.code,
                    baris.product.name,
                    baris.jumlah,
                    baris.harga(pembelian()),
                    baris.subtotal(pembelian())
            });
            total += baris.subtotal(pembelian());
        }
        lblTotal.setText("Total: Rp " + total);
        perbaruiInfoBarang();
    }

    private boolean cekPihak() {
        if (!pembelian() && "CUSTOMER".equals(actor.role)) {
            notePihak.setText("✓ Pesanan atas nama sendiri");
            notePihak.setForeground(WARNA_VALID);
            return true;
        }
        boolean valid = idPihakTerpilih() > 0;
        String jenis = pembelian() ? "Supplier" : "Pelanggan";
        notePihak.setText(valid ? "✓ " + jenis + " dipilih"
                : "Pilih " + jenis.toLowerCase() + " dari database");
        notePihak.setForeground(valid ? WARNA_VALID : WARNA_ERROR);
        return valid;
    }

    private void simpanTransaksi() {
        if (!cekPihak()) {
            pesanError("Pilih pelanggan/supplier dari database terlebih dahulu.", "Data belum lengkap");
            return;
        }
        if (keranjang.isEmpty()) {
            pesanError("Tambahkan minimal satu barang ke keranjang.", "Keranjang kosong");
            return;
        }
        String tipe = pembelian() ? "IN" : "OUT";
        int pihakId = idPihakTerpilih();

        List<BengkelApp.ItemTransaksi> items = new ArrayList<>();
        for (BarisKeranjang baris : keranjang) {
            items.add(new BengkelApp.ItemTransaksi(baris.product.id, baris.jumlah));
        }

        try {
            String noFaktur = BengkelApp.createTransaction(actor, tipe, pihakId, items);
            muatRiwayat();
            muatBarang();
            kosongkanKeranjang();
            JOptionPane.showMessageDialog(this,
                    "Transaksi berhasil disimpan: " + noFaktur + "\nJumlah jenis barang: " + items.size());
        } catch (SQLException ex) {
            pesanError(ex.getMessage(), "Gagal menyimpan transaksi");
        }
    }

    private void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        try {
            for (Object[] row : BengkelApp.getTransactionRows()) {
                modelRiwayat.addRow(row);
            }
        } catch (SQLException ex) {
            pesanError(ex.getMessage(), "Gagal memuat transaksi");
        }
    }

    private void pesanError(String pesan, String judul) {
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}
