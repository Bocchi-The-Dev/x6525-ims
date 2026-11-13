package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class CbServiceData extends SscServiceData {
    public ArrayList mRuleSet;

    public CbServiceData(int i, ESsType eSsType, int i2, int i3, int i4, int i5, ArrayList arrayList) {
        super(i, eSsType, i2, i3, i4);
        this.mCondition = i5;
        this.mRuleSet = arrayList;
    }

    public ArrayList getRuleSet() {
        return this.mRuleSet;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        ArrayList arrayList = this.mRuleSet;
        if (arrayList != null) {
            int size = arrayList.size();
            int i = 0;
            while (i < size) {
                Object obj = arrayList.get(i);
                i++;
                ((SscRuleData) obj).toString();
            }
        }
        return super.toString() + ", IsEnabled : " + this.mServiceState + ", mCondition : " + this.mCondition;
    }
}
