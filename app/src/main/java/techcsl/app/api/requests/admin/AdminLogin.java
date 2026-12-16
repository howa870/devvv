/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.api.requests.admin;

import android.app.Activity;
import android.os.AsyncTask;
import android.util.Base64;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import techcsl.app.activity.admin.ifl_a_admin_dashboard;
import techcsl.app.activity.ifl_a_menu;
import techcsl.app.api.models.AppResponse;
import techcsl.app.managers.PreferenceManager;
import techcsl.app.utils.GeneralFn;
import techcsl.app.utils.AdminUser;
import techcsl.app.utils.types.PreferenceKeys;
import techcsl.app.utils.dialog.AppDialog;

public class AdminLogin extends AsyncTask<String, Void, AppResponse> {

    private String uname, pass;
    private Activity activity;
    private AppDialog techcslDialog;

    public AdminLogin(Activity activity, String username, String password, AppDialog iflDialog) {
        this.activity = activity;
        this.uname = username;
        this.pass = password;
        this.techcslDialog = iflDialog;
    }

    @Override
    protected AppResponse doInBackground(String... f_url) {
        AppResponse techcslResponse = null;
        try {
            URL url = new URL(f_url[0]);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("ifl-admin-username", Base64.encodeToString(uname.getBytes(), Base64.NO_WRAP));
            connection.setRequestProperty("ifl-admin-password", Base64.encodeToString(pass.getBytes(), Base64.NO_WRAP));
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                techcslResponse = new AppResponse(response.toString());
            } else {
                Log.v("TechCsl", "Request failed with code " + responseCode);
                techcslDialog.hide();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return techcslResponse;
    }

    @Override
    protected void onPostExecute(AppResponse techcslResponse) {
        if (techcslResponse != null) {
            Log.v("TechCsl", techcslResponse.getStatus());
            
            if (techcslResponse.getStatus().equals("SUCCESS")) {
                AdminUser.login(activity, uname, pass);
                AppDialog techcslDialog2 = AppDialog.createSimpleDialog(activity,
                        "Welcome",
                        techcslResponse.getDesc() +"\n\nDo you want a shortcut created in the menu for quick access to admin dashboard?",
                        "Yes",
                        "No",
                        view -> {
                            PreferenceManager preferenceManager = new PreferenceManager(activity);
                            preferenceManager.setPreferenceBoolean(PreferenceKeys.ifl_show_admin_dash_as_tile, true);

                            activity.finish();
                            GeneralFn.startIntent(activity, ifl_a_menu.class);
                        },
                        view -> {
                            activity.finish();
                            GeneralFn.startIntent(activity, ifl_a_admin_dashboard.class);
                        }
                );
                techcslDialog.hide();
                techcslDialog2.show();
            } else if (techcslResponse.getStatus().equals("AUTHENTICATION_REJECTED")){
                techcslDialog.hide();
                AppDialog.createSimpleAlertDialog(activity, "Error", "Authentication rejected, please check your credentials");
            }
        } else {
            Log.v("TechCsl", "techcslResponse is null on postExcute");
        }

        super.onPostExecute(techcslResponse);
    }
}
