/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.activity.admin;

import static techcsl.app.utils.GeneralFn.updateIflUi;
import static techcsl.app.utils.localization.LocalizationUtils.updateIflLocale;

import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import techcsl.app.R;
import techcsl.app.api.models.AppResponse;
import techcsl.app.api.requests.ApiCallbackInterface;
import techcsl.app.api.requests.ApiPostAdmin;
import techcsl.app.managers.PreferenceManager;
import techcsl.app.ota.IflEnvironment;
import techcsl.app.ui.TileLarge;
import techcsl.app.ui.TileLargeEditText;
import techcsl.app.utils.GeneralFn;
import techcsl.app.utils.types.PreferenceKeys;
import techcsl.app.utils.dialog.AppDialog;
import techcsl.app.utils.dialog.AppDialogMargins;
import techcsl.app.utils.dialog.AppDialogTextType;

public class ifl_a_admin_action_approvepreview extends AppCompatActivity implements ApiCallbackInterface {

    PreferenceManager preferenceManager;
    TextView buttonText;
    LinearLayout button;
    TileLargeEditText tileChangelog;
    TileLarge tileGenerationId;
    boolean clickLock = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateIflUi(this);
        updateIflLocale(this, false);
        setContentView(R.layout.ifl_at_admin_action_approvepreview);

        preferenceManager = new PreferenceManager(this);
        button = findViewById(R.id.ifl_button_approvepreview);
        buttonText = findViewById(R.id.ifl_text_button);
        tileChangelog = findViewById(R.id.ifl_tile_setchangelog);
        tileGenerationId = findViewById(R.id.ifl_tile_selectbackupfile);

        EditText editText = tileChangelog.getEditTextView();
        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editText.setMaxLines(20);
        editText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                        (event.getAction() == KeyEvent.ACTION_DOWN &&
                                event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    editText.append("\n");
                    return true;
                }
                return false;
            }
        });

        String GENERATION_ID = IflEnvironment.getGenerationId(this);
        tileGenerationId.setSubtitleText(GENERATION_ID);
        buttonText.setText("Approve this preview");

        button.setOnClickListener(view -> {
            try {
               if (!clickLock) {
                   ApiPostAdmin apiPostAdmin = new ApiPostAdmin(
                           ifl_a_admin_action_approvepreview.this,
                           19,
                           preferenceManager.getPreferenceString(PreferenceKeys.ifl_admin_username, "null"),
                           preferenceManager.getPreferenceString(PreferenceKeys.ifl_admin_password, "null"),
                           new JSONObject().put("gen_id", GENERATION_ID).put("clog", editText.getText().toString()));
                   apiPostAdmin.execute(GeneralFn.getApiUrl(ifl_a_admin_action_approvepreview.this) + "/user_admin/approve-preview");
                   clickLock = true;
               } else {
                   Toast.makeText(ifl_a_admin_action_approvepreview.this, "Please wait for finish process", Toast.LENGTH_SHORT).show();
               }

            } catch (JSONException e) {
                Toast.makeText(ifl_a_admin_action_approvepreview.this, "Error while building request", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
                finish();
            }});
    }

    public void showDialog(String title, String description) {
        AppDialog techcslDialog = new AppDialog(this);
        techcslDialog.addSpace("top_space", 25);
        techcslDialog.addTextView(
                "dialog_title",
                title,
                30,
                0,
                AppDialogTextType.TITLE,
                new AppDialogMargins(this, 0, 0));
        techcslDialog.addSpace("mid_space", 20);
        techcslDialog.addTextView(
                "dialog_desc",
                description,
                16,
                310,
                AppDialogTextType.DESCRIPTION,
                new AppDialogMargins(this, 24, 24));
        techcslDialog.addSpace("button_top_space", 20);
        techcslDialog.addPozitiveAndNegativeButton(
                "buttons",
                "Okay",
                null,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        techcslDialog.dismiss();
                        finish();
                    }
                },
                null);
        techcslDialog.addSpace("bottom_space", 27);
        techcslDialog.show();
    }

    @Override
    public void getResponse(AppResponse techcslResponse, int taskId) {
        if (taskId == 19) {
            if (techcslResponse != null) {
                try {
                    if (techcslResponse.getStatus().equals("SUCCESS")) {
                        showDialog("Success", techcslResponse.getDesc());
                    } else if (techcslResponse.getStatus().equals("ALREADY_APPROVED")) {
                        showDialog("Already Approved", techcslResponse.getDesc());
                    } else {
                        showDialog(techcslResponse.getStatus(), techcslResponse.getDesc());
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Error while parsing response.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    public void getResponse(String rawResponse, int taskId) {

    }
}