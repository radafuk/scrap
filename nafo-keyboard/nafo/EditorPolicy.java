// SPDX-License-Identifier: WTFPL
package helium314.keyboard.nafo;

import static android.text.InputType.*;

/** Restrict replacements to prose. A web text area is distinct from a URL or login field. */
public final class EditorPolicy {
    private EditorPolicy() {}

    public static boolean allows(int type, boolean password, boolean noLearning) {
        if (password || noLearning || (type & TYPE_MASK_CLASS) != TYPE_CLASS_TEXT
                || (type & (TYPE_TEXT_FLAG_NO_SUGGESTIONS | TYPE_TEXT_FLAG_CAP_CHARACTERS)) != 0)
            return false;
        int variation = type & TYPE_MASK_VARIATION;
        return variation == TYPE_TEXT_VARIATION_NORMAL
                || variation == TYPE_TEXT_VARIATION_SHORT_MESSAGE
                || variation == TYPE_TEXT_VARIATION_LONG_MESSAGE
                || variation == TYPE_TEXT_VARIATION_WEB_EDIT_TEXT;
    }
}
