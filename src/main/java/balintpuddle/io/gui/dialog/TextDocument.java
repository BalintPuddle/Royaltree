package balintpuddle.io.gui.dialog;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import java.awt.*;

public class TextDocument extends PlainDocument {
    private int maxChars;

    TextDocument(int maxChars) {
        super();
        this.maxChars = maxChars;
    }

    @Override
    public void insertString(int offset, String  str, AttributeSet attr) throws BadLocationException {
        if (str == null) return;

        if ((getLength() + str.length()) <= maxChars) {
            super.insertString(offset, str, attr);
        }
    }
}
