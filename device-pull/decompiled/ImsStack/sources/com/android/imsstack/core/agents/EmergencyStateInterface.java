package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface EmergencyStateInterface extends IAgent {

    public interface EmergencyStateListener {
        void onEmergencyCallbackModeChanged(int i, EmergencyCallbackModeState emergencyCallbackModeState, long j);

        void onEmergencyModeChanged(int i, boolean z);
    }

    void addListener(EmergencyStateListener emergencyStateListener);

    void removeListener(EmergencyStateListener emergencyStateListener);

    public enum EmergencyCallbackModeState {
        STOP(0),
        START(1),
        STOP_BY_EMERGENCY(2);

        private final int mValue;

        EmergencyCallbackModeState(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name() + "(" + this.mValue + ")";
        }
    }
}
