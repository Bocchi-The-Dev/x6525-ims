package com.android.imsstack.imsservice.mmtel.videocall.base;

import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.util.Size;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class ImsCamera {
    public static final Size DEFAULT_PREVIEW_SIZE = new Size(1920, 1080);
    private String mCameraId;
    private CameraCharacteristics mCharacteristics = null;
    private int mOrientation = -1;

    public boolean isZoomSupported(float f) {
        return f > 1.0f;
    }

    public ImsCamera(String str) {
        this.mCameraId = String.valueOf(1);
        log("ImsCamera :: cameraId=" + str);
        this.mCameraId = str;
    }

    public Size getPreviewSize() {
        StreamConfigurationMap streamConfigurationMap;
        getCameraCharacteristics(this.mCameraId);
        CameraCharacteristics cameraCharacteristics = this.mCharacteristics;
        if (cameraCharacteristics == null) {
            loge("mCharacteristics is null, return default preview size");
            return DEFAULT_PREVIEW_SIZE;
        }
        try {
            streamConfigurationMap = (StreamConfigurationMap) cameraCharacteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
        } catch (Exception unused) {
            loge("Unable to obtain preview size");
            streamConfigurationMap = null;
        }
        if (streamConfigurationMap == null) {
            return DEFAULT_PREVIEW_SIZE;
        }
        Size[] outputSizes = streamConfigurationMap.getOutputSizes(SurfaceTexture.class);
        if (outputSizes == null) {
            return DEFAULT_PREVIEW_SIZE;
        }
        if (outputSizes.length == 0) {
            return DEFAULT_PREVIEW_SIZE;
        }
        return outputSizes[0];
    }

    public boolean isLandscape() {
        return getCameraOrientation() == 90 || getCameraOrientation() == 270;
    }

    public float getMaxZoom() {
        getCameraCharacteristics(this.mCameraId);
        CameraCharacteristics cameraCharacteristics = this.mCharacteristics;
        if (cameraCharacteristics == null) {
            loge("mCharacteristics is null, return unzoomed ratio");
            return 1.0f;
        }
        try {
            return ((Float) cameraCharacteristics.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM)).floatValue();
        } catch (Exception unused) {
            loge("Unable to obtain max digital zoom");
            return 1.0f;
        }
    }

    private void getCameraCharacteristics(String str) {
        CameraManager cameraManager;
        if (this.mCharacteristics == null && (cameraManager = getCameraManager()) != null) {
            try {
                this.mCharacteristics = cameraManager.getCameraCharacteristics(str);
            } catch (CameraAccessException e) {
                loge("getCameraCharacteristics: " + e);
            } catch (Exception e2) {
                loge("getCameraCharacteristics: " + e2);
            }
        }
    }

    private int getCameraOrientation() {
        getCameraCharacteristics(this.mCameraId);
        CameraCharacteristics cameraCharacteristics = this.mCharacteristics;
        if (cameraCharacteristics == null) {
            return 0;
        }
        if (this.mOrientation == -1) {
            this.mOrientation = ((Integer) cameraCharacteristics.get(CameraCharacteristics.SENSOR_ORIENTATION)).intValue();
        }
        return this.mOrientation;
    }

    private CameraManager getCameraManager() {
        return (CameraManager) AppContext.getInstance().getSystemService(CameraManager.class);
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void loge(String str) {
        ImsLog.e("[ISIL] " + str);
    }
}
