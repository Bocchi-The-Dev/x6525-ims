package com.android.imsstack.enabler.ssc.data;

import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SscRuleData {
    protected ArrayList mRuleActionList;
    protected ArrayList mRuleConditionList;
    private String mRuleId = null;
    private int mSsCondition = -1;
    private int mState = 0;
    private int mServiceClass = 0;
    private String mForwardToNumber = null;

    public String getRuleId() {
        return this.mRuleId;
    }

    public void setRuleId(String str) {
        this.mRuleId = str;
    }

    public int getSsCondition() {
        return this.mSsCondition;
    }

    public void setSsCondition(int i) {
        this.mSsCondition = i;
    }

    public int getState() {
        return this.mState;
    }

    public void setState(int i) {
        this.mState = i;
    }

    public int getServiceClass() {
        return this.mServiceClass;
    }

    public void addServiceClass(int i) {
        this.mServiceClass = i | this.mServiceClass;
    }

    public void setForwardToNumber(String str) {
        this.mForwardToNumber = str;
    }

    public String getForwardToNumber() {
        return this.mForwardToNumber;
    }

    public void setConditionList(ArrayList arrayList) {
        this.mRuleConditionList = arrayList;
    }

    public void setActionList(ArrayList arrayList) {
        this.mRuleActionList = arrayList;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("Rule ID : ");
        sb.append(this.mRuleId);
        sb.append(", Status : ");
        sb.append(this.mState);
        sb.append(", target number : ");
        sb.append(this.mForwardToNumber);
        sb.append(", ServiceClass :");
        sb.append(this.mServiceClass);
        sb.append("\n");
        ArrayList arrayList = this.mRuleConditionList;
        int i = 0;
        if (arrayList != null && arrayList.size() > 0) {
            sb.append("<< Condition >>\n");
            ArrayList arrayList2 = this.mRuleConditionList;
            int size = arrayList2.size();
            int i2 = 0;
            while (i2 < size) {
                Object obj = arrayList2.get(i2);
                i2++;
                sb.append(((SscRuleElement) obj).toString());
            }
        }
        ArrayList arrayList3 = this.mRuleActionList;
        if (arrayList3 != null && arrayList3.size() > 0) {
            sb.append("<<  Action  >>\n");
            ArrayList arrayList4 = this.mRuleActionList;
            int size2 = arrayList4.size();
            while (i < size2) {
                Object obj2 = arrayList4.get(i);
                i++;
                sb.append(((SscRuleElement) obj2).toString());
            }
        }
        return sb.toString();
    }
}
