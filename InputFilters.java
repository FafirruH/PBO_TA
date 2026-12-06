import java.util.function.IntPredicate;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

final class InputFilters {
    private InputFilters() {
    }

    static void digits(JTextField field, int maxLength) {
        install(field, maxLength, character -> character >= '0' && character <= '9');
    }

    static void username(JTextField field) {
        install(field, 50, character -> character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z'
                || character >= '0' && character <= '9'
                || character == '_' || character == '.' || character == '-');
    }

    static void productCode(JTextField field) {
        install(field, 30, character -> character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z'
                || character >= '0' && character <= '9'
                || character == '_' || character == '-');
    }

    static void personName(JTextField field, int maxLength) {
        install(field, maxLength, character -> character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z'
                || character == ' ' || ".'-".indexOf(character) >= 0);
    }

    static void productText(JTextField field, int maxLength) {
        install(field, maxLength, character -> character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z'
                || character >= '0' && character <= '9'
                || character == ' ' || "._/'()-".indexOf(character) >= 0);
    }

    static void address(JTextField field, int maxLength) {
        install(field, maxLength, character -> character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z'
                || character >= '0' && character <= '9'
                || character == ' ' || ".,#/-'():;&".indexOf(character) >= 0);
    }

    private static void install(JTextField field, int maxLength, IntPredicate allowed) {
        String currentText = field.getText();
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            private boolean accepts(String current, int offset, int length, String inserted) {
                if (current.length() - length + inserted.length() > maxLength) {
                    return false;
                }
                for (int i = 0; i < inserted.length(); i++) {
                    if (!allowed.test(inserted.charAt(i))) {
                        return false;
                    }
                }
                return true;
            }

            @Override
            public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                    throws BadLocationException {
                String current = bypass.getDocument().getText(0, bypass.getDocument().getLength());
                if (text != null && accepts(current, offset, 0, text)) {
                    bypass.insertString(offset, text, attributes);
                }
            }

            @Override
            public void replace(FilterBypass bypass, int offset, int length, String text,
                    AttributeSet attributes) throws BadLocationException {
                String current = bypass.getDocument().getText(0, bypass.getDocument().getLength());
                String inserted = text == null ? "" : text;
                if (accepts(current, offset, length, inserted)) {
                    bypass.replace(offset, length, text, attributes);
                }
            }
        });
        StringBuilder sanitized = new StringBuilder();
        for (int i = 0; i < currentText.length() && sanitized.length() < maxLength; i++) {
            char character = currentText.charAt(i);
            if (allowed.test(character)) {
                sanitized.append(character);
            }
        }
        if (!currentText.equals(sanitized.toString())) {
            field.setText(sanitized.toString());
        }
    }
}
