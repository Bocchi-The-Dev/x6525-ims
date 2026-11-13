package com.spreadtrum.ims.vt;

import android.content.Context;
import android.net.Uri;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.os.PersistableBundle;
import android.telecom.VideoProfile;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.Surface;
import com.spreadtrum.ims.CarrierConfigStrings;
import com.spreadtrum.ims.ImsCallParameterManager;
import com.spreadtrum.ims.ImsCallSessionImpl;
import com.spreadtrum.ims.ImsDriverCall;
import com.spreadtrum.ims.ImsRadioInterface;
import com.spreadtrum.ims.ImsService;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class VTManagerProxy {
    private static final int EVENT_CONNECTION_AUDIO_QUALITY_CHANGED = 404;
    private static final int EVENT_CONNECTION_LOCAL_VIDEO_CAPABILITY_CHANGED = 401;
    private static final int EVENT_CONNECTION_REMOTE_VIDEO_CAPABILITY_CHANGED = 402;
    private static final int EVENT_CONNECTION_VIDEO_PROVIDER_CHANGED = 403;
    private static final int EVENT_CONNECTION_VIDEO_STATE_CHANGED = 400;
    private static final int EVENT_HANDOVER_STATE_CHANGED = 103;
    private static final int EVENT_IMS_VIDEO_QOS = 303;
    public static final int EVENT_ON_SET_CAMERA = 200;
    public static final int EVENT_ON_SET_DEVICE_ORIENTATION = 204;
    public static final int EVENT_ON_SET_DISPLAY_SURFACE = 202;
    public static final int EVENT_ON_SET_PAUSE_IMAGE = 203;
    public static final int EVENT_ON_SET_PREVIEW_SURFACE = 201;
    public static final int EVENT_ON_VT_DISCONNECT = 601;
    public static final int EVENT_ON_VT_ESTABLISH = 600;
    private static final int EVENT_VIDEO_CALL_CODEC = 300;
    private static final int EVENT_VIDEO_CALL_FALL_BACK = 302;
    private static final String TAG = "ImsVTManagerProxy";
    private static VTManagerProxy mInstance;
    private static final Object mLock = new Object();
    private static final Object mObj = new Object();
    private ImsCallSessionImpl mActiveImsCallSessionImpl;
    private Context mContext;
    private Surface mDisplaySurface;
    public VTHandler mHandler;
    private ImsService mImsService;
    private int mImsVideoQos;
    private Surface mPreviewSurface;
    private ImsRadioInterface mRIL;
    private VideoCallCameraManager mVideoCallCameraManager;
    private VideoCallEngine mVideoCallEngine;
    private int mPeerWidth = 480;
    private int mPeerHeight = 640;
    public int mPreviewWidth = 480;
    public int mPreviewHeight = 640;
    private int mRotation = -1;
    public int mCameraWidth = 480;
    public int mCameraHeight = 640;
    public int mCameraFrameRate = 30;

    private VTManagerProxy(Context context, ImsService imsService) {
        this.mImsService = imsService;
        this.mContext = context;
        this.mHandler = new VTHandler(this.mContext.getMainLooper());
    }

    public static VTManagerProxy init(Context context, ImsService imsService) {
        VTManagerProxy vTManagerProxy;
        synchronized (mObj) {
            if (mInstance == null) {
                mInstance = new VTManagerProxy(context, imsService);
            }
            vTManagerProxy = mInstance;
        }
        return vTManagerProxy;
    }

    public static VTManagerProxy getInstance() {
        VTManagerProxy vTManagerProxy;
        synchronized (mObj) {
            vTManagerProxy = mInstance;
        }
        return vTManagerProxy;
    }

    /* JADX INFO: Access modifiers changed from: private */
    class VTHandler extends Handler {
        VTHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 200:
                    VTManagerProxy.this.handleSetCamera((String) msg.obj);
                    break;
                case 201:
                    VTManagerProxy.this.handleSetPreviewSurface((Surface) msg.obj);
                    break;
                case 202:
                    VTManagerProxy.this.handleSetDisplaySurface((Surface) msg.obj);
                    break;
                case 203:
                    VTManagerProxy.this.log("handleMessage:what = EVENT_ON_SET_PAUSE_IMAGE");
                    VTManagerProxy.this.handleSetPauseImage((Uri) msg.obj);
                    break;
                case 204:
                    VTManagerProxy.this.handleSetDeviceOrientation((Integer) msg.obj);
                    break;
                case VTManagerProxy.EVENT_IMS_VIDEO_QOS /* 303 */:
                    VTManagerProxy.this.handleImsQosReport((AsyncResult) msg.obj);
                    break;
                case VTManagerProxy.EVENT_ON_VT_ESTABLISH /* 600 */:
                    VTManagerProxy.this.handleVTConnectionEstablished((ImsCallSessionImpl) msg.obj);
                    break;
                case VTManagerProxy.EVENT_ON_VT_DISCONNECT /* 601 */:
                    VTManagerProxy.this.handleDisconnect((ImsCallSessionImpl) msg.obj);
                    break;
                default:
                    VTManagerProxy.this.log("handleMessage,unkwon message:what =" + msg.what);
                    break;
            }
        }
    }

    public void handleVTConnectionEstablished(ImsCallSessionImpl imsCallSessionImpl) {
        log("VTConnectionEstablished->imsCallSessionImpl=" + imsCallSessionImpl);
        if (isImsCallAlive() && imsCallSessionImpl.mImsDriverCall != null && (imsCallSessionImpl.mImsDriverCall.state == ImsDriverCall.State.INCOMING || imsCallSessionImpl.mImsDriverCall.state == ImsDriverCall.State.DIALING || imsCallSessionImpl.mImsDriverCall.state == ImsDriverCall.State.ALERTING || imsCallSessionImpl.mImsDriverCall.state == ImsDriverCall.State.ACTIVE)) {
            this.mActiveImsCallSessionImpl = imsCallSessionImpl;
        }
        if (isImsCallAlive()) {
            log("handleVTConnectionEstablished->Don't create VTManager cause : isVideoCallAlive()=" + isImsCallAlive());
            return;
        }
        this.mActiveImsCallSessionImpl = imsCallSessionImpl;
        ImsRadioInterface ril = this.mActiveImsCallSessionImpl.mCi;
        this.mRIL = ril;
        if (this.mVideoCallEngine == null) {
            int serviceId = imsCallSessionImpl.getServiceId();
            if (this.mContext != null && this.mImsService.getImsConfig(serviceId - 1) != null) {
                this.mVideoCallEngine = new VideoCallEngine(ril, this.mContext, this.mImsService.getImsConfig(serviceId - 1));
                this.mVideoCallCameraManager = new VideoCallCameraManager(this.mVideoCallEngine, this.mContext, this);
            }
            log("handleVTConnectionEstablished mVideoCallEngine and mVideoCallCameraManager have been created mVideoCallEngine: " + this.mVideoCallEngine);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDisconnect(ImsCallSessionImpl imsCallSessionImpl) {
        log("handleDisconnect->imsCallSessionImpl=" + imsCallSessionImpl);
        if (imsCallSessionImpl != null && imsCallSessionImpl == this.mActiveImsCallSessionImpl) {
            ImsCallSessionImpl activeImsCallSessionImpl = imsCallSessionImpl.mImsServiceCallTracker.getAliveVideoCallSession(imsCallSessionImpl);
            if (activeImsCallSessionImpl != null) {
                this.mActiveImsCallSessionImpl = activeImsCallSessionImpl;
                log("has other active video call, NO disconnected!");
            } else {
                putSurfaceExtra(null);
                onVTConnectionDisconnected();
            }
        }
    }

    public void onVTConnectionDisconnected() {
        if (!isImsCallAlive()) {
            log("No active video call!");
            return;
        }
        if (this.mVideoCallEngine != null) {
            this.mVideoCallEngine.releaseVideocallEngine();
            if (this.mVideoCallCameraManager != null) {
                this.mVideoCallCameraManager.releaseVideoCamera();
            }
            this.mVideoCallCameraManager = null;
            this.mVideoCallEngine = null;
            this.mActiveImsCallSessionImpl = null;
            this.mPeerWidth = 480;
            this.mPeerHeight = 640;
            this.mPreviewWidth = 480;
            this.mPreviewHeight = 640;
            this.mRotation = -1;
            log("onVTConnectionDisconnected::");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetCamera(String cameraId) {
        log("handleSetCamera->cameraId=" + cameraId);
        if (this.mVideoCallCameraManager == null) {
            log("handleSetCamera mVideoCallCameraManager is null!");
        } else {
            this.mVideoCallCameraManager.handleSetCamera(cameraId);
        }
    }

    private void updateSessionModificationState() {
        if (this.mActiveImsCallSessionImpl == null) {
            log("updateSessionModificationState mActiveImsCallSessionImpl is null!");
            return;
        }
        ImsVideoCallProvider vtProvider = this.mActiveImsCallSessionImpl.getImsVideoCallProvider();
        if (vtProvider != null) {
            log("updateSessionModificationState receiveSessionModifyResponse");
            vtProvider.receiveSessionModifyResponse(1, null, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetPreviewSurface(Surface surface) {
        log("handleSetPreviewSurface->Surface=" + surface);
        this.mPreviewSurface = surface;
        if (this.mVideoCallEngine != null) {
            this.mVideoCallEngine.setImsLocalSurface(this.mPreviewSurface);
        }
        if (this.mVideoCallCameraManager == null) {
            log("handleSetPreviewSurface-->mVideoCallCameraManager is null");
        } else {
            this.mVideoCallCameraManager.handleSetCameraPreSurface(this.mPreviewSurface);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetDisplaySurface(Surface surface) {
        log("handleSetDisplaySurface->Surface=" + surface);
        this.mDisplaySurface = surface;
        if (this.mVideoCallEngine != null) {
            this.mVideoCallEngine.setImsRemoteSurface(this.mDisplaySurface);
        }
        if (surface != null) {
            setPeerDimensions(this.mPeerWidth, this.mPeerHeight);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetDeviceOrientation(Integer rotation) {
        log("handleSetDeviceOrientation->rotation=" + rotation + "  mRotation=" + this.mRotation);
        if (this.mVideoCallCameraManager == null) {
            log("handleSetDeviceOrientation-->mVideoCallCameraManager is null");
        } else if (rotation != null && this.mRotation != rotation.intValue()) {
            this.mRotation = rotation.intValue();
            this.mVideoCallCameraManager.onSetDeviceRotation(rotation.intValue());
        }
    }

    public boolean isImsCallAlive() {
        return this.mActiveImsCallSessionImpl != null;
    }

    public void setPreviewSize(int width, int height) {
        ImsVideoCallProvider vp;
        if (this.mActiveImsCallSessionImpl != null && (vp = this.mActiveImsCallSessionImpl.getImsVideoCallProvider()) != null) {
            log("setPreviewSize->width=" + width + " height=" + height + ",mPreviewWidth=" + this.mPreviewWidth + " mPreviewHeight=" + this.mPreviewHeight);
            if (this.mPreviewWidth != width || this.mPreviewHeight != height) {
                this.mPreviewWidth = width;
                this.mPreviewHeight = height;
            }
            VideoProfile.CameraCapabilities cc = new VideoProfile.CameraCapabilities(width, height, false, 0.0f);
            vp.changeCameraCapabilities(cc);
        }
    }

    public void notifyLocalResoulutionChanged(int width, int height) {
        if (this.mVideoCallCameraManager != null) {
            this.mVideoCallCameraManager.updatePreviewSurfaceSize(width, height);
        }
        setPreviewSize(width, height);
    }

    public void setCameraSize(int width, int height, int framerate) {
        if (this.mActiveImsCallSessionImpl != null) {
            ImsVideoCallProvider vp = this.mActiveImsCallSessionImpl.getImsVideoCallProvider();
            if (vp != null) {
                log("setCameraSize->width = " + width + " height = " + height + " framerate = " + framerate + ", mCameraWidth = " + this.mCameraWidth + " mCameraHeight = " + this.mCameraHeight + " mCameraFrameRate = " + this.mCameraFrameRate);
                if (this.mCameraWidth != width || this.mCameraHeight != height || this.mCameraFrameRate != framerate) {
                    this.mCameraWidth = width;
                    this.mCameraHeight = height;
                    this.mCameraFrameRate = framerate;
                    this.mActiveImsCallSessionImpl.putScreenSurfaceExtra(null, true, this.mCameraWidth, this.mCameraHeight, this.mCameraFrameRate);
                }
            }
        }
    }

    public void setPreviewSize() {
        setPreviewSize(this.mPreviewWidth, this.mPreviewHeight);
    }

    public void setPeerDimensions(int width, int height) {
        ImsVideoCallProvider vp;
        this.mPeerWidth = width;
        this.mPeerHeight = height;
        if (this.mActiveImsCallSessionImpl != null && (vp = this.mActiveImsCallSessionImpl.getImsVideoCallProvider()) != null) {
            log("setPeerDimensions->width=" + width + " height=" + height);
            vp.changePeerDimensions(width, height);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsQosReport(AsyncResult ar) {
        if (ar == null || ar.result == null || ar.exception != null) {
            log("handleImsQosReport : ar = " + ar + "exception = " + (ar == null ? null : ar.exception) + " ar.result= " + (ar != null ? ar.result : null));
            return;
        }
        int[] result = (int[]) ar.result;
        if (result.length >= 4) {
            this.mImsVideoQos = result[3];
            log("handleImsQosReport : qos = " + this.mImsVideoQos);
        }
        log("handleImsQosReport : result.length = " + result.length + " mVideoCallEngine:" + this.mVideoCallEngine);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetPauseImage(Uri uri) {
        log("handleSetPauseImage->uri null = " + (uri == null));
        if (this.mVideoCallEngine != null) {
            this.mVideoCallEngine.setImsPauseImage(uri);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String string) {
        Log.i(TAG, string);
    }

    public void notifyImsEventListener(int eventType, int enventCode) {
        this.mImsService.notifyImsEventListener(eventType, enventCode, null);
    }

    public boolean hasPermission(Context context, String permission) {
        return context.checkSelfPermission(permission) == 0;
    }

    public void requestDownToAudio() {
        boolean isAllownDowngrade = false;
        CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        log("requestDownToAudio-> isVideoCall=" + isVideoCall());
        if (isVideoCall()) {
            int phoneId = this.mActiveImsCallSessionImpl.getServiceId() - 1;
            if (configManager != null) {
                int[] subIds = SubscriptionManager.getSubId(phoneId);
                PersistableBundle config = null;
                if (subIds != null && subIds.length >= 1) {
                    config = configManager.getConfigForSubId(subIds[0]);
                }
                if (CarrierConfigManager.isConfigForIdentifiedCarrier(config)) {
                    isAllownDowngrade = config.getBoolean(CarrierConfigStrings.KEY_CARRIER_DOWNGRADE_TO_VOICE_WHEN_RTP_TIMEOUT);
                }
            }
            if (isAllownDowngrade && this.mRIL != null && !TextUtils.isEmpty(this.mActiveImsCallSessionImpl.getCallId())) {
                this.mRIL.requestVolteCallMediaChange(6, Integer.parseInt(this.mActiveImsCallSessionImpl.getCallId()), null);
            }
        }
    }

    private boolean isVideoCall() {
        if (isImsCallAlive() && this.mActiveImsCallSessionImpl.mImsDriverCall != null && this.mActiveImsCallSessionImpl.mImsDriverCall.isVideoCall()) {
            return true;
        }
        return false;
    }

    public void putSurfaceExtra(Surface surface) {
        log("putSurfaceExtra surface = " + surface);
        if (this.mActiveImsCallSessionImpl != null) {
            this.mActiveImsCallSessionImpl.putScreenSurfaceExtra(surface, false, this.mCameraWidth, this.mCameraHeight, this.mCameraFrameRate);
        }
    }

    public void setIsInScreenShare(boolean isInScreenShare) {
        if (this.mActiveImsCallSessionImpl != null && this.mActiveImsCallSessionImpl.getImsVideoCallProvider() != null) {
            this.mActiveImsCallSessionImpl.getImsVideoCallProvider().setIsInScreenShare(isInScreenShare);
        }
    }

    public void setIsInARCall(boolean isInsetIsInARCall) {
        if (this.mActiveImsCallSessionImpl != null && this.mActiveImsCallSessionImpl.getImsVideoCallProvider() != null) {
            this.mActiveImsCallSessionImpl.getImsVideoCallProvider().setIsInARCall(isInsetIsInARCall);
        }
    }

    public void setVideoNegParameters(Parcel data) {
        if (this.mActiveImsCallSessionImpl != null && ImsCallParameterManager.getInstance() != null) {
            ImsCallParameterManager.getInstance().setVideoNegParameters(data, this.mActiveImsCallSessionImpl.getServiceId(), this.mActiveImsCallSessionImpl.getCallId());
        }
    }

    public void setVideoRealParameters(Parcel data) {
        if (this.mActiveImsCallSessionImpl != null && ImsCallParameterManager.getInstance() != null) {
            ImsCallParameterManager.getInstance().setVideoRealParameters(data, this.mActiveImsCallSessionImpl.getServiceId(), this.mActiveImsCallSessionImpl.getCallId());
        }
    }
}
