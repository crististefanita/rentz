package ro.rentzlab.app.ui.profile;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import android.widget.EditText;
import java.util.function.Consumer;
import ro.cardtable.ui.profile.PlayerNameDialog;
import ro.cardtable.ui.profile.PlayerNameLengthFilter;

import static android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
import static android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE;

/** Supplies the Rentz name policy to the shared Android dialog. */
public final class RentzNameDialog {
    private RentzNameDialog() { }

    public static AlertDialog show(Context context, PlayerNameDialog.Text copy, String current, Consumer<String> save) {
        var dialog = PlayerNameDialog.show(context, copy, current, nameLengthFilter(), DisplayName::normalize, save);
        var window = dialog.getWindow();
        EditText editor = window.getDecorView().findViewWithTag("player-name");
        if (editor != null && editor.requestFocus()) {
            window.setSoftInputMode(SOFT_INPUT_STATE_ALWAYS_VISIBLE | SOFT_INPUT_ADJUST_RESIZE);
        }
        return dialog;
    }

    static InputFilter nameLengthFilter() {
        return new PlayerNameLengthFilter(DisplayName.MAX_LENGTH, DisplayName::normalizedLength);
    }
}
