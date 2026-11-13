package com.android.imsstack.core.agents.dcmif;

/* JADX INFO: loaded from: classes.dex */
public interface IDcUtils extends IDc {
    AccessNetworkInfo getAccessNetworkInfo(int i);

    String getAccessNetworkPlmn();

    boolean isMobileDataEnabled();

    void updateAllCellInfoForcinglyOnLimitedServiceState();

    public class AccessNetworkInfo {
        public String[] mAni;
        public int mNetworkType;

        public AccessNetworkInfo(int i, String[] strArr) {
            this.mNetworkType = i;
            this.mAni = strArr;
        }
    }
}
