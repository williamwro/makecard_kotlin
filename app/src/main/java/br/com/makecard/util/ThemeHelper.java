package br.com.makecard.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeHelper {

    private static final String PREF_NAME = "theme_prefs";
    private static final String KEY_THEME_MODE = "theme_mode";

    public static final int MODE_SYSTEM = 0;
    public static final int MODE_LIGHT = 1;
    public static final int MODE_DARK = 2;

    public static void applyTheme(Context context) {
        int mode = getSavedThemeMode(context);
        switch (mode) {
            case MODE_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case MODE_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case MODE_SYSTEM:
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    public static void saveThemeMode(Context context, int mode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
        applyTheme(context);
    }

    public static int getSavedThemeMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_THEME_MODE, MODE_SYSTEM);
    }

    public static void showThemeChooserDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        final String[] options = new String[]{"☀️ Modo Claro", "🌙 Modo Escuro", "📱 Padrão do Sistema"};
        int currentMode = getSavedThemeMode(activity);
        int checkedItem = (currentMode == MODE_LIGHT) ? 0 : (currentMode == MODE_DARK ? 1 : 2);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Escolha o Tema do App");
        builder.setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
            int newMode = MODE_SYSTEM;
            if (which == 0) {
                newMode = MODE_LIGHT;
            } else if (which == 1) {
                newMode = MODE_DARK;
            } else if (which == 2) {
                newMode = MODE_SYSTEM;
            }
            dialog.dismiss();
            if (newMode != getSavedThemeMode(activity)) {
                saveThemeMode(activity, newMode);
                activity.recreate();
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
