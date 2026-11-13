package com.android.ims.internal;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class ImsCallIdsInfor implements Parcelable {
    public static final Parcelable.Creator<ImsCallIdsInfor> CREATOR = new Parcelable.Creator<ImsCallIdsInfor>() { // from class: com.android.ims.internal.ImsCallIdsInfor.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ImsCallIdsInfor createFromParcel(Parcel in) {
            return new ImsCallIdsInfor(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ImsCallIdsInfor[] newArray(int size) {
            return new ImsCallIdsInfor[size];
        }
    };
    public final Map<String, String> mImsCallSessionIdByConnCallIds = new ConcurrentHashMap();
    public final Map<String, String> mImsCallSessionIdByConfCallIds = new ConcurrentHashMap();

    public ImsCallIdsInfor() {
    }

    public ImsCallIdsInfor(Parcel in) {
        readFromParcel(in);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        Set<Map.Entry<String, String>> entries;
        Set<Map.Entry<String, String>> entries2;
        out.writeInt(this.mImsCallSessionIdByConnCallIds.size());
        out.writeInt(this.mImsCallSessionIdByConfCallIds.size());
        if (this.mImsCallSessionIdByConnCallIds.size() > 0 && (entries2 = this.mImsCallSessionIdByConnCallIds.entrySet()) != null) {
            for (Map.Entry<String, String> entry : entries2) {
                out.writeString(entry.getKey());
                out.writeString(entry.getValue());
            }
        }
        if (this.mImsCallSessionIdByConfCallIds.size() > 0 && (entries = this.mImsCallSessionIdByConfCallIds.entrySet()) != null) {
            for (Map.Entry<String, String> entry2 : entries) {
                out.writeString(entry2.getKey());
                out.writeString(entry2.getValue());
            }
        }
    }

    private void readFromParcel(Parcel in) {
        int size1 = in.readInt();
        int size2 = in.readInt();
        for (int i = 0; i < size1; i++) {
            String callid = in.readString();
            String callSessionid = in.readString();
            this.mImsCallSessionIdByConnCallIds.put(callid, callSessionid);
        }
        for (int i2 = 0; i2 < size2; i2++) {
            String callid2 = in.readString();
            String callSessionid2 = in.readString();
            this.mImsCallSessionIdByConfCallIds.put(callid2, callSessionid2);
        }
    }

    public String toString() {
        Set<Map.Entry<String, String>> entries;
        Set<Map.Entry<String, String>> entries2;
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        sb.append(ImsCallIdsInfor.class.getSimpleName());
        sb.append(": ");
        if (this.mImsCallSessionIdByConnCallIds.size() > 0 && (entries2 = this.mImsCallSessionIdByConnCallIds.entrySet()) != null) {
            sb.append("<");
            for (Map.Entry<String, String> entry : entries2) {
                sb.append(entry.getKey());
                sb.append(": ");
                sb.append(entry.getValue());
                sb.append(", ");
            }
            sb.append(">");
        }
        if (this.mImsCallSessionIdByConfCallIds.size() > 0 && (entries = this.mImsCallSessionIdByConfCallIds.entrySet()) != null) {
            sb.append("<");
            for (Map.Entry<String, String> entry2 : entries) {
                sb.append(entry2.getKey());
                sb.append(": ");
                sb.append(entry2.getValue());
                sb.append(", ");
            }
            sb.append(">");
        }
        sb.append("]");
        return sb.toString();
    }
}
