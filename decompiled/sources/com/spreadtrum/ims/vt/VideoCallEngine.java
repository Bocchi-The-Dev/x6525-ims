package com.spreadtrum.ims.vt;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android.view.Surface;
import com.android.ims.internal.IN3AMVideoStateNoitfy;
import com.spreadtrum.ims.ImsConfigImpl;
import com.spreadtrum.ims.ImsRadioInterface;
import java.lang.ref.WeakReference;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class VideoCallEngine {
    private static final String BIND_ACTION_N3AM_VIDEO_STATE_NOTIFY = "com.android.ims.internal.IN3AMVideoStateNoitfy";
    private static final String CAMERA_CLOSE_STR = "close_:camera_";
    private static final String CAMERA_OPEN_STR = "open_:camera_";
    public static final int CODEC_CLOSE = 2;
    public static final int CODEC_OPEN = 1;
    public static final int CODEC_SET_PARAM = 3;
    public static final int GOOGLE_DIALER = 1;
    public static final String GOOGLE_DIALER_PACKAGE = "com.google.android.dialer";
    static final int MAX_BUFFER_SIZE = 262144;
    static final int MAX_FRAME_SIZE = 38016;
    public static final int MEDIA_CALLEVENT_CAMERACLOSE = 100;
    public static final int MEDIA_CALLEVENT_CAMERAOPEN = 101;
    public static final int MEDIA_CALLEVENT_CODEC_CLOSE = 107;
    public static final int MEDIA_CALLEVENT_CODEC_OPEN = 103;
    public static final int MEDIA_CALLEVENT_CODEC_SET_PARAM_DECODER = 104;
    public static final int MEDIA_CALLEVENT_CODEC_SET_PARAM_ENCODER = 105;
    public static final int MEDIA_CALLEVENT_CODEC_START = 106;
    public static final int MEDIA_CALLEVENT_MEDIA_START = 108;
    public static final int MEDIA_CALLEVENT_STRING = 102;
    private static final int MEDIA_ERROR = 100;
    private static final int MEDIA_INFO = 200;
    private static final int MEDIA_PREPARED = 1;
    private static final int MEDIA_SET_VIDEO_SIZE = 2;
    private static final String PACKAGE_NAME_N3AM_VIDEO_STATE_NOTIFY = "com.unisoc.n3am.vowifi.VideoStateNotifyService";
    public static final int SPRD_DIALER = 0;
    public static final String SPRD_DIALER_PACKAGE = "com.android.dialer";
    public static final int VCE_EVENT_CAMERA_RESOLUTION_CHANGED = 1017;
    public static final int VCE_EVENT_INIT_COMPLETE = 1001;
    public static final int VCE_EVENT_NATIVE_SURFACE_NULL = 1003;
    public static final int VCE_EVENT_NATIVE_SURFACE_READY = 1002;
    public static final int VCE_EVENT_NEG_PARAMS = 1004;
    public static final int VCE_EVENT_NONE = 1000;
    public static final int VCE_EVENT_REAL_PARAMS = 1005;
    public static final int VCE_EVENT_REMOTE_ROTATE_CHANGE = 1011;
    public static final int VCE_EVENT_SHUTDOWN = 1006;
    public static final int VCE_EVENT_STRM_RTCP_RR = 1016;
    public static final int VCE_EVENT_STRM_RTP_BREAK = 1014;
    public static final int VCE_EVENT_STRM_RTP_FIRST_PKT = 1013;
    public static final int VCE_EVENT_STRM_RTP_RECVED = 1015;
    public static final int VC_EVENT_LOCAL_RESOLUTION_CHANGED = 1010;
    static final int VIDEO_TYPE_H263 = 1;
    static final int VIDEO_TYPE_MPEG4 = 2;
    private ImsRadioInterface mCm;
    private Context mContext;
    private EventHandler mEventHandler;
    private ImsConfigImpl mImsConfigImpl;
    private int mLocalNativeSurfaceTexture;
    Surface mLocalSurface;
    private OnCallEventListener mOnCallEventListener;
    private int mRemoteNativeSurfaceTexture;
    Surface mRemoteSurface;
    private static String TAG = "ImsVideoCallEngine";
    private static VideoCallEngine gInstance = null;
    private static PackageManager mPackageManager = null;
    private int mCameraResolution = 1;
    private IN3AMVideoStateNoitfy mN3amVideoStateNoitfy = null;
    private int mCodecCount = 0;
    private int mCurrentCodecType = 1;
    private int mStrmRtpBreakTimes = 0;
    private ServiceConnection mN3amServiceConn = new ServiceConnection() { // from class: com.spreadtrum.ims.vt.VideoCallEngine.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder binder) {
            VideoCallEngine.this.mN3amVideoStateNoitfy = IN3AMVideoStateNoitfy.Stub.asInterface(binder);
            Log.i(VideoCallEngine.TAG, "N3AM: onServiceConnected");
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            VideoCallEngine.this.mN3amVideoStateNoitfy = null;
            Log.i(VideoCallEngine.TAG, "N3AM: onServiceDisconnected");
        }
    };
    private int mVideoState = 0;

    public interface OnCallEventListener {
        boolean onCallEvent(VideoCallEngine videoCallEngine, int i, Object obj);
    }

    public static native Surface getNativeSurface();

    public static native void hideLocalImage(boolean z, String str);

    public static native void init();

    public static native void jfinalize();

    private final native int native_closePipe();

    private final native int native_waitRequestForAT();

    public static native void prepare();

    public static native void release();

    public static native void reset();

    public static native void selectRecordFileFormat(int i);

    public static native void selectRecordSource(int i);

    public static native void setCamera(Object obj, int i);

    public static native int setCameraId(int i);

    public static native int setCaptureSurfaceSize(int i, int i2);

    public static native void setDialerType(int i);

    public static native void setLocalSurface(Object obj);

    public static native void setPreviewDisplayOrientation(int i, int i2, int i3);

    public static native void setRecordFileFD(Object obj, long j, long j2);

    public static native void setRecordMaxFileSize(long j);

    public static native void setRemoteSurface(Object obj);

    public static native void setUplinkImageFileFD(Object obj, long j, long j2);

    public static native void setup(Object obj);

    public static native void startDownlink();

    public static native void startRecord();

    public static native void startUplink();

    public static native void stopDownlink();

    public static native void stopRecord();

    public static native void stopUplink();

    static {
        try {
            System.loadLibrary("video_call_engine_jni");
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, " #loadLibrary video_call_engine_jni failed " + e);
        }
    }

    public enum CodecState {
        CODEC_IDLE,
        CODEC_OPEN,
        CODEC_START,
        CODEC_CLOSE;

        @Override // java.lang.Enum
        public String toString() {
            switch (this) {
                case CODEC_IDLE:
                    return "CODEC_IDLE";
                case CODEC_OPEN:
                    return "CODEC_OPEN";
                case CODEC_START:
                    return "CODEC_START";
                case CODEC_CLOSE:
                    return "CODEC_CLOSE";
                default:
                    return "CODEC_IDLE";
            }
        }
    }

    public VideoCallEngine(ImsRadioInterface ril, Context context, ImsConfigImpl imsConfigImpl) {
        this.mCm = ril;
        this.mContext = context;
        this.mImsConfigImpl = imsConfigImpl;
        Intent intent = new Intent();
        intent.setPackage(PACKAGE_NAME_N3AM_VIDEO_STATE_NOTIFY);
        intent.setAction("com.android.ims.internal.IN3AMVideoStateNoitfy");
        this.mContext.bindService(intent, this.mN3amServiceConn, 1);
        initContext(context);
        gInstance = this;
        Log.i(TAG, "VideoCallEngine create.");
        try {
            init();
        } catch (Error e) {
            Log.i(TAG, "init() fail:" + e);
            e.printStackTrace();
        }
        postEventFromNative(new WeakReference(this), 0, 0, 0, null);
        try {
            setup(new WeakReference(this));
        } catch (Error e2) {
            Log.i(TAG, "setup() fail:" + e2);
            e2.printStackTrace();
        }
        try {
            setDialerType(getDefaultDialer());
        } catch (Error e3) {
            Log.i(TAG, "setDialerType() fail:" + e3);
            e3.printStackTrace();
        }
    }

    public static VideoCallEngine getInstance() {
        return gInstance;
    }

    private void initContext(Context context) {
        log("initContext() E");
        this.mEventHandler = new EventHandler(context.getMainLooper());
        this.mVideoState = 0;
        initCameraResolution();
        checkSupportedDialer();
        log("initContext() X");
    }

    public void initCameraResolution() {
        this.mCameraResolution = this.mImsConfigImpl.getVideoQualityFromPreference();
        Log.i(TAG, "initCameraResolution():" + this.mCameraResolution);
    }

    public int getCameraResolution() {
        Log.i(TAG, "getCameraResolution():" + this.mCameraResolution);
        return this.mCameraResolution;
    }

    private static void postEventFromNative(Object vce_ref, int what, int arg1, int arg2, Object obj) {
        if (vce_ref == null) {
            return;
        }
        int what2 = what + 1000;
        Log.i(TAG, "postEventFromNative what=" + what2);
        VideoCallEngine vce = (VideoCallEngine) ((WeakReference) vce_ref).get();
        if (vce.mEventHandler != null) {
            Message msg = vce.mEventHandler.obtainMessage(what2, arg1, arg2, obj);
            vce.mEventHandler.sendMessage(msg);
        }
    }

    public void releaseVideocallEngine() {
        log("release() E");
        this.mVideoState = 0;
        this.mStrmRtpBreakTimes = 0;
        try {
            release();
        } catch (Error e) {
            Log.i(TAG, "releaseVideocallEngine fail:" + e);
            e.printStackTrace();
        }
        log("release() X");
    }

    public void setImsLocalSurface(Surface sf) {
        Log.i(TAG, "setImsLocalSurface->sf is null " + (sf == null));
        this.mLocalSurface = sf;
        try {
            setLocalSurface(sf);
        } catch (Error e) {
            Log.i(TAG, "setLocalSurface() fail:" + e);
            e.printStackTrace();
        }
    }

    public void setImsRemoteSurface(Surface sf) {
        log("setImsRemoteSurface() Surface:" + sf);
        this.mRemoteSurface = sf;
        try {
            setRemoteSurface(sf);
        } catch (Error e) {
            Log.i(TAG, "setImsRemoteSurface fail:" + e);
            e.printStackTrace();
        }
        log("setRemoteSurface() mVideoState:" + this.mVideoState);
    }

    public int setImsCameraId(int cameraId) {
        try {
            return setCameraId(cameraId);
        } catch (Error e) {
            Log.i(TAG, "setCameraId() fail:" + e);
            e.printStackTrace();
            return -1;
        }
    }

    public void setImsCamera(Camera cam, int quality) {
        try {
            setCamera(cam, quality);
        } catch (Error e) {
            Log.i(TAG, "setImsCamera() fail:" + e);
            e.printStackTrace();
        }
    }

    public void setImsCamera(Camera cam) {
        if (cam == null) {
            log("setImsRemoteSurface() setCameraId as -1, local surface set to null.");
            setImsCameraId(-1);
        } else {
            setImsCamera(cam, this.mCameraResolution);
        }
    }

    public void setImsPauseImage(Uri uri) {
        log("setImsPauseImage() uri null:" + (uri == null));
        boolean enable = false;
        String uriString = "";
        if (uri != null && !TextUtils.isEmpty(uri.toString())) {
            enable = true;
            uriString = uri.getPath().toString();
        }
        log("setImsPauseImage() enable:" + enable + " uriString:" + uriString);
        try {
            hideLocalImage(enable, uriString);
        } catch (Error e) {
            Log.i(TAG, "setImsPauseImage() fail:" + e);
            e.printStackTrace();
        }
    }

    public int setImsCaptureSurfaceSize(int width, int height) {
        try {
            return setCaptureSurfaceSize(width, height);
        } catch (Error e) {
            Log.i(TAG, "setCaptureSurfaceSize() fail:" + e);
            e.printStackTrace();
            return -1;
        }
    }

    private void checkSupportedDialer() {
        mPackageManager = this.mContext.getPackageManager();
        if (mPackageManager == null) {
            return;
        }
        Intent intent = new Intent("android.intent.action.DIAL");
        List<ResolveInfo> resInfo = mPackageManager.queryIntentActivities(intent, 131072);
        if (resInfo == null || resInfo.size() == 0) {
            return;
        }
        for (ResolveInfo resolveInfo : resInfo) {
            if (resolveInfo.activityInfo != null) {
                Log.i(TAG, "checkSupportedDialer: " + resolveInfo.activityInfo.packageName);
            }
        }
    }

    private int getDefaultDialer() {
        if (mPackageManager == null) {
            return 0;
        }
        Intent intent = new Intent("android.intent.action.DIAL");
        ResolveInfo defaultInfo = mPackageManager.resolveActivity(intent, 0);
        if (defaultInfo == null || defaultInfo.activityInfo == null) {
            return 0;
        }
        String packageName = defaultInfo.activityInfo.packageName;
        Log.i(TAG, "getDefaultDialer: " + packageName);
        return (packageName == null || !packageName.equals(GOOGLE_DIALER_PACKAGE)) ? 0 : 1;
    }

    public EventHandler getEventHandler() {
        return this.mEventHandler;
    }

    public void setOnCallEventListener(OnCallEventListener listener) {
        this.mOnCallEventListener = listener;
    }

    private class EventHandler extends Handler {
        public EventHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.d(VideoCallEngine.TAG, "handleMessage " + msg);
            switch (msg.what) {
                case 1000:
                    break;
                case 1001:
                    VideoCallEngine.this.mVideoState = 0;
                    break;
                case 1002:
                    Surface screenShareSurface = VideoCallEngine.getNativeSurface();
                    Log.d(VideoCallEngine.TAG, "handleMessage VCE_EVENT_NATIVE_SURFACE_READY, surface = " + screenShareSurface);
                    if (VTManagerProxy.getInstance() != null && screenShareSurface != null) {
                        VTManagerProxy.getInstance().putSurfaceExtra(screenShareSurface);
                        break;
                    }
                    break;
                case 1003:
                    Log.d(VideoCallEngine.TAG, "handleMessage VCE_EVENT_NATIVE_SURFACE_NULL");
                    if (VTManagerProxy.getInstance() != null) {
                        VTManagerProxy.getInstance().putSurfaceExtra(null);
                    }
                    break;
                case 1004:
                    VideoCallEngine.this.log("VCE_EVENT_NEG_PARAMS");
                    if (msg.obj != null) {
                        Parcel data = (Parcel) msg.obj;
                        if (VTManagerProxy.getInstance() != null) {
                            VTManagerProxy.getInstance().setVideoNegParameters(data);
                        }
                    }
                    break;
                case 1005:
                    VideoCallEngine.this.log("VCE_EVENT_REAL_PARAMS");
                    if (msg.obj != null) {
                        Parcel data2 = (Parcel) msg.obj;
                        if (VTManagerProxy.getInstance() != null) {
                            VTManagerProxy.getInstance().setVideoRealParameters(data2);
                        }
                    }
                    break;
                case 1006:
                    VideoCallEngine.this.mVideoState = 0;
                    break;
                case 1007:
                case 1008:
                case 1009:
                case 1012:
                case VideoCallEngine.VCE_EVENT_STRM_RTP_FIRST_PKT /* 1013 */:
                default:
                    Log.e(VideoCallEngine.TAG, "Unknown message type " + msg.what);
                    break;
                case VideoCallEngine.VC_EVENT_LOCAL_RESOLUTION_CHANGED /* 1010 */:
                    if (msg.obj != null) {
                        Parcel data3 = (Parcel) msg.obj;
                        int width = data3.readInt();
                        int height = data3.readInt();
                        if (VTManagerProxy.getInstance() != null) {
                            VTManagerProxy.getInstance().notifyLocalResoulutionChanged(width, height);
                        }
                        VideoCallEngine.this.log("VC_EVENT_LOCAL_RESOLUTION_CHANGED, width = " + width + " height = " + height);
                    }
                    break;
                case VideoCallEngine.VCE_EVENT_REMOTE_ROTATE_CHANGE /* 1011 */:
                    Log.d(VideoCallEngine.TAG, "handleMessage VCE_EVENT_REMOTE_ROTATE_CHANGE");
                    if (msg.obj != null) {
                        Parcel data4 = (Parcel) msg.obj;
                        int width2 = data4.readInt();
                        int height2 = data4.readInt();
                        if (VTManagerProxy.getInstance() != null) {
                            VTManagerProxy.getInstance().setPeerDimensions(width2, height2);
                        }
                        VideoCallEngine.this.log("VCE_EVENT_REMOTE_ROTATE_CHANGE, width = " + width2 + " height = " + height2);
                    }
                    break;
                case VideoCallEngine.VCE_EVENT_STRM_RTP_BREAK /* 1014 */:
                    VideoCallEngine.this.mStrmRtpBreakTimes++;
                    if (VTManagerProxy.getInstance() != null && VideoCallEngine.this.mStrmRtpBreakTimes >= 4) {
                        VTManagerProxy.getInstance().requestDownToAudio();
                    }
                    VideoCallEngine.this.log("VCE_EVENT_STRM_RTP_BREAK, mStrmRtpBreakTimes = " + VideoCallEngine.this.mStrmRtpBreakTimes);
                    if (VideoCallEngine.this.mN3amVideoStateNoitfy != null) {
                        VideoCallEngine.this.log("temp");
                        try {
                            VideoCallEngine.this.mN3amVideoStateNoitfy.notifyRtpReceived(0, false);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            return;
                        }
                    }
                    break;
                case VideoCallEngine.VCE_EVENT_STRM_RTP_RECVED /* 1015 */:
                    VideoCallEngine.this.mStrmRtpBreakTimes = 0;
                    VideoCallEngine.this.log("VCE_EVENT_STRM_RTP_RECVED");
                    if (VideoCallEngine.this.mN3amVideoStateNoitfy != null) {
                        VideoCallEngine.this.log("temp");
                        try {
                            VideoCallEngine.this.mN3amVideoStateNoitfy.notifyRtpReceived(0, true);
                        } catch (RemoteException e2) {
                            e2.printStackTrace();
                            return;
                        }
                    }
                    break;
                case VideoCallEngine.VCE_EVENT_STRM_RTCP_RR /* 1016 */:
                    if (msg.obj != null) {
                        Parcel data5 = (Parcel) msg.obj;
                        int jitter = data5.readInt();
                        int rtt = data5.readInt();
                        int loss = data5.readInt();
                        VideoCallEngine.this.log("VCE_EVENT_STRM_RTCP_RR, jitter = " + jitter + " rtt = " + rtt + " loss = " + loss);
                        if (VideoCallEngine.this.mN3amVideoStateNoitfy != null) {
                            VideoCallEngine.this.log("temp");
                            try {
                                VideoCallEngine.this.mN3amVideoStateNoitfy.notifyVideoQos(0, loss, jitter, rtt);
                            } catch (RemoteException e3) {
                                e3.printStackTrace();
                                return;
                            }
                        }
                    } else {
                        Log.w(VideoCallEngine.TAG, "VCE_EVENT_STRM_RTCP_RR: result is null");
                    }
                    break;
                case VideoCallEngine.VCE_EVENT_CAMERA_RESOLUTION_CHANGED /* 1017 */:
                    if (msg.obj != null) {
                        Parcel data6 = (Parcel) msg.obj;
                        int width3 = data6.readInt();
                        int height3 = data6.readInt();
                        int framerate = data6.readInt();
                        if (VTManagerProxy.getInstance() != null) {
                            VTManagerProxy.getInstance().setCameraSize(width3, height3, framerate);
                        }
                        VideoCallEngine.this.log("VCE_EVENT_CAMERA_RESOLUTION_CHANGED, width = " + width3 + " height = " + height3 + " framerate = " + framerate);
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String msg) {
        Log.d(TAG, msg);
    }

    private static class VideoState {
        public static final int AUDIO_ONLY = 0;
        public static final int BIDIRECTIONAL = 3;
        public static final int PAUSED = 4;
        public static final int RX_ENABLED = 2;
        public static final int TX_ENABLED = 1;

        private VideoState() {
        }

        public static boolean isAudioOnly(int videoState) {
            return (hasState(videoState, 1) || hasState(videoState, 2)) ? false : true;
        }

        public static boolean isTransmissionEnabled(int videoState) {
            return hasState(videoState, 1);
        }

        public static boolean isReceptionEnabled(int videoState) {
            return hasState(videoState, 2);
        }

        public static boolean isBidirectional(int videoState) {
            return hasState(videoState, 3);
        }

        public static boolean isPaused(int videoState) {
            return hasState(videoState, 4);
        }

        private static boolean hasState(int videoState, int state) {
            return (videoState & state) == state;
        }
    }
}
