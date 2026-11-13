package com.android.imsstack.enabler.mtc;

import android.text.TextUtils;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class ConferenceInfoManager {
    private static ConferenceInfoManager sConferenceInfoManager = new ConferenceInfoManager();
    private final List mConferenceInfos = new ArrayList();

    private ConferenceInfoManager() {
    }

    public static ConferenceInfoManager getInstance() {
        return sConferenceInfoManager;
    }

    public ConferenceInfo createConferenceInfo(String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        ConferenceInfo conferenceInfo = getConferenceInfo(str);
        if (conferenceInfo != null) {
            return conferenceInfo;
        }
        ConferenceInfo conferenceInfo2 = new ConferenceInfo(str);
        this.mConferenceInfos.add(conferenceInfo2);
        log("ConferenceInfo(add): ccid=" + str + ", size=" + this.mConferenceInfos.size());
        return conferenceInfo2;
    }

    public void destroyConferenceInfo(String str) {
        if (TextUtils.isEmpty(str)) {
            return;
        }
        for (int i = 0; i < this.mConferenceInfos.size(); i++) {
            ConferenceInfo conferenceInfo = (ConferenceInfo) this.mConferenceInfos.get(i);
            if (conferenceInfo != null && str.equalsIgnoreCase(conferenceInfo.getCcid())) {
                this.mConferenceInfos.remove(i);
                log("ConferenceInfo(remove): ccid=" + str + ", size=" + this.mConferenceInfos.size());
                return;
            }
        }
    }

    public void destroyAllConferenceInfos() {
        if (this.mConferenceInfos.isEmpty()) {
            return;
        }
        log("destroyAllConferenceInfos :: size=" + this.mConferenceInfos.size());
        this.mConferenceInfos.clear();
    }

    public ConferenceInfo getConferenceInfo(String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        for (ConferenceInfo conferenceInfo : this.mConferenceInfos) {
            if (str.equalsIgnoreCase(conferenceInfo.getCcid())) {
                return conferenceInfo;
            }
        }
        return null;
    }

    public ConferenceInfo getConferenceInfoByUser(String str, String str2) {
        if (TextUtils.isEmpty(str) && TextUtils.isEmpty(str2)) {
            return null;
        }
        for (ConferenceInfo conferenceInfo : this.mConferenceInfos) {
            if (conferenceInfo.getUser(str, str2) != null) {
                return conferenceInfo;
            }
        }
        return null;
    }

    public boolean hasConferenceInfo() {
        return !this.mConferenceInfos.isEmpty();
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }
}
