package com.spreadtrum.ims;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Parcel;
import android.text.TextUtils;
import android.util.Log;
import com.newcalllib.datachannel.V1_0.IAudioCallParameter;
import com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback;
import com.newcalllib.datachannel.V1_0.IVideoCallParameter;
import java.util.HashMap;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsCallParameterManager {
    private static final String IMS_AUDIO_QUALITY_EXC_UNSOL_EVENTID = "260";
    private static final String IMS_AUDIO_QUALITY_EXC_UNSOL_SCENEID = "4161";
    private static final String TAG = "ImsCallParameterManager";
    private static ImsCallParameterManager mInstance;
    private static final Object mObj = new Object();
    private Context mContext;
    private ImsService mImsService;
    private HashMap<String, IImsVideoCallParameterCallback> mImsVTParameterCallbacks = new HashMap<>();

    private ImsCallParameterManager(Context context, ImsService imsService) {
        this.mImsService = imsService;
        this.mContext = context;
    }

    public static ImsCallParameterManager init(Context context, ImsService imsService) {
        ImsCallParameterManager imsCallParameterManager;
        synchronized (mObj) {
            if (mInstance == null) {
                mInstance = new ImsCallParameterManager(context, imsService);
            }
            imsCallParameterManager = mInstance;
        }
        return imsCallParameterManager;
    }

    public static ImsCallParameterManager getInstance() {
        ImsCallParameterManager imsCallParameterManager;
        synchronized (mObj) {
            imsCallParameterManager = mInstance;
        }
        return imsCallParameterManager;
    }

    public void setImsVideoCallParameterCallback(IImsVideoCallParameterCallback callBack, int slotId, String callId) {
        logd("setImsVideoCallParameterCallback->callBack:" + callBack + " callId:" + callId);
        String callSessionId = this.mImsService.getCallSessionId(callId);
        if (!TextUtils.isEmpty(callSessionId)) {
            this.mImsVTParameterCallbacks.put(callSessionId, callBack);
        } else {
            logd("setImsVideoCallParameterCallback maybe callsessionId null callSessionId:" + callSessionId);
        }
    }

    public void setVideoNegParameters(Parcel data, int serviceId, String callSessionId) {
        if (data == null) {
            logd("setVideoNegParameters() data is null");
            return;
        }
        IImsVideoCallParameterCallback iImsVideoCallParameterCallback = this.mImsVTParameterCallbacks.get(callSessionId);
        if (iImsVideoCallParameterCallback == null) {
            logd("setVideoNegParameters() iImsVideoCallParameterCallback is null");
            return;
        }
        String codecFormat = data.readString8();
        int targetBitRate = data.readInt();
        int targetWidth = data.readInt();
        int targetHeight = data.readInt();
        int targetFrameRate = data.readInt();
        IVideoCallParameter iVideoCallParameter = new IVideoCallParameter();
        iVideoCallParameter.setCodecFormat(codecFormat);
        iVideoCallParameter.setTargetBitRate(targetBitRate);
        iVideoCallParameter.setTargetResolutionWidth(targetWidth);
        iVideoCallParameter.setTargetResolutionHeight(targetHeight);
        iVideoCallParameter.setTargetFrameRate(targetFrameRate);
        iVideoCallParameter.setSendResolutionWidth(-1);
        iVideoCallParameter.setRecvResolutionWidth(-1);
        iVideoCallParameter.setSendResolutionHeight(-1);
        iVideoCallParameter.setRecvResolutionHeight(-1);
        iVideoCallParameter.setSendFrameRate(-1);
        iVideoCallParameter.setRecvFrameRate(-1);
        iVideoCallParameter.setDownLinkBitRate(-1);
        iVideoCallParameter.setUpLinkBitRate(-1);
        iVideoCallParameter.setDownLinkLossRate(-1.0f);
        iVideoCallParameter.setmRTT(-1);
        iVideoCallParameter.setmJitter(-1);
        iVideoCallParameter.setFractionLost(-1);
        try {
            logd("setVideoNegParameters, iVideoCallParameter = " + iVideoCallParameter);
            iImsVideoCallParameterCallback.onVideoCallParameterResponse(iVideoCallParameter, serviceId - 1, this.mImsService.getCallId(callSessionId));
        } catch (Exception e) {
            logd("setVideoNegParameters-Exception: " + e);
        }
    }

    public void setVideoRealParameters(Parcel data, int serviceId, String callSessionId) {
        IImsVideoCallParameterCallback iImsVideoCallParameterCallback;
        if (data == null) {
            logd("setVideoRealParameters() data is null");
            return;
        }
        IImsVideoCallParameterCallback iImsVideoCallParameterCallback2 = this.mImsVTParameterCallbacks.get(callSessionId);
        if (iImsVideoCallParameterCallback2 == null) {
            logd("setVideoRealParameters() iImsVideoCallParameterCallback is null");
            return;
        }
        int sendResolWidth = data.readInt();
        int recvResolWidth = data.readInt();
        int sendResolHeight = data.readInt();
        int recvResolHeight = data.readInt();
        int sendFrameRate = data.readInt();
        int recvFrameRate = data.readInt();
        int downLinkBitRate = data.readInt();
        int upLinkBitRate = data.readInt();
        float downLinkLossRate = data.readFloat();
        int RTT = data.readInt();
        int jitter = data.readInt();
        int fractionLost = data.readInt();
        IVideoCallParameter iVideoCallParameter = new IVideoCallParameter();
        iVideoCallParameter.setCodecFormat("");
        iVideoCallParameter.setTargetBitRate(-1);
        iVideoCallParameter.setTargetResolutionWidth(-1);
        iVideoCallParameter.setTargetResolutionHeight(-1);
        iVideoCallParameter.setTargetFrameRate(-1);
        iVideoCallParameter.setSendResolutionWidth(sendResolWidth);
        iVideoCallParameter.setRecvResolutionWidth(recvResolWidth);
        iVideoCallParameter.setSendResolutionHeight(sendResolHeight);
        iVideoCallParameter.setRecvResolutionHeight(recvResolHeight);
        iVideoCallParameter.setSendFrameRate(sendFrameRate);
        iVideoCallParameter.setRecvFrameRate(recvFrameRate);
        iVideoCallParameter.setDownLinkBitRate(downLinkBitRate);
        iVideoCallParameter.setUpLinkBitRate(upLinkBitRate);
        iVideoCallParameter.setDownLinkLossRate(downLinkLossRate);
        iVideoCallParameter.setmRTT(RTT);
        iVideoCallParameter.setmJitter(jitter);
        iVideoCallParameter.setFractionLost(fractionLost);
        try {
            try {
                logd("setVideoRealParameters, iVideoCallParameter = " + iVideoCallParameter);
                iImsVideoCallParameterCallback = iImsVideoCallParameterCallback2;
                try {
                    iImsVideoCallParameterCallback.onVideoCallParameterResponse(iVideoCallParameter, serviceId - 1, this.mImsService.getCallId(callSessionId));
                } catch (Exception e) {
                    e = e;
                    logd("setVideoRealParameters-Exception: " + e);
                }
            } catch (Exception e2) {
                e = e2;
                iImsVideoCallParameterCallback = iImsVideoCallParameterCallback2;
            }
        } catch (Exception e3) {
            e = e3;
            iImsVideoCallParameterCallback = iImsVideoCallParameterCallback2;
        }
    }

    public void setAudioParameters(Object data, int serviceId) {
        if (data == null) {
            logd("setAudioParameters() data is null");
            return;
        }
        AsyncResult ar = (AsyncResult) data;
        if (ar.result == null) {
            logd("setAudioParameters() and  ar.result is null");
            return;
        }
        String audioInfo = (String) ar.result;
        String[] strArr = audioInfo.split(",");
        logd("setAudioParameters() and  strArr.length = " + strArr.length);
        if (strArr.length != 11) {
            return;
        }
        String callSessionId = strArr[2];
        Log.d(TAG, "setAudioParameters eventId:" + strArr[0] + ", sceneId:" + strArr[1] + ", callSessionId:" + callSessionId);
        if (!IMS_AUDIO_QUALITY_EXC_UNSOL_EVENTID.equals(strArr[0]) || !IMS_AUDIO_QUALITY_EXC_UNSOL_SCENEID.equals(strArr[1])) {
            return;
        }
        IImsVideoCallParameterCallback iImsVideoCallParameterCallback = this.mImsVTParameterCallbacks.get(callSessionId);
        if (iImsVideoCallParameterCallback == null) {
            logd("setAudioParameters() iImsVideoCallParameterCallback is null");
            return;
        }
        IAudioCallParameter iAudioCallParameter = new IAudioCallParameter();
        iAudioCallParameter.setCodecFormat(strArr[3]);
        iAudioCallParameter.setTargetBitRate(Integer.parseInt(TextUtils.isEmpty(strArr[4]) ? "-1" : strArr[4]));
        iAudioCallParameter.setDownLinkBitRate(Integer.parseInt(TextUtils.isEmpty(strArr[5]) ? "-1" : strArr[5]));
        iAudioCallParameter.setUpLinkBitRate(Integer.parseInt(TextUtils.isEmpty(strArr[6]) ? "-1" : strArr[6]));
        iAudioCallParameter.setDownLinkLossRate(Integer.parseInt(TextUtils.isEmpty(strArr[7]) ? "-1" : strArr[7]));
        iAudioCallParameter.setmRTT(Integer.parseInt(TextUtils.isEmpty(strArr[8]) ? "-1" : strArr[8]));
        iAudioCallParameter.setmJitter(Integer.parseInt(TextUtils.isEmpty(strArr[9]) ? "-1" : strArr[9]));
        iAudioCallParameter.setFractionLost(Integer.parseInt(TextUtils.isEmpty(strArr[10]) ? "-1" : strArr[10]));
        try {
            Log.d(TAG, "setAudioParameters-iAudioCallParameter: " + iAudioCallParameter);
            iImsVideoCallParameterCallback.onAudioCallParameterResponse(iAudioCallParameter, serviceId - 1, this.mImsService.getCallId(callSessionId));
        } catch (Exception e) {
            logd("setAudioParameters-Exception: " + e);
        }
    }

    private static void logd(String msg) {
        Log.d(TAG, msg);
    }
}
