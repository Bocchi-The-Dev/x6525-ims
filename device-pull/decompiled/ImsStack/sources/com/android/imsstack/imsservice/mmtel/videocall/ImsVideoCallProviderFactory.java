package com.android.imsstack.imsservice.mmtel.videocall;

import com.android.imsstack.enabler.mtc.MtcMediaSession;
import com.android.imsstack.imsservice.mmtel.call.IVideoCallSession;
import com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsVideoCallProviderFactory {
    public static ImsVideoCallProviderBase createVideoCallProvider(IVideoCallSession iVideoCallSession, MtcMediaSession mtcMediaSession) {
        return new ImsVideoCallProviderImpl(iVideoCallSession, mtcMediaSession);
    }
}
