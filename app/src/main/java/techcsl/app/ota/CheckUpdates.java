/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.ota;

import android.app.Activity;
import android.widget.Toast;

import org.json.JSONObject;

import techcsl.app.api.models.AutoUpdateInfo;
import techcsl.app.api.tasks.BackupUpdateTask;
import techcsl.app.AppEnv;
import techcsl.app.managers.PreferenceManager;
import techcsl.app.ota.tasks.ChangelogTask;
import techcsl.app.ota.tasks.VersionTask;
import techcsl.app.ui.TileLarge;
import techcsl.app.utils.GeneralFn;
import techcsl.app.utils.localization.LocalizationUtils;
import techcsl.app.utils.localization.LocalizedStringGetter;
import techcsl.app.utils.types.PreferenceKeys;
import techcsl.app.utils.dialog.AppDialog;
import techcsl.app.utils.dialog.AppDialogMargins;
import techcsl.app.utils.dialog.AppDialogTextType;
import techcsl.app.utils.types.Types;

import java.util.Locale;

public class CheckUpdates {
    public static void set(Activity activity, TileLarge checkUpdates) {
        checkUpdates.setOnClickListener(v -> {
            try {
                check(activity, true);
            } catch (Exception e) {
                Toast.makeText(activity, "Error while checking updates.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static void checkUpdates(Activity activity) {
        PreferenceManager preferenceManager = new PreferenceManager(activity);
        boolean welcomeState = preferenceManager.getPreferenceBoolean(PreferenceKeys.ifl_welcome_message, false);
        boolean updateBackupState = preferenceManager.getPreferenceBoolean(PreferenceKeys.ifl_enable_auto_update, false);
        if (!welcomeState) {
            showWelcomeDialog(activity);
        } else {
            if (AppEnv.PRODUCTION_MODE) {
                long oneDayMs = 24 * 60 * 60 * 1000;
                long currentTimeStamp = System.currentTimeMillis();

                if (updateBackupState) {
                    long backupLastCheckStamp = preferenceManager.getPreferenceLong(PreferenceKeys.ifl_backup_last_check, 0);
                    long elapsedTime = currentTimeStamp - backupLastCheckStamp;
                    if (elapsedTime >= oneDayMs) {
                        checkBackupUpdate(activity);
                    }
                }

                long lastSuccessUpdateTimestamp = preferenceManager.getPreferenceLong(PreferenceKeys.ifl_ota_last_success_install, 0);
                if (lastSuccessUpdateTimestamp != 0) {
                    checkChangelog(activity, currentTimeStamp, lastSuccessUpdateTimestamp);
                }

                boolean updateState = preferenceManager.getPreferenceBoolean(PreferenceKeys.ifl_ota_setting, false);
                int freqData = preferenceManager.getPreferenceInt(PreferenceKeys.ifl_ota_freq, Types.FreqLabels.EVERY_OPEN);
                long lastCheckStamp = preferenceManager.getPreferenceLong(PreferenceKeys.ifl_ota_last_check, 0);

                if (updateState) {
                    long elapsedTime = currentTimeStamp - lastCheckStamp;

                    boolean requireCheck = false;
                    switch (freqData) {
                        case 0:
                            requireCheck = true;
                            break;
                        case 1:
                            requireCheck = false;
                            break;
                        case 2:
                            if (elapsedTime >= oneDayMs) {
                                requireCheck = true;
                            }
                            break;
                        case 3:
                            if (elapsedTime >= oneDayMs * 3) {
                                requireCheck = true;
                            }
                            break;
                        case 4:
                            if (elapsedTime >= oneDayMs * 5) {
                                requireCheck = true;
                            }
                            break;
                        case 5:
                            if (elapsedTime >= oneDayMs * 7) {
                                requireCheck = true;
                            }
                            break;
                    }

                    if (requireCheck) {
                        check(activity, false);
                    }
                }
            }
        }
    }

    public static void checkBackupUpdate(Activity activity) {
        Locale iflLocale = LocalizationUtils.getIflLocale(activity);
        PreferenceManager preferenceManager = new PreferenceManager(activity);
        try {
            JSONObject jsonObject = new JSONObject(preferenceManager.getPreferenceString(PreferenceKeys.ifl_backup_update_value, "[]"));
            if (jsonObject.has("id") && jsonObject.has("name") && jsonObject.has("current_version")) {
                AutoUpdateInfo autoUpdateInfo = new AutoUpdateInfo(jsonObject.getString("id"), jsonObject.getString("name"), jsonObject.getInt("current_version"));
                new BackupUpdateTask(activity, preferenceManager, autoUpdateInfo, iflLocale)
                        .execute("https://raw.githubusercontent.com/techcsl/backups/main/" + autoUpdateInfo.getBackup_id() + "/manifest.json");
            } else {
                Toast.makeText(activity, LocalizedStringGetter.getDialogLocalizedString(activity, iflLocale, "ifl_a11_26"), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(activity, LocalizedStringGetter.getDialogLocalizedString(activity, iflLocale, "ifl_a11_26"), Toast.LENGTH_SHORT).show();
        }
    }

    private static void checkChangelog(Activity activity, long j, long j2) {
        int ifl_version = IflEnvironment.getIflVersion(activity);
        if (j - j2 < 3600000 || ifl_version == 204) {
            new ChangelogTask(activity, ifl_version).execute("https://api.github.com/repos/techcsl/techcsl/contents/mcq.json");
        }
    }

    public static void check(Activity activity, boolean checkType) {
        int ifl_version = IflEnvironment.getIflVersion(activity);
        String ifl_type = IflEnvironment.getType(activity);
        new VersionTask(activity, ifl_type, ifl_version, checkType).execute("https://api.mamii.dev/content/rels/list?page=1");
    }

    public static void showBackupUpdateDialog(Activity activity, Locale locale, String backupId) {
        AppDialog techcslDialog = new AppDialog(activity);
        techcslDialog.addSpace("top_space", 25);
        techcslDialog.addTextView(
                "dialog_title",
                LocalizedStringGetter.getDialogLocalizedString(activity, locale, "ifl_a11_27"),
                30,
                0,
                AppDialogTextType.TITLE,
                new AppDialogMargins(activity, 0, 0));
        techcslDialog.addSpace("mid_space", 20);
        techcslDialog.addTextView(
                "dialog_desc",
                "You can see changelog from website.",
                16,
                310,
                AppDialogTextType.DESCRIPTION,
                new AppDialogMargins(activity, 24, 24));
        techcslDialog.addSpace("button_top_space", 20);
        techcslDialog.addPozitiveAndNegativeButton(
                "buttons",
                LocalizedStringGetter.getDialogLocalizedString(activity, locale, "ifl_a11_28"),
                "View Changelog",
                v -> {
                    System.exit(0);
                    techcslDialog.dismiss();
                },
                view -> GeneralFn.openInWebBrowser(activity, "https://techcsl.mamii.dev/backup?id=" + backupId));
        techcslDialog.addSpace("bottom_space", 27);
        techcslDialog.show();
    }

    private static void showWelcomeDialog(Activity activity) {
        PreferenceManager preferenceManager = new PreferenceManager(activity);
        Locale iflLocale = LocalizationUtils.getIflLocale(activity);

        AppDialog techcslDialog = new AppDialog(activity);
        techcslDialog.addSpace("top_space", 25);
        techcslDialog.addTextView(
                "dialog_title",
                LocalizedStringGetter.getDialogLocalizedString(activity, iflLocale, "ifl_d4_01"),
                30,
                0,
                AppDialogTextType.TITLE,
                new AppDialogMargins(activity, 0, 0));
        techcslDialog.addSpace("mid_space", 20);
        techcslDialog.addTextView(
                "dialog_desc",
                LocalizedStringGetter.getDialogLocalizedString(activity, iflLocale, "ifl_d4_02"),
                16,
                310,
                AppDialogTextType.DESCRIPTION,
                new AppDialogMargins(activity, 24, 24));
        techcslDialog.addSpace("button_top_space", 20);
        techcslDialog.addPozitiveAndNegativeButton(
                "buttons",
                LocalizedStringGetter.getDialogLocalizedString(activity, iflLocale, "ifl_d3_02"),
                null,
                v -> {
                    techcslDialog.dismiss();
                    preferenceManager.setPreferenceBoolean(PreferenceKeys.ifl_welcome_message, true);
                },
                null);
        techcslDialog.addSpace("bottom_space", 27);
        techcslDialog.show();

    }
}

