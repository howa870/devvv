/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.api.requests;

import techcsl.app.api.models.AppResponse;

public interface ApiCallbackInterface {
    void getResponse(AppResponse techcslResponse, int taskId);
    void getResponse(String rawResponse, int taskId);
}
