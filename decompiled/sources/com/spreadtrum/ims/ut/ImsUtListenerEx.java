package com.spreadtrum.ims.ut;

import android.os.Bundle;
import android.os.RemoteException;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsSsInfo;
import android.util.Log;
import com.android.ims.internal.IImsUtListenerEx;
import com.android.ims.internal.ImsCallForwardInfoEx;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsUtListenerEx {
    private static final String LOG_TAG = "ImsUtListenerEx";
    private IImsUtListenerEx mServiceInterface;

    public void onUtConfigurationUpdated(int id) {
        try {
            this.mServiceInterface.utConfigurationUpdated(null, id);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationUpdated: remote exception");
        }
    }

    public void onUtConfigurationUpdateFailed(int id, ImsReasonInfo error) {
        try {
            this.mServiceInterface.utConfigurationUpdateFailed(null, id, error);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationUpdateFailed: remote exception");
        }
    }

    public void onUtConfigurationQueried(int id, Bundle ssInfo) {
        try {
            this.mServiceInterface.utConfigurationQueried(null, id, ssInfo);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationQueried: remote exception");
        }
    }

    public void onUtConfigurationQueryFailed(int id, ImsReasonInfo error) {
        try {
            this.mServiceInterface.utConfigurationQueryFailed(null, id, error);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationQueryFailed: remote exception");
        }
    }

    public void onUtConfigurationCallBarringQueried(int id, ImsSsInfo[] cbInfo) {
        try {
            this.mServiceInterface.utConfigurationCallBarringQueried(null, id, cbInfo);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationCallBarringQueried: remote exception");
        }
    }

    public void onUtConfigurationCallForwardQueried(int id, ImsCallForwardInfoEx[] cfInfo) {
        try {
            this.mServiceInterface.utConfigurationCallForwardQueried(null, id, cfInfo);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationCallForwardQueried: remote exception");
        }
    }

    public void onUtConfigurationCallWaitingQueried(int id, ImsSsInfo[] cwInfo) {
        try {
            this.mServiceInterface.utConfigurationCallWaitingQueried(null, id, cwInfo);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationCallWaitingQueried: remote exception");
        }
    }

    public void onUtConfigurationCallBarringFailed(int id, int[] result, int errorCode) {
        try {
            this.mServiceInterface.utConfigurationCallBarringFailed(id, result, errorCode);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationCallBarringFailed: remote exception");
        }
    }

    public void onUtConfigurationCallBarringResult(int id, int[] result) {
        try {
            this.mServiceInterface.utConfigurationCallBarringResult(id, result);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "utConfigurationCallBarringResult: remote exception");
        }
    }

    public void onImsCallBarringRequiredChange(boolean pwdRequired) {
        try {
            this.mServiceInterface.onImsCallBarringRequiredChange(pwdRequired);
        } catch (RemoteException e) {
            Log.w(LOG_TAG, "onImsCallBarringRequiredChange: remote exception");
        } catch (NoSuchMethodError e2) {
            Log.w(LOG_TAG, "onImsCallBarringRequiredChange: method unavailable on this framework");
        }
    }

    public ImsUtListenerEx(IImsUtListenerEx serviceInterface) {
        this.mServiceInterface = serviceInterface;
    }

    public IImsUtListenerEx getListenerInterface() {
        return this.mServiceInterface;
    }
}
