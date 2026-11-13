package com.android.telephony.imsmedia.config;

import android.os.Build;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.util.SparseArray;
import android.view.Window;
import com.android.telephony.imsmedia.JNIImsMediaService;
import com.android.telephony.imsmedia.R;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class ConfigPreference extends PreferenceActivity {
    private static final String[] KEY_LIST_PREFERENCES = {"list_log_level"};
    private static final String[] KEY_CHECKBOX_PREFERENCES = {"log_mode_socket", "log_mode_audio", "log_mode_video", "log_mode_text", "log_mode_rtp", "log_mode_payload", "log_mode_jitterbuffer", "log_mode_rtcp", "log_mode_rtpstack", "log_mode_video_jitter"};
    private static final int[] DEBUG_MODE_ARRAY = {1, 2, 4, 8, 16, 32, 64, 128, 256, 512};
    private final SparseArray mListPrefs = new SparseArray(KEY_LIST_PREFERENCES.length);
    private final SparseArray mCheckboxPrefs = new SparseArray(KEY_CHECKBOX_PREFERENCES.length);
    private int mLogMode = 0;
    private int mDebugLogMode = 0;

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        Log.dc("ConfigPreference", "onCreate");
        super.onCreate(bundle);
        String action = getIntent().getAction();
        if (!Build.IS_DEBUGGABLE || action == null || !action.equals("com.android.telephony.imsmedia.PREFERENCE")) {
            Log.e("ConfigPreference", "Configuration Menu cannot be launched");
            finish();
            return;
        }
        Window window = getWindow();
        if (window != null) {
            window.setAttributes(window.getAttributes());
        }
        addPreferencesFromResource(R.xml.config_preference);
        initPreferences();
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        this.mListPrefs.clear();
        this.mCheckboxPrefs.clear();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        Log.dc("ConfigPreference", "onResume");
        initPreferences();
    }

    @Override // android.preference.PreferenceActivity
    protected boolean isValidFragment(String str) {
        return ConfigListItemChangeListener.class.getName().equals(str) || CheckBoxItemChangeListener.class.getName().equals(str);
    }

    private void initPreferences() {
        Log.dc("ConfigPreference", "initPreferences");
        int i = 0;
        int i2 = 0;
        while (true) {
            String[] strArr = KEY_LIST_PREFERENCES;
            if (i2 >= strArr.length) {
                break;
            }
            Log.dc("ConfigPreference", "initPreferences, key=" + strArr[i2]);
            ListPreference listPreference = (ListPreference) findPreference(strArr[i2]);
            this.mListPrefs.put(i2, listPreference);
            if (listPreference != null) {
                listPreference.setOnPreferenceChangeListener(new ConfigListItemChangeListener(i2));
                if (strArr[i2].equals("list_log_level")) {
                    this.mLogMode = parseInt(listPreference.getValue(), 0);
                }
            }
            i2++;
        }
        while (true) {
            String[] strArr2 = KEY_CHECKBOX_PREFERENCES;
            if (i < strArr2.length) {
                Log.dc("ConfigPreference", "initPreferences, key=" + strArr2[i]);
                CheckBoxPreference checkBoxPreference = (CheckBoxPreference) findPreference(strArr2[i]);
                this.mCheckboxPrefs.put(i, checkBoxPreference);
                if (checkBoxPreference != null) {
                    checkBoxPreference.setOnPreferenceChangeListener(new CheckBoxItemChangeListener(i));
                    boolean zIsChecked = checkBoxPreference.isChecked();
                    int i3 = this.mDebugLogMode;
                    if (zIsChecked) {
                        this.mDebugLogMode = DEBUG_MODE_ARRAY[i] | i3;
                    } else {
                        this.mDebugLogMode = (~DEBUG_MODE_ARRAY[i]) & i3;
                    }
                }
                i++;
            } else {
                Log.dc("ConfigPreference", "initPreferences, LogMode=" + this.mLogMode + ", DebugLogMode=" + this.mDebugLogMode);
                JNIImsMediaService.setLogMode(this.mLogMode, this.mDebugLogMode);
                Log.init(this.mLogMode);
                return;
            }
        }
    }

    final class ConfigListItemChangeListener implements Preference.OnPreferenceChangeListener {
        private int mPrefIndex;

        ConfigListItemChangeListener(int i) {
            this.mPrefIndex = i;
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            Log.dc("ConfigPreference", "onPreferenceChange: key=" + preference.getKey() + ",value=" + string);
            ListPreference listPreference = (ListPreference) ConfigPreference.this.mListPrefs.valueAt(this.mPrefIndex);
            if (listPreference == null) {
                return true;
            }
            ConfigPreference.this.mLogMode = ConfigPreference.parseInt(string, 0);
            listPreference.setSummary(string);
            JNIImsMediaService.setLogMode(ConfigPreference.this.mLogMode, ConfigPreference.this.mDebugLogMode);
            Log.setLogLevel(ConfigPreference.this.mLogMode);
            return true;
        }
    }

    final class CheckBoxItemChangeListener implements Preference.OnPreferenceChangeListener {
        private int mPrefIndex;

        CheckBoxItemChangeListener(int i) {
            this.mPrefIndex = i;
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            Log.dc("ConfigPreference", "onPreferenceChange: key=" + preference.getKey() + ", value=" + string);
            boolean zBooleanValue = Boolean.valueOf(string).booleanValue();
            ConfigPreference configPreference = ConfigPreference.this;
            if (zBooleanValue) {
                configPreference.mDebugLogMode |= ConfigPreference.DEBUG_MODE_ARRAY[this.mPrefIndex];
            } else {
                configPreference.mDebugLogMode &= ~ConfigPreference.DEBUG_MODE_ARRAY[this.mPrefIndex];
            }
            JNIImsMediaService.setLogMode(ConfigPreference.this.mLogMode, ConfigPreference.this.mDebugLogMode);
            Log.setLogLevel(ConfigPreference.this.mLogMode);
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int parseInt(String str, int i) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            Log.e("ConfigPreference", "NumberFormatException: " + e.toString());
            return i;
        }
    }
}
