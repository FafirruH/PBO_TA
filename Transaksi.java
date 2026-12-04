import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class Transaksi extends JFrame {

    private static final Color WARNA_NORMAL = new Color(110, 110, 110);
    private static final Color WARNA_ERROR = new Color(200, 30, 30);
    private static final Color WARNA_VALID = new Color(25, 135, 84);

    JComboBox<String> txtPihak = new JComboBox<>(
        new String[]{"", "A", "B", "C", "D"}
    );
    JTextField txtBarang = new JTextField();
    JTextField txtJumlah = new JTextField();
    JTextField txtHarga = new JTextField();
    private final JLabel noteBarang = new JLabel("Wajib diisi");
    private final JLabel noteJumlah = new JLabel("Angka bulat lebih dari 0");
    private final JLabel noteHarga = new JLabel("Angka bulat minimal 0");

    JComboBox<String> cmbTipe = new JComboBox<>(
        new String[]{"Penjualan (OUT)", "Pembelian (IN)"}
    );

    DefaultTableModel model;
    JTable tabel;

    private static void pasangLiveCheck(JTextField field, Runnable aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        });
    }

    private JPanel buatInputDenganNote(JTextField field, JLabel note) {
        JPanel inputPanel = new JPanel(new BorderLayout(0, 2));
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f));
        note.setForeground(WARNA_NORMAL);
        inputPanel.add(field, BorderLayout.CENTER);
        inputPanel.add(note, BorderLayout.SOUTH);
        return inputPanel;
    }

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
        panel.add(buatInputDenganNote(txtBarang, noteBarang));

        panel.add(new JLabel("Jumlah"));
        panel.add(buatInputDenganNote(txtJumlah, noteJumlah));

        panel.add(new JLabel("Harga Satuan"));
        panel.add(buatInputDenganNote(txtHarga, noteHarga));

        JButton btnTambah = new JButton("Buat Transaksi");
        JButton btnClear = new JButton("Clear");

        panel.add(btnTambah);
        panel.add(btnClear);

        pasangLiveCheck(txtBarang, this::cekBarang);
        pasangLiveCheck(txtJumlah, this::cekJumlah);
        pasangLiveCheck(txtHarga, this::cekHarga);
        txtPihak.addActionListener(e -> cekPihak(true));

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
            String barang = txtBarang.getText().trim();
            valid &= cekPihak(true);
            valid &= cekBarang(true);
            valid &= cekJumlah(true);
            valid &= cekHarga(true);

            if (!valid) {
                return;
            }

            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            int harga = Integer.parseInt(txtHarga.getText().trim());
            long total = (long) jumlah * harga;

            model.addRow(new Object[]{
                tipe, pihak, barang, jumlah, harga, total
            });

            clearForm();
        });

        btnClear.addActionListener(e -> clearForm());

        setVisible(true);
    }

    private boolean cekPihak(boolean tampilkanError) {
        boolean valid = txtPihak.getSelectedIndex() != 0;
        if (valid) {
            txtPihak.setBorder(BorderFactory.createLineBorder(WARNA_VALID));
        } else if (tampilkanError) {
            txtPihak.setBorder(BorderFactory.createLineBorder(WARNA_ERROR, 2));
        } else {
            txtPihak.setBorder(UIManager.getBorder("ComboBox.border"));
        }
        return valid;
    }

    private boolean cekBarang() {
        return cekBarang(false);
    }

    private boolean cekBarang(boolean tampilkanError) {
        String barang = txtBarang.getText().trim();
        boolean valid = !barang.isEmpty();
        aturFeedback(txtBarang, noteBarang, barang.isEmpty() && !tampilkanError, valid,
                "Wajib diisi", "Nama barang wajib diisi", "✓ Nama barang valid");
        return valid;
    }

    private boolean cekJumlah() {
        return cekJumlah(false);
    }

    private boolean cekJumlah(boolean tampilkanError) {
        String jumlah = txtJumlah.getText().trim();
        if (jumlah.isEmpty()) {
            aturFeedback(txtJumlah, noteJumlah, !tampilkanError, false,
                    "Angka bulat lebih dari 0", "Jumlah wajib diisi", "");
            return false;
        }
        try {
            boolean valid = Integer.parseInt(jumlah) > 0;
            aturFeedback(txtJumlah, noteJumlah, false, valid,
                    "", valid ? "" : "Jumlah harus lebih dari 0",
                    "✓ Jumlah valid");
            return valid;
        } catch (NumberFormatException ex) {
            aturFeedback(txtJumlah, noteJumlah, false, false,
                    "", "Harus berupa angka bulat lebih dari 0", "");
            return false;
        }
    }

    private boolean cekHarga() {
        return cekHarga(false);
    }

    private boolean cekHarga(boolean tampilkanError) {
        String harga = txtHarga.getText().trim();
        if (harga.isEmpty()) {
            aturFeedback(txtHarga, noteHarga, !tampilkanError, false,
                    "Angka bulat minimal 0", "Harga wajib diisi", "");
            return false;
        }
        try {
            boolean valid = Integer.parseInt(harga) >= 0;
            aturFeedback(txtHarga, noteHarga, false, valid,
                    "", valid ? "" : "Harga tidak boleh negatif", "✓ Harga valid");
            return valid;
        } catch (NumberFormatException ex) {
            aturFeedback(txtHarga, noteHarga, false, false,
                    "", "Harus berupa angka bulat minimal 0", "");
            return false;
        }
    }

    private void aturFeedback(JTextField field, JLabel note, boolean kosong,
            boolean valid, String petunjuk, String salah, String benar) {
        note.setText(kosong ? petunjuk : valid ? benar : "* " + salah);
        note.setForeground(kosong ? WARNA_NORMAL : valid ? WARNA_VALID : WARNA_ERROR);
        field.setBorder(kosong
                ? UIManager.getBorder("TextField.border")
                : BorderFactory.createLineBorder(valid ? WARNA_VALID : WARNA_ERROR));
    }

    void clearForm() {
        txtPihak.setSelectedIndex(0);
        txtPihak.setBorder(UIManager.getBorder("ComboBox.border"));

        txtBarang.setText("");
        txtJumlah.setText("");
        txtHarga.setText("");
        cekBarang();
        cekJumlah();
        cekHarga();
    }

    public static void main(String[] args) {
        new Transaksi();
    }
}