package com.android.imsstack.jni;

import android.os.Parcel;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public interface JniSystemListener {
    byte[] onMessage(Parcel parcel, FileDescriptor fileDescriptor);
}
