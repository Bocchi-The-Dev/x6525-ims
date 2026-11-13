package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.telephony.CallQuality;
import java.util.List;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public abstract class AudioSessionCallback extends ImsMediaManager.SessionCallback {
    private final CallbackBinder mCallbackBinder = new CallbackBinder(this);

    public abstract void notifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus);

    public abstract void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats);

    public abstract void onAddConfigResponse(AudioConfig audioConfig, int i);

    public abstract void onCallQualityChanged(CallQuality callQuality);

    public abstract void onConfirmConfigResponse(AudioConfig audioConfig, int i);

    public abstract void onDtmfReceived(char c, int i);

    public abstract void onFirstMediaPacketReceived(AudioConfig audioConfig);

    public abstract void onHeaderExtensionReceived(List list);

    public abstract void onModifySessionResponse(AudioConfig audioConfig, int i);

    public abstract void triggerAnbrQuery(AudioConfig audioConfig);

    @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
    public IBinder getBinder() {
        return this.mCallbackBinder;
    }

    @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
    public void setExecutor(Executor executor) {
        this.mCallbackBinder.setExecutor(executor);
    }

    class CallbackBinder extends IImsAudioSessionCallback.Stub {
        private Executor mExecutor;
        private final AudioSessionCallback mLocalCallback;

        CallbackBinder(AudioSessionCallback audioSessionCallback) {
            this.mLocalCallback = audioSessionCallback;
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onOpenSessionSuccess(final IImsAudioSession iImsAudioSession) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda7
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onOpenSessionSuccess$0(iImsAudioSession);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onOpenSessionSuccess$0(IImsAudioSession iImsAudioSession) {
            this.mLocalCallback.onOpenSessionSuccess(new ImsAudioSession(iImsAudioSession));
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onOpenSessionFailure(final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda12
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

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onSessionClosed() {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda2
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

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onModifySessionResponse(final AudioConfig audioConfig, final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onModifySessionResponse$3(audioConfig, i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onModifySessionResponse$3(AudioConfig audioConfig, int i) {
            this.mLocalCallback.onModifySessionResponse(audioConfig, i);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onAddConfigResponse(final AudioConfig audioConfig, final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAddConfigResponse$4(audioConfig, i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onAddConfigResponse$4(AudioConfig audioConfig, int i) {
            this.mLocalCallback.onAddConfigResponse(audioConfig, i);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onConfirmConfigResponse(final AudioConfig audioConfig, final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda9
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onConfirmConfigResponse$5(audioConfig, i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onConfirmConfigResponse$5(AudioConfig audioConfig, int i) {
            this.mLocalCallback.onConfirmConfigResponse(audioConfig, i);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onFirstMediaPacketReceived(final AudioConfig audioConfig) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onFirstMediaPacketReceived$6(audioConfig);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onFirstMediaPacketReceived$6(AudioConfig audioConfig) {
            this.mLocalCallback.onFirstMediaPacketReceived(audioConfig);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onHeaderExtensionReceived(final List list) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onHeaderExtensionReceived$7(list);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onHeaderExtensionReceived$7(List list) {
            this.mLocalCallback.onHeaderExtensionReceived(list);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void notifyMediaQualityStatus(final MediaQualityStatus mediaQualityStatus) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda11
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyMediaQualityStatus$8(mediaQualityStatus);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyMediaQualityStatus$8(MediaQualityStatus mediaQualityStatus) {
            this.mLocalCallback.notifyMediaQualityStatus(mediaQualityStatus);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onCallQualityChanged(final CallQuality callQuality) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onCallQualityChanged$9(callQuality);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onCallQualityChanged$9(CallQuality callQuality) {
            this.mLocalCallback.onCallQualityChanged(callQuality);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void triggerAnbrQuery(final AudioConfig audioConfig) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$triggerAnbrQuery$10(audioConfig);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$triggerAnbrQuery$10(AudioConfig audioConfig) {
            this.mLocalCallback.triggerAnbrQuery(audioConfig);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void onDtmfReceived(final char c, final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDtmfReceived$11(c, i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onDtmfReceived$11(char c, int i) {
            this.mLocalCallback.onDtmfReceived(c, i);
        }

        @Override // android.telephony.imsmedia.IImsAudioSessionCallback
        public void notifyRtpReceptionStats(final RtpReceptionStats rtpReceptionStats) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.AudioSessionCallback$CallbackBinder$$ExternalSyntheticLambda8
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyRtpReceptionStats$12(rtpReceptionStats);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyRtpReceptionStats$12(RtpReceptionStats rtpReceptionStats) {
            this.mLocalCallback.notifyRtpReceptionStats(rtpReceptionStats);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setExecutor(Executor executor) {
            this.mExecutor = executor;
        }
    }
}
