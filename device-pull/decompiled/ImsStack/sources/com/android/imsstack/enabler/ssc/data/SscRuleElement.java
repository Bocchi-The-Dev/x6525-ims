package com.android.imsstack.enabler.ssc.data;

/* JADX INFO: loaded from: classes.dex */
public class SscRuleElement {
    private String key;
    private String value;

    public SscRuleElement(String str, String str2) {
        this.key = str;
        this.value = str2;
    }

    public String toString() {
        return "key : " + this.key + ", value : " + this.value + "\n";
    }
}
