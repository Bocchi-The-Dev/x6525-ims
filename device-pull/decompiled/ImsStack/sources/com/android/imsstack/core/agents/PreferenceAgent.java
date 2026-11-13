package com.android.imsstack.core.agents;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.util.ImsLog;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class PreferenceAgent implements PreferenceInterface {
    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
    }

    @Override // com.android.imsstack.core.agents.PreferenceInterface
    public String getString(String str, int i) {
        return getString("imsstack_preferences", str, i);
    }

    @Override // com.android.imsstack.core.agents.PreferenceInterface
    public String getString(String str, String str2, int i) {
        ImsLog.d(this, i, "Pref: getString - file=" + str + ", key=" + str2);
        if (TextUtils.isEmpty(str2)) {
            return null;
        }
        return getSharedPreferences(str, i).getString(str2, null);
    }

    @Override // com.android.imsstack.core.agents.PreferenceInterface
    public boolean putString(String str, String str2, int i) {
        return putString("imsstack_preferences", str, str2, i);
    }

    @Override // com.android.imsstack.core.agents.PreferenceInterface
    public boolean putString(String str, String str2, String str3, int i) {
        ImsLog.d(this, i, "Pref: putString - file=" + str + ", key=" + str2 + ", value=" + str3);
        if (TextUtils.isEmpty(str2) || str3 == null) {
            return false;
        }
        SharedPreferences.Editor editorEdit = getSharedPreferences(str, i).edit();
        editorEdit.putString(str2, str3);
        editorEdit.apply();
        return true;
    }

    private SharedPreferences getSharedPreferences(String str, int i) {
        return AppContext.getInstance().getSharedPreferences(getFileName(str, i), 0);
    }

    private static String getFileName(String str, int i) {
        if (TextUtils.isEmpty(str)) {
            str = "imsstack_preferences";
        }
        return String.format(Locale.US, "%s_%d", str, Integer.valueOf(i));
    }
}
