package com.android.imsstack.enabler.uce.impl.options;

import android.os.Parcel;
import com.android.imsstack.enabler.uce.impl.jni.UceJNI;
import com.android.imsstack.enabler.uce.impl.utils.UceUtils;
import com.android.imsstack.enabler.uce.interf.RemoteOptionsCallback;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class UceOptionsResponseCallback implements RemoteOptionsCallback {
    public final int mKey;
    private final int mSlotId;
    private final UceJNI mUceJNI;

    public UceOptionsResponseCallback(int i, int i2) {
        this(i, i2, UceJNI.getInstance());
    }

    public UceOptionsResponseCallback(int i, int i2, UceJNI uceJNI) {
        this.mKey = i;
        this.mSlotId = i2;
        this.mUceJNI = uceJNI;
    }

    @Override // com.android.imsstack.enabler.uce.interf.RemoteOptionsCallback
    public void onRespondToCapabilityRequest(Set set, boolean z) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(3005);
        parcelObtain.writeInt(this.mKey);
        parcelObtain.writeInt(200);
        parcelObtain.writeString("");
        if (z || set.isEmpty()) {
            parcelObtain.writeLong(0L);
        } else {
            parcelObtain.writeLong(UceUtils.getCapabilities(set));
        }
        this.mUceJNI.sendMessage(this.mSlotId, parcelObtain);
    }

    @Override // com.android.imsstack.enabler.uce.interf.RemoteOptionsCallback
    public void onRespondToCapabilityRequestWithError(int i, String str) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(3005);
        parcelObtain.writeInt(this.mKey);
        parcelObtain.writeInt(i);
        parcelObtain.writeString(str);
        parcelObtain.writeLong(0L);
        this.mUceJNI.sendMessage(this.mSlotId, parcelObtain);
    }
}
