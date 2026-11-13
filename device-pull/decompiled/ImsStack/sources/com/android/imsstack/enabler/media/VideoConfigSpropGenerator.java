package com.android.imsstack.enabler.media;

import android.os.PersistableBundle;
import android.telephony.imsmedia.ImsMediaManager;
import android.telephony.imsmedia.VideoConfig;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public abstract class VideoConfigSpropGenerator {
    private static final HashMap sConfigListeners = new HashMap();

    public static void init(int i) {
        ImsLog.i(i, "VideoConfigSpropGenerator: init");
        if (hasConfigChangeListener(i)) {
            return;
        }
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
        if (configInterface == null) {
            ImsLog.e(i, "VideoConfigSpropGenerator: ConfigInterface is null. Listener for CarrierConfig change not added");
            return;
        }
        CarrierConfigChangeListener carrierConfigChangeListener = new CarrierConfigChangeListener();
        configInterface.addListener(carrierConfigChangeListener);
        ImsLog.i(i, "VideoConfigSpropGenerator: ConfigInterface listener added");
        sConfigListeners.put(Integer.valueOf(i), carrierConfigChangeListener);
    }

    public static void cleanup(int i) {
        ImsLog.i(i, "VideoConfigSpropGenerator: cleanup");
        if (hasConfigChangeListener(i)) {
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
            if (configInterface != null) {
                configInterface.removeListener((ConfigInterface.Listener) sConfigListeners.get(Integer.valueOf(i)));
                ImsLog.i(i, "VideoConfigSpropGenerator: ConfigInterface listener removed");
            }
            sConfigListeners.remove(Integer.valueOf(i));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static VideoConfig[] readVideoConfigs(int i, CarrierConfig carrierConfig) {
        char c;
        int[] intArray;
        int[] intArray2;
        int[] iArr;
        String str = null;
        if (!carrierConfig.getBoolean("carrier_vt_available_bool")) {
            ImsLog.e(i, "readVideoConfigs: VT not enabled for this carrier");
            return null;
        }
        PersistableBundle bundle = carrierConfig.getBundle("imsvt.video_codec_capability_payload_types_bundle");
        if (bundle == null || bundle.isEmpty()) {
            ImsLog.e(i, "readVideoConfigs: Unable to read video payload types fromcarrier config.");
            return null;
        }
        ImsLog.i(i, "readVideoConfigs.videoPayloadTypes: " + bundle);
        ArrayList arrayList = new ArrayList();
        int[] intArray3 = bundle.getIntArray("imsvt.hevc_payload_type_int_array");
        if (intArray3 == null || intArray3.length <= 0) {
            c = 1;
        } else {
            c = 1;
            ImsLog.i(i, "readVideoConfigs.hevcPayloadTypes: " + Arrays.toString(intArray3));
            PersistableBundle bundle2 = carrierConfig.getBundle("imsvt.hevc_payload_description_bundle");
            if (bundle2 == null) {
                ImsLog.e(i, "readVideoConfigs: Unable to read hevc payloaddescriptions from carrier config.");
            } else {
                ImsLog.i(i, "readVideoConfigs.hevcPayloadDescription: " + bundle2);
                int i2 = 0;
                for (int i3 = 3; i2 < intArray3.length && i2 <= i3; i3 = 3) {
                    int i4 = intArray3[i2];
                    PersistableBundle persistableBundle = bundle2.getPersistableBundle("" + i4);
                    if (persistableBundle == null) {
                        ImsLog.e(i, "hevcPayloadDescription is null for hevcPayloadType-Idx:" + i2 + ". This is a CarrierConfig issue!");
                    } else {
                        String string = persistableBundle.getString("imsvt.hevc_sprop_parameter_sets_string", str);
                        if ((string == null || string.isEmpty()) && (intArray2 = persistableBundle.getIntArray("imsvt.video_codec_attribute_resolution_int_array")) != null) {
                            iArr = intArray3;
                            if (intArray2.length == 2) {
                                int[] intArray4 = persistableBundle.getIntArray("imsvt.video_codec_bitrate_int_array");
                                int i5 = intArray4 != null ? intArray4[0] : 512;
                                int i6 = persistableBundle.getInt("imsvt.hevc_level_int");
                                if (i6 == -1) {
                                    i6 = 0;
                                }
                                int i7 = persistableBundle.getInt("imsvt.video_codec_attribute_frame_rate_int");
                                if (i7 == -1) {
                                    i7 = 30;
                                }
                                arrayList.add(((VideoConfig.Builder) new VideoConfig.Builder().setTxPayloadTypeNumber((byte) i4)).setCodecType(64).setCodecProfile(persistableBundle.getInt("imsvt.hevc_profile_int")).setCodecLevel(i6).setResolutionWidth(intArray2[0]).setResolutionHeight(intArray2[1]).setFramerate(i7).setBitrate(i5).build());
                            }
                            i2++;
                            intArray3 = iArr;
                            bundle2 = bundle2;
                            str = null;
                        }
                        i2++;
                        intArray3 = iArr;
                        bundle2 = bundle2;
                        str = null;
                    }
                    iArr = intArray3;
                    i2++;
                    intArray3 = iArr;
                    bundle2 = bundle2;
                    str = null;
                }
            }
        }
        int[] intArray5 = bundle.getIntArray("imsvt.h264_payload_type_int_array");
        if (intArray5 != null && intArray5.length > 0) {
            PersistableBundle bundle3 = carrierConfig.getBundle("imsvt.h264_payload_description_bundle");
            if (bundle3 == null) {
                ImsLog.e(i, "readVideoConfigs: Unable to read h264 payloaddescriptions from carrier config.");
            } else {
                ImsLog.i(i, "readVideoConfigs.h264PayloadDescription: " + bundle3);
                for (int i8 = 0; i8 < intArray5.length && i8 <= 3; i8++) {
                    int i9 = intArray5[i8];
                    PersistableBundle persistableBundle2 = bundle3.getPersistableBundle("" + i9);
                    if (persistableBundle2 == null) {
                        ImsLog.e(i, "avcPayloadDesc is null for h264PayloadType-Idx:" + i8 + ". This is a CarrierConfig issue!");
                    } else {
                        String string2 = persistableBundle2.getString("imsvt.avc_sprop_parameter_sets_string", null);
                        if ((string2 == null || string2.isEmpty()) && (intArray = persistableBundle2.getIntArray("imsvt.video_codec_attribute_resolution_int_array")) != null && intArray.length == 2) {
                            int[] intArray6 = persistableBundle2.getIntArray("imsvt.video_codec_bitrate_int_array");
                            int i10 = intArray6 != null ? intArray6[0] : 384;
                            int i11 = persistableBundle2.getInt("imsvt.video_codec_attribute_frame_rate_int");
                            if (i11 == -1) {
                                i11 = 30;
                            }
                            String string3 = persistableBundle2.getString("imsvt.h264_video_codec_attribute_profile_level_id_string");
                            if (string3 == null || string3.isEmpty()) {
                                ImsLog.e(i, "readVideoConfigs: profileLevelStr is empty forpayloadType:" + i9);
                            } else {
                                arrayList.add(((VideoConfig.Builder) new VideoConfig.Builder().setTxPayloadTypeNumber((byte) i9)).setCodecType(32).setCodecProfileLevelString(string3).setResolutionWidth(intArray[0]).setResolutionHeight(intArray[c]).setFramerate(i11).setBitrate(i10).build());
                            }
                        }
                    }
                }
            }
        }
        if (arrayList.isEmpty()) {
            ImsLog.e(i, "readVideoConfigs: videoConfigs is empty");
            return null;
        }
        return (VideoConfig[]) arrayList.toArray(new VideoConfig[arrayList.size()]);
    }

    class CarrierConfigChangeListener implements ConfigInterface.Listener {
        private CarrierConfigChangeListener() {
        }

        @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
        public void onCarrierConfigChanged(int i, int i2) {
            ImsLog.d(i, "onCarrierConfigChanged subId:" + i2);
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
            if (configInterface == null) {
                ImsLog.e(i, "onCarrierConfigChanged: ConfigInterface is null");
                return;
            }
            CarrierConfig carrierConfig = configInterface.getCarrierConfig();
            if (carrierConfig == null) {
                ImsLog.e(i, "onCarrierConfigChanged: CarrierConfig is null");
                return;
            }
            VideoConfig[] videoConfigs = VideoConfigSpropGenerator.readVideoConfigs(i, carrierConfig);
            if (videoConfigs == null || videoConfigs.length == 0) {
                ImsLog.i(i, "onCarrierConfigChanged: No videoConfigs to generate SPROP");
            } else {
                MediaCallback mediaCallback = new MediaCallback(i);
                mediaCallback.setMediaManager(new ImsMediaManager(AppContext.getInstance(), Executors.newSingleThreadExecutor(), mediaCallback));
            }
        }
    }

    class MediaCallback implements ImsMediaManager.OnConnectedCallback {
        private ImsMediaManager mImsMediaManager;
        private final int mSlotId;

        MediaCallback(int i) {
            this.mSlotId = i;
        }

        public void setMediaManager(ImsMediaManager imsMediaManager) {
            this.mImsMediaManager = imsMediaManager;
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.OnConnectedCallback
        public void onConnected() {
            ImsLog.i(this.mSlotId, "Service connected.");
            if (this.mImsMediaManager == null) {
                ImsLog.e(this.mSlotId, "ImsMediaManager is null");
                return;
            }
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
            if (configInterface == null) {
                ImsLog.e(this.mSlotId, "ConfigInterface is null");
                return;
            }
            VideoConfig[] videoConfigs = VideoConfigSpropGenerator.readVideoConfigs(this.mSlotId, configInterface.getCarrierConfig());
            if (videoConfigs == null || videoConfigs.length == 0) {
                ImsLog.e(this.mSlotId, "No videoConfigs available in carrier config");
            } else {
                this.mImsMediaManager.generateVideoSprop(videoConfigs, new ImsMediaManager.ImsMediaManagerCallback() { // from class: com.android.imsstack.enabler.media.VideoConfigSpropGenerator.MediaCallback.1
                    @Override // android.telephony.imsmedia.ImsMediaManager.ImsMediaManagerCallback
                    public void onVideoSpropResponse(String[] strArr) {
                        ImsLog.i(MediaCallback.this.mSlotId, "SPROP Response received: " + Arrays.toString(strArr));
                        ConfigInterface configInterface2 = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, MediaCallback.this.mSlotId);
                        if (configInterface2 == null) {
                            ImsLog.e(MediaCallback.this.mSlotId, "ConfigInterface is null");
                            return;
                        }
                        PersistableBundle config = configInterface2.getCarrierConfig().getConfig();
                        for (String str : strArr) {
                            String[] strArrSplit = str.split(":");
                            MediaCallback.this.addSpropToCarrierConfig(config, Integer.parseInt(strArrSplit[0]), strArrSplit[1]);
                        }
                        ImsLog.i(MediaCallback.this.mSlotId, "Updated CarrierConfig with sprop values");
                        configInterface2.notifyCarrierConfigChangedForNative();
                        MediaCallback.this.mImsMediaManager.release();
                        MediaCallback.this.mImsMediaManager = null;
                    }
                });
            }
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.OnConnectedCallback
        public void onDisconnected() {
            ImsLog.d(this.mSlotId, "Service disconnected.");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addSpropToCarrierConfig(PersistableBundle persistableBundle, int i, String str) {
            PersistableBundle persistableBundle2;
            PersistableBundle persistableBundle3;
            if (persistableBundle == null || i == 0 || str == null) {
                ImsLog.e(this.mSlotId, "addSpropToCarierConfig: Invalid params");
                return;
            }
            PersistableBundle persistableBundle4 = persistableBundle.getPersistableBundle("imsvt.video_codec_capability_payload_types_bundle");
            int[] intArray = persistableBundle4.getIntArray("imsvt.hevc_payload_type_int_array");
            if (intArray != null) {
                for (int i2 : intArray) {
                    if (i2 == i && (persistableBundle3 = persistableBundle.getPersistableBundle("imsvt.hevc_payload_description_bundle")) != null) {
                        PersistableBundle persistableBundle5 = persistableBundle3.getPersistableBundle("" + i);
                        if (persistableBundle5 != null) {
                            persistableBundle5.putString("imsvt.hevc_sprop_parameter_sets_string", str);
                            return;
                        }
                        return;
                    }
                }
            }
            int[] intArray2 = persistableBundle4.getIntArray("imsvt.h264_payload_type_int_array");
            if (intArray2 != null) {
                for (int i3 : intArray2) {
                    if (i3 == i && (persistableBundle2 = persistableBundle.getPersistableBundle("imsvt.h264_payload_description_bundle")) != null) {
                        PersistableBundle persistableBundle6 = persistableBundle2.getPersistableBundle("" + i);
                        if (persistableBundle6 != null) {
                            persistableBundle6.putString("imsvt.avc_sprop_parameter_sets_string", str);
                            return;
                        }
                        return;
                    }
                }
            }
        }
    }

    protected static boolean hasConfigChangeListener(int i) {
        return sConfigListeners.containsKey(Integer.valueOf(i));
    }
}
