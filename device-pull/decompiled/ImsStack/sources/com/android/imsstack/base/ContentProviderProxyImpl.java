package com.android.imsstack.base;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.provider.Settings;
import com.android.imsstack.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class ContentProviderProxyImpl implements ContentProviderProxy {
    private final Context mContext;
    private final GlobalSettingsProxy mGlobalSettings = new GlobalSettingsProxy();
    private final SecureSettingsProxy mSecureSettings = new SecureSettingsProxy();
    private final SystemSettingsProxy mSystemSettings = new SystemSettingsProxy();

    ContentProviderProxyImpl(Context context) {
        this.mContext = context;
    }

    @Override // com.android.imsstack.base.ContentProviderProxy
    public ContentProviderProxy.SettingsProxy getGlobalSettings() {
        return this.mGlobalSettings;
    }

    @Override // com.android.imsstack.base.ContentProviderProxy
    public ContentProviderProxy.SettingsProxy getSecureSettings() {
        return this.mSecureSettings;
    }

    @Override // com.android.imsstack.base.ContentProviderProxy
    public void registerContentObserver(Uri uri, ContentObserver contentObserver) {
        this.mContext.getContentResolver().registerContentObserver(uri, true, contentObserver);
    }

    @Override // com.android.imsstack.base.ContentProviderProxy
    public void unregisterContentObserver(ContentObserver contentObserver) {
        this.mContext.getContentResolver().unregisterContentObserver(contentObserver);
    }

    abstract class SettingsProxyImpl implements ContentProviderProxy.SettingsProxy {
        protected abstract Uri getUriFor(String str);

        SettingsProxyImpl() {
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public void registerContentObserver(String str, ContentObserver contentObserver) {
            ContentProviderProxyImpl.this.registerContentObserver(getUriFor(str), contentObserver);
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public void unregisterContentObserver(ContentObserver contentObserver) {
            ContentProviderProxyImpl.this.unregisterContentObserver(contentObserver);
        }
    }

    class GlobalSettingsProxy extends SettingsProxyImpl {
        GlobalSettingsProxy() {
            super();
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public int getInt(String str, int i) {
            try {
                return Settings.Global.getInt(ContentProviderProxyImpl.this.mContext.getContentResolver(), str, i);
            } catch (SecurityException e) {
                Log.e(this, "Global#getInt: " + str + ", exception=" + e, e);
                return i;
            }
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public String getString(String str, String str2) {
            try {
                String string = Settings.Global.getString(ContentProviderProxyImpl.this.mContext.getContentResolver(), str);
                return string != null ? string : str2;
            } catch (SecurityException e) {
                Log.e(this, "Global#getString " + str + ", exception=" + e, e);
                return str2;
            }
        }

        @Override // com.android.imsstack.base.ContentProviderProxyImpl.SettingsProxyImpl
        protected Uri getUriFor(String str) {
            return Settings.Global.getUriFor(str);
        }
    }

    class SecureSettingsProxy extends SettingsProxyImpl {
        SecureSettingsProxy() {
            super();
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public int getInt(String str, int i) {
            try {
                return Settings.Secure.getInt(ContentProviderProxyImpl.this.mContext.getContentResolver(), str, i);
            } catch (SecurityException e) {
                Log.e(this, "Secure#getInt: " + str + ", exception=" + e, e);
                return i;
            }
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public String getString(String str, String str2) {
            try {
                String string = Settings.Secure.getString(ContentProviderProxyImpl.this.mContext.getContentResolver(), str);
                return string != null ? string : str2;
            } catch (SecurityException e) {
                Log.e(this, "Secure#getString: " + str + ", exception=" + e, e);
                return str2;
            }
        }

        @Override // com.android.imsstack.base.ContentProviderProxyImpl.SettingsProxyImpl
        protected Uri getUriFor(String str) {
            return Settings.Secure.getUriFor(str);
        }
    }

    class SystemSettingsProxy extends SettingsProxyImpl {
        SystemSettingsProxy() {
            super();
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public int getInt(String str, int i) {
            try {
                return Settings.System.getInt(ContentProviderProxyImpl.this.mContext.getContentResolver(), str, i);
            } catch (SecurityException e) {
                Log.e(this, "System#getInt: " + str + ", exception=" + e, e);
                return i;
            }
        }

        @Override // com.android.imsstack.base.ContentProviderProxy.SettingsProxy
        public String getString(String str, String str2) {
            try {
                String string = Settings.System.getString(ContentProviderProxyImpl.this.mContext.getContentResolver(), str);
                return string != null ? string : str2;
            } catch (SecurityException e) {
                Log.e(this, "System#getString: " + str + ", exception=" + e, e);
                return str2;
            }
        }

        @Override // com.android.imsstack.base.ContentProviderProxyImpl.SettingsProxyImpl
        protected Uri getUriFor(String str) {
            return Settings.System.getUriFor(str);
        }
    }
}
