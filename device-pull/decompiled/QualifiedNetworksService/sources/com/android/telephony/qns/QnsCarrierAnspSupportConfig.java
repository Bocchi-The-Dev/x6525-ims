package com.android.telephony.qns;

import android.os.PersistableBundle;
import android.util.Log;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
class QnsCarrierAnspSupportConfig {
    static final String[] THRESHOLD_KEYS = {"qns.idle_eutran_rsrp_int_array", "qns.voice_eutran_rsrp_int_array", "qns.video_eutran_rsrp_int_array", "qns.idle_eutran_rsrq_int_array", "qns.voice_eutran_rsrq_int_array", "qns.video_eutran_rsrq_int_array", "qns.idle_eutran_rssnr_int_array", "qns.voice_eutran_rssnr_int_array", "qns.video_eutran_rssnr_int_array", "qns.idle_ngran_ssrsrp_int_array", "qns.voice_ngran_ssrsrp_int_array", "qns.video_ngran_ssrsrp_int_array", "qns.idle_ngran_ssrsrq_int_array", "qns.voice_ngran_ssrsrq_int_array", "qns.video_ngran_ssrsrq_int_array", "qns.idle_ngran_sssinr_int_array", "qns.voice_ngran_sssinr_int_array", "qns.video_ngran_sssinr_int_array", "qns.idle_utran_rscp_int_array", "qns.voice_utran_rscp_int_array", "qns.video_utran_rscp_int_array", "qns.idle_utran_ecno_int_array", "qns.idle_geran_rssi_int_array", "qns.voice_geran_rssi_int_array", "qns.video_geran_rssi_int_array", "qns.idle_wifi_rssi_int_array", "qns.voice_wifi_rssi_int_array", "qns.video_wifi_rssi_int_array", "qns.override_wifi_pref_idle_wifi_rssi_int_array", "qns.override_wifi_pref_voice_wifi_rssi_int_array", "qns.override_wifi_pref_video_wifi_rssi_int_array", "qns.idle_wifi_rssi_without_cellular_int_array", "qns.voice_wifi_rssi_without_cellular_int_array", "qns.video_wifi_rssi_without_cellular_int_array"};
    private final String mLogTag;
    private final HashMap mQnsRatThresholdMap = new HashMap();
    private final HashMap mQnsPolicyMap = new HashMap();

    QnsCarrierAnspSupportConfig(int i) {
        this.mLogTag = "QNS_" + QnsCarrierAnspSupportConfig.class.getSimpleName() + "_" + i;
    }

    void loadQnsAnspSupportArray(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        updateAnspThresholdArrayList(persistableBundle, persistableBundle2);
        updateAnspPolicyArrayList(persistableBundle, persistableBundle2);
    }

    private void updateAnspThresholdArrayList(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        for (String str : THRESHOLD_KEYS) {
            int[] iArrValidateAndAdjustThresholdArray = (int[]) QnsUtils.getConfig(persistableBundle, persistableBundle2, str);
            if (iArrValidateAndAdjustThresholdArray != null && iArrValidateAndAdjustThresholdArray.length > 1) {
                iArrValidateAndAdjustThresholdArray = validateAndAdjustThresholdArray(iArrValidateAndAdjustThresholdArray, str);
            }
            this.mQnsRatThresholdMap.put(str, iArrValidateAndAdjustThresholdArray);
        }
    }

    private int[] validateAndAdjustThresholdArray(int[] iArr, String str) {
        int i;
        int i2 = iArr[0];
        if (i2 != 65535 && (i = iArr[1]) != 65535 && i2 - i < 3) {
            if (i2 - i < 0) {
                Log.d(this.mLogTag, "invalid Thresholds for " + str + " use default.");
                return (int[]) QnsUtils.getConfig(null, null, str);
            }
            if (i2 - i < 3) {
                int i3 = i2 - i;
                int[] iArr2 = (int[]) iArr.clone();
                for (int i4 = i3; i4 < 3; i4++) {
                    if ((i4 - i3) % 2 == 0) {
                        iArr2[0] = iArr2[0] + 1;
                    } else {
                        iArr2[1] = iArr2[1] - 1;
                    }
                }
                Log.d(this.mLogTag, "Thresholds(" + str + ") gap is too small adjust:[" + iArr[0] + "] > [" + iArr2[0] + "][" + iArr[1] + "] > [" + iArr2[1] + "]");
                return iArr2;
            }
        }
        return iArr;
    }

