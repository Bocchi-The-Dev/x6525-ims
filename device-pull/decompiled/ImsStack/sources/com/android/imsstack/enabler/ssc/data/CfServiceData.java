package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class CfServiceData extends SscServiceData {
    private int mNoReplyTimer;
    private ArrayList mRuleSet;

    public CfServiceData(int i, ESsType eSsType, int i2, int i3, int i4, int i5, int i6, ArrayList arrayList) {
        super(i, eSsType, i2, i3, i4);
        this.mCondition = i5;
        this.mNoReplyTimer = i6;
        this.mRuleSet = arrayList;
    }

    public int getNoReplyTimer() {
        return this.mNoReplyTimer;
    }

    public ArrayList getRuleSet() {
        return this.mRuleSet;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        StringBuilder sb = new StringBuilder();
        ArrayList arrayList = this.mRuleSet;
        if (arrayList != null) {
            int size = arrayList.size();
            int i = 0;
            while (i < size) {
                Object obj = arrayList.get(i);
                i++;
                sb.append(((SscRuleData) obj).toString());
            }
        }
        return "\ncommunication-diversion : " + this.mServiceState + "\nNoReplyTimer : " + this.mNoReplyTimer + "\n" + ((Object) sb);
    }
}
