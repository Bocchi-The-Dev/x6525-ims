package com.spreadtrum.ims.datachannel;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.SystemProperties;
import android.util.Log;
import com.newcalllib.datachannel.V1_0.IImsCallParameter;
import com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback;
import com.spreadtrum.ims.ImsCallParameterManager;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsCallParameterService extends Service {
    private static final boolean DEBUG = true;
    public static String PROPERTY_QOSTEST_ENABLE = "persist.vendor.sys.qostest.enable";
    private static final String TAG = "ImsCallQualityService";
    protected final IBinder mIImsCallParameter = new IImsCallParameter.Stub() { // from class: com.spreadtrum.ims.datachannel.ImsCallParameterService.1
        @Override // com.newcalllib.datachannel.V1_0.IImsCallParameter
        public void setImsVideoCallParameterCallback(IImsVideoCallParameterCallback callBack, int slotId, String callId) {
            ImsCallParameterService.logi("IImsCallParameter-setImsVideoCallParameterCallback.");
            ImsCallParameterService.this.setVideoCallParameterCallback(callBack, slotId, callId);
        }
    };

    @Override // android.app.Service
    public void onCreate() {
        if (!SystemProperties.getBoolean(PROPERTY_QOSTEST_ENABLE, false)) {
            logi("onCreate not support qostest.");
        } else {
            logi("onCreate.");
            super.onCreate();
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        logi("Destroyed.");
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        logi("onBind:" + intent.getAction());
        if (!SystemProperties.getBoolean(PROPERTY_QOSTEST_ENABLE, false)) {
            logi("onBind not support qostest.");
            return null;
        }
        return this.mIImsCallParameter;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setVideoCallParameterCallback(IImsVideoCallParameterCallback callBack, int slotId, String callId) {
        if (ImsCallParameterManager.getInstance() != null) {
            ImsCallParameterManager.getInstance().setImsVideoCallParameterCallback(callBack, slotId, callId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String msg) {
        Log.i(TAG, msg);
    }
}
