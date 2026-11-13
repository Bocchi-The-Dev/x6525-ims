package com.spreadtrum.ims;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PersistableBundle;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.preference.PreferenceManager;
import android.telephony.ims.RcsClientConfiguration;
import android.telephony.ims.stub.ImsConfigImplBase;
import android.util.Log;
import com.android.ims.ImsConfigListener;
import com.spreadtrum.ims.acs.AcsController;
import com.spreadtrum.ims.acs.AcsUtils;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsConfigImpl extends ImsConfigImplBase {
    private static final int ACTION_GET_IMS_CALL_AVAILABILITY = 103;
    private static final int ACTION_GET_VT_RESOLUTION = 101;
    private static final int ACTION_SET_IMS_CALL_AVAILABILITY = 104;
    private static final int ACTION_SET_IMS_RTT_AVAILABILITY = 108;
    private static final int ACTION_SET_SMS_OVER_IP_AVAILABILITY = 106;
    private static final int ACTION_SET_VT_RESOLUTION = 102;
    private static final int EVENT_NOTIFY_INT_CONFIG_CHANGED = 110;
    private static final int EVENT_SET_IMS_RTT_DONE = 109;
    private static final int EVENT_SET_SMS_OVER_IP_DONE = 107;
    private static final int EVENT_VOLTE_CALL_DEFINED_MEDIA_TYPE = 105;
    private static final String SMS_OVER_IP = "sms_over_ip";
    private static final String TAG = ImsConfigImpl.class.getSimpleName();
    private static final String VIDEO_CALL_RESOLUTION = "vt_resolution";
    private static final String VOLTE = "volte";
    private static final String VOWIFI = "vowifi";
    public static final int VT_RESOLUTION_1080P_30 = 15;
    public static final int VT_RESOLUTION_1080P_REVERSED_30 = 14;
    public static final int VT_RESOLUTION_720P = 0;
    public static final int VT_RESOLUTION_720P_60 = 13;
    public static final int VT_RESOLUTION_720P_REVERSED_60 = 12;
    public static final int VT_RESOLUTION_CIF = 5;
    public static final int VT_RESOLUTION_INVALID = -1;
    public static final int VT_RESOLUTION_QCIF = 6;
    public static final int VT_RESOLUTION_QVGA_15 = 9;
    public static final int VT_RESOLUTION_QVGA_30 = 10;
    public static final int VT_RESOLUTION_QVGA_REVERSED_15 = 3;
    public static final int VT_RESOLUTION_QVGA_REVERSED_30 = 4;
    public static final String VT_RESOLUTION_VALUE = "vt_resolution";
    public static final int VT_RESOLUTION_VGA_15 = 7;
    public static final int VT_RESOLUTION_VGA_30 = 8;
    public static final int VT_RESOLUTION_VGA_REVERSED_15 = 1;
    public static final int VT_RESOLUTION_VGA_REVERSED_30 = 2;
    private AcsController mAcsController;
    private int mCameraResolution;
    private ImsRadioInterface mCi;
    private Context mContext;
    public int mDefaultVtResolution;
    private ImsHandler mHandler;
    private ImsService mImsService;
    private int mImsServiceId;
    private ImsServiceImpl mImsServiceImpl;
    private int mPhoneId;
    private SharedPreferences mSharedPreferences;
    private int mSmsOverIp;
    public int mDefaultSmsOverIp = 1;
    private int mRttEnabled = 0;
    private int mRttUserEnabled = 0;
    public int mDefaultVolte = 0;
    public int mDefaultVowifi = 0;
    private SharedPreferences.OnSharedPreferenceChangeListener mSharedPreferenceListener = new SharedPreferences.OnSharedPreferenceChangeListener() { // from class: com.spreadtrum.ims.ImsConfigImpl.1
        @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            Log.d(ImsConfigImpl.TAG, "onSharedPreferenceChanged()->key:" + key + " | mImsServiceId = " + ImsConfigImpl.this.mImsServiceId);
            if (("vt_resolution" + ImsConfigImpl.this.mImsServiceId).equals(key)) {
                ImsConfigImpl.this.mCameraResolution = sharedPreferences.getInt("vt_resolution" + ImsConfigImpl.this.mImsServiceId, ImsConfigImpl.this.mDefaultVtResolution);
                ImsConfigImpl.this.mHandler.removeMessages(105);
                ImsConfigImpl.this.mHandler.sendEmptyMessageDelayed(105, 1000L);
                Log.d(ImsConfigImpl.TAG, "onSharedPreferenceChanged()->mCameraResolution:" + ImsConfigImpl.this.mCameraResolution);
                return;
            }
            if ((ImsConfigImpl.SMS_OVER_IP + ImsConfigImpl.this.mImsServiceId).equals(key)) {
                ImsConfigImpl.this.mSmsOverIp = sharedPreferences.getInt(ImsConfigImpl.SMS_OVER_IP + ImsConfigImpl.this.mImsServiceId, ImsConfigImpl.this.mDefaultSmsOverIp);
                ImsConfigImpl.this.mHandler.removeMessages(106);
                ImsConfigImpl.this.mHandler.sendEmptyMessageDelayed(106, 1000L);
            }
        }
    };

    public static class VideoQualityConstants {
        public static final int FEATURE_VT_RESOLUTION = 50;
        public static final int NETWORK_VT_RESOLUTION = 51;
    }

    public int getConfigInt(int item) {
        if (item == 55) {
            int quality = getVideoQualityFromPreference();
            Log.d(TAG, "getVideoQuality qualiy = " + quality);
            return quality;
        }
        if (item == 14) {
            int type = getSmsOverIp();
            Log.d(TAG, "getSmsOverIp type = " + type);
            return type;
        }
        if (item == 66) {
            getSmsOverIp();
            Log.d(TAG, "getConfigInt for RTT_SETTING_ENABLED");
            return this.mRttUserEnabled;
        }
        if (item == 10) {
            int type2 = getVolte();
            Log.d(TAG, "getVolte type = " + type2);
            return type2;
        }
        if (item == 28) {
            int type3 = getVowifi();
            Log.d(TAG, "getVowifi type = " + type3);
            return type3;
        }
        return -1;
    }

    public String getConfigString(int item) {
        return null;
    }

    public int setConfig(int item, int value) {
        if (item == 55) {
            Log.d(TAG, "setVideoQuality from screen qualiy = " + value);
            setVideoQualityPreference(value);
            return value == -1 ? -1 : 0;
        }
        if (item == 14) {
            Log.d(TAG, "setSmsOverIp set value = " + value);
            setSmsOverIp(value);
            return 0;
        }
        if (item == 66) {
            Log.d(TAG, "setConfigInt set value = " + value);
            if (ImsService.isRttSupported(this.mImsServiceId, this.mContext)) {
                updateRttConfig(value);
                return 0;
            }
            Log.w(TAG, "setConfigInt : RTT not allowed by CP, return failed.");
            return 1;
        }
        if (item == 10) {
            Log.d(TAG, "setVolte set value = " + value);
            setVolte(value);
            this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(EVENT_NOTIFY_INT_CONFIG_CHANGED, item, value), 500L);
            return 0;
        }
        if (item != 28) {
            return -1;
        }
        Log.d(TAG, "setVowifi set value = " + value);
        setVowifi(value);
        this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(EVENT_NOTIFY_INT_CONFIG_CHANGED, item, value), 500L);
        return 0;
    }

    public int setConfig(int item, String value) {
        return -1;
    }

    public void updateImsCarrierConfigs(PersistableBundle bundle) {
    }

    public void triggerAutoConfiguration() {
        this.mAcsController.triggerReconfiguration();
    }

    public void setRcsClientConfiguration(RcsClientConfiguration rcc) {
        SharedPreferences preferences = this.mContext.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(AcsUtils.CONFIG_CLIENT_VENDOR, rcc.getClientVendor());
        editor.putString(AcsUtils.CONFIG_CLIENT_VERSION, rcc.getClientVersion());
        editor.putString(AcsUtils.RCS_PROFILE, rcc.getRcsProfile());
        editor.putString(AcsUtils.RCS_VERSION, rcc.getRcsVersion());
        editor.commit();
    }

    public ImsConfigImpl(Context context, ImsServiceImpl imsServiceImpl, int imsserviceid, ImsRadioInterface radioInterface, ImsService imsService) {
        this.mCameraResolution = 2;
        this.mDefaultVtResolution = 2;
        this.mImsServiceImpl = null;
        this.mSmsOverIp = 1;
        if (SystemProperties.getInt("persist.sys.ims.vt_resolution", -1) == 3) {
            this.mDefaultVtResolution = 3;
        }
        this.mPhoneId = imsserviceid - 1;
        this.mCi = radioInterface;
        this.mImsServiceImpl = imsServiceImpl;
        this.mHandler = new ImsHandler(context.getMainLooper());
        this.mContext = context;
        this.mImsService = imsService;
        this.mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        this.mSharedPreferences.registerOnSharedPreferenceChangeListener(this.mSharedPreferenceListener);
        this.mCameraResolution = this.mSharedPreferences.getInt("vt_resolution" + imsserviceid, this.mDefaultVtResolution);
        this.mSmsOverIp = this.mSharedPreferences.getInt(SMS_OVER_IP + imsserviceid, this.mDefaultSmsOverIp);
        this.mImsServiceId = imsserviceid;
        this.mAcsController = this.mImsService.getAcsController(this.mPhoneId);
    }

    private class ImsHandler extends Handler {
        ImsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int status;
            int status2;
            Log.d(ImsConfigImpl.TAG, "handleMessage what:" + msg.what + " msg.obj:" + msg.obj);
            switch (msg.what) {
                case 101:
                    try {
                        ImsConfigListener imsConfigListener = (ImsConfigListener) msg.obj;
                        int result = msg.arg1;
                        Log.i(ImsConfigImpl.TAG, "ACTION_GET_VT_RESOLUTION->status:0 result:" + result);
                        if (imsConfigListener != null) {
                            imsConfigListener.onGetVideoQuality(0, result);
                        } else {
                            Log.w(ImsConfigImpl.TAG, "ACTION_GET_VT_RESOLUTION->imsConfigListener is null!");
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        return;
                    }
                    break;
                case 102:
                    try {
                        ImsConfigListener imsConfigListener2 = (ImsConfigListener) msg.obj;
                        if (imsConfigListener2 != null) {
                            imsConfigListener2.onSetVideoQuality(0);
                        } else {
                            Log.w(ImsConfigImpl.TAG, "ACTION_GET_VT_RESOLUTION->imsConfigListener is null!");
                        }
                    } catch (RemoteException e2) {
                        e2.printStackTrace();
                        return;
                    }
                    break;
                case 103:
                    try {
                        AsyncResult ar = (AsyncResult) msg.obj;
                        if (ar != null) {
                            ImsConfigListener imsConfigListener3 = (ImsConfigListener) ar.userObj;
                            int result2 = -1;
                            if (ar.exception != null || (ar.userObj instanceof Throwable)) {
                                status = 1;
                            } else {
                                status = 0;
                                int[] results = (int[]) ar.result;
                                if (results != null && results.length > 0) {
                                    result2 = results[0];
                                }
                            }
                            Log.i(ImsConfigImpl.TAG, "ACTION_GET_IMS_CALL_AVAILABILITY->status:" + status + " result:" + result2);
                            if (imsConfigListener3 != null) {
                                imsConfigListener3.onGetFeatureResponse(0, 13, result2, status);
                            } else {
                                Log.w(ImsConfigImpl.TAG, "ACTION_GET_IMS_CALL_AVAILABILITY->imsConfigListener is null!");
                            }
                        }
                    } catch (RemoteException e3) {
                        e3.printStackTrace();
                        return;
                    }
                    break;
                case 104:
                    try {
                        AsyncResult ar2 = (AsyncResult) msg.obj;
                        if (ar2 != null) {
                            ImsConfigListener imsConfigListener4 = (ImsConfigListener) ar2.userObj;
                            if (ar2.exception != null) {
                                status2 = 1;
                            } else {
                                status2 = 0;
                            }
                            Log.i(ImsConfigImpl.TAG, "ACTION_SET_IMS_CALL_AVAILABILITY->status:" + status2 + " result:-1");
                            if (imsConfigListener4 != null) {
                                imsConfigListener4.onSetFeatureResponse(0, 13, -1, status2);
                            } else {
                                Log.w(ImsConfigImpl.TAG, "ACTION_SET_IMS_CALL_AVAILABILITY->imsConfigListener is null!");
                            }
                        }
                    } catch (RemoteException e4) {
                        e4.printStackTrace();
                        return;
                    }
                    break;
                case 105:
                    int resolution = ImsConfigImpl.this.mCameraResolution;
                    try {
                        int resolutionConfig = SystemProperties.getInt("persist.sys.videotelcel", -1);
                        Log.i(ImsConfigImpl.TAG, "EVENT_VOLTE_CALL_DEFINED_MEDIA_TYPE ->resolutionConfig:" + resolutionConfig);
                        if (resolutionConfig != -1) {
                            ImsConfigImpl.this.mCameraResolution = resolutionConfig;
                            resolution = resolutionConfig;
                        }
                    } catch (Exception e5) {
                        Log.e(ImsConfigImpl.TAG, "EVENT_VOLTE_CALL_DEFINED_MEDIA_TYPE Exception: " + e5.getMessage());
                        e5.printStackTrace();
                    }
                    Log.i(ImsConfigImpl.TAG, "EVENT_VOLTE_CALL_DEFINED_MEDIA_TYPE ->resolution = " + resolution);
                    ImsConfigImpl.this.mCi.setVideoResolution(resolution, null);
                    break;
                case 106:
                    Log.i(ImsConfigImpl.TAG, "ACTION_SET_SMS_OVER_IP_AVAILABILITY ->mSmsOverIp = " + ImsConfigImpl.this.mSmsOverIp);
                    ImsConfigImpl.this.mCi.setSmsBearer(ImsConfigImpl.this.mSmsOverIp, ImsConfigImpl.this.mHandler.obtainMessage(107));
                    break;
                case 107:
                    AsyncResult ar3 = (AsyncResult) msg.obj;
                    Log.i(ImsConfigImpl.TAG, "EVENT_SET_SMS_OVER_IP_DONE -> =ar " + ar3);
                    Throwable th = ar3.exception;
                    break;
                case 108:
                    Log.i(ImsConfigImpl.TAG, "ACTION_SET_IMS_RTT_AVAILABILITY -> enable :" + msg.arg1);
                    ImsConfigImpl.this.mCi.setRTTEnable(msg.arg1, ImsConfigImpl.this.mHandler.obtainMessage(ImsConfigImpl.EVENT_SET_IMS_RTT_DONE));
                    break;
                case ImsConfigImpl.EVENT_SET_IMS_RTT_DONE /* 109 */:
                    Log.i(ImsConfigImpl.TAG, "EVENT_SET_IMS_RTT_DONE -> mRttUserEnabled" + ImsConfigImpl.this.mRttUserEnabled);
                    try {
                        AsyncResult ar4 = (AsyncResult) msg.obj;
                        if (ar4 != null && ar4.exception != null) {
                            Log.w(ImsConfigImpl.TAG, "EVENT_SET_IMS_RTT_DONE -> exception:" + ar4.exception);
                            ImsConfigImpl.this.mImsService.notifyImsEventListener(100, 104, null);
                        } else {
                            ImsConfigImpl.this.mRttEnabled = ImsConfigImpl.this.mRttUserEnabled;
                        }
                    } catch (Exception e6) {
                        Log.e(ImsConfigImpl.TAG, "EVENT_SET_IMS_RTT_DONE Exception: " + e6.getMessage());
                        e6.printStackTrace();
                        return;
                    }
                    break;
                case ImsConfigImpl.EVENT_NOTIFY_INT_CONFIG_CHANGED /* 110 */:
                    Log.i(ImsConfigImpl.TAG, "EVENT_NOTIFY_INT_CONFIG_CHANGED -> item: " + msg.arg1 + "value: " + msg.arg2);
                    try {
                        ImsConfigImpl.this.getIImsConfig().notifyIntImsConfigChanged(msg.arg1, msg.arg2);
                    } catch (RemoteException e7) {
                        return;
                    }
                    break;
                default:
                    Log.e(ImsConfigImpl.TAG, "handleMessage: unhandled message");
                    break;
            }
        }
    }

    public int getProvisionedValue(int item) {
        return 0;
    }

    public String getProvisionedStringValue(int item) {
        return null;
    }

    public int setProvisionedValue(int item, int value) {
        return 0;
    }

    public int setProvisionedStringValue(int item, String value) {
        return 0;
    }

    public void getFeatureValue(int feature, int network, ImsConfigListener listener) {
        if (feature == 50 && network == 51 && listener != null) {
            getVideoQuality(listener);
        }
    }

    public void setFeatureValue(int feature, int network, int value, ImsConfigListener listener) {
        Log.d(TAG, "setFeatureValue: feature = " + feature + ", network =" + network + ", value =" + value + ", listener =" + listener);
        if (feature == 50 && network == 51 && listener != null) {
            setVideoQuality(value, listener);
        }
    }

    public boolean getVolteProvisioned() {
        return isVolteEnabledBySystemProperties();
    }

    public void getVideoQuality(ImsConfigListener imsConfigListener) {
        Log.d(TAG, "  getVideoQuality  String:vt_resolution" + this.mImsServiceId);
        Message m = this.mHandler.obtainMessage(101, getVideoQualityFromPreference(), 0, imsConfigListener);
        m.sendToTarget();
    }

    public void setVideoQuality(int quality, ImsConfigListener imsConfigListener) {
        Log.d(TAG, "setVideoQuality from screen! qualiy = " + quality);
        setVideoQualityPreference(quality);
        Message m = this.mHandler.obtainMessage(102, quality, 0, imsConfigListener);
        m.sendToTarget();
    }

    public void setVideoQualityPreference(int value) {
        Log.d(TAG, "setVideoQualityPreference, qualiy = " + value);
        if (value == -1) {
            value = this.mDefaultVtResolution;
        }
        SharedPreferences.Editor editor = this.mSharedPreferences.edit();
        editor.putInt("vt_resolution" + this.mImsServiceId, value);
        editor.apply();
    }

    public void setSmsOverIp(int value) {
        SharedPreferences.Editor editor = this.mSharedPreferences.edit();
        editor.putInt(SMS_OVER_IP + this.mImsServiceId, value);
        editor.apply();
    }

    public void sendVideoQualitytoIMS(int value) {
        if (SystemProperties.getInt("persist.sys.ims.vt_resolution", -1) == 2 && value == 0) {
            this.mDefaultVtResolution = 2;
        } else {
            this.mDefaultVtResolution = value;
        }
        this.mCameraResolution = this.mSharedPreferences.getInt("vt_resolution" + this.mImsServiceId, this.mDefaultVtResolution);
        Log.i(TAG, "sendVideoQualitytoIMS : mCameraResolution = " + this.mCameraResolution + " | mDefaultVtResolution = " + this.mDefaultVtResolution + " | value = " + value);
        this.mHandler.removeMessages(105);
        this.mHandler.sendEmptyMessageDelayed(105, 1000L);
    }

    public void setVolte(int value) {
        SharedPreferences.Editor editor = this.mSharedPreferences.edit();
        editor.putInt(VOLTE + this.mImsServiceId, value);
        editor.apply();
    }

    public void setVowifi(int value) {
        SharedPreferences.Editor editor = this.mSharedPreferences.edit();
        editor.putInt(VOWIFI + this.mImsServiceId, value);
        editor.apply();
    }

    public void configSmsBearer(int value) {
        int smsBearerByUser = this.mSharedPreferences.getInt(SMS_OVER_IP + this.mImsServiceId, -1);
        Log.i(TAG, "sendSmsOverIpToIMS : smsBearerByUser = " + smsBearerByUser + " | value = " + value + " | mDefaultSmsOverIp = " + this.mDefaultSmsOverIp);
        if (smsBearerByUser == -1) {
            this.mSmsOverIp = value;
            this.mDefaultSmsOverIp = value;
            return;
        }
        this.mSmsOverIp = smsBearerByUser;
        if (smsBearerByUser != value) {
            this.mHandler.removeMessages(106);
            this.mHandler.sendEmptyMessageDelayed(106, 1000L);
        }
    }

    public int getVideoQualityFromPreference() {
        return this.mSharedPreferences.getInt("vt_resolution" + this.mImsServiceId, this.mDefaultVtResolution);
    }

    public int getSmsOverIp() {
        return this.mSharedPreferences.getInt(SMS_OVER_IP + this.mImsServiceId, this.mDefaultSmsOverIp);
    }

    public int getVolte() {
        return this.mSharedPreferences.getInt(VOLTE + this.mImsServiceId, this.mDefaultVolte);
    }

    public int getVowifi() {
        return this.mSharedPreferences.getInt(VOWIFI + this.mImsServiceId, this.mDefaultVowifi);
    }

    public static boolean isVolteEnabledBySystemProperties() {
        return SystemProperties.getBoolean("persist.vendor.sys.volte.enable", false);
    }

    public static boolean isImsEnabledBySystemProperties(Context context) {
        if (context == null) {
            return false;
        }
        boolean deviceSupportIms = context.getResources().getBoolean(android.R.bool.config_defaultWindowFeatureOptionsPanel);
        return SystemProperties.getBoolean("persist.vendor.sys.volte.enable", false) || SystemProperties.getInt("persist.dbg.wfc_avail_ovr", 0) == 1 || deviceSupportIms;
    }

    public static boolean isVoWiFiEnabledByBoard(Context context) {
        if (context == null) {
            return false;
        }
        return context.getResources().getBoolean(android.R.bool.config_deviceSupportsHighPerfTransitions);
    }

    private void updateRttConfig(int state) {
        Log.d(TAG, "updateRttConfig : state = " + state);
        this.mRttUserEnabled = state;
        Message m = this.mHandler.obtainMessage(108, state, -1);
        m.sendToTarget();
    }

    public int getServiceId() {
        return this.mImsServiceId;
    }
}
