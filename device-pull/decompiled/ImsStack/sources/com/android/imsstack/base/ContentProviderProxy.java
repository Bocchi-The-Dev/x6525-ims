package com.android.imsstack.base;

import android.database.ContentObserver;
import android.net.Uri;

/* JADX INFO: loaded from: classes.dex */
public interface ContentProviderProxy {

    public interface SettingsProxy {
        int getInt(String str, int i);

        String getString(String str, String str2);

        void registerContentObserver(String str, ContentObserver contentObserver);

        void unregisterContentObserver(ContentObserver contentObserver);
    }

    SettingsProxy getGlobalSettings();

    SettingsProxy getSecureSettings();

    void registerContentObserver(Uri uri, ContentObserver contentObserver);

    void unregisterContentObserver(ContentObserver contentObserver);
}
