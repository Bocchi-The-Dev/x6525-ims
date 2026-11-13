package com.spreadtrum.ims.n3am.vowifi;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.telecom.Log;
import com.android.ims.internal.IN3AMVideoStateNoitfy;
import com.spreadtrum.ims.n3am.util.Utils;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class VideoStateNotifyService extends Service {
    private static final String TAG = Utils.getTag(VideoStateNotifyService.class.getSimpleName());
    private SrmiServiceProxy.SrmiChannel mCmChannelSim1 = null;
    private SrmiServiceProxy.SrmiChannel mCmChannelSim2 = null;
    private IBinder mBinder = new VideoStateNotifyImpl(this);

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mCmChannelSim1 = SrmiServiceProxy.getSrmiChannel(this, Constants.SRMI_NAME_CM_SIM1, 0);
        this.mCmChannelSim2 = SrmiServiceProxy.getSrmiChannel(this, Constants.SRMI_NAME_CM_SIM2, 0);
        Log.d(TAG, "Start video state notify service.", new Object[0]);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyVideoQos(int phoneId, int lose, int jitter, int rtt) {
        Log.i(TAG, "Notify video qos. lose: " + lose + ", jitter: " + jitter + ", rtt: " + rtt, new Object[0]);
        Utilities.CmMsgVideoQos msgVideoQos = new Utilities.CmMsgVideoQos();
        msgVideoQos.addAttr(new Utilities.CmAttrVideoQosLoss(Integer.valueOf(lose)));
        msgVideoQos.addAttr(new Utilities.CmAttrVideoQosJitter(Integer.valueOf(jitter)));
        msgVideoQos.addAttr(new Utilities.CmAttrVideoQosRtt(Integer.valueOf(rtt)));
        if (phoneId == 0) {
            this.mCmChannelSim1.sendMsg(msgVideoQos);
        } else if (phoneId == 1) {
            this.mCmChannelSim2.sendMsg(msgVideoQos);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyRtpReceived(int phoneId, boolean isReceived) {
        Log.i(TAG, "Notify rtp received. isReceived: " + isReceived, new Object[0]);
        SrmiServiceProxy.SrmiChannel channel = phoneId == 0 ? this.mCmChannelSim1 : this.mCmChannelSim2;
        if (isReceived) {
            channel.sendMsg(new Utilities.CmMsgVideoRtpReceived());
        } else {
            channel.sendMsg(new Utilities.CmMsgVideoNoRtp());
        }
    }

    private class VideoStateNotifyImpl extends IN3AMVideoStateNoitfy.Stub {
        private VideoStateNotifyService mService;

        public VideoStateNotifyImpl(VideoStateNotifyService service) {
            this.mService = service;
        }

        @Override // com.android.ims.internal.IN3AMVideoStateNoitfy
        public void notifyVideoQos(int phoneId, int lose, int jitter, int rtt) throws RemoteException {
            this.mService.notifyVideoQos(phoneId, lose, jitter, rtt);
        }

        @Override // com.android.ims.internal.IN3AMVideoStateNoitfy
        public void notifyRtpReceived(int phoneId, boolean isReceived) throws RemoteException {
            this.mService.notifyRtpReceived(phoneId, isReceived);
        }
    }
}
