package com.android.imsstack.enabler.ssc;

import android.content.SharedPreferences;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class SscPreferenceHelper {
    private final int mSlotId;

    public SscPreferenceHelper(int i) {
        this.mSlotId = i;
    }

    public int queryCb(int i, int i2) {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return -1;
        }
        return getInt(getCbKey(subId, i, i2), -1);
    }

    public boolean updateCb(int i, int i2, int i3) {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return false;
        }
        putInt(getCbKey(subId, i, i2), i3);
        return true;
    }

    public int queryOir() {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return -1;
        }
        return getInt("oir_sub" + subId, -1);
    }

    public boolean updateOir(int i) {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return false;
        }
        putInt("oir_sub" + subId, i);
        return true;
    }

    public int queryOip() {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return -1;
        }
        return getInt("oip_sub" + subId, -1);
    }

    public boolean updateOip(int i) {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return false;
        }
        putInt("oip_sub" + subId, i);
        return true;
    }

    public int queryTir() {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return -1;
        }
        return getInt("tir_sub" + subId, -1);
    }

    public boolean updateTir(int i) {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return false;
        }
        putInt("tir_sub" + subId, i);
        return true;
    }

    public int queryTip() {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return -1;
        }
        return getInt("tip_sub" + subId, -1);
    }

    public boolean updateTip(int i) {
        int subId = getSubId();
        if (subId == -1) {
            ImsLog.e(this.mSlotId, "Invalid subId");
            return false;
        }
        putInt("tip_sub" + subId, i);
        return true;
    }

    private int getInt(String str, int i) {
        return getSharedPreferences().getInt(str, i);
    }

    private void putInt(String str, int i) {
        SharedPreferences.Editor editorEdit = getSharedPreferences().edit();
        editorEdit.putInt(str, i);
        editorEdit.apply();
    }

    private SharedPreferences getSharedPreferences() {
        return AppContext.getInstance().getSharedPreferences("ssc_preference", 0);
    }

    private int getSubId() {
        int subId = MSimUtils.getSubId(this.mSlotId);
        if (MSimUtils.isValidSubId(subId)) {
            return subId;
        }
        return -1;
    }

    private static String getCbKey(int i, int i2, int i3) {
        return "cb_sub" + i + "_" + i2 + "_" + i3;
    }
}
