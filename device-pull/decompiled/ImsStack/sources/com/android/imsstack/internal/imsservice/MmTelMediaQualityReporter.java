package com.android.imsstack.internal.imsservice;

import android.telephony.ims.MediaQualityStatus;
import android.telephony.ims.feature.MmTelFeature;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class MmTelMediaQualityReporter {
    private final String mCallId;
    private final MmTelMediaRegistry mMediaRegistry;
    private final MmTelFeature mMmTelFeature;

    MmTelMediaQualityReporter(MmTelMediaRegistry mmTelMediaRegistry, MmTelFeature mmTelFeature, String str) {
        this.mMediaRegistry = mmTelMediaRegistry;
        this.mMmTelFeature = mmTelFeature;
        this.mCallId = str;
    }

    public MmTelMediaRegistry getMediaRegistry() {
        return this.mMediaRegistry;
    }

    public void notifyMediaQualityStatusChanged(int i, int i2, int i3, int i4, long j) {
        try {
            this.mMmTelFeature.notifyMediaQualityStatusChanged(new MediaQualityStatus(this.mCallId, i, i2, i3, i4, j));
        } catch (RuntimeException e) {
            ImsLog.e("notifyMediaQualityStatusChanged ::" + e.toString());
        }
    }
}
