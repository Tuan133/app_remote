package hs.duongminhthuymien.remotehub.storage;

import android.content.Context;
import android.content.SharedPreferences;

public class MacroStorage {
    private static final String PREF_NAME = "macro_prefs";

    private final SharedPreferences prefs;

    public MacroStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveRawMacro(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    public String getRawMacro(String key) {
        return prefs.getString(key, "");
    }
}