import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class DaftarPelanggan {
    private static int selectedRow = -1;

    private static boolean isValidNoWA(String noWA) {
        return noWA.matches("^(08|628)[0-9]{8,12}$");
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setSize(700, 520);
        frame.setTitle("Aplikasi Daftar Pelanggan");
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLayout(null);

        JLabel lblNoWA = new JLabel("No WhatsApp");
        lblNoWA.setBounds(40, 30, 110, 30);
        frame.add(lblNoWA);

        JLabel lblNama = new JLabel("Nama");
        lblNama.setBounds(40, 72, 110, 30);
        frame.add(lblNama);

        JLabel lblAlamat = new JLabel("Alamat");
        lblAlamat.setBounds(40, 114, 110, 30);
        frame.add(lblAlamat);

        JTextField txtNoWA = new JTextField();
        txtNoWA.setBounds(155, 30, 505, 30);
        frame.add(txtNoWA);

        JTextField txtNama = new JTextField();
        txtNama.setBounds(155, 72, 505, 30);
        frame.add(txtNama);

        JTextField txtAlamat = new JTextField();
        txtAlamat.setBounds(155, 114, 505, 30);
        frame.add(txtAlamat);

        JButton btnCreate = new JButton("Create");
        JButton btnEdit = new JButton("Edit");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        btnEdit.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setEnabled(false);

        btnCreate.setBounds(40, 165, 195, 36);
        btnEdit.setBounds(252, 165, 196, 36);
        btnUpdate.setBounds(252, 165, 196, 36);
        btnDelete.setBounds(465, 165, 195, 36);

        frame.add(btnCreate);
        frame.add(btnEdit);
        frame.add(btnUpdate);
        frame.add(btnDelete);

        String[] kolom = { "No WhatsApp", "Nama", "Alamat" };
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(190);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(290);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBounds(40, 225, 620, 220);
        frame.add(scrollPane);

        btnCreate.addActionListener(e -> {
            String noWA = txtNoWA.getText().trim();
            String nama = txtNama.getText().trim();
            String alamat = txtAlamat.getText().trim();

            if (noWA.isEmpty() || nama.isEmpty() || alamat.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No WhatsApp, Nama, dan Alamat harus diisi!");
                return;
            }

            if (!isValidNoWA(noWA)) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Format No WhatsApp tidak valid!\nGunakan awalan 08 atau 628 (10-14 digit angka, tanpa spasi/tanda hubung).",
                        "Peringatan Validasi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            model.addRow(new Object[] { noWA, nama, alamat });
            txtNoWA.setText("");
            txtNama.setText("");
            txtAlamat.setText("");
        });

        btnEdit.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris pada tabel terlebih dahulu!");
                return;
            }

            selectedRow = row;
            txtNoWA.setText(model.getValueAt(row, 0).toString());
            txtNama.setText(model.getValueAt(row, 1).toString());
            txtAlamat.setText(model.getValueAt(row, 2).toString());

            btnCreate.setEnabled(false);
            btnEdit.setVisible(false);
            btnUpdate.setVisible(true);
            btnDelete.setEnabled(true);
        });

        btnUpdate.addActionListener(e -> {
            if (selectedRow == -1)
                return;

            String noWA = txtNoWA.getText().trim();
            String nama = txtNama.getText().trim();
            String alamat = txtAlamat.getText().trim();

            if (noWA.isEmpty() || nama.isEmpty() || alamat.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No WhatsApp, Nama, dan Alamat harus diisi!");
                return;
            }

            if (!isValidNoWA(noWA)) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Format No WhatsApp tidak valid!\nGunakan awalan 08 atau 628 (10-14 digit angka, tanpa spasi/tanda hubung).",
                        "Peringatan Validasi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            model.setValueAt(noWA, selectedRow, 0);
            model.setValueAt(nama, selectedRow, 1);
            model.setValueAt(alamat, selectedRow, 2);

            txtNoWA.setText("");
            txtNama.setText("");
            txtAlamat.setText("");

            btnCreate.setEnabled(true);
            btnUpdate.setVisible(false);
            btnEdit.setVisible(true);
            btnDelete.setEnabled(false);
            selectedRow = -1;
            tabel.clearSelection();
        });

        btnDelete.addActionListener(e -> {
            if (selectedRow == -1)
                return;

            model.removeRow(selectedRow);

            txtNoWA.setText("");
            txtNama.setText("");
            txtAlamat.setText("");

            btnCreate.setEnabled(true);
            btnUpdate.setVisible(false);
            btnEdit.setVisible(true);
            btnDelete.setEnabled(false);
            selectedRow = -1;
        });

        frame.setVisible(true);
    }
}