package balintpuddle.io.gui.dialog;

import balintpuddle.math.Vector2i;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

public class NumberDocument extends PlainDocument {
    private int maxChars;
    private Vector2i caps;

    NumberDocument(int maxChars) {
        super();
        this.maxChars = maxChars;
    }

    NumberDocument(int maxChars, Vector2i caps) {
        super();
        this.maxChars = maxChars;
        this.caps = caps;
    }

    @Override
    public void insertString(int offset, String  str, AttributeSet attr) throws BadLocationException {
        if (str == null) return;

        try {
            int number = Integer.parseInt(getText(0, getLength()) + str);
            if ((getLength() + str.length()) <= maxChars) {
                if (caps != null) {
                    if (number >= Math.min(caps.x, caps.y) && number <= Math.max(caps.x, caps.y)) {
                        super.insertString(offset, str, attr);
                    }
                }
                else {
                    super.insertString(offset, str, attr);
                }
            }
        }
        catch (NumberFormatException _) {}
    }
}
