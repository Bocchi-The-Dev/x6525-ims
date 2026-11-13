package com.android.imsstack.enabler.uce.impl.publish;

import android.os.Parcel;
import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.PreferenceInterface;
import com.android.imsstack.enabler.uce.impl.jni.UceJNI;
import com.android.imsstack.enabler.uce.interf.PublishResponse;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class UcePublishRequest {
    private final PublishResponse callback;
    private long mCapability;
    private String mEtag;
    private int mExtended;
    private final boolean mIsUseExpiredEtag;
    private final int mKey;
    private final PreferenceInterface mPf;
    private String mPidfXml;
    private final int mSlotId;
    private UceJNI mUceJNI;

    public UcePublishRequest(PublishResponse publishResponse, int i, int i2, boolean z) {
        this(publishResponse, i, i2, z, UceJNI.getInstance(), "", (PreferenceInterface) AgentFactory.getInstance().getAgent(PreferenceInterface.class));
    }

    public UcePublishRequest(PublishResponse publishResponse, int i, int i2, boolean z, UceJNI uceJNI, String str, PreferenceInterface preferenceInterface) {
        this.mKey = i2;
        this.callback = publishResponse;
        this.mSlotId = i;
        this.mUceJNI = uceJNI;
        this.mEtag = str;
        this.mPf = preferenceInterface;
        this.mIsUseExpiredEtag = z;
        if (!z || preferenceInterface == null) {
            return;
        }
        this.mEtag = preferenceInterface.getString("publish_etag", i);
    }

    public void setRequestInfo(String str, boolean z, long j) {
        ImsLog.d(this.mSlotId, "setRequestInfo:bAvailability=" + z + ", capability=" + j);
        this.mPidfXml = str;
        this.mExtended = !z ? 0 : 1;
        this.mCapability = j;
    }

    public boolean sendRequest() {
        if (TextUtils.isEmpty(this.mPidfXml)) {
            ImsLog.e(this.mSlotId, "pidfXml is empty");
            informCommandError(2);
            return false;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(3001);
        parcelObtain.writeInt(this.mKey);
        parcelObtain.writeString(this.mPidfXml);
        parcelObtain.writeInt(this.mExtended);
        parcelObtain.writeLong(this.mCapability);
        if (TextUtils.isEmpty(this.mEtag)) {
            parcelObtain.writeInt(0);
        } else {
            parcelObtain.writeInt(1);
            parcelObtain.writeString(this.mEtag);
        }
        this.mUceJNI.sendMessage(this.mSlotId, parcelObtain);
        return true;
    }

    public void informNetworkResponse(int i, String str, int i2, String str2, String str3) {
        PreferenceInterface preferenceInterface;
        ImsLog.d(this.mSlotId, "informNetworkResponse:responseCode=" + i + ", reasonHdrCause=" + i2);
        PublishResponse publishResponse = this.callback;
        try {
            if (i2 <= 0) {
                publishResponse.onNetworkResponse(i, str);
            } else {
                publishResponse.onNetworkResponse(i, str, i2, str2);
            }
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
        if (TextUtils.isEmpty(str3) || (preferenceInterface = this.mPf) == null) {
            return;
        }
        preferenceInterface.putString("publish_etag", str3, this.mSlotId);
    }

    public void informCommandError(int i) {
        ImsLog.d(this.mSlotId, "informCommandError:code=" + i);
        try {
            this.callback.onCommandError(i);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    public int getKey() {
        return this.mKey;
    }
}
