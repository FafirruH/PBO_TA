import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AplikasiTransaksiGUI extends JFrame {

    JTextField txtPihak = new JTextField();
    JTextField txtBarang = new JTextField();
    JTextField txtJumlah = new JTextField();
    JTextField txtHarga = new JTextField();

    JComboBox<String> cmbTipe = new JComboBox<>(
        new String[]{"Penjualan (OUT)", "Pembelian (IN)"}
    );

    DefaultTableModel model;
    JTable tabel;

    public AplikasiTransaksiGUI() {
        setTitle("Manajemen Transaksi - Sumber Lancar");
        setSize(700, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(new JLabel("Tipe Transaksi"));
        panel.add(cmbTipe);

        panel.add(new JLabel("Pelanggan / Supplier"));
        panel.add(txtPihak);

        panel.add(new JLabel("Nama Barang"));
        panel.add(txtBarang);

        panel.add(new JLabel("Jumlah"));
        panel.add(txtJumlah);

        panel.add(new JLabel("Harga Satuan"));
        panel.add(txtHarga);

        JButton btnTambah = new JButton("Buat Transaksi");
        JButton btnClear = new JButton("Clear");

        panel.add(btnTambah);
        panel.add(btnClear);

        model = new DefaultTableModel(
            new String[]{"Tipe", "Pihak", "Barang", "Jumlah", "Harga", "Total"}, 0
        );

        tabel = new JTable(model);

        add(panel, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnTambah.addActionListener(e -> {
            try {
                String tipe = cmbTipe.getSelectedItem().toString();
                String pihak = txtPihak.getText();
                String barang = txtBarang.getText();
                int jumlah = Integer.parseInt(txtJumlah.getText());
                int harga = Integer.parseInt(txtHarga.getText());

                if (pihak.isEmpty() || barang.isEmpty()
                        || jumlah <= 0 || harga < 0) {
                    JOptionPane.showMessageDialog(this, "Data tidak valid!");
                    return;
                }

                int total = jumlah * harga;

                model.addRow(new Object[]{
                    tipe, pihak, barang, jumlah, harga, total
                });

                clearForm();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Jumlah dan harga harus berupa angka!");
            }
        });

        btnClear.addActionListener(e -> clearForm());

        setVisible(true);
    }

    void clearForm() {
        txtPihak.setText("");
        txtBarang.setText("");
        txtJumlah.setText("");
        txtHarga.setText("");
    }

    public static void main(String[] args) {
        new AplikasiTransaksiGUI();
    }
}