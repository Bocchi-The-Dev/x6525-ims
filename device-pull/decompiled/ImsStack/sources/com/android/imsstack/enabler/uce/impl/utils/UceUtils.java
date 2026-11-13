package com.android.imsstack.enabler.uce.impl.utils;

import android.util.ArraySet;
import com.android.imsstack.enabler.uce.impl.define.UceFeatureTags$Tags;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public abstract class UceUtils {
    private static int UCE_KEY;

    public static synchronized int generateKey() {
        int i;
        i = UCE_KEY + 1;
        UCE_KEY = i;
        return i;
    }

    public static synchronized long getCapabilities(Set set) {
        long capa;
        try {
            Iterator it = set.iterator();
            capa = 0;
            while (it.hasNext()) {
                String str = (String) it.next();
                UceFeatureTags$Tags uceFeatureTags$Tags = UceFeatureTags$Tags.FEATURE_TAG_PRESENCE;
                if (str.contains(uceFeatureTags$Tags.getTag())) {
                    capa |= uceFeatureTags$Tags.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags2 = UceFeatureTags$Tags.FEATURE_TAG_IPCALL_VOICE;
                if (str.contains(uceFeatureTags$Tags2.getTag())) {
                    capa |= uceFeatureTags$Tags2.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags3 = UceFeatureTags$Tags.FEATURE_TAG_IPCALL_VIDEO;
                if (str.contains(uceFeatureTags$Tags3.getTag())) {
                    capa |= uceFeatureTags$Tags3.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags4 = UceFeatureTags$Tags.FEATURE_TAG_PAGER_MESSAGING;
                if (str.contains(uceFeatureTags$Tags4.getTag())) {
                    capa |= uceFeatureTags$Tags4.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags5 = UceFeatureTags$Tags.FEATURE_TAG_LARGE_MESSAGING;
                if (str.contains(uceFeatureTags$Tags5.getTag())) {
                    capa |= uceFeatureTags$Tags5.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags6 = UceFeatureTags$Tags.FEATURE_TAG_CPM_CHAT;
                if (str.contains(uceFeatureTags$Tags6.getTag())) {
                    capa |= uceFeatureTags$Tags6.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags7 = UceFeatureTags$Tags.FEATURE_TAG_SIMPLE_IM;
                if (str.contains(uceFeatureTags$Tags7.getTag())) {
                    capa |= uceFeatureTags$Tags7.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags8 = UceFeatureTags$Tags.FEATURE_TAG_STORE_AND_FORWARD_GROUP_CHAT;
                if (str.contains(uceFeatureTags$Tags8.getTag())) {
                    capa |= uceFeatureTags$Tags8.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags9 = UceFeatureTags$Tags.FEATURE_TAG_FILE_TRANSFER_THUMBNAIL;
                if (str.contains(uceFeatureTags$Tags9.getTag())) {
                    capa |= uceFeatureTags$Tags9.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags10 = UceFeatureTags$Tags.FEATURE_TAG_FT_STORE_AND_FORWARD;
                if (str.contains(uceFeatureTags$Tags10.getTag())) {
                    capa |= uceFeatureTags$Tags10.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags11 = UceFeatureTags$Tags.FEATURE_TAG_FT_HTTP;
                if (str.contains(uceFeatureTags$Tags11.getTag())) {
                    capa |= uceFeatureTags$Tags11.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags12 = UceFeatureTags$Tags.FEATURE_TAG_GEOLOCATION_PUSH;
                if (str.contains(uceFeatureTags$Tags12.getTag())) {
                    capa |= uceFeatureTags$Tags12.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags13 = UceFeatureTags$Tags.FEATURE_TAG_FILE_TRANSFER;
                if (str.contains(uceFeatureTags$Tags13.getTag())) {
                    capa |= uceFeatureTags$Tags13.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags14 = UceFeatureTags$Tags.FEATURE_TAG_SHARED_MAP;
                if (str.contains(uceFeatureTags$Tags14.getTag())) {
                    capa |= uceFeatureTags$Tags14.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags15 = UceFeatureTags$Tags.FEATURE_TAG_SHARED_SKETCH;
                if (str.contains(uceFeatureTags$Tags15.getTag())) {
                    capa |= uceFeatureTags$Tags15.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags16 = UceFeatureTags$Tags.FEATURE_TAG_CALL_COMPOSER;
                if (str.contains(uceFeatureTags$Tags16.getTag())) {
                    capa |= uceFeatureTags$Tags16.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags17 = UceFeatureTags$Tags.FEATURE_TAG_CALL_COMPOSER_MMTEL;
                if (str.contains(uceFeatureTags$Tags17.getTag())) {
                    capa |= uceFeatureTags$Tags17.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags18 = UceFeatureTags$Tags.FEATURE_TAG_CALL_POST_CALL;
                if (str.contains(uceFeatureTags$Tags18.getTag())) {
                    capa |= uceFeatureTags$Tags18.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags19 = UceFeatureTags$Tags.FEATURE_TAG_FT_SMS;
                if (str.contains(uceFeatureTags$Tags19.getTag())) {
                    capa |= uceFeatureTags$Tags19.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags20 = UceFeatureTags$Tags.FEATURE_TAG_GEOLOCATION_SMS;
                if (str.contains(uceFeatureTags$Tags20.getTag())) {
                    capa |= uceFeatureTags$Tags20.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags21 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_SESSION;
                if (str.contains(uceFeatureTags$Tags21.getTag())) {
                    capa |= uceFeatureTags$Tags21.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags22 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_SA;
                if (str.contains(uceFeatureTags$Tags22.getTag())) {
                    capa |= uceFeatureTags$Tags22.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags23 = UceFeatureTags$Tags.FEATURE_TAG_IS_BOT;
                if (str.contains(uceFeatureTags$Tags23.getTag())) {
                    capa |= uceFeatureTags$Tags23.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags24 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_VERSION_V1;
                if (str.contains(uceFeatureTags$Tags24.getTag())) {
                    capa |= uceFeatureTags$Tags24.getCapa();
                }
                UceFeatureTags$Tags uceFeatureTags$Tags25 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_VERSION_V2;
                if (str.contains(uceFeatureTags$Tags25.getTag())) {
                    capa |= uceFeatureTags$Tags25.getCapa();
                } else {
                    ImsLog.d("un-supported feature tag:" + str);
                }
            }
        } catch (Throwable th) {
            throw th;
        }
        return capa;
    }

    public static synchronized Set getFeatureTags(long j) {
        ArraySet arraySet;
        try {
            arraySet = new ArraySet();
            UceFeatureTags$Tags uceFeatureTags$Tags = UceFeatureTags$Tags.FEATURE_TAG_PRESENCE;
            if ((uceFeatureTags$Tags.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags2 = UceFeatureTags$Tags.FEATURE_TAG_IPCALL_VOICE;
            if ((uceFeatureTags$Tags2.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags2.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags3 = UceFeatureTags$Tags.FEATURE_TAG_IPCALL_VIDEO;
            if ((uceFeatureTags$Tags3.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags3.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags4 = UceFeatureTags$Tags.FEATURE_TAG_PAGER_MESSAGING;
            if ((uceFeatureTags$Tags4.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags4.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags5 = UceFeatureTags$Tags.FEATURE_TAG_LARGE_MESSAGING;
            if ((uceFeatureTags$Tags5.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags5.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags6 = UceFeatureTags$Tags.FEATURE_TAG_CPM_CHAT;
            if ((uceFeatureTags$Tags6.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags6.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags7 = UceFeatureTags$Tags.FEATURE_TAG_SIMPLE_IM;
            if ((uceFeatureTags$Tags7.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags7.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags8 = UceFeatureTags$Tags.FEATURE_TAG_STORE_AND_FORWARD_GROUP_CHAT;
            if ((uceFeatureTags$Tags8.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags8.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags9 = UceFeatureTags$Tags.FEATURE_TAG_FILE_TRANSFER_THUMBNAIL;
            if ((uceFeatureTags$Tags9.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags9.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags10 = UceFeatureTags$Tags.FEATURE_TAG_FT_STORE_AND_FORWARD;
            if ((uceFeatureTags$Tags10.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags10.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags11 = UceFeatureTags$Tags.FEATURE_TAG_FT_HTTP;
            if ((uceFeatureTags$Tags11.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags11.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags12 = UceFeatureTags$Tags.FEATURE_TAG_GEOLOCATION_PUSH;
            if ((uceFeatureTags$Tags12.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags12.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags13 = UceFeatureTags$Tags.FEATURE_TAG_FILE_TRANSFER;
            if ((uceFeatureTags$Tags13.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags13.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags14 = UceFeatureTags$Tags.FEATURE_TAG_SHARED_MAP;
            if ((uceFeatureTags$Tags14.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags14.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags15 = UceFeatureTags$Tags.FEATURE_TAG_SHARED_SKETCH;
            if ((uceFeatureTags$Tags15.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags15.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags16 = UceFeatureTags$Tags.FEATURE_TAG_CALL_COMPOSER;
            if ((uceFeatureTags$Tags16.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags16.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags17 = UceFeatureTags$Tags.FEATURE_TAG_CALL_COMPOSER_MMTEL;
            if ((uceFeatureTags$Tags17.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags17.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags18 = UceFeatureTags$Tags.FEATURE_TAG_CALL_POST_CALL;
            if ((uceFeatureTags$Tags18.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags18.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags19 = UceFeatureTags$Tags.FEATURE_TAG_FT_SMS;
            if ((uceFeatureTags$Tags19.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags19.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags20 = UceFeatureTags$Tags.FEATURE_TAG_GEOLOCATION_SMS;
            if ((uceFeatureTags$Tags20.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags20.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags21 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_SESSION;
            if ((uceFeatureTags$Tags21.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags21.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags22 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_SA;
            if ((uceFeatureTags$Tags22.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags22.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags23 = UceFeatureTags$Tags.FEATURE_TAG_IS_BOT;
            if ((uceFeatureTags$Tags23.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags23.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags24 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_VERSION_V1;
            if ((uceFeatureTags$Tags24.getCapa() & j) > 0) {
                arraySet.add(uceFeatureTags$Tags24.getTag());
            }
            UceFeatureTags$Tags uceFeatureTags$Tags25 = UceFeatureTags$Tags.FEATURE_TAG_CHATBOT_VERSION_V2;
            if ((j & uceFeatureTags$Tags25.getCapa()) > 0) {
                arraySet.add(uceFeatureTags$Tags25.getTag());
            }
        } catch (Throwable th) {
            throw th;
        }
        return arraySet;
    }
}
