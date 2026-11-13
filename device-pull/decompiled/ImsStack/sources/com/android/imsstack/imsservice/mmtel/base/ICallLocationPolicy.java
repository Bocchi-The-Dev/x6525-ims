package com.android.imsstack.imsservice.mmtel.base;

import android.telephony.ims.ImsCallProfile;

/* JADX INFO: loaded from: classes.dex */
public interface ICallLocationPolicy {
    long getValidityPeriod();

    long getWaitingTimeForLocationFix();

    boolean isLocationRequired(String str, ImsCallProfile imsCallProfile);

    boolean isPositionInfoRequired();
}
