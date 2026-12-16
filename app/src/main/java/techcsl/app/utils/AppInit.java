/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.utils;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import techcsl.app.activity.ifl_a_menu;
import techcsl.app.AppEnv;
import techcsl.app.managers.OverridesManager;
import techcsl.app.ota.CheckUpdates;
import techcsl.app.utils.localization.LocalizationUtils;

import java.util.Locale;

public class AppInit {
    public static Context ctx;

    public static void setContext(Application application) {
        ctx = application;
        Locale iflLocale = LocalizationUtils.getIflLocale(ctx);
        AppEnv.IFL_LANG = iflLocale;
        techcsl.app.trace.Trace.install(application);
        techcsl.app.utils.SignatureGuard.check(application); // stops a re-signed / repackaged copy
        // each feature starts on its own, so one that fails cannot take the others with it
        start("LocalBadge", () -> techcsl.app.features.LocalBadge.warm(application));
        start("FontManager", () -> techcsl.app.font.FontManager.install(application));
        start("DmHistory", () -> techcsl.app.dm.DmHistory.start(application));
        start("PostButtons", () -> techcsl.app.media.PostButtons.start(application));
        techcsl.app.ui.Txt.attach(application);
        start("MenuExtras", () -> techcsl.app.ui.MenuExtras.start(application));
        start("WelcomeDialog", () -> techcsl.app.ui.WelcomeDialog.start(application));
        start("ChatLayer", () -> techcsl.app.ui.ChatLayer.start(application));
        start("HomeButton", () -> techcsl.app.ui.HomeButton.start(application));
        start("BioTools", () -> techcsl.app.media.BioTools.start(application));
        start("StoryTools", () -> techcsl.app.media.StoryTools.start(application));
        start("ChatTools", () -> techcsl.app.media.ChatTools.start(application));
        start("StoryFonts", () -> techcsl.app.story.StoryFontBar.start(application));
        start("ThreadsHider", () -> techcsl.app.media.ThreadsHider.start(application));
        start("StoryMentionBadge", () -> techcsl.app.media.StoryMentionBadge.start(application));
        start("CallWatch", () -> techcsl.app.call.CallRecorder.watch(application));
        start("VerifiedMark", () -> techcsl.app.ui.VerifiedMark.start(application));
        start("VisitLog", () -> techcsl.app.archive.VisitLog.start(application));
        start("FeedHider", () -> techcsl.app.ui.FeedHider.start(application));
        start("UiHider", () -> techcsl.app.ui.UiHider.start(application));
        start("FullReport", () -> techcsl.app.trace.Trace.snapshotOnOpen(application));
        start("BadgePainter", () -> techcsl.app.ui.BadgePainter.start(application));
        start("Usage", () -> techcsl.app.features.Usage.start(application));
        start("ReelDownloadButton", () -> techcsl.app.media.ReelDownloadButton.start(application));
        start("Cleaner", () -> techcsl.app.ui.Cleaner.start(application));
        start("FollowListTools", () -> techcsl.app.ui.FollowListTools.start(application));
        start("EmojiImages", () -> techcsl.app.ui.EmojiImages.start(application));
        start("HiddenChats", () -> techcsl.app.ui.HiddenChatsUi.start(application));
        Log.v("IFL", "AppEnv.IFL_LANG is set to " + LocalizationUtils.convertToLangCode(iflLocale));
    }

    private static void start(String name, Runnable feature) {
        try {
            feature.run();
            techcsl.app.trace.Trace.event("START", name + " ok");
            techcsl.app.diag.Diag.note("start." + name, "ok");
        } catch (Throwable t) {
            techcsl.app.diag.Diag.note("start." + name, android.util.Log.getStackTraceString(t));
            techcsl.app.trace.Trace.event("START", name + " FAILED " + t);
        }
    }

    public static void triggerCheckUpdates(Activity activity) {
        CheckUpdates.checkUpdates(activity);
    }

    public static void triggerUploadMapping(Activity activity) {
        OverridesManager overridesManager = new OverridesManager(activity);
        if (AdminUser.isUserLogged(activity) && overridesManager.getMappingFile().exists()) {
            new UploadMapping(activity);
        }
    }

    public static void startTechCsl() {
        Intent intent = new Intent(ctx, ifl_a_menu.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }
}
