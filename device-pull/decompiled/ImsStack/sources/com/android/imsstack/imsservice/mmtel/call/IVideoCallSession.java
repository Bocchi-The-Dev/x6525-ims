package com.android.imsstack.imsservice.mmtel.call;

import android.telecom.VideoProfile;
import android.telephony.ims.ImsStreamMediaProfile;
import android.telephony.ims.ImsVideoCallProvider;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;

/* JADX INFO: loaded from: classes.dex */
public interface IVideoCallSession {

    public interface EventListener {
        void onCallEvent(int i);
    }

    ICallContext getCallContext();

    ImsStreamMediaProfile getProposedStreamMediaProfile();

    int getSessionModificationType();

    ImsStreamMediaProfile getStreamMediaProfile();

    void onSetCamera(String str);

    void sendSessionModifyRequest(VideoProfile videoProfile, VideoProfile videoProfile2);

    void sendSessionModifyResponse(VideoProfile videoProfile);

    void setEventListener(EventListener eventListener);

    void setVideoCallProvider(ImsVideoCallProvider imsVideoCallProvider);
}
