import java.awt.*;
import java.sql.SQLException;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Transaksi extends JFrame {
    private final BengkelApp.User actor;
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"Penjualan (OUT)", "Pembelian (IN)"});
    private final JComboBox<Object> cmbPihak = new JComboBox<>();
    private final JComboBox<BengkelApp.Product> cmbBarang = new JComboBox<>();
    private final JSpinner spinJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JLabel lblHarga = new JLabel("-"), lblStok = new JLabel("-"), notePihak = new JLabel(), lblTotal = new JLabel("Total: Rp 0");

    private static class BarisKeranjang {
        BengkelApp.Product product;
        int jumlah;
        BarisKeranjang(BengkelApp.Product p, int j) { product = p; jumlah = j; }
        int harga(boolean beli) { return beli ? product.buyPrice : product.price; }
    }

    private final java.util.List<BarisKeranjang> keranjang = new ArrayList<>();
    private boolean memuatPihak;
    private Object pihakTerakhir;
    private final DefaultTableModel modelKeranjang = model("Kode", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal");
    private final DefaultTableModel modelRiwayat = model("Tipe", "Pihak", "Barang", "Jumlah", "Harga", "Total");
    private final JTable tabelKeranjang = new JTable(modelKeranjang), tabelRiwayat = new JTable(modelRiwayat);

    private static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    public Transaksi(BengkelApp.User actor) {
        this.actor = actor;
        setTitle("Manajemen Transaksi - Sumber Lancar");
        setSize(860, 720);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel utama = new JPanel(new BorderLayout(8, 8));
        utama.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        utama.add(panelInput(), BorderLayout.NORTH);
        utama.add(panelTengah(), BorderLayout.CENTER);
        utama.add(panelTombol(), BorderLayout.SOUTH);
        add(utama);

        cmbTipe.addActionListener(e -> {
            keranjang.clear(); spinJumlah.setValue(1);
            muatPilihanPihak(); perbaruiKeranjang();
        });
        cmbPihak.addActionListener(e -> pihakBerubah());
        cmbBarang.addActionListener(e -> perbaruiInfoBarang());
        cmbPihak.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof BengkelApp.User) {
                    BengkelApp.User u = (BengkelApp.User) value;
                    setText(u.name + " (" + u.username + ")");
                }
                return this;
            }
        });

        muatPilihanPihak(); muatBarang(); muatRiwayat();
        setVisible(true);
    }

    private boolean pembelian() { return cmbTipe.getSelectedIndex() == 1; }

    private JPanel panelInput() {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 6));
        tambahBaris(p, "Tipe Transaksi", cmbTipe);
        notePihak.setFont(notePihak.getFont().deriveFont(Font.ITALIC, 11f));
        JPanel pihak = new JPanel(new BorderLayout(0, 2));
        pihak.add(cmbPihak); pihak.add(notePihak, BorderLayout.SOUTH);
        tambahBaris(p, "Pelanggan / Supplier", pihak);
        tambahBaris(p, "Barang", cmbBarang);
        tambahBaris(p, "Stok Tersedia", lblStok);
        tambahBaris(p, "Harga Satuan", lblHarga);
        tambahBaris(p, "Jumlah", spinJumlah);
        return p;
    }

    private void tambahBaris(JPanel panel, String label, Component input) {
        panel.add(new JLabel(label)); panel.add(input);
    }

    private JPanel panelTengah() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKeranjang.getTableHeader().setReorderingAllowed(false);
        tabelRiwayat.getTableHeader().setReorderingAllowed(false);

        JPanel keranjangPanel = new JPanel(new BorderLayout(0, 4));
        keranjangPanel.setBorder(BorderFactory.createTitledBorder("Keranjang Barang"));
        keranjangPanel.add(new JScrollPane(tabelKeranjang));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton tambah = new JButton("Tambah Barang"), hapus = new JButton("Hapus Barang");
        aksi.add(tambah); aksi.add(hapus); aksi.add(lblTotal);
        keranjangPanel.add(aksi, BorderLayout.SOUTH);
        tambah.addActionListener(e -> tambahKeKeranjang());
        hapus.addActionListener(e -> hapusDariKeranjang());

        JPanel riwayatPanel = new JPanel(new BorderLayout());
        riwayatPanel.setBorder(BorderFactory.createTitledBorder("Riwayat Transaksi Tersimpan"));
        riwayatPanel.add(new JScrollPane(tabelRiwayat));
        p.add(keranjangPanel); p.add(riwayatPanel);
        return p;
    }

    private JPanel panelTombol() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton kosongkan = new JButton("Kosongkan Keranjang"), simpan = new JButton("Buat Transaksi");
        p.add(kosongkan); p.add(simpan);
        kosongkan.addActionListener(e -> { keranjang.clear(); perbaruiKeranjang(); });
        simpan.addActionListener(e -> simpanTransaksi());
        return p;
    }

    private void muatPilihanPihak() {
        memuatPihak = true;
        try {
            cmbPihak.removeAllItems(); cmbPihak.addItem("");
            if (pembelian()) {
                for (BengkelApp.Supplier s : BengkelApp.getActiveSuppliers()) cmbPihak.addItem(s);
            } else {
                for (BengkelApp.User u : BengkelApp.getUsers())
                    if (u.active && "CUSTOMER".equals(u.role)) cmbPihak.addItem(u);
            }
            boolean sendiri = !pembelian() && "CUSTOMER".equals(actor.role);
            cmbPihak.setEnabled(!sendiri);
            if (sendiri) for (int i = 0; i < cmbPihak.getItemCount(); i++) {
                Object item = cmbPihak.getItemAt(i);
                if (item instanceof BengkelApp.User && ((BengkelApp.User) item).id == actor.id) {
                    cmbPihak.setSelectedIndex(i); break;
                }
            }
        } catch (SQLException ex) {
            pesanError(ex.getMessage(), "Gagal memuat data pihak");
        } finally {
            pihakTerakhir = cmbPihak.getSelectedItem(); memuatPihak = false;
        }
        cekPihak();
    }

    private void pihakBerubah() {
        if (memuatPihak) return;
        Object baru = cmbPihak.getSelectedItem();
        if (pihakTerakhir != baru && (pihakTerakhir instanceof BengkelApp.User || pihakTerakhir instanceof BengkelApp.Supplier)) {
            keranjang.clear(); spinJumlah.setValue(1); perbaruiKeranjang();
        }
        pihakTerakhir = baru; cekPihak();
    }

    private void muatBarang() {
        BengkelApp.Product sebelumnya = barangTerpilih();
        cmbBarang.removeAllItems();
        try {
            for (BengkelApp.Product p : BengkelApp.getActiveProducts()) {
                cmbBarang.addItem(p);
                if (sebelumnya != null && p.id == sebelumnya.id) cmbBarang.setSelectedItem(p);
            }
        } catch (SQLException ex) { pesanError(ex.getMessage(), "Gagal memuat barang"); }
        perbaruiInfoBarang();
    }

    private BengkelApp.Product barangTerpilih() { return (BengkelApp.Product) cmbBarang.getSelectedItem(); }

    private int idPihakTerpilih() {
        Object pihak = cmbPihak.getSelectedItem();
        if (pihak instanceof BengkelApp.User) return ((BengkelApp.User) pihak).id;
        if (pihak instanceof BengkelApp.Supplier) return ((BengkelApp.Supplier) pihak).id;
        return -1;
    }

    private BarisKeranjang cariBaris(int id) {
        for (BarisKeranjang b : keranjang) if (b.product.id == id) return b;
        return null;
    }

    private void perbaruiInfoBarang() {
        BengkelApp.Product p = barangTerpilih();
        if (p == null) { lblStok.setText("-"); lblHarga.setText("-"); return; }
        BarisKeranjang b = cariBaris(p.id);
        lblStok.setText(p.stock + " unit" + (b == null ? "" : " (" + b.jumlah + " di keranjang)"));
        lblHarga.setText("Rp " + (pembelian() ? p.buyPrice : p.price));
    }

    private void tambahKeKeranjang() {
        BengkelApp.Product p = barangTerpilih();
        if (p == null) { pesanError("Pilih barang terlebih dahulu.", "Data belum lengkap"); return; }
        int jumlah = (Integer) spinJumlah.getValue();
        BarisKeranjang b = cariBaris(p.id);
        int total = jumlah + (b == null ? 0 : b.jumlah);
        if (!pembelian() && total > p.stock) {
            pesanError("Stok " + p.name + " tidak cukup. Tersedia: " + p.stock, "Stok tidak cukup"); return;
        }
        if (b == null) keranjang.add(new BarisKeranjang(p, jumlah)); else b.jumlah = total;
        spinJumlah.setValue(1); perbaruiKeranjang();
    }

    private void hapusDariKeranjang() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) { pesanError("Pilih barang yang ingin dihapus.", "Belum ada pilihan"); return; }
        keranjang.remove(baris); perbaruiKeranjang();
    }

    private void perbaruiKeranjang() {
        modelKeranjang.setRowCount(0);
        int total = 0;
        for (BarisKeranjang b : keranjang) {
            int harga = b.harga(pembelian()), subtotal = harga * b.jumlah;
            modelKeranjang.addRow(new Object[]{b.product.code, b.product.name, b.jumlah, harga, subtotal});
            total += subtotal;
        }
        lblTotal.setText("Total: Rp " + total); perbaruiInfoBarang();
    }

    private boolean cekPihak() {
        if (!pembelian() && "CUSTOMER".equals(actor.role)) {
            notePihak.setText("✓ Pesanan atas nama sendiri"); notePihak.setForeground(new Color(25, 135, 84));
            return true;
        }
        boolean valid = idPihakTerpilih() > 0;
        String jenis = pembelian() ? "Supplier" : "Pelanggan";
        notePihak.setText(valid ? "✓ " + jenis + " dipilih" : "Pilih " + jenis.toLowerCase() + " dari database");
        notePihak.setForeground(valid ? new Color(25, 135, 84) : new Color(200, 30, 30));
        return valid;
    }

    private void simpanTransaksi() {
        if (!cekPihak()) { pesanError("Pilih pelanggan/supplier terlebih dahulu.", "Data belum lengkap"); return; }
        if (keranjang.isEmpty()) { pesanError("Tambahkan barang ke keranjang.", "Keranjang kosong"); return; }
        java.util.List<BengkelApp.ItemTransaksi> items = new ArrayList<>();
        for (BarisKeranjang b : keranjang) items.add(new BengkelApp.ItemTransaksi(b.product.id, b.jumlah));
        try {
            String faktur = BengkelApp.createTransaction(actor, pembelian() ? "IN" : "OUT", idPihakTerpilih(), items);
            muatRiwayat(); muatBarang(); keranjang.clear(); perbaruiKeranjang();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan: " + faktur);
        } catch (SQLException ex) { pesanError(ex.getMessage(), "Gagal menyimpan transaksi"); }
    }

    private void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        try { for (Object[] row : BengkelApp.getTransactionRows()) modelRiwayat.addRow(row); }
        catch (SQLException ex) { pesanError(ex.getMessage(), "Gagal memuat transaksi"); }
    }

    private void pesanError(String pesan, String judul) {
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegister::tampilkan);
    }
}
