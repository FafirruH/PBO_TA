import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Transaksi extends JFrame {

    JComboBox<String> txtPihak = new JComboBox<>(
        new String[]{"", "A", "B", "C", "D"}
    );
    JTextField txtBarang = new JTextField();
    JTextField txtJumlah = new JTextField();
    JTextField txtHarga = new JTextField();

    JComboBox<String> cmbTipe = new JComboBox<>(
        new String[]{"Penjualan (OUT)", "Pembelian (IN)"}
    );

    DefaultTableModel model;
    JTable tabel;

    public Transaksi() {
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

        setupFieldReset(txtBarang);
        setupFieldReset(txtJumlah);
        setupFieldReset(txtHarga);

        txtPihak.addActionListener(e -> {
            if (txtPihak.getSelectedIndex() != 0) {
                txtPihak.setBorder(UIManager.getBorder("ComboBox.border"));
            }
        });

        model = new DefaultTableModel(
            new String[]{"Tipe", "Pihak", "Barang", "Jumlah", "Harga", "Total"}, 0
        );

        tabel = new JTable(model);

        add(panel, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnTambah.addActionListener(e -> {
            boolean valid = true;

            String tipe = cmbTipe.getSelectedItem().toString();
            String pihak = txtPihak.getSelectedItem().toString();
            String barang = isErrorState(txtBarang) ? "" : txtBarang.getText().trim();
            String strJumlah = isErrorState(txtJumlah) ? "" : txtJumlah.getText().trim();
            String strHarga = isErrorState(txtHarga) ? "" : txtHarga.getText().trim();

            int jumlah = 0;
            int harga = 0;

            if (txtPihak.getSelectedIndex() == 0) {
                txtPihak.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                valid = false;
            }

            if (barang.isEmpty()) {
                setFieldError(txtBarang, "Nama barang wajib diisi!");
                valid = false;
            }

            if (strJumlah.isEmpty()) {
                setFieldError(txtJumlah, "Jumlah wajib diisi!");
                valid = false;
            } else {
                try {
                    jumlah = Integer.parseInt(strJumlah);
                    if (jumlah <= 0) {
                        setFieldError(txtJumlah, "Tolong kalau masukiin angka dipikir dlu");
                        valid = false;
                    }
                } catch (NumberFormatException ex) {
                    setFieldError(txtJumlah, "Harus berupa angka!");
                    valid = false;
                }
            }

            if (strHarga.isEmpty()) {
                setFieldError(txtHarga, "Harga wajib diisi!");
                valid = false;
            } else {
                try {
                    harga = Integer.parseInt(strHarga);
                    if (harga < 0) {
                        setFieldError(txtHarga, "Gagboleh utang mas");
                        valid = false;
                    }
                } catch (NumberFormatException ex) {
                    setFieldError(txtHarga, "Harus berupa angka!");
                    valid = false;
                }
            }

            if (!valid) {
                return;
            }

            int total = jumlah * harga;

            model.addRow(new Object[]{
                tipe, pihak, barang, jumlah, harga, total
            });

            clearForm();
        });

        btnClear.addActionListener(e -> clearForm());

        setVisible(true);
    }

    void setFieldError(JTextField field, String pesan) {
        field.setText(pesan);
        field.setForeground(Color.RED);
        field.setBorder(BorderFactory.createLineBorder(Color.RED));
    }

    boolean isErrorState(JTextField field) {
        return field.getForeground().equals(Color.RED);
    }

    void resetFieldStyle(JTextField field) {
        if (isErrorState(field)) {
            field.setText("");
            field.setForeground(Color.BLACK);
            field.setBorder(UIManager.getBorder("TextField.border"));
        }
    }

    void setupFieldReset(JTextField field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                resetFieldStyle(field);
            }
        });
    }

    void clearForm() {
        txtPihak.setSelectedIndex(0);
        txtPihak.setBorder(UIManager.getBorder("ComboBox.border"));

        for (JTextField f : new JTextField[]{txtBarang, txtJumlah, txtHarga}) {
            f.setText("");
            f.setForeground(Color.BLACK);
            f.setBorder(UIManager.getBorder("TextField.border"));
        }
    }

    public static void main(String[] args) {
        new Transaksi();
    }
}