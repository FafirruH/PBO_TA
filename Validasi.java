import javax.swing.*;
import java.awt.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public final class Validasi {

    public static final Color WARNA_PETUNJUK = new Color(110, 110, 110);
    public static final Color WARNA_ERROR = new Color(200, 30, 30);
    public static final Color WARNA_VALID = new Color(25, 135, 84);

    public static final String POLA_USERNAME = "(?i)[A-Za-z0-9]{0,50}";
    public static final String POLA_NAMA = "(?i)[A-Za-z ]{0,100}";
    public static final String POLA_TELEPON = "[0-9+()\\-. ]{0,20}";
    public static final String POLA_ALAMAT = "[^\\n]{0,500}";
    public static final String POLA_HARGA = "\\d{0,9}";
    public static final String POLA_TEKS = "[^\\n]{0,100}";

    public static final int MAX_USERNAME = 50;
    public static final int MAX_NAMA = 100;
    public static final int MAX_TELEPON = 20;
    public static final int MAX_ALAMAT = 500;
    public static final int MAX_HARGA = 9;

    private Validasi() {
    }

    public static void pasang(JTextField kotak, String pola, int maksPanjang) {
        pasang(kotak, pola, maksPanjang, null);
    }

    public static void pasang(JTextField kotak, String pola, int maksPanjang, Runnable saatDitolak) {
        AbstractDocument dokumen = (AbstractDocument) kotak.getDocument();
        dokumen.setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String teks, AttributeSet atribut)
                    throws BadLocationException {
                ubah(fb, offset, 0, teks, atribut);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int panjang, String teks, AttributeSet atribut)
                    throws BadLocationException {
                ubah(fb, offset, panjang, teks, atribut);
            }

            private void ubah(FilterBypass fb, int offset, int panjang, String teks, AttributeSet atribut)
                    throws BadLocationException {
                String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
                int akhir = Math.min(offset + panjang, lama.length());
                String baru = lama.substring(0, offset) + (teks == null ? "" : teks) + lama.substring(akhir);

                if (baru.length() <= maksPanjang && baru.matches(pola)) {
                    fb.replace(offset, panjang, teks, atribut);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                    if (saatDitolak != null) {
                        saatDitolak.run();
                    }
                }
            }
        });
    }

    public static void pasangUsername(JTextField kotak) {
        pasang(kotak, POLA_USERNAME, MAX_USERNAME);
    }

    public static void pasangNama(JTextField kotak) {
        pasang(kotak, POLA_NAMA, MAX_NAMA);
    }

    public static void pasangTelepon(JTextField kotak) {
        pasang(kotak, POLA_TELEPON, MAX_TELEPON);
    }

    public static void pasangAlamat(JTextField kotak) {
        pasang(kotak, POLA_ALAMAT, MAX_ALAMAT);
    }

    public static void pasangHarga(JTextField kotak) {
        pasang(kotak, POLA_HARGA, MAX_HARGA);
    }

    public static void pasangTeks(JTextField kotak) {
        pasang(kotak, POLA_TEKS, MAX_NAMA);
    }

    public static String cekUsername(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Username wajib diisi.";
        if (v.length() < 3 || v.length() > MAX_USERNAME) return "Username harus 3-50 huruf/angka.";
        if (!v.matches("(?i)[A-Za-z0-9]+")) return "Username hanya boleh huruf dan angka, tanpa spasi.";
        return "";
    }

    public static String cekNama(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Nama wajib diisi.";
        if (v.length() < 3 || v.length() > MAX_NAMA) return "Nama harus 3-100 huruf.";
        if (!v.matches("(?i)[A-Za-z ]+")) return "Nama hanya boleh huruf dan spasi.";
        return "";
    }

    public static String cekTelepon(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Telepon wajib diisi.";
        if (v.length() > MAX_TELEPON) return "Telepon maksimal 20 karakter.";
        String angka = v.replaceAll("[\\s\\-().+]", "");
        if (!angka.matches("(08|62)[0-9]{8,13}")) return "Telepon harus diawali 08/62 dan terdiri dari 10-15 digit.";
        return "";
    }

    public static String cekAlamat(String value, boolean wajib) {
        String v = value == null ? "" : value.trim();
        if (wajib && v.isEmpty()) return "Alamat wajib diisi.";
        if (v.length() > MAX_ALAMAT) return "Alamat maksimal 500 karakter.";
        return "";
    }

    public static String cekAlamat(String value) {
        return cekAlamat(value, false);
    }

    public static String cekPassword(String value, boolean wajib) {
        String v = value == null ? "" : value;
        if (v.isEmpty()) return wajib ? "Password wajib diisi." : "";
        if (v.length() < 8) return "Password minimal 8 karakter.";
        return "";
    }

    public static String cekHarga(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Harga wajib diisi.";
        if (!v.matches("\\d{1,9}")) return "Harga harus angka bulat, maksimal 9 digit.";
        return "";
    }

    public static String cekNamaBarang(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Nama barang wajib diisi.";
        if (v.length() < 3) return "Nama barang minimal 3 karakter.";
        if (v.length() > MAX_NAMA) return "Nama barang maksimal 100 karakter.";
        if (!v.matches("(?s).*[A-Za-z].*")) return "Nama barang harus mengandung huruf.";
        return "";
    }

    public static void aturCatatan(JLabel note, String value, String error,
            String petunjuk, String benar) {
        boolean kosong = value == null || value.isEmpty();
        note.setText(kosong ? petunjuk : error.isEmpty() ? benar : "* " + error);
        note.setForeground(kosong ? WARNA_PETUNJUK : error.isEmpty() ? WARNA_VALID : WARNA_ERROR);
    }

    public static boolean tampilkanNote(JLabel note, String isi, String error,
            String petunjuk, String salah, String benar) {
        boolean kosong = isi == null || isi.isEmpty();
        note.setText(kosong ? petunjuk : error.isEmpty() ? benar : "* " + salah);
        note.setForeground(kosong ? WARNA_PETUNJUK : error.isEmpty() ? WARNA_VALID : WARNA_ERROR);
        return !kosong && error.isEmpty();
    }

    public static void showError(JFrame frame, String pesan, String judul) {
        JOptionPane.showMessageDialog(frame, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }
}
