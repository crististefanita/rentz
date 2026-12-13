package ro.rentzlab.app.ui.profile;

import android.text.Spanned;
import java.lang.reflect.Proxy;
import org.junit.Test;
import ro.rentzlab.app.testing.AndroidComponentLayer;

import static org.junit.Assert.*;

@AndroidComponentLayer
public final class RentzNameInputComponentTest {
    private static final String LETTER = new String(Character.toChars(0x10400));

    @Test public void acceptsTenSupplementaryLettersAndRejectsAnEleventhWhileTyping() {
        var filter = RentzNameDialog.nameLengthFilter();
        String draft = "";
        for (int count = 1; count <= 10; count++) {
            assertNull("Typing code point " + count,
                    filter.filter(LETTER, 0, LETTER.length(), field(draft), draft.length(), draft.length()));
            draft += LETTER;
        }
        assertEquals(20, draft.length());
        assertEquals(draft, DisplayName.normalize(draft));
        assertEquals("", filter.filter(LETTER, 0, LETTER.length(), field(draft), draft.length(), draft.length()));
    }

    @Test public void pasteAndReplacementKeepTheWholeEditOrTheOriginalSelection() {
        var filter = RentzNameDialog.nameLengthFilter();
        String ten = LETTER.repeat(10);
        String eleven = ten + LETTER;
        String slice = "[" + ten + "]";
        assertNull(filter.filter(slice, 1, slice.length() - 1, field("Ana"), 0, 3));
        assertEquals("Ana", filter.filter(eleven, 0, eleven.length(), field("Ana"), 0, 3));
        assertEquals("", filter.filter(eleven, 0, eleven.length(), field(""), 0, 0));
        assertNull(filter.filter("", 0, 0, field(ten), 0, LETTER.length()));
        assertThrows(IllegalArgumentException.class, () -> DisplayName.normalize(eleven));
    }

    @Test public void countsTrimmedNfcWithoutRelaxingTheSavePolicy() {
        var filter = RentzNameDialog.nameLengthFilter();
        String draft = "  " + "S\u0326".repeat(10) + "  ";
        assertNull(filter.filter(draft, 0, draft.length(), field(""), 0, 0));
        assertEquals("Ș".repeat(10), DisplayName.normalize(draft));
        String tooLong = draft.stripTrailing() + "S\u0326";
        assertEquals("", filter.filter(tooLong, 0, tooLong.length(), field(""), 0, 0));
        assertThrows(IllegalArgumentException.class, () -> DisplayName.normalize(tooLong));
        assertThrows(IllegalArgumentException.class, () -> DisplayName.normalize("Ana/"));
        assertThrows(IllegalArgumentException.class, () -> DisplayName.normalize("   "));
    }

    private static Spanned field(String text) {
        return (Spanned) Proxy.newProxyInstance(Spanned.class.getClassLoader(), new Class<?>[]{Spanned.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "length" -> text.length();
                    case "charAt" -> text.charAt((int) args[0]);
                    case "subSequence" -> text.substring((int) args[0], (int) args[1]);
                    case "toString" -> text;
                    default -> throw new AssertionError(method);
                });
    }
}
