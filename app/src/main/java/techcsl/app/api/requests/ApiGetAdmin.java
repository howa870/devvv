/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.api.requests;

import android.os.AsyncTask;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import techcsl.app.api.models.AppResponse;

public class ApiGetAdmin extends AsyncTask<String, Void, AppResponse> {

    private String uname, pass;
    private ApiCallbackInterface apiCallbackInterface = null;
    private int taskId = 0;

    public ApiGetAdmin(ApiCallbackInterface apiCallbackInterface, int taskId, String username, String  password) {
        this.apiCallbackInterface = apiCallbackInterface;
        this.taskId = taskId;
        this.uname = username;
        this.pass = password;
    }

    @Override
    protected AppResponse doInBackground(String... f_url) {
        AppResponse techcslResponse = null;
        try {
            URL url = new URL(f_url[0]);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("ifl-admin-username", uname);
            connection.setRequestProperty("ifl-admin-password", pass);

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
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return techcslResponse;
    }

    @Override
    protected void onPostExecute(AppResponse techcslResponse) {
        if (apiCallbackInterface != null) {
            apiCallbackInterface.getResponse(techcslResponse, taskId);
        }
    }
}
