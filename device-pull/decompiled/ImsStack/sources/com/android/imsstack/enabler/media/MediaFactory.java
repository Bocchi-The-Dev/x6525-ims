package com.android.imsstack.enabler.media;

import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.MtcMediaSession;

/* JADX INFO: loaded from: classes.dex */
public abstract class MediaFactory {
    public static MediaSession createMediaSession(IBaseContext iBaseContext, MtcMediaSession mtcMediaSession) {
        return new MediaSession(iBaseContext, mtcMediaSession);
    }
}