    private void updateAnspPolicyArrayList(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        String[] strArr = {"qns.condition_rove_in_idle_wifi_pref_home_string_array", "qns.condition_rove_in_voice_wifi_pref_home_string_array", "qns.condition_rove_in_video_wifi_pref_home_string_array", "qns.condition_rove_in_idle_cell_pref_home_string_array", "qns.condition_rove_in_voice_cell_pref_home_string_array", "qns.condition_rove_in_video_cell_pref_home_string_array", "qns.condition_rove_out_idle_wifi_pref_home_string_array", "qns.condition_rove_out_voice_wifi_pref_home_string_array", "qns.condition_rove_out_video_wifi_pref_home_string_array", "qns.condition_rove_out_idle_cell_pref_home_string_array", "qns.condition_rove_out_voice_cell_pref_home_string_array", "qns.condition_rove_out_video_cell_pref_home_string_array", "qns.condition_rove_in_idle_wifi_pref_roam_string_array", "qns.condition_rove_in_voice_wifi_pref_roam_string_array", "qns.condition_rove_in_video_wifi_pref_roam_string_array", "qns.condition_rove_in_idle_cell_pref_roam_string_array", "qns.condition_rove_in_voice_cell_pref_roam_string_array", "qns.condition_rove_in_video_cell_pref_roam_string_array", "qns.condition_rove_out_idle_wifi_pref_roam_string_array", "qns.condition_rove_out_voice_wifi_pref_roam_string_array", "qns.condition_rove_out_video_wifi_pref_roam_string_array", "qns.condition_rove_out_idle_cell_pref_roam_string_array", "qns.condition_rove_out_voice_cell_pref_roam_string_array", "qns.condition_rove_out_video_cell_pref_roam_string_array", "qns.condition_rove_in_idle_wifi_pref_home_guarding_none_string_array", "qns.condition_rove_in_idle_wifi_pref_home_guarding_wifi_string_array", "qns.condition_rove_in_voice_wifi_pref_home_guarding_none_string_array", "qns.condition_rove_in_voice_wifi_pref_home_guarding_wifi_string_array", "qns.condition_rove_in_video_wifi_pref_home_guarding_none_string_array", "qns.condition_rove_in_video_wifi_pref_home_guarding_wifi_string_array", "qns.condition_rove_in_idle_cell_pref_home_guarding_none_string_array", "qns.condition_rove_in_idle_cell_pref_home_guarding_wifi_string_array", "qns.condition_rove_in_voice_cell_pref_home_guarding_none_string_array", "qns.condition_rove_in_voice_cell_pref_home_guarding_wifi_string_array", "qns.condition_rove_in_video_cell_pref_home_guarding_none_string_array", "qns.condition_rove_in_video_cell_pref_home_guarding_wifi_string_array", "qns.condition_rove_out_idle_wifi_pref_home_guarding_none_string_array", "qns.condition_rove_out_idle_wifi_pref_home_guarding_cell_string_array", "qns.condition_rove_out_voice_wifi_pref_home_guarding_none_string_array", "qns.condition_rove_out_voice_wifi_pref_home_guarding_cell_string_array", "qns.condition_rove_out_video_wifi_pref_home_guarding_none_string_array", "qns.condition_rove_out_video_wifi_pref_home_guarding_cell_string_array", "qns.condition_rove_out_idle_cell_pref_home_guarding_none_string_array", "qns.condition_rove_out_idle_cell_pref_home_guarding_cell_string_array", "qns.condition_rove_out_voice_cell_pref_home_guarding_none_string_array", "qns.condition_rove_out_voice_cell_pref_home_guarding_cell_string_array", "qns.condition_rove_out_video_cell_pref_home_guarding_none_string_array", "qns.condition_rove_out_video_cell_pref_home_guarding_cell_string_array", "qns.condition_rove_in_idle_wifi_pref_roam_guarding_none_string_array", "qns.condition_rove_in_idle_wifi_pref_roam_guarding_wifi_string_array", "qns.condition_rove_in_voice_wifi_pref_roam_guarding_none_string_array", "qns.condition_rove_in_voice_wifi_pref_roam_guarding_wifi_string_array", "qns.condition_rove_in_video_wifi_pref_roam_guarding_none_string_array", "qns.condition_rove_in_video_wifi_pref_roam_guarding_wifi_string_array", "qns.condition_rove_in_idle_cell_pref_roam_guarding_none_string_array", "qns.condition_rove_in_idle_cell_pref_roam_guarding_wifi_string_array", "qns.condition_rove_in_voice_cell_pref_roam_guarding_none_string_array", "qns.condition_rove_in_voice_cell_pref_roam_guarding_wifi_string_array", "qns.condition_rove_in_video_cell_pref_roam_guarding_none_string_array", "qns.condition_rove_in_video_cell_pref_roam_guarding_wifi_string_array", "qns.condition_rove_out_idle_wifi_pref_roam_guarding_none_string_array", "qns.condition_rove_out_idle_wifi_pref_roam_guarding_cell_string_array", "qns.condition_rove_out_voice_wifi_pref_roam_guarding_none_string_array", "qns.condition_rove_out_voice_wifi_pref_roam_guarding_cell_string_array", "qns.condition_rove_out_video_wifi_pref_roam_guarding_none_string_array", "qns.condition_rove_out_video_wifi_pref_roam_guarding_cell_string_array", "qns.condition_rove_out_idle_cell_pref_roam_guarding_none_string_array", "qns.condition_rove_out_idle_cell_pref_roam_guarding_cell_string_array", "qns.condition_rove_out_voice_cell_pref_roam_guarding_none_string_array", "qns.condition_rove_out_voice_cell_pref_roam_guarding_cell_string_array", "qns.condition_rove_out_video_cell_pref_roam_guarding_none_string_array", "qns.condition_rove_out_video_cell_pref_roam_guarding_cell_string_array"};
        for (int i = 0; i < 72; i++) {
            String str = strArr[i];
            this.mQnsPolicyMap.put(str, (String[]) QnsUtils.getConfig(persistableBundle, persistableBundle2, str));
        }
    }

    int[] getAnspCarrierThreshold(String str) {
        return (int[]) this.mQnsRatThresholdMap.get(str);
    }

    String[] getAnspCarrierPolicy(String str) {
        return (String[]) this.mQnsPolicyMap.get(str);
    }

    synchronized boolean checkQnsAnspConfigChange(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        return isThresholdConfigChanged(persistableBundle, persistableBundle2);
    }

    private boolean isThresholdConfigChanged(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        HashMap map = new HashMap();
        for (String str : THRESHOLD_KEYS) {
            map.put(str, (int[]) QnsUtils.getConfig(persistableBundle, persistableBundle2, str));
        }
        for (String str2 : this.mQnsRatThresholdMap.keySet()) {
            if (!Arrays.equals((int[]) this.mQnsRatThresholdMap.get(str2), (int[]) map.get(str2))) {
                this.mQnsRatThresholdMap.putAll(map);
                return true;
            }
        }
        return false;
    }
}
