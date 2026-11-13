package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import java.util.List;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public abstract class VideoSessionCallback extends ImsMediaManager.SessionCallback {
    private final CallbackBinder mCallbackBinder = new CallbackBinder(this);

    public abstract void notifyBitrate(int i);

    public abstract void notifyMediaInactivity(int i);

    public abstract void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats);

    public abstract void notifyVideoDataUsage(long j);

    public abstract void onFirstMediaPacketReceived(VideoConfig videoConfig);

    public abstract void onHeaderExtensionReceived(List list);

    public abstract void onModifySessionResponse(VideoConfig videoConfig, int i);

    public abstract void onPeerDimensionChanged(int i, int i2);

    @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
    public IBinder getBinder() {
        return this.mCallbackBinder;
    }

    @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
    public void setExecutor(Executor executor) {
        this.mCallbackBinder.setExecutor(executor);
    }

    class CallbackBinder extends IImsVideoSessionCallback.Stub {
        private Executor mExecutor;
        private final VideoSessionCallback mLocalCallback;

        CallbackBinder(VideoSessionCallback videoSessionCallback) {
            this.mLocalCallback = videoSessionCallback;
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onOpenSessionSuccess(final IImsVideoSession iImsVideoSession) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda9
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onOpenSessionSuccess$0(iImsVideoSession);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onOpenSessionSuccess$0(IImsVideoSession iImsVideoSession) {
            this.mLocalCallback.onOpenSessionSuccess(new ImsVideoSession(iImsVideoSession));
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onOpenSessionFailure(final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onOpenSessionFailure$1(i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onOpenSessionFailure$1(int i) {
            this.mLocalCallback.onOpenSessionFailure(i);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onSessionClosed() {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onSessionClosed$2();
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onSessionClosed$2() {
            this.mLocalCallback.onSessionClosed();
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onModifySessionResponse(final VideoConfig videoConfig, final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onModifySessionResponse$3(videoConfig, i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onModifySessionResponse$3(VideoConfig videoConfig, int i) {
            this.mLocalCallback.onModifySessionResponse(videoConfig, i);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onFirstMediaPacketReceived(final VideoConfig videoConfig) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onFirstMediaPacketReceived$4(videoConfig);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onFirstMediaPacketReceived$4(VideoConfig videoConfig) {
            this.mLocalCallback.onFirstMediaPacketReceived(videoConfig);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onPeerDimensionChanged(final int i, final int i2) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onPeerDimensionChanged$5(i, i2);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onPeerDimensionChanged$5(int i, int i2) {
            this.mLocalCallback.onPeerDimensionChanged(i, i2);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void onHeaderExtensionReceived(final List list) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onHeaderExtensionReceived$6(list);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onHeaderExtensionReceived$6(List list) {
            this.mLocalCallback.onHeaderExtensionReceived(list);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void notifyMediaInactivity(final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyMediaInactivity$7(i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyMediaInactivity$7(int i) {
            this.mLocalCallback.notifyMediaInactivity(i);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void notifyBitrate(final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda7
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyBitrate$8(i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyBitrate$8(int i) {
            this.mLocalCallback.notifyBitrate(i);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void notifyVideoDataUsage(final long j) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda8
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyVideoDataUsage$9(j);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyVideoDataUsage$9(long j) {
            this.mLocalCallback.notifyVideoDataUsage(j);
        }

        @Override // android.telephony.imsmedia.IImsVideoSessionCallback
        public void notifyRtpReceptionStats(final RtpReceptionStats rtpReceptionStats) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.VideoSessionCallback$CallbackBinder$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyRtpReceptionStats$10(rtpReceptionStats);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyRtpReceptionStats$10(RtpReceptionStats rtpReceptionStats) {
            this.mLocalCallback.notifyRtpReceptionStats(rtpReceptionStats);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setExecutor(Executor executor) {
            this.mExecutor = executor;
        }
    }
}
