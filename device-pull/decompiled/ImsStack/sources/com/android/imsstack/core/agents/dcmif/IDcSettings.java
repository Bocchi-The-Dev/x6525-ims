package com.android.imsstack.core.agents.dcmif;

import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IDcSettings extends IDc {
    boolean disableN1ModeOnImsPduEstablishFailure();

    int getEmergencyPreferredIpVersion();

    List getImsSupportedAccessNetworks();

    int getPreferredIpVersion();

    boolean isCrossSimEnabledByPlatform();

    boolean isCrossStackRedialCause(EApnType eApnType, int i);

    boolean isEmergencyCallbackModeSupported();

    boolean isImsPdnRequestWithoutMmtelRequired();

    boolean isPermanentFailure(EApnType eApnType, int i);

    boolean isVopsIgnored();
}
