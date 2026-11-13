package com.android.imsstack.enabler.mtc;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.util.ImsArgs;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class MtcConference {
    private final ConferenceTracker mCT;
    private final MessageHandler mHandler;
    private final Call mParent;
    private Listener mListener = null;
    private boolean mDisposed = false;
    private MtcJniProxy mMtcJniProxy = MtcJniProxy.getInstance();

    public abstract class Listener {
        public void onCallConferenceExtendFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
        }

        public void onCallConferenceExtendReceived(MtcConference mtcConference, long j, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallConferenceExtended(MtcConference mtcConference, long j, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallConferenceStateUpdated(MtcConference mtcConference, UsersInfo usersInfo) {
        }

        public void onCallDeleteParticipantsRequestCompleted(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
        }

        public void onCallInviteParticipantsRequestDelivered(MtcConference mtcConference) {
        }

        public void onCallInviteParticipantsRequestFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
        }

        public void onCallMergeFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
        }

        public void onCallMergeStarted(MtcConference mtcConference, MtcConference mtcConference2, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallMerged(MtcConference mtcConference, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo, UsersInfo usersInfo) {
        }

        public void onCallProxyExtendToConference(MtcConference mtcConference, MtcConference mtcConference2, String[] strArr) {
        }

        public void onCallProxyMerge(MtcConference mtcConference, MtcConference mtcConference2, MtcConference mtcConference3) {
        }

        public void onCallRemoveParticipantsRequestDelivered(MtcConference mtcConference) {
        }

        public void onCallRemoveParticipantsRequestFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
        }
    }

    public static boolean isMessageForConference(int i) {
        return i == 1331 || i == 1332 || i == 1333 || i == 1334 || i == 1335 || i == 1336 || i == 1337 || i == 1338 || i == 1339;
    }

    public MtcConference(Looper looper, Call call, ConferenceTracker conferenceTracker) {
        this.mHandler = new MessageHandler(looper);
        this.mCT = conferenceTracker;
        this.mParent = call;
    }

    public void setMtcJniProxy(MtcJniProxy mtcJniProxy) {
        this.mMtcJniProxy = mtcJniProxy;
    }

    public void dispose() {
        if (isConferenceValid()) {
            log("dispose");
            this.mListener = null;
            this.mDisposed = true;
        }
    }

    public Call getParent() {
        return this.mParent;
    }

    public boolean isSameCall(MtcConference mtcConference) {
        Call call = this.mParent;
        if (call != null) {
            return call.equals(mtcConference != null ? mtcConference.getParent() : null);
        }
        return false;
    }

    public void extendToConference(UsersInfo usersInfo) {
        if (!isConferenceValid()) {
            Listener listener = this.mListener;
            if (listener != null) {
                listener.onCallConferenceExtendFailed(this, new CallReasonInfo(103, 0, ""));
                return;
            }
            return;
        }
        log("extendToConference :: " + MtcCallUtils.toString(usersInfo));
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1231);
        usersInfo.writeToParcel(parcelObtain, 1);
        sendRequest(parcelObtain);
        this.mCT.updateConferenceState(this, 2, ImsArgs.obtain(usersInfo, null, null));
    }

    public void merge(UsersInfo usersInfo) {
        if (isConferenceValid()) {
            log("merge :: ");
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1232);
            usersInfo.writeToParcel(parcelObtain, 1);
            sendRequest(parcelObtain);
            this.mCT.updateConferenceState(this, 1, ImsArgs.obtain(usersInfo, null, null));
        }
    }

    public void inviteParticipants(UsersInfo usersInfo) {
        if (isConferenceValid()) {
            log("inviteParticipants :: " + MtcCallUtils.toString(usersInfo));
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1233);
            usersInfo.writeToParcel(parcelObtain, 1);
            sendRequest(parcelObtain);
            this.mCT.updateConferenceState(this, 3, ImsArgs.obtain(usersInfo, null, null));
        }
    }

    public void removeParticipants(UsersInfo usersInfo) {
        if (isConferenceValid()) {
            log("removeParticipants :: " + MtcCallUtils.toString(usersInfo));
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1234);
            usersInfo.writeToParcel(parcelObtain, 1);
            sendRequest(parcelObtain);
            this.mCT.updateConferenceState(this, 4, ImsArgs.obtain(usersInfo, null, null));
        }
    }

    public void setListener(Listener listener) {
        this.mListener = listener;
    }

    public void handleMessage(int i, Parcel parcel) {
        Listener listener = this.mListener;
        if (listener == null) {
            return;
        }
        switch (i) {
            case 1331:
                CallInfo callInfo = new CallInfo(parcel);
                MediaInfo mediaInfo = new MediaInfo(parcel);
                SuppInfo suppInfo = new SuppInfo(parcel);
                logi("EXPANDED :: Call Id=" + Long.toHexString(0L));
                ImsArgs imsArgsObtain = ImsArgs.obtain(callInfo, mediaInfo, suppInfo);
                imsArgsObtain.mLongArg = 0L;
                this.mCT.updateConferenceState(this, 5, imsArgsObtain);
                listener.onCallConferenceExtended(this, 0L, callInfo, mediaInfo, suppInfo);
                break;
            case 1332:
                CallReasonInfo callReasonInfo = new CallReasonInfo(parcel);
                this.mCT.updateConferenceState(this, 10, ImsArgs.obtain(callReasonInfo, null, null));
                listener.onCallConferenceExtendFailed(this, callReasonInfo);
                break;
            case 1333:
                CallInfo callInfo2 = new CallInfo(parcel);
                MediaInfo mediaInfo2 = new MediaInfo(parcel);
                SuppInfo suppInfo2 = new SuppInfo(parcel);
                long j = parcel.readLong();
                logi("EXPANDED_BY :: confCallId=" + Long.toHexString(j));
                ImsArgs imsArgsObtain2 = ImsArgs.obtain(callInfo2, mediaInfo2, suppInfo2);
                imsArgsObtain2.mLongArg = j;
                this.mCT.updateConferenceState(this, 6, imsArgsObtain2);
                listener.onCallConferenceExtendReceived(this, j, callInfo2, mediaInfo2, suppInfo2);
                break;
            case 1334:
                CallInfo callInfo3 = new CallInfo(parcel);
                MediaInfo mediaInfo3 = new MediaInfo(parcel);
                SuppInfo suppInfo3 = new SuppInfo(parcel);
                UsersInfo usersInfo = new UsersInfo(parcel);
                this.mCT.updateConferenceState(this, 7, ImsArgs.obtain(callInfo3, mediaInfo3, suppInfo3));
                listener.onCallMerged(this, callInfo3, mediaInfo3, suppInfo3, usersInfo);
                break;
            case 1335:
                CallReasonInfo callReasonInfo2 = new CallReasonInfo(parcel);
                this.mCT.updateConferenceState(this, 11, ImsArgs.obtain(callReasonInfo2, null, null));
                listener.onCallMergeFailed(this, callReasonInfo2);
                break;
            case 1336:
                int i2 = parcel.readInt();
                logi("JOINED :: result=" + i2);
                if (i2 != 0) {
                    this.mCT.updateConferenceState(this, 8, null);
                    listener.onCallInviteParticipantsRequestDelivered(this);
                } else {
                    CallReasonInfo callReasonInfo3 = new CallReasonInfo(parcel);
                    this.mCT.updateConferenceState(this, 12, ImsArgs.obtain(callReasonInfo3, null, null));
                    listener.onCallInviteParticipantsRequestFailed(this, callReasonInfo3);
                }
                break;
            case 1337:
                int i3 = parcel.readInt();
                logi("DROPPED :: result=" + i3);
                if (i3 != 0) {
                    this.mCT.updateConferenceState(this, 9, null);
                    listener.onCallRemoveParticipantsRequestDelivered(this);
                } else {
                    CallReasonInfo callReasonInfo4 = new CallReasonInfo(parcel);
                    this.mCT.updateConferenceState(this, 13, ImsArgs.obtain(callReasonInfo4, null, null));
                    listener.onCallRemoveParticipantsRequestFailed(this, callReasonInfo4);
                }
                break;
            case 1338:
                int i4 = parcel.readInt();
                CallReasonInfo callReasonInfo5 = new CallReasonInfo(parcel);
                StringBuilder sb = new StringBuilder("DELETED :: result=");
                sb.append(i4);
                sb.append(" ");
                sb.append(i4 == 0 ? MtcCallUtils.toString(callReasonInfo5) : "");
                logi(sb.toString());
                this.mCT.updateConferenceState(this, 52, i4 == 0 ? ImsArgs.obtain(callReasonInfo5, null, null) : null);
                listener.onCallDeleteParticipantsRequestCompleted(this, i4 == 0 ? callReasonInfo5 : null);
                break;
            case 1339:
                UsersInfo usersInfo2 = new UsersInfo(parcel);
                logi("NOTIFY_USERS_INFO :: " + MtcCallUtils.toString(usersInfo2));
                listener.onCallConferenceStateUpdated(this, usersInfo2);
                break;
        }
    }

    private boolean isConferenceValid() {
        return !this.mDisposed;
    }

    private void sendRequest(Parcel parcel) {
        Message.obtain(this.mHandler, 101, parcel).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class MessageHandler extends Handler {
        public MessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 101) {
                return;
            }
            MtcConference.log("MtcConference :: sendRequest");
            MtcConference.this.mMtcJniProxy.sendDataToNative(MtcConference.this.mParent.getNativeCallId(), (Parcel) message.obj);
        }
    }
}
