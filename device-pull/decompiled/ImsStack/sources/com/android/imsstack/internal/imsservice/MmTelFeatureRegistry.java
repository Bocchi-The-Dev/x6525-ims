package com.android.imsstack.internal.imsservice;

import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ContentProviderProxy;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class MmTelFeatureRegistry {
    public static final String RTT_MODE_SETTING = "dialer_rtt_configuration";
    private volatile boolean mAdvancedCallingSettingEnabled;
    private final Handler mHandler;
    private final Set mListeners;
    private volatile int mRttMode;
    private final int mSlotId;
    private volatile int mSrvccState;
    private volatile boolean mTerminalBasedCallWaitingEnabled;
    private volatile int mTtyMode;
    private final UserSettings mUserSettings;
    private volatile int mVoWiFiMode;
    private volatile int mVoWiFiRoamingMode;
    private volatile boolean mVoWiFiRoamingSettingEnabled;
    private volatile boolean mVoWiFiSettingEnabled;
    private volatile boolean mVtSettingEnabled;

    public interface Listener {
        default void onAdvancedCallingSettingChanged() {
        }

        default void onRttModeChanged() {
        }

        default void onSrvccStateChanged(int i) {
        }

        default void onTerminalBasedCallWaitingStatusChanged() {
        }

        default void onVoWiFiSettingChanged() {
        }

        default void onVtSettingChanged() {
        }
    }

    public static long getSimultaneousCallingCapabilities() {
        return 8L;
    }

    public static long getTerminalBasedServiceCapabilities() {
        return 4L;
    }

    public class UserSettings {
        private Uri mAdvancedCallingSettingUri;
        private SystemServiceProxy.ImsMmTelManagerProxy mMmTelManagerProxy;
        private Uri mRttModeUri;
        private ContentObserver mSettingsObserver;
        private int mSubId = -1;
        private Uri mVoWiFiModeUri;
        private Uri mVoWiFiRoamingModeUri;
        private Uri mVoWiFiRoamingSettingUri;
        private Uri mVoWiFiSettingUri;
        private Uri mVtSettingUri;

        public UserSettings() {
        }

        protected void init() {
            int subId = MSimUtils.getSubId(MmTelFeatureRegistry.this.mSlotId);
            if (this.mSubId != subId) {
                ImsLog.i(MmTelFeatureRegistry.this.mSlotId, "UserSettings#init: " + this.mSubId + " >> " + subId);
                unregisterSettingsObserver();
                this.mSubId = subId;
                this.mMmTelManagerProxy = getImsMmTelManagerProxy();
                if (MSimUtils.isValidSubId(this.mSubId)) {
                    registerSettingsObserver();
                }
            }
        }

        protected ContentObserver getContentObserver() {
            return this.mSettingsObserver;
        }

        public boolean isAdvancedCallingSettingEnabled() {
            try {
                SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = this.mMmTelManagerProxy;
                if (imsMmTelManagerProxy != null) {
                    return imsMmTelManagerProxy.isAdvancedCallingSettingEnabled();
                }
                return false;
            } catch (Exception e) {
                ImsLog.e(MmTelFeatureRegistry.this.mSlotId, "isAdvancedCallingSettingEnabled: " + e.toString());
                return false;
            }
        }

        public boolean isVtSettingEnabled() {
            try {
                SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = this.mMmTelManagerProxy;
                if (imsMmTelManagerProxy != null) {
                    return imsMmTelManagerProxy.isVtSettingEnabled();
                }
                return false;
            } catch (Exception e) {
                ImsLog.e(MmTelFeatureRegistry.this.mSlotId, "isVtSettingEnabled: " + e.toString());
                return false;
            }
        }

        public boolean isVoWiFiSettingEnabled() {
            try {
                SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = this.mMmTelManagerProxy;
                if (imsMmTelManagerProxy != null) {
                    return imsMmTelManagerProxy.isVoWiFiSettingEnabled();
                }
                return false;
            } catch (Exception e) {
                ImsLog.e(MmTelFeatureRegistry.this.mSlotId, "isVoWiFiSettingEnabled: " + e.toString());
                return false;
            }
        }

        public int getVoWiFiModeSetting() {
            try {
                SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = this.mMmTelManagerProxy;
                if (imsMmTelManagerProxy != null) {
                    return imsMmTelManagerProxy.getVoWiFiModeSetting();
                }
                return 2;
            } catch (Exception e) {
                ImsLog.e(MmTelFeatureRegistry.this.mSlotId, "getVoWiFiModeSetting: " + e.toString());
                return 2;
            }
        }

        public boolean isVoWiFiRoamingSettingEnabled() {
            try {
                SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = this.mMmTelManagerProxy;
                if (imsMmTelManagerProxy != null) {
                    return imsMmTelManagerProxy.isVoWiFiRoamingSettingEnabled();
                }
                return false;
            } catch (Exception e) {
                ImsLog.e(MmTelFeatureRegistry.this.mSlotId, "isVoWiFiRoamingSettingEnabled: " + e.toString());
                return false;
            }
        }

        public int getVoWiFiRoamingModeSetting() {
            try {
                SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = this.mMmTelManagerProxy;
                if (imsMmTelManagerProxy != null) {
                    return imsMmTelManagerProxy.getVoWiFiRoamingModeSetting();
                }
                return 2;
            } catch (Exception e) {
                ImsLog.e(MmTelFeatureRegistry.this.mSlotId, "getVoWiFiRoamingModeSetting: " + e.toString());
                return 2;
            }
        }

        private SystemServiceProxy.ImsMmTelManagerProxy getImsMmTelManagerProxy() {
            return ((SystemServiceProxy.ImsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ImsManagerProxy.class)).getImsMmTelManagerProxy(this.mSubId);
        }

        private void registerSettingsObserver() {
            if (this.mSettingsObserver == null) {
                this.mSettingsObserver = new ContentObserver(MmTelFeatureRegistry.this.mHandler) { // from class: com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.UserSettings.1
                    @Override // android.database.ContentObserver
                    public void onChange(boolean z, Uri uri) {
                        if (uri == null) {
                            return;
                        }
                        boolean zEquals = uri.equals(UserSettings.this.mAdvancedCallingSettingUri);
                        UserSettings userSettings = UserSettings.this;
                        if (zEquals) {
                            MmTelFeatureRegistry.this.updateAdvancedCallingSetting();
                            return;
                        }
                        boolean zEquals2 = uri.equals(userSettings.mVtSettingUri);
                        UserSettings userSettings2 = UserSettings.this;
                        if (zEquals2) {
                            MmTelFeatureRegistry.this.updateVtSetting();
                            return;
                        }
                        boolean zEquals3 = uri.equals(userSettings2.mVoWiFiSettingUri);
                        UserSettings userSettings3 = UserSettings.this;
                        if (zEquals3) {
                            MmTelFeatureRegistry.this.updateVoWiFiSetting();
                            return;
                        }
                        boolean zEquals4 = uri.equals(userSettings3.mVoWiFiModeUri);
                        UserSettings userSettings4 = UserSettings.this;
                        if (zEquals4) {
                            MmTelFeatureRegistry.this.updateVoWiFiMode();
                            return;
                        }
                        boolean zEquals5 = uri.equals(userSettings4.mVoWiFiRoamingSettingUri);
                        UserSettings userSettings5 = UserSettings.this;
                        if (zEquals5) {
                            MmTelFeatureRegistry.this.updateVoWiFiRoamingSetting();
                            return;
                        }
                        boolean zEquals6 = uri.equals(userSettings5.mVoWiFiRoamingModeUri);
                        UserSettings userSettings6 = UserSettings.this;
                        if (zEquals6) {
                            MmTelFeatureRegistry.this.updateVoWiFiRoamingMode();
                            return;
                        }
                        boolean zEquals7 = uri.equals(userSettings6.mRttModeUri);
                        UserSettings userSettings7 = UserSettings.this;
                        if (zEquals7) {
                            MmTelFeatureRegistry.this.updateRttMode();
                            return;
                        }
                        ImsLog.d(MmTelFeatureRegistry.this.mSlotId, "Unknown URI: " + uri);
                    }
                };
            }
            ContentProviderProxy contentProviderProxy = AppContext.getInstance().getContentProviderProxy();
            Uri uriFor = getUriFor(SubscriptionManager.ADVANCED_CALLING_ENABLED_CONTENT_URI);
            this.mAdvancedCallingSettingUri = uriFor;
            contentProviderProxy.registerContentObserver(uriFor, this.mSettingsObserver);
            Uri uriFor2 = getUriFor(SubscriptionManager.VT_ENABLED_CONTENT_URI);
            this.mVtSettingUri = uriFor2;
            contentProviderProxy.registerContentObserver(uriFor2, this.mSettingsObserver);
            Uri uriFor3 = getUriFor(SubscriptionManager.WFC_ENABLED_CONTENT_URI);
            this.mVoWiFiSettingUri = uriFor3;
            contentProviderProxy.registerContentObserver(uriFor3, this.mSettingsObserver);
            Uri uriFor4 = getUriFor(SubscriptionManager.WFC_MODE_CONTENT_URI);
            this.mVoWiFiModeUri = uriFor4;
            contentProviderProxy.registerContentObserver(uriFor4, this.mSettingsObserver);
            Uri uriFor5 = getUriFor(SubscriptionManager.WFC_ROAMING_ENABLED_CONTENT_URI);
            this.mVoWiFiRoamingSettingUri = uriFor5;
            contentProviderProxy.registerContentObserver(uriFor5, this.mSettingsObserver);
            Uri uriFor6 = getUriFor(SubscriptionManager.WFC_ROAMING_MODE_CONTENT_URI);
            this.mVoWiFiRoamingModeUri = uriFor6;
            contentProviderProxy.registerContentObserver(uriFor6, this.mSettingsObserver);
            Uri uriFor7 = Settings.Secure.getUriFor(MmTelFeatureRegistry.RTT_MODE_SETTING);
            this.mRttModeUri = uriFor7;
            contentProviderProxy.registerContentObserver(uriFor7, this.mSettingsObserver);
        }

        private void unregisterSettingsObserver() {
            if (this.mSettingsObserver != null) {
                AppContext.getInstance().getContentProviderProxy().unregisterContentObserver(this.mSettingsObserver);
                this.mAdvancedCallingSettingUri = null;
                this.mVtSettingUri = null;
                this.mVoWiFiSettingUri = null;
                this.mVoWiFiModeUri = null;
                this.mVoWiFiRoamingSettingUri = null;
                this.mVoWiFiRoamingModeUri = null;
                this.mRttModeUri = null;
                this.mSettingsObserver = null;
            }
        }

        private Uri getUriFor(Uri uri) {
            return Uri.withAppendedPath(uri, String.valueOf(this.mSubId));
        }
    }

    MmTelFeatureRegistry(int i) {
        this.mTerminalBasedCallWaitingEnabled = (4 & getTerminalBasedServiceCapabilities()) > 0;
        this.mSrvccState = -1;
        this.mTtyMode = 0;
        this.mListeners = new CopyOnWriteArraySet();
        this.mUserSettings = new UserSettings();
        this.mVoWiFiMode = 2;
        this.mVoWiFiRoamingMode = 2;
        this.mRttMode = 0;
        this.mSlotId = i;
        this.mHandler = new Handler(AppContext.getInstance().getMainLooper());
    }

    public void initUserSettings() {
        this.mUserSettings.init();
        updateAdvancedCallingSetting();
        updateVtSetting();
        updateVoWiFiSettings();
        updateRttMode();
    }

    public boolean isTerminalBasedCallWaitingEnabled() {
        return this.mTerminalBasedCallWaitingEnabled;
    }

    public void setTerminalBasedCallWaitingStatus(boolean z) {
        if (this.mTerminalBasedCallWaitingEnabled != z) {
            ImsLog.i(this.mSlotId, "setTerminalBasedCallWaitingStatus: " + this.mTerminalBasedCallWaitingEnabled + " >> " + z);
            this.mTerminalBasedCallWaitingEnabled = z;
            notifyTerminalBasedCallWaitingStatusChanged();
        }
    }

    public void setSrvccState(int i) {
        if (this.mSrvccState != i) {
            ImsLog.i(this.mSlotId, "setSrvccState: " + srvccStateToString(this.mSrvccState) + " >> " + srvccStateToString(i));
            if (i == 0) {
                this.mSrvccState = i;
            } else {
                this.mSrvccState = -1;
            }
            notifySrvccStateChanged(i);
        }
    }

    public int getTtyMode() {
        return this.mTtyMode;
    }

    public void setTtyMode(int i) {
        if (this.mTtyMode != i) {
            ImsLog.i(this.mSlotId, "setTtyMode: " + this.mTtyMode + " >> " + i);
            this.mTtyMode = i;
        }
    }

    public boolean isAdvancedCallingSettingEnabled() {
        return this.mAdvancedCallingSettingEnabled;
    }

    public boolean isVtSettingEnabled() {
        return this.mVtSettingEnabled;
    }

    public boolean isVoWiFiSettingEnabled() {
        return this.mVoWiFiSettingEnabled;
    }

    public int getVoWiFiModeSetting() {
        return this.mVoWiFiMode;
    }

    public int getRttMode() {
        return this.mRttMode;
    }

    public void addListener(Listener listener) {
        this.mListeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.mListeners.remove(listener);
    }

    private void notifySrvccStateChanged(int i) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onSrvccStateChanged(i);
        }
    }

    private void notifyTerminalBasedCallWaitingStatusChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onTerminalBasedCallWaitingStatusChanged();
        }
    }

    private void notifyAdvancedCallingSettingChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onAdvancedCallingSettingChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAdvancedCallingSetting() {
        boolean zIsAdvancedCallingSettingEnabled = this.mUserSettings.isAdvancedCallingSettingEnabled();
        if (this.mAdvancedCallingSettingEnabled != zIsAdvancedCallingSettingEnabled) {
            ImsLog.i(this.mSlotId, "isAdvancedCallingSettingEnabled: " + this.mAdvancedCallingSettingEnabled + " >> " + zIsAdvancedCallingSettingEnabled);
            this.mAdvancedCallingSettingEnabled = zIsAdvancedCallingSettingEnabled;
            notifyAdvancedCallingSettingChanged();
        }
    }

    private void notifyVtSettingChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onVtSettingChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVtSetting() {
        boolean zIsVtSettingEnabled = this.mUserSettings.isVtSettingEnabled();
        if (this.mVtSettingEnabled != zIsVtSettingEnabled) {
            ImsLog.i(this.mSlotId, "isVtSettingEnabled: " + this.mVtSettingEnabled + " >> " + zIsVtSettingEnabled);
            this.mVtSettingEnabled = zIsVtSettingEnabled;
            notifyVtSettingChanged();
        }
    }

    private void notifyVoWiFiSettingChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onVoWiFiSettingChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVoWiFiSetting() {
        boolean zIsVoWiFiSettingEnabled = this.mUserSettings.isVoWiFiSettingEnabled();
        if (this.mVoWiFiSettingEnabled != zIsVoWiFiSettingEnabled) {
            ImsLog.i(this.mSlotId, "updateVoWiFiSetting: " + this.mVoWiFiSettingEnabled + " >> " + zIsVoWiFiSettingEnabled);
            this.mVoWiFiSettingEnabled = zIsVoWiFiSettingEnabled;
            notifyVoWiFiSettingChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVoWiFiMode() {
        int voWiFiModeSetting = this.mUserSettings.getVoWiFiModeSetting();
        if (this.mVoWiFiMode != voWiFiModeSetting) {
            ImsLog.i(this.mSlotId, "updateVoWiFiMode: " + this.mVoWiFiMode + " >> " + voWiFiModeSetting);
            this.mVoWiFiMode = voWiFiModeSetting;
            notifyVoWiFiSettingChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVoWiFiRoamingSetting() {
        boolean zIsVoWiFiRoamingSettingEnabled = this.mUserSettings.isVoWiFiRoamingSettingEnabled();
        if (this.mVoWiFiRoamingSettingEnabled != zIsVoWiFiRoamingSettingEnabled) {
            ImsLog.i(this.mSlotId, "updateVoWiFiRoamingSetting: " + this.mVoWiFiSettingEnabled + " >> " + zIsVoWiFiRoamingSettingEnabled);
            this.mVoWiFiRoamingSettingEnabled = zIsVoWiFiRoamingSettingEnabled;
            notifyVoWiFiSettingChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVoWiFiRoamingMode() {
        int voWiFiRoamingModeSetting = this.mUserSettings.getVoWiFiRoamingModeSetting();
        if (this.mVoWiFiRoamingMode != voWiFiRoamingModeSetting) {
            ImsLog.i(this.mSlotId, "updateVoWiFiRoamingMode: " + this.mVoWiFiRoamingMode + " >> " + voWiFiRoamingModeSetting);
            this.mVoWiFiRoamingMode = voWiFiRoamingModeSetting;
            notifyVoWiFiSettingChanged();
        }
    }

    private void updateVoWiFiSettings() {
        updateVoWiFiSetting();
        updateVoWiFiMode();
        updateVoWiFiRoamingSetting();
        updateVoWiFiRoamingMode();
    }

    private void notifyRttModeChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onRttModeChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRttMode() {
        int i = AppContext.getInstance().getContentProviderProxy().getSecureSettings().getInt(RTT_MODE_SETTING, 0);
        if (this.mRttMode != i) {
            ImsLog.i(this.mSlotId, "updateRttMode: " + this.mRttMode + " >> " + i);
            this.mRttMode = i;
            notifyRttModeChanged();
        }
    }

    private static String srvccStateToString(int i) {
        if (i == 0) {
            return "STARTED";
        }
        if (i == 1) {
            return "COMPLETED";
        }
        if (i == 2) {
            return "FAILED";
        }
        if (i == 3) {
            return "CANCELED";
        }
        return "NONE";
    }
}
