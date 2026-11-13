package com.android.imsstack.imsservice.mmtel.videocall.base;

import android.telephony.ims.ImsCallProfile;
import com.android.imsstack.imsservice.mmtel.util.VideoDimension;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public abstract class VideoCallUtils {
    private static final LinkedHashMap sOrientationReversedVideoQualities;
    private static final LinkedHashMap sVideoDimensions;
    private static final LinkedHashMap sVideoQualityForMediaProfileAndMediaInfo;

    public static VideoDimension getReversedVideoDimension(int i) {
        Integer num = (Integer) sOrientationReversedVideoQualities.get(Integer.valueOf(i));
        if (num != null) {
            return (VideoDimension) sVideoDimensions.get(num);
        }
        return null;
    }

    public static VideoDimension getVideoDimension(int i) {
        return (VideoDimension) sVideoDimensions.get(Integer.valueOf(i));
    }

    public static int getNegotiatedVideoQuality(ImsCallProfile imsCallProfile, int i) {
        int videoQuality = imsCallProfile.getMediaProfile().getVideoQuality();
        if (videoQuality == 0) {
            return 0;
        }
        if ((i & 1) != 0) {
            return 1;
        }
        Set<Map.Entry> setEntrySet = sVideoQualityForMediaProfileAndMediaInfo.entrySet();
        if (setEntrySet != null) {
            for (Map.Entry entry : setEntrySet) {
                Integer num = (Integer) entry.getKey();
                if (num != null && (num.intValue() & videoQuality) != 0) {
                    Integer num2 = (Integer) entry.getValue();
                    if (num2 == null) {
                        break;
                    }
                    return num2.intValue();
                }
            }
        }
        return 0;
    }

    public static int getVideoQualityFromMediaInfoForMediaProfile(int i) {
        Set<Map.Entry> setEntrySet = sVideoQualityForMediaProfileAndMediaInfo.entrySet();
        if (setEntrySet != null) {
            for (Map.Entry entry : setEntrySet) {
                Integer num = (Integer) entry.getValue();
                if (num != null && num.intValue() == i) {
                    Integer num2 = (Integer) entry.getKey();
                    if (num2 == null) {
                        break;
                    }
                    return num2.intValue();
                }
            }
        }
        return 0;
    }

    public static int getVideoQualityFromMediaProfileForMediaInfo(int i) {
        Integer num = (Integer) sVideoQualityForMediaProfileAndMediaInfo.get(Integer.valueOf(i));
        if (num != null) {
            return num.intValue();
        }
        return 0;
    }

    static {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        sVideoQualityForMediaProfileAndMediaInfo = linkedHashMap;
        linkedHashMap.put(1, 1);
        linkedHashMap.put(8192, 8);
        linkedHashMap.put(524288, 14);
        linkedHashMap.put(262144, 13);
        linkedHashMap.put(16, 5);
        linkedHashMap.put(8, 4);
        linkedHashMap.put(4096, 7);
        linkedHashMap.put(2048, 6);
        linkedHashMap.put(131072, 12);
        linkedHashMap.put(65536, 11);
        linkedHashMap.put(4, 3);
        linkedHashMap.put(2, 2);
        linkedHashMap.put(32768, 10);
        linkedHashMap.put(16384, 9);
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        sVideoDimensions = linkedHashMap2;
        linkedHashMap2.put(1, new VideoDimension(176, 144));
        linkedHashMap2.put(2, new VideoDimension(320, 240));
        linkedHashMap2.put(3, new VideoDimension(240, 320));
        linkedHashMap2.put(4, new VideoDimension(640, 480));
        linkedHashMap2.put(5, new VideoDimension(480, 640));
        linkedHashMap2.put(6, new VideoDimension(352, 288));
        linkedHashMap2.put(7, new VideoDimension(288, 352));
        linkedHashMap2.put(8, new VideoDimension(144, 176));
        linkedHashMap2.put(9, new VideoDimension(128, 96));
        linkedHashMap2.put(10, new VideoDimension(96, 128));
        linkedHashMap2.put(11, new VideoDimension(352, 240));
        linkedHashMap2.put(12, new VideoDimension(240, 352));
        linkedHashMap2.put(13, new VideoDimension(1280, 720));
        linkedHashMap2.put(14, new VideoDimension(720, 1280));
        LinkedHashMap linkedHashMap3 = new LinkedHashMap();
        sOrientationReversedVideoQualities = linkedHashMap3;
        linkedHashMap3.put(1, 8);
        linkedHashMap3.put(2, 3);
        linkedHashMap3.put(3, 2);
        linkedHashMap3.put(4, 5);
        linkedHashMap3.put(5, 4);
        linkedHashMap3.put(6, 7);
        linkedHashMap3.put(7, 6);
        linkedHashMap3.put(8, 1);
        linkedHashMap3.put(9, 10);
        linkedHashMap3.put(10, 9);
        linkedHashMap3.put(11, 12);
        linkedHashMap3.put(12, 11);
        linkedHashMap3.put(13, 14);
        linkedHashMap3.put(14, 13);
    }
}
