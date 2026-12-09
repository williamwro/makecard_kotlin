package br.com.makecard;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

import br.com.makecard.util.ThemeHelper;

public class OrgsApplication extends Application {

    private static final String PREFS_NAME = "app_version_prefs";
    private static final String KEY_VERSION_CODE = "last_installed_version_code";

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applyTheme(this);

        checkVersionAndClearOldData();
    }

    private void checkVersionAndClearOldData() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            int lastVersion = prefs.getInt(KEY_VERSION_CODE, -1);
            int currentVersion = BuildConfig.VERSION_CODE;

            if (lastVersion != currentVersion) {
                Log.d("OrgsApplication", "Nova versão ou instalação limpa detectada (Versão " + currentVersion + "). Limpando dados locais de versão anterior...");

                try {
                    RoomDB.getInstance(this).clearAllTables();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    RoomDBConvenio.getInstance(this).clearAllTables();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                prefs.edit().putInt(KEY_VERSION_CODE, currentVersion).apply();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
