package com.android.imsstack.core.config;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class FeatureTable {
    private static List sServiceFeatureList;

    public class Feature {
        private String mFeature;
        private int mFeatureMask;

        Feature(String str, int i) {
            this.mFeature = str;
            this.mFeatureMask = i;
        }

        public String getFeature() {
            return this.mFeature;
        }

        public int getFeatureMask() {
            return this.mFeatureMask;
        }
    }

    public static List getServiceFeatures() {
        return sServiceFeatureList;
    }

    static {
        ArrayList arrayList = new ArrayList();
        sServiceFeatureList = arrayList;
        arrayList.add(new Feature("VOLTE", 1));
        sServiceFeatureList.add(new Feature("VOWIFI", 2));
        sServiceFeatureList.add(new Feature("VT", 4));
        sServiceFeatureList.add(new Feature("SMS", 8));
        sServiceFeatureList.add(new Feature("UCE", 32));
    }
}
