package com.android.imsstack.enabler.aos;

import android.content.Intent;

/* JADX INFO: loaded from: classes.dex */
public interface IAosInfo {
    void notifyAllowedNetworkTypesChanged(long j);

    void notifyCarrierSignalPcoValueChanged(Intent intent);

    void notifyMobileDataSetting(boolean z);

    void notifyNasSecurityAlgorithmChanged(boolean z);

    void notifyPowerOff();

    void notifyServiceSetting(ServiceSetting serviceSetting, int i);

    public enum ServiceSetting {
        OFF(0),
        ON(1),
        PRESENTITY(2);

        private final int mValue;

        ServiceSetting(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }

    public enum LocationInfo {
        FIXED(1),
        COUNTRY_CHANGED(2),
        CHANGED(3),
        AVAILABLE(4);

        private final int mValue;

        LocationInfo(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }

    public enum PhoneNumberState {
        SIM_LOADED(0),
        RETRY_SUCCESS(1),
        RETRY_FAILURE(2);

        private final int mValue;

        PhoneNumberState(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }

    public enum CrossSimStatus {
        DATA_DISCONNECTED(0),
        DATA_CONNECTED(1);

        private final int mValue;

        CrossSimStatus(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }

    public enum EmergencyCallbackModeType {
        CALL(1),
        SMS(2);

        private final int mValue;

        EmergencyCallbackModeType(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }
}
