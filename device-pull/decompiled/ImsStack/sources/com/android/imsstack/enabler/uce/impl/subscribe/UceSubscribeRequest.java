package com.android.imsstack.enabler.uce.impl.subscribe;

import android.net.Uri;
import android.os.Parcel;
import android.util.Pair;
import com.android.imsstack.enabler.uce.impl.jni.UceJNI;
import com.android.imsstack.enabler.uce.interf.SubscribeResponse;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class UceSubscribeRequest {
    private final SubscribeResponse callback;
    private final int mKey;
    private final int mSlotId;
    private final UceJNI mUceJNI;

    public UceSubscribeRequest(SubscribeResponse subscribeResponse, int i, int i2) {
        this(subscribeResponse, i, i2, UceJNI.getInstance());
    }

    public UceSubscribeRequest(SubscribeResponse subscribeResponse, int i, int i2, UceJNI uceJNI) {
        this.mKey = i2;
        this.callback = subscribeResponse;
        this.mSlotId = i;
        this.mUceJNI = uceJNI;
        ImsLog.d(i, "key:" + i2);
    }

    public boolean sendRequest(ArrayList arrayList) {
        ImsLog.i(this.mSlotId, "");
        if (arrayList == null || arrayList.size() == 0) {
            ImsLog.e(this.mSlotId, "remoteUris is empty");
            informCommandError(2);
            return false;
        }
        Parcel parcelObtain = Parcel.obtain();
        int size = arrayList.size();
        if (size == 1) {
            parcelObtain.writeInt(3002);
        } else {
            parcelObtain.writeInt(3003);
        }
        parcelObtain.writeInt(this.mKey);
        parcelObtain.writeInt(size);
        for (int i = 0; i < size; i++) {
            parcelObtain.writeString((String) arrayList.get(i));
        }
        this.mUceJNI.sendMessage(this.mSlotId, parcelObtain);
        return true;
    }

    public void informNetworkResponse(int i, String str, int i2, String str2) {
        ImsLog.d(this.mSlotId, "informNetworkResponse:responseCode=" + i + ", reasonHdrCause=" + i2);
        SubscribeResponse subscribeResponse = this.callback;
        try {
            if (i2 == 0) {
                subscribeResponse.onNetworkResponse(i, str);
            } else {
                subscribeResponse.onNetworkResponse(i, str, i2, str2);
            }
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    public void informCommandError(int i) {
        ImsLog.d(this.mSlotId, "informCommandError:code=" + i);
        try {
            this.callback.onCommandError(i);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    public void informCapabilitiesUpdate(List list) {
        ImsLog.d(this.mSlotId, "informCapabilitiesUpdate");
        try {
            this.callback.onNotifyCapabilitiesUpdate(list);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    public void informTerminate(String str, int i) {
        ImsLog.d(this.mSlotId, "informTerminate:reason=" + str + ",retryAfterSecond=" + i);
        try {
            this.callback.onTerminated(str, TimeUnit.SECONDS.toMillis(i));
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    public void informResourceTerminate(ArrayList arrayList) {
        ArrayList arrayList2 = new ArrayList();
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            UceResourceInfo uceResourceInfo = (UceResourceInfo) obj;
            arrayList2.add(new Pair(Uri.parse(uceResourceInfo.getId()), uceResourceInfo.getReason()));
        }
        try {
            this.callback.onResourceTerminated(arrayList2);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }
}
