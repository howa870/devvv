/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.ota.tasks;

import android.app.Activity;
import android.os.AsyncTask;
import android.util.Base64;
import android.view.View;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

import techcsl.app.managers.PreferenceManager;
import techcsl.app.utils.localization.LocalizationUtils;
import techcsl.app.utils.localization.LocalizedStringGetter;
import techcsl.app.utils.types.PreferenceKeys;
import techcsl.app.utils.dialog.AppDialog;
import techcsl.app.utils.dialog.AppDialogMargins;
import techcsl.app.utils.dialog.AppDialogTextType;

public class ChangelogContentTask extends AsyncTask<String, Void, String> {

    private final Activity act;
    private AppDialog techcslDialog;
    private int ifl_version = 0;
    private int clog_version = 0;

    public ChangelogContentTask(Activity activity, int _ifl_version, int clog_version) {
        this.ifl_version = _ifl_version;
        this.techcslDialog = new AppDialog(activity);
        this.act = activity;
        this.clog_version = clog_version;
    }

    @Override
    protected String doInBackground(String... urls) {
        try {
            return sendGetRequest(urls[0]);
        } catch (IOException e) {
            e.printStackTrace();
            return "Couldn't connect to the server";
        }
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();

    }

    @Override
    protected void onPostExecute(String result) {
        try {
            JSONObject apiResponse = new JSONObject(result);
            byte[] dataBytes = Base64.decode(apiResponse.getString("content"), Base64.DEFAULT);
            String content = new String(dataBytes);

            PreferenceManager preferenceManager = new PreferenceManager(act);
            Locale locale = LocalizationUtils.getIflLocale(act);

            AppDialog techcslDialog = new AppDialog(act);
            techcslDialog.addSpace("top_space", 25);
            techcslDialog.addTextView(
                    "dialog_title",
                    "Changelog v" + clog_version,
                    30,
                    0,
                    AppDialogTextType.TITLE,
                    new AppDialogMargins(act, 0, 0));
            techcslDialog.addSpace("mid_space", 20);
            techcslDialog.addTextView(
                    "dialog_desc_left",
                    content,
                    16,
                    310,
                    AppDialogTextType.DESCRIPTION,
                    new AppDialogMargins(act, 24, 24));
            techcslDialog.addSpace("button_top_space", 20);
            techcslDialog.addPozitiveAndNegativeButton(
                    "buttons",
                    LocalizedStringGetter.getDialogLocalizedString(act, locale, "ifl_d3_02"),
                    null,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            techcslDialog.dismiss();
                            preferenceManager.setPreferenceInt(PreferenceKeys.ifl_clog_last_shown_version, ifl_version);
                        }
                    },
                    null);
            techcslDialog.addSpace("bottom_space", 27);
            techcslDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String sendGetRequest(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
        urlConnection.setConnectTimeout(15000);
        try {
            InputStream in = urlConnection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        } finally {
            urlConnection.disconnect();
        }
    }
}