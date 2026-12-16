/*
 * (c) 2026 Muhammed Ali Bulut, All rights reserved.
 *
 * See LICENSE file in repository root for copy file of license. For copyright
 * notices, technical issues, feedback, or any other related to this code file or
 * project, please contact me via mamii@mamii.dev or other ways.
 */

package techcsl.app.activity.about;

import static techcsl.app.utils.GeneralFn.updateIflUi;
import static techcsl.app.utils.localization.LocalizationUtils.updateIflLocale;

import android.os.Bundle;

import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import techcsl.app.R;
import techcsl.app.AppEnv;
import techcsl.app.ota.IflEnvironment;
import techcsl.app.ui.TileLarge;
import techcsl.app.utils.GeneralFn;

public class ifl_a_build_info extends AppCompatActivity {

    private TileLarge tileGenerationId, tilePatcherVersion, tileAppliedPatches, tileInstallationType, tileCommit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateIflUi(this);
        updateIflLocale(this, false);
        setContentView(R.layout.ifl_at_build_info);

        tileGenerationId = findViewById(R.id.ifl_tile_generation_id);
        tilePatcherVersion = findViewById(R.id.ifl_tile_patcher_version);
        tileCommit = findViewById(R.id.ifl_tile_commit);
        tileAppliedPatches = findViewById(R.id.ifl_tile_applied_patches);
        tileInstallationType = findViewById(R.id.ifl_tile_installation_type);

        tileGenerationId.setSubtitleText(IflEnvironment.getGenerationId(this));
        tileGenerationId.setOnClickListener(view -> openUrlInWeb("https://techcsl.mamii.dev/releases/view?version=" + AppEnv.IFL_VERSION));

        tilePatcherVersion.setSubtitleText(AppEnv.PATCHER_VERSION + " (" + AppEnv.PATCHER_TAG + ")");
        tileCommit.setSubtitleText(AppEnv.COMMIT + " (main)");

        tileCommit.setOnClickListener(view -> openUrlInWeb("https://github.com/mamiiblt/techcsl/commit/" + AppEnv.COMMIT));
        tilePatcherVersion.setOnClickListener(view -> openUrlInWeb("https://github.com/techcsl/p-rel/releases/tag/" + AppEnv.PATCHER_VERSION));

        tileAppliedPatches.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GeneralFn.startIntent(ifl_a_build_info.this, ifl_a_patches_info.class);
            }
        });

        tileInstallationType.setSubtitleText(IflEnvironment.getTypeString(this, Locale.getDefault()));
    }

    public void openUrlInWeb(String url) {
        GeneralFn.openInWebBrowser(this, url);
    }
}