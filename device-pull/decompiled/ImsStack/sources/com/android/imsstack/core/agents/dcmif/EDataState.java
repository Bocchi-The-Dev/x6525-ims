package com.android.imsstack.core.agents.dcmif;

/* JADX INFO: loaded from: classes.dex */
public enum EDataState {
    DATA_STATE_DISCONNECTED(0),
    DATA_STATE_CONNECTED(2),
    DATA_STATE_CONNECT_FAILED(4),
    DATA_STATE_IP_CHANGED(5),
    DATA_STATE_PCSCF_CHANGED(6);

    private final int mState;

    EDataState(int i) {
        this.mState = i;
    }

    public static int convertFromTMtoImsType(int i) {
        if (i == 2 || i == 3) {
            return DATA_STATE_CONNECTED.getState();
        }
        return DATA_STATE_DISCONNECTED.getState();
    }

    public static EDataState convertIntTypeToEnum(int i) {
        EDataState eDataState = DATA_STATE_CONNECTED;
        if (eDataState.getState() == i) {
            return eDataState;
        }
        EDataState eDataState2 = DATA_STATE_DISCONNECTED;
        if (eDataState2.getState() != i) {
            EDataState eDataState3 = DATA_STATE_CONNECT_FAILED;
            if (eDataState3.getState() == i) {
                return eDataState3;
            }
            EDataState eDataState4 = DATA_STATE_IP_CHANGED;
            if (eDataState4.getState() == i) {
                return eDataState4;
            }
        }
        return eDataState2;
    }

    public int getState() {
        return this.mState;
    }
}
