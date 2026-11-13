package com.spreadtrum.ims.vt;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;
import android.view.Display;
import android.view.Surface;
import android.view.WindowManager;
import com.android.ims.internal.ImsManagerEx;
import com.spreadtrum.ims.ImsUtils;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class VideoCallCameraManager {
    private static final int EVENT_CAMERA_FAIL = 100;
    private static final int EVENT_CHANGE_ORIENTATION = 1000;
    private static final int EVENT_DELAYED_CREATE_CAMERA = 999;
    private static final int EVENT_HANDLE_SET_CAMERA = 10001;
    private static final int ORIENTATION_SETTING_OFF = 0;
    private static final int ORIENTATION_SETTING_ON = 1;
    private static String TAG = VideoCallCameraManager.class.getSimpleName();
    private static final String UNISOC_DISPLAY_ORIENTATION = "uniosc_display_orientation";
    private String mCameraId;
    private ContentResolver mContentResolver;
    private Context mContext;
    private VTHandler mHandler;
    private boolean mIsGoogleDialer;
    private boolean mIsOpened;
    private Thread mOperateCameraThread;
    private int mOrientationSetting;
    private RotationObserver mOrientationSettingListener;
    private boolean mThreadRunning;
    private VTManagerProxy mVTManagerProxy;
    private VideoCallEngine mVideoCallEngine;
    private WindowManager mWinMana;
    private Object mCameraLock = new Object();
    private Object mThreadLock = new Object();
    public int mWidth = 176;
    public int mHeight = 144;
    private int mDeviceRotation = 0;
    private boolean mIsFirstInit = true;
    private int mScreenRotation = 0;
    private ContentObserver mRotationValueObserver = new ContentObserver(new Handler()) { // from class: com.spreadtrum.ims.vt.VideoCallCameraManager.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            VideoCallCameraManager.this.mScreenRotation = Integer.parseInt(Settings.Global.getString(VideoCallCameraManager.this.mContentResolver, VideoCallCameraManager.UNISOC_DISPLAY_ORIENTATION));
            Log.i(VideoCallCameraManager.TAG, "onChange displayOrientation mScreenRotation():" + VideoCallCameraManager.this.mScreenRotation);
            VideoCallCameraManager.this.updateCameraPara();
        }
    };

    public enum WorkerTaskType {
        NONE,
        CAMERA_SWITCH,
        CAMERA_CLOSE,
        CAMERA_OPEN,
        VIEW_SWTICH
    }

    private class VTHandler extends Handler {
        VTHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.i(VideoCallCameraManager.TAG, "handleMessage the message: " + msg.what);
            switch (msg.what) {
                case 100:
                    VideoCallCameraManager.this.mVTManagerProxy.notifyImsEventListener(200, ImsManagerEx.IMS_CALL_EVENT_VIDEO_CAMERA_OPEN_FAILED);
                    break;
                case VideoCallCameraManager.EVENT_DELAYED_CREATE_CAMERA /* 999 */:
                    VideoCallCameraManager.this.initCameraAndStartPreview();
                    break;
                case 1000:
                    VideoCallCameraManager.this.handleOrientationChange();
                    break;
                case VideoCallCameraManager.EVENT_HANDLE_SET_CAMERA /* 10001 */:
                    String cameraId = (String) msg.obj;
                    VideoCallCameraManager.this.excuteSetCamera(cameraId);
                    break;
                default:
                    Log.w(VideoCallCameraManager.TAG, "handleMessage unsupport message: " + msg.what);
                    break;
            }
        }
    }

    public VideoCallCameraManager(VideoCallEngine videoCallEngine, Context context, VTManagerProxy vtManagerProxy) {
        this.mOrientationSetting = 1;
        this.mIsGoogleDialer = false;
        this.mVideoCallEngine = videoCallEngine;
        this.mVTManagerProxy = vtManagerProxy;
        this.mContext = context;
        this.mContentResolver = context.getContentResolver();
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor(UNISOC_DISPLAY_ORIENTATION), true, this.mRotationValueObserver);
        this.mHandler = new VTHandler(context.getMainLooper());
        this.mWinMana = (WindowManager) this.mContext.getSystemService("window");
        this.mOrientationSetting = Settings.System.getInt(this.mContext.getContentResolver(), "accelerometer_rotation", 0);
        this.mOrientationSettingListener = new RotationObserver(this.mHandler);
        this.mOrientationSettingListener.startObserver();
        this.mIsGoogleDialer = ImsUtils.isGoogleDialer(this.mContext);
    }

    private String getCamerID() {
        Log.d(TAG, "getCamerID(): " + this.mCameraId);
        return this.mCameraId;
    }

    public void setCameraID(String id) {
        this.mCameraId = id;
    }

    public boolean isSameCamera(String id) {
        if (this.mCameraId != null && this.mCameraId.equals(id)) {
            return true;
        }
        return false;
    }

    private boolean isThreadRunning() {
        return this.mThreadRunning;
    }

    public void initCameraAndStartPreview() {
        if (this.mOperateCameraThread != null) {
            try {
                this.mOperateCameraThread.join();
            } catch (InterruptedException ex) {
                Log.d(TAG, "initCameraAndStartPreview mOperateCameraThread.quit() exception:" + ex);
            }
        }
        this.mOperateCameraThread = new Thread(new Runnable() { // from class: com.spreadtrum.ims.vt.VideoCallCameraManager.2
            @Override // java.lang.Runnable
            public void run() {
                if (VideoCallCameraManager.this.mVideoCallEngine != null) {
                    synchronized (VideoCallCameraManager.this.mThreadLock) {
                        VideoCallCameraManager.this.mThreadRunning = true;
                    }
                }
                Log.i(VideoCallCameraManager.TAG, "initCameraAndStartPreview mOperateCameraThread start. ");
                VideoCallCameraManager.this.openCamera();
                if (VideoCallCameraManager.this.mVideoCallEngine != null) {
                    synchronized (VideoCallCameraManager.this.mThreadLock) {
                        VideoCallCameraManager.this.mThreadRunning = false;
                    }
                }
                Log.d(VideoCallCameraManager.TAG, "initCameraAndStartPreview mOperateCameraThread end. ");
            }
        });
        this.mOperateCameraThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openCamera() {
        try {
            synchronized (this.mCameraLock) {
                Log.i(TAG, "openCamera(), mIsOpened: " + this.mIsOpened);
                if (!this.mIsOpened) {
                    String cameraId = getCamerID();
                    if (cameraId != null) {
                        if (cameraId.equals("screenshare")) {
                            WindowManager winMana = (WindowManager) this.mContext.getSystemService("window");
                            Display display = winMana.getDefaultDisplay();
                            if (display != null) {
                                int width = display.getWidth();
                                int height = display.getHeight();
                                int result = this.mVideoCallEngine.setImsCaptureSurfaceSize(width, height);
                                if (result == 0) {
                                    this.mVTManagerProxy.setIsInScreenShare(true);
                                }
                            }
                            return;
                        }
                        if (cameraId.equals("ARCALL")) {
                            int result2 = this.mVideoCallEngine.setImsCaptureSurfaceSize(VTManagerProxy.getInstance().mCameraWidth, VTManagerProxy.getInstance().mCameraHeight);
                            if (result2 == 0) {
                                this.mVTManagerProxy.setIsInARCall(true);
                            }
                            return;
                        }
                        int result3 = Integer.parseInt(cameraId);
                        if (result3 == -1) {
                            return;
                        }
                        if (this.mVideoCallEngine.setImsCameraId(Integer.parseInt(cameraId)) != 0) {
                            this.mHandler.removeMessages(100);
                            this.mHandler.sendEmptyMessageDelayed(100, 200L);
                            return;
                        }
                        VideoCallEngine.setPreviewDisplayOrientation(this.mDeviceRotation, this.mScreenRotation, this.mOrientationSetting);
                    }
                    if (this.mVideoCallEngine != null && this.mVideoCallEngine.mLocalSurface != null) {
                        this.mVideoCallEngine.setImsLocalSurface(this.mVideoCallEngine.mLocalSurface);
                    }
                    Log.i(TAG, "openCamera(), cameraId: " + cameraId + "   mVideoCallEngine=" + this.mVideoCallEngine);
                    this.mIsOpened = true;
                    this.mIsFirstInit = false;
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Open Camera Fail: " + e);
            closeCamera();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeCamera() {
        Log.i(TAG, "closeCamera");
        this.mHandler.removeMessages(EVENT_DELAYED_CREATE_CAMERA);
        synchronized (this.mCameraLock) {
            try {
                this.mVideoCallEngine.setImsCameraId(-1);
                this.mIsOpened = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void handleSetCameraPreSurface(Surface surface) {
        Log.i(TAG, "handleSetCameraPreSurface surface:" + surface + " mIsOpened:" + this.mIsOpened);
        if (this.mCameraId != null && !this.mIsOpened && !this.mCameraId.equals(String.valueOf(-1))) {
            openVideoCamera();
        }
    }

    public void openVideoCamera() {
        operateCamera(WorkerTaskType.CAMERA_OPEN);
    }

    public void switchVideoCamera() {
        operateCamera(WorkerTaskType.CAMERA_SWITCH);
    }

    public void releaseVideoCamera() {
        this.mHandler.removeMessages(EVENT_HANDLE_SET_CAMERA);
        this.mOrientationSettingListener.stopObserver();
        if (this.mOperateCameraThread != null) {
            try {
                this.mOperateCameraThread.join();
                Log.i(TAG, "releaseVideoCamera closeCamera-> wait for mOperateCameraThread done.");
            } catch (InterruptedException ex) {
                Log.d(TAG, "releaseVideoCamera mOperateCameraThread.quit() exception " + ex);
            }
        }
        closeCamera();
    }

    public void closeVideoCamera() {
        operateCamera(WorkerTaskType.CAMERA_CLOSE);
    }

    public void handleSetCamera(String cameraId) {
        Log.i(TAG, "handleSetCamera()->isFirstInit:" + this.mIsFirstInit + " cameraId=" + cameraId + " mCameraId=" + this.mCameraId);
        if (!this.mIsFirstInit) {
            this.mHandler.removeMessages(EVENT_HANDLE_SET_CAMERA);
            Message msg = this.mHandler.obtainMessage(EVENT_HANDLE_SET_CAMERA, cameraId);
            this.mHandler.sendMessageDelayed(msg, 200L);
            return;
        }
        excuteSetCamera(cameraId);
    }

    public void excuteSetCamera(String cameraId) {
        Log.i(TAG, "excuteSetCamera()->isFirstInit:" + this.mIsFirstInit + " cameraId=" + cameraId + " mCameraId=" + this.mCameraId);
        if (cameraId == null) {
            closeVideoCamera();
            setCameraID(String.valueOf(-1));
            return;
        }
        if (this.mIsFirstInit) {
            setCameraID(cameraId);
            initCameraAndStartPreview();
        } else {
            if (!isSameCamera(cameraId)) {
                if (this.mCameraId.equals(String.valueOf(-1))) {
                    setCameraID(cameraId);
                    openVideoCamera();
                    return;
                } else {
                    setCameraID(cameraId);
                    switchVideoCamera();
                    return;
                }
            }
            onSetSameCameraId();
        }
    }

    public void onSetSameCameraId() {
        Log.i(TAG, "onSetSameCameraId->mIsOpened:" + this.mIsOpened);
        if (!this.mIsOpened) {
            openVideoCamera();
        } else {
            VTManagerProxy.getInstance().setPreviewSize();
        }
    }

    public void onSetDeviceRotation(int rotation) {
    }

    private synchronized void operateCamera(final WorkerTaskType type) {
        if (this.mThreadRunning && this.mOperateCameraThread != null) {
            Log.e(TAG, "operateCamera(), CODEC is closed or work task locked! operateCamera join");
            try {
                this.mOperateCameraThread.join();
            } catch (InterruptedException ex) {
                Log.e(TAG, "operateCamera updateVideoCameraQuality.quit() exception " + ex);
            }
        }
        this.mOperateCameraThread = new Thread(new Runnable() { // from class: com.spreadtrum.ims.vt.VideoCallCameraManager.3
            @Override // java.lang.Runnable
            public void run() {
                Log.i(VideoCallCameraManager.TAG, "operateCamera() E, type: " + type);
                VideoCallCameraManager.this.mThreadRunning = true;
                if (WorkerTaskType.CAMERA_CLOSE == type || WorkerTaskType.CAMERA_OPEN == type) {
                    if (WorkerTaskType.CAMERA_CLOSE == type) {
                        VideoCallCameraManager.this.closeCamera();
                    } else if (WorkerTaskType.CAMERA_OPEN == type) {
                        VideoCallCameraManager.this.openCamera();
                    }
                } else if (WorkerTaskType.CAMERA_SWITCH == type) {
                    VideoCallCameraManager.this.closeCamera();
                    VideoCallCameraManager.this.openCamera();
                }
                Log.i(VideoCallCameraManager.TAG, "operateCamera() X");
                VideoCallCameraManager.this.mThreadRunning = false;
            }
        });
        Log.i(TAG, "operateCamera mOperateCameraThread: " + this.mOperateCameraThread);
        this.mOperateCameraThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOrientationChange() {
        Log.i(TAG, "handleOrientationChange->mDeviceRotation: " + this.mDeviceRotation + " mScreenRotation: " + this.mScreenRotation);
        if (!this.mIsGoogleDialer) {
            if (this.mDeviceRotation == 90 || this.mDeviceRotation == 270) {
                VTManagerProxy.getInstance().mPreviewWidth = this.mHeight;
                VTManagerProxy.getInstance().mPreviewHeight = this.mWidth;
            } else if (this.mDeviceRotation == 0 || this.mDeviceRotation == 180) {
                VTManagerProxy.getInstance().mPreviewWidth = this.mWidth;
                VTManagerProxy.getInstance().mPreviewHeight = this.mHeight;
            }
        }
        updateCameraPara();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCameraPara() {
        try {
            VideoCallEngine.setPreviewDisplayOrientation(this.mDeviceRotation, this.mScreenRotation, this.mOrientationSetting);
        } catch (Error e) {
            Log.w(TAG, "updateCameraPara vce setPreviewDisplayOrientation is fail:" + e);
            e.printStackTrace();
        }
    }

    public void updatePreviewSurfaceSize(int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
    }

    private class RotationObserver extends ContentObserver {
        boolean mIsStartObserver;
        ContentResolver mResolver;

        public RotationObserver(Handler handler) {
            super(handler);
            if (VideoCallCameraManager.this.mContext != null) {
                this.mResolver = VideoCallCameraManager.this.mContext.getContentResolver();
            }
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            Log.i(VideoCallCameraManager.TAG, "onChange selfChange=" + selfChange);
            VideoCallCameraManager.this.mOrientationSetting = Settings.System.getInt(VideoCallCameraManager.this.mContext.getContentResolver(), "accelerometer_rotation", 0);
            if (VideoCallCameraManager.this.mVideoCallEngine != null) {
                if (VideoCallCameraManager.this.mOrientationSetting == 0) {
                    VideoCallCameraManager.this.mScreenRotation = 0;
                    Log.i(VideoCallCameraManager.TAG, "onChange OrientationSettingClosed(0), force change mScreenRotation to 0");
                } else {
                    VideoCallCameraManager.this.mScreenRotation = VideoCallCameraManager.this.mWinMana.getDefaultDisplay().getRotation();
                }
                Log.i(VideoCallCameraManager.TAG, "onChange OrientationSettingChanged->setPreviewDisplayOrientation,mDeviceRotation: " + VideoCallCameraManager.this.mDeviceRotation + " mScreenRotation: " + VideoCallCameraManager.this.mScreenRotation + " mOrientationSetting: " + VideoCallCameraManager.this.mOrientationSetting);
                try {
                    VideoCallEngine unused = VideoCallCameraManager.this.mVideoCallEngine;
                    VideoCallEngine.setPreviewDisplayOrientation(VideoCallCameraManager.this.mDeviceRotation, VideoCallCameraManager.this.mScreenRotation, VideoCallCameraManager.this.mOrientationSetting);
                } catch (Error e) {
                    Log.w(VideoCallCameraManager.TAG, "onChange setPreviewDisplayOrientation is fail:" + e);
                    e.printStackTrace();
                }
            }
        }

        public void startObserver() {
            Log.i(VideoCallCameraManager.TAG, "startObserver mResolver=" + this.mResolver + " mIsStartObserver =" + this.mIsStartObserver);
            if (this.mResolver != null && !this.mIsStartObserver) {
                this.mIsStartObserver = true;
                this.mResolver.registerContentObserver(Settings.System.getUriFor("accelerometer_rotation"), false, this);
            }
        }

        public void stopObserver() {
            Log.i(VideoCallCameraManager.TAG, "stopObserver mIsStartObserver =" + this.mIsStartObserver);
            if (this.mIsStartObserver) {
                this.mResolver.unregisterContentObserver(this);
                this.mIsStartObserver = false;
            }
        }
    }

    protected void finalize() throws Throwable {
        if (this.mContext != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mRotationValueObserver);
        } else {
            Log.i(TAG, "finalize unRegisterContentObserver: mContext is null");
        }
    }
}
