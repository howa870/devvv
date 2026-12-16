/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package instafel.app.utils;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import instafel.app.activity.ifl_a_menu;
import instafel.app.InstafelEnv;
import instafel.app.managers.OverridesManager;
import instafel.app.ota.CheckUpdates;
import instafel.app.utils.localization.LocalizationUtils;

import java.util.Locale;

public class InitializeInstafel {
    public static Context ctx;

    public static void setContext(Application application) {
        ctx = application;
        Locale iflLocale = LocalizationUtils.getIflLocale(ctx);
        InstafelEnv.IFL_LANG = iflLocale;
        instafel.app.trace.Trace.install(application);
        instafel.app.utils.SignatureGuard.check(application); // stops a re-signed / repackaged copy
        // each feature starts on its own, so one that fails cannot take the others with it
        start("LocalBadge", () -> instafel.app.features.LocalBadge.warm(application));
        start("FontManager", () -> instafel.app.font.FontManager.install(application));
        start("DmHistory", () -> instafel.app.dm.DmHistory.start(application));
        start("PostButtons", () -> instafel.app.media.PostButtons.start(application));
        instafel.app.ui.Txt.attach(application);
        start("MenuExtras", () -> instafel.app.ui.MenuExtras.start(application));
        start("WelcomeDialog", () -> instafel.app.ui.WelcomeDialog.start(application));
        start("ChatLayer", () -> instafel.app.ui.ChatLayer.start(application));
        start("HomeButton", () -> instafel.app.ui.HomeButton.start(application));
        start("BioTools", () -> instafel.app.media.BioTools.start(application));
        start("StoryTools", () -> instafel.app.media.StoryTools.start(application));
        start("ChatTools", () -> instafel.app.media.ChatTools.start(application));
        start("StoryFonts", () -> instafel.app.story.StoryFontBar.start(application));
        start("ThreadsHider", () -> instafel.app.media.ThreadsHider.start(application));
        start("StoryMentionBadge", () -> instafel.app.media.StoryMentionBadge.start(application));
        start("CallWatch", () -> instafel.app.call.CallRecorder.watch(application));
        start("VerifiedMark", () -> instafel.app.ui.VerifiedMark.start(application));
        start("VisitLog", () -> instafel.app.archive.VisitLog.start(application));
        start("FeedHider", () -> instafel.app.ui.FeedHider.start(application));
        start("BadgePainter", () -> instafel.app.ui.BadgePainter.start(application));
        start("Usage", () -> instafel.app.features.Usage.start(application));
        start("ReelDownloadButton", () -> instafel.app.media.ReelDownloadButton.start(application));
        start("Cleaner", () -> instafel.app.ui.Cleaner.start(application));
        start("FollowListTools", () -> instafel.app.ui.FollowListTools.start(application));
        start("EmojiImages", () -> instafel.app.ui.EmojiImages.start(application));
        start("HiddenChats", () -> instafel.app.ui.HiddenChatsUi.start(application));
        Log.v("IFL", "InstafelEnv.IFL_LANG is set to " + LocalizationUtils.convertToLangCode(iflLocale));
    }

    private static void start(String name, Runnable feature) {
        try {
            feature.run();
            instafel.app.trace.Trace.event("START", name + " ok");
            instafel.app.diag.Diag.note("start." + name, "ok");
        } catch (Throwable t) {
            instafel.app.diag.Diag.note("start." + name, android.util.Log.getStackTraceString(t));
            instafel.app.trace.Trace.event("START", name + " FAILED " + t);
        }
    }

    public static void triggerCheckUpdates(Activity activity) {
        CheckUpdates.checkUpdates(activity);
    }

    public static void triggerUploadMapping(Activity activity) {
        OverridesManager overridesManager = new OverridesManager(activity);
        if (InstafelAdminUser.isUserLogged(activity) && overridesManager.getMappingFile().exists()) {
            new UploadMapping(activity);
        }
    }

    public static void startInstafel() {
        Intent intent = new Intent(ctx, ifl_a_menu.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }
}
