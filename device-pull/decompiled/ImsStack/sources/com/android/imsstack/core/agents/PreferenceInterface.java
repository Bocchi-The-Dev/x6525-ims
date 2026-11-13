package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface PreferenceInterface extends IAgent {
    String getString(String str, int i);

    String getString(String str, String str2, int i);

    boolean putString(String str, String str2, int i);

    boolean putString(String str, String str2, String str3, int i);
}
