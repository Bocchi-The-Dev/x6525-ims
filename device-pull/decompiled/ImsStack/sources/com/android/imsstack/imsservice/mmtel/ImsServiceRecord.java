package com.android.imsstack.imsservice.mmtel;

import android.content.Context;
import com.android.imsstack.imsservice.base.ImsContext;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.MessageExecutor;

/* JADX INFO: loaded from: classes.dex */
public class ImsServiceRecord {
    private final ImsContext mContext;
    private MessageExecutor mExecutor;
    private ImsServiceRegistry mImsServiceRegistry;
    private int mSlotId;
    private final Object mLock = new Object();
    private Listener mListener = null;
    private ImsConfigImpl mConfig = null;
    private ImsRegistrationImpl mRegistration = null;
    private ImsRegistrationTracker mRegTracker = null;
    private ImsCallApp mCallApp = null;
    private boolean mServiceUp = false;

    public interface Listener {
        void onServiceRecordStateChanged();
    }

    public ImsServiceRecord(Context context, MessageExecutor messageExecutor, int i) {
        this.mExecutor = null;
        this.mSlotId = -1;
        log("ImsServiceRecord :: phoneId=" + i);
        ImsContext imsContext = new ImsContext(context, messageExecutor, i);
        this.mContext = imsContext;
        this.mExecutor = messageExecutor;
        this.mImsServiceRegistry = ImsServiceRegistry.getInstance(imsContext.getSlotId());
        this.mSlotId = i;
        getRegistration();
        getRegistrationTracker();
    }

    public void setImsService(ImsServiceRegistry imsServiceRegistry) {
        this.mImsServiceRegistry = imsServiceRegistry;
    }

    public void broadcastServiceUp() {
        synchronized (this.mLock) {
            try {
                if (this.mServiceUp) {
                    log("Ims service is already up");
                    return;
                }
                this.mServiceUp = true;
                Listener listener = this.mListener;
                logi("broadcastServiceUp :: phoneId=" + this.mContext.getPhoneId());
                if (listener != null) {
                    listener.onServiceRecordStateChanged();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public ImsCallApp getCallApp() {
        ImsCallApp imsCallApp;
        synchronized (this.mLock) {
            imsCallApp = this.mCallApp;
        }
        return imsCallApp;
    }

    public ImsConfigImpl getConfig() {
        ImsConfigImpl imsConfigImpl;
        logi("getConfig :: slotid =" + this.mSlotId);
        synchronized (this.mLock) {
            try {
                if (this.mConfig == null) {
                    this.mConfig = new ImsConfigImpl(this.mContext);
                }
                imsConfigImpl = this.mConfig;
            } catch (Throwable th) {
                throw th;
            }
        }
        return imsConfigImpl;
    }

    public ImsRegistrationImpl getRegistration() {
        ImsRegistrationImpl imsRegistrationImpl;
        logi("getRegistration :: slotid =" + this.mSlotId);
        synchronized (this.mLock) {
            try {
                if (this.mRegistration == null) {
                    this.mRegistration = new ImsRegistrationImpl();
                }
                imsRegistrationImpl = this.mRegistration;
            } catch (Throwable th) {
                throw th;
            }
        }
        return imsRegistrationImpl;
    }

    public ImsRegistrationTracker getRegistrationTracker() {
        ImsRegistrationTracker imsRegistrationTracker;
        synchronized (this.mLock) {
            try {
                if (this.mRegTracker == null) {
                    this.mRegTracker = new ImsRegistrationTracker(this.mContext, getRegistration());
                }
                imsRegistrationTracker = this.mRegTracker;
            } catch (Throwable th) {
                throw th;
            }
        }
        return imsRegistrationTracker;
    }

    public boolean isServiceUp() {
        boolean z;
        synchronized (this.mLock) {
            z = this.mServiceUp;
        }
        return z;
    }

    public void reconfigure() {
        synchronized (this.mLock) {
            try {
                if (this.mConfig != null) {
                    logi("reconfigure");
                    this.mConfig.clear();
                    this.mConfig.init();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void setCallApp(ImsCallApp imsCallApp) {
        synchronized (this.mLock) {
            this.mCallApp = imsCallApp;
        }
    }

    public void setListener(Listener listener) {
        synchronized (this.mLock) {
            this.mListener = listener;
        }
    }

    public void disableIms() {
        this.mImsServiceRegistry.setImsEnabled(false);
    }

    public void enableIms() {
        this.mImsServiceRegistry.setImsEnabled(true);
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        ImsRegistrationTracker imsRegistrationTracker = this.mRegTracker;
        if (imsRegistrationTracker != null) {
            imsRegistrationTracker.dump(indentingPrintWriter);
        }
        ImsCallApp imsCallApp = this.mCallApp;
        if (imsCallApp != null) {
            imsCallApp.dump(indentingPrintWriter);
        }
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
