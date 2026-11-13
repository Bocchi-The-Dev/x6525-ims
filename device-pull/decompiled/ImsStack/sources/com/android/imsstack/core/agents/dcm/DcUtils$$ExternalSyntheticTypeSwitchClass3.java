package com.android.imsstack.core.agents.dcm;

import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityNr;
import android.telephony.CellIdentityWcdma;
import java.util.Objects;

/* JADX INFO: compiled from: R8$$SyntheticClass */
/* JADX INFO: loaded from: classes.dex */
public abstract /* synthetic */ class DcUtils$$ExternalSyntheticTypeSwitchClass3 {
    /* JADX WARN: Code duplicated, block: B:21:0x0023 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:24:0x0028 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:25:0x0029 A[ORIG_RETURN, RETURN] */
    public static /* synthetic */ int switchDispatch(Object obj, int i) {
        Objects.checkIndex(i, 5);
        if (obj == null) {
            return -1;
        }
        if (i != 0) {
            if (i != 1) {
                if (i != 2) {
                    if (i != 3) {
                        return -2;
                    }
                }
                if (obj instanceof CellIdentityNr) {
                    return 3;
                }
                return -2;
            }
            if (obj instanceof CellIdentityLte) {
                return 2;
            }
            if (obj instanceof CellIdentityNr) {
                return 3;
            }
            return -2;
        }
        if (obj instanceof CellIdentityGsm) {
            return 0;
        }
        if (obj instanceof CellIdentityWcdma) {
            return 1;
        }
        if (obj instanceof CellIdentityLte) {
            return 2;
        }
        if (obj instanceof CellIdentityNr) {
            return 3;
        }
        return -2;
    }
}
