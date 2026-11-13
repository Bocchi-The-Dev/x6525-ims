package com.android.imsstack.imsservice.mmtel.ut.base;

import android.telephony.ims.ImsCallForwardInfo;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsSsInfo;

/* JADX INFO: loaded from: classes.dex */
public interface IUtListener {
    void lineIdentificationSupplementaryServiceResponse(int i, ImsSsInfo imsSsInfo);

    void utConfigurationCallBarringQueried(int i, ImsSsInfo[] imsSsInfoArr);

    void utConfigurationCallForwardQueried(int i, ImsCallForwardInfo[] imsCallForwardInfoArr);

    void utConfigurationCallWaitingQueried(int i, ImsSsInfo[] imsSsInfoArr);

    void utConfigurationQueryFailed(int i, ImsReasonInfo imsReasonInfo);

    void utConfigurationUpdateFailed(int i, ImsReasonInfo imsReasonInfo);

    void utConfigurationUpdated(int i);
}
