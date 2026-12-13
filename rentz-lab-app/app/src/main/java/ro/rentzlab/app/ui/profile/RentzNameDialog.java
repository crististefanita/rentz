package ro.rentzlab.app.ui.profile;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import java.util.function.Consumer;
import ro.cardtable.ui.profile.PlayerNameDialog;
import ro.cardtable.ui.profile.PlayerNameLengthFilter;

/** Supplies the Rentz name policy to the shared Android dialog. */
public final class RentzNameDialog {
    private RentzNameDialog() { }

    public static AlertDialog show(Context context, PlayerNameDialog.Text copy, String current, Consumer<String> save) {
        return PlayerNameDialog.show(context, copy, current, nameLengthFilter(), DisplayName::normalize, save);
    }

    static InputFilter nameLengthFilter() {
        return new PlayerNameLengthFilter(DisplayName.MAX_LENGTH, DisplayName::normalizedLength);
    }
}
