/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.utils.dialog;

import android.widget.EditText;

public class StringInputViews {

    private EditText editText;
    private AppDialog techcslDialog;

    public StringInputViews(EditText editText, AppDialog techcslDialog) {
        this.editText = editText;
        this.techcslDialog = techcslDialog;
    }

    public EditText getEditText() {
        return editText;
    }

    public AppDialog getAppDialog() {
        return techcslDialog;
    }
}