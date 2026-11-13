package com.android.imsstack.enabler.mtc.conf;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class UsersInfo implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.conf.UsersInfo.1
        @Override // android.os.Parcelable.Creator
        public UsersInfo createFromParcel(Parcel parcel) {
            return new UsersInfo(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public UsersInfo[] newArray(int i) {
            return new UsersInfo[i];
        }
    };
    public ArrayList Users = new ArrayList();

    public class User {
        public long callID = 0;
        public String target = "";
        public String userEntity = "";
        public String epEntity = "";
        public String displayName = "";
        public int status = 0;
        public int statusCode = 0;
        public int ccType = 0;
        public boolean anonymize = false;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public UsersInfo() {
        ImsLog.i("");
    }

    public UsersInfo(Parcel parcel) {
        readFromParcel(parcel);
    }

    public void logLn(String str) {
        ImsLog.i(str + " - User : size[" + this.Users.size() + "]");
        for (int i = 0; i < this.Users.size(); i++) {
            User user = (User) this.Users.get(i);
            ImsLog.i("[" + i + "] callID : " + user.callID + " target : " + ImsLog.hiddenString(user.target) + " userEntity : " + ImsLog.hiddenString(user.userEntity) + " epEntity : " + ImsLog.hiddenString(user.epEntity) + " displayName : " + ImsLog.hiddenString(user.displayName) + " status : " + user.status + " statuscode : " + user.statusCode + " ccType : " + user.ccType + " anonymize : " + user.anonymize);
        }
    }

    public void addUser(long j, String str, String str2, String str3, String str4, int i, int i2, boolean z) {
        User user = new User();
        user.callID = j;
        user.target = str;
        user.userEntity = str2;
        user.epEntity = str3;
        user.displayName = str4;
        user.status = i;
        user.statusCode = -1;
        user.ccType = i2;
        user.anonymize = z;
        this.Users.add(user);
        logLn("addUser");
    }

    public void readFromParcel(Parcel parcel) {
        int i = parcel.readInt();
        ImsLog.i("users[" + i + "]");
        for (int i2 = 0; i2 < i; i2++) {
            long j = parcel.readLong();
            String string = parcel.readString();
            String string2 = parcel.readString();
            String string3 = parcel.readString();
            String string4 = parcel.readString();
            int i3 = parcel.readInt();
            int i4 = parcel.readInt();
            int i5 = parcel.readInt();
            boolean z = true;
            if (parcel.readInt() != 1) {
                z = false;
            }
            User user = new User();
            user.callID = j;
            user.target = string;
            user.userEntity = string2;
            user.epEntity = string3;
            user.displayName = string4;
            user.status = i3;
            user.statusCode = i4;
            user.ccType = i5;
            user.anonymize = z;
            this.Users.add(user);
        }
        logLn("read");
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.Users.size());
        for (int i2 = 0; i2 < this.Users.size(); i2++) {
            User user = (User) this.Users.get(i2);
            parcel.writeLong(user.callID);
            parcel.writeString(user.target);
            parcel.writeString(user.userEntity);
            parcel.writeString(user.epEntity);
            parcel.writeString(user.displayName);
            parcel.writeInt(user.status);
            parcel.writeInt(user.statusCode);
            parcel.writeInt(user.ccType);
            if (user.anonymize) {
                parcel.writeInt(1);
            } else {
                parcel.writeInt(0);
            }
        }
        logLn("write");
    }
}
