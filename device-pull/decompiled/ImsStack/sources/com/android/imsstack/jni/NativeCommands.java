package com.android.imsstack.jni;

import android.content.Context;
import android.os.Parcel;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.core.config.ServiceCaps;

/* JADX INFO: loaded from: classes.dex */
public abstract class NativeCommands {
    public static void setDeviceConfig(Context context) {
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        int activeSimCount = DeviceConfig.getActiveSimCount();
        boolean zIsVoLteEnabledByDevice = ServiceCaps.isVoLteEnabledByDevice(context, 0);
        boolean zIsVtEnabledByDevice = ServiceCaps.isVtEnabledByDevice(context, 0);
        boolean zIsWfcEnabledByDevice = ServiceCaps.isWfcEnabledByDevice(context, 0);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(supportedSimCount);
        parcelObtain.writeInt(activeSimCount);
        parcelObtain.writeInt(1);
        parcelObtain.writeInt(zIsVoLteEnabledByDevice ? 1 : 0);
        parcelObtain.writeInt(zIsVtEnabledByDevice ? 1 : 0);
        parcelObtain.writeInt(zIsWfcEnabledByDevice ? 1 : 0);
        byte[] bArrMarshall = parcelObtain.marshall();
        parcelObtain.recycle();
        JniImsProxy.sendCommand(1, -1, bArrMarshall);
    }

    public static void startEnabler(int i) {
        JniImsProxy.sendCommand(2, i, null);
    }

    public static void stopEnabler(int i) {
        JniImsProxy.sendCommand(3, i, null);
    }
}
