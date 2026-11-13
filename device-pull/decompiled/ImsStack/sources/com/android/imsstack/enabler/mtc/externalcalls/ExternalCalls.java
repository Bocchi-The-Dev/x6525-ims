package com.android.imsstack.enabler.mtc.externalcalls;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import android.telephony.ims.ImsExternalCallState;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ExternalCalls implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.externalcalls.ExternalCalls.1
        @Override // android.os.Parcelable.Creator
        public ExternalCalls createFromParcel(Parcel parcel) {
            try {
                return new ExternalCalls(parcel);
            } catch (Exception e) {
                ImsLog.e("createFromParcel() ::Exception occurred when creating ExternalCalls from parcel", e);
                return null;
            }
        }

        @Override // android.os.Parcelable.Creator
        public ExternalCalls[] newArray(int i) {
            return new ExternalCalls[i];
        }
    };
    private ArrayList mImsExternalCallStates = new ArrayList();

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public ExternalCalls(Parcel parcel) {
        readFromParcel(parcel);
    }

    public void logLn(String str) {
        ImsLog.i(str + " - mImsExternalCallStates : size[" + this.mImsExternalCallStates.size() + "]");
        for (int i = 0; i < this.mImsExternalCallStates.size(); i++) {
            ImsLog.i("[" + i + "]" + ((ImsExternalCallState) this.mImsExternalCallStates.get(i)).toString());
        }
    }

    public ArrayList getImsExternalCallStates() {
        return this.mImsExternalCallStates;
    }

    public void readFromParcel(Parcel parcel) {
        boolean z;
        boolean z2;
        int i = parcel.readInt();
        ImsLog.i("ImsExternalCallStates[" + i + "]");
        for (int i2 = 0; i2 < i; i2++) {
            String string = parcel.readString();
            Uri uri = Uri.parse(parcel.readString());
            Uri uri2 = Uri.parse(parcel.readString());
            if (parcel.readInt() == 1) {
                z = true;
                z2 = true;
            } else {
                z = false;
                z2 = true;
            }
            int i3 = parcel.readInt();
            boolean z3 = z2;
            int i4 = parcel.readInt();
            if (parcel.readInt() != z3) {
                z3 = false;
            }
            this.mImsExternalCallStates.add(new ImsExternalCallState(string, uri, uri2, z, i3, i4, z3));
        }
        logLn("readFromParcel");
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mImsExternalCallStates.size());
        for (int i2 = 0; i2 < this.mImsExternalCallStates.size(); i2++) {
            ImsExternalCallState imsExternalCallState = (ImsExternalCallState) this.mImsExternalCallStates.get(i2);
            parcel.writeString(Integer.toString(imsExternalCallState.getCallId()));
            parcel.writeString(imsExternalCallState.getAddress().toString());
            parcel.writeString(imsExternalCallState.getLocalAddress().toString());
            parcel.writeInt(imsExternalCallState.isCallPullable() ? 1 : 0);
            parcel.writeInt(imsExternalCallState.getCallState());
            parcel.writeInt(imsExternalCallState.getCallType());
            parcel.writeInt(imsExternalCallState.isCallHeld() ? 1 : 0);
        }
        logLn("writeToParcel");
    }
}
