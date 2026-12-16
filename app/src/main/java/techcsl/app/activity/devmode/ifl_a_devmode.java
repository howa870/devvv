/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.activity.devmode;

import static techcsl.app.utils.GeneralFn.updateIflUi;
import static techcsl.app.utils.localization.LocalizationUtils.updateIflLocale;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Toast;

import org.json.JSONObject;

import techcsl.app.R;
import techcsl.app.activity.devmode.analyzer.ifl_a_devmode_backup_analyzer_menu;
import techcsl.app.activity.devmode.backup.ifl_a_export_backup;
import techcsl.app.activity.devmode.comparator.ifl_a_devmode_backup_comparator_menu;
import techcsl.app.managers.OverridesManager;
import techcsl.app.managers.PreferenceManager;
import techcsl.app.utils.GeneralFn;
import techcsl.app.utils.dialog.AppDialog;
import techcsl.app.utils.dialog.AppDialogMargins;
import techcsl.app.utils.dialog.AppDialogTextType;

public class ifl_a_devmode extends AppCompatActivity {

    PreferenceManager preferenceManager;
    OverridesManager overridesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.overridesManager = new OverridesManager(this);
        this.preferenceManager = new PreferenceManager(this);

        updateIflUi(this);
        updateIflLocale(this, false);
        setContentView(R.layout.ifl_at_devmode);

        findViewById(R.id.ifl_tile_exp_import).setOnClickListener(v -> GeneralFn.startIntent(ifl_a_devmode.this, ifl_a_devmode_import.class));
        findViewById(R.id.ifl_tile_exp_export).setOnClickListener(v -> GeneralFn.startIntent(ifl_a_devmode.this, ifl_a_export_backup.class));
        findViewById(R.id.ifl_tile_exp_comperator).setOnClickListener(view -> GeneralFn.startIntent(ifl_a_devmode.this, ifl_a_devmode_backup_comparator_menu.class));

        findViewById(R.id.ifl_tile_exp_analyzer).setOnClickListener(v -> {
            JSONObject overrideContent = overridesManager.readOverrideFile();
            if (overrideContent != null) {
                GeneralFn.startIntent(ifl_a_devmode.this, ifl_a_devmode_backup_analyzer_menu.class);
            } else {
                AppDialog.createSimpleAlertDialogNoFinish(ifl_a_devmode.this, "Alert", ifl_a_devmode.this.getString(R.string.ifl_a4_34));
            }
        });

        findViewById(R.id.ifl_tile_exp_develeov).setOnClickListener(v -> {
            if (overridesManager.existsOverrideFile()) {
                AppDialog techcslDialog = new AppDialog(ifl_a_devmode.this);
                techcslDialog.addSpace("top_space", 25);
                techcslDialog.addTextView(
                        "dialog_title",
                        ifl_a_devmode.this.getString(R.string.ifl_a4_35),
                        30,
                        0,
                        AppDialogTextType.TITLE,
                        new AppDialogMargins(ifl_a_devmode.this, 0, 0));
                techcslDialog.addSpace("mid_space", 20);
                techcslDialog.addTextView(
                        "dialog_desc",
                        ifl_a_devmode.this.getString(R.string.ifl_a4_36),
                        16,
                        310,
                        AppDialogTextType.DESCRIPTION,
                        new AppDialogMargins(ifl_a_devmode.this, 24, 24));
                techcslDialog.addSpace("button_top_space", 20);
                techcslDialog.addPozitiveAndNegativeButton(
                        "buttons",
                        ifl_a_devmode.this.getString(R.string.ifl_a4_37),
                        ifl_a_devmode.this.getString(R.string.ifl_a4_38),
                        v2 -> {
                            techcslDialog.dismiss();
                            overridesManager.deleteOverrideFile();
                            Toast.makeText(ifl_a_devmode.this, R.string.ifl_a4_13, Toast.LENGTH_SHORT).show();
                        },
                        v1 -> techcslDialog.dismiss());
                techcslDialog.addSpace("bottom_space", 27);
                techcslDialog.show();
            } else {
                AppDialog.createSimpleAlertDialogNoFinish(ifl_a_devmode.this, "Alert", ifl_a_devmode.this.getString(R.string.ifl_a4_14));
            }
        });
    }
}