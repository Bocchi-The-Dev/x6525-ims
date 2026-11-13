package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public abstract class TextSessionCallback extends ImsMediaManager.SessionCallback {
    private final CallbackBinder mCallbackBinder = new CallbackBinder(this);

    public abstract void notifyMediaInactivity(int i);

    public abstract void onModifySessionResponse(TextConfig textConfig, int i);

    public abstract void onRttReceived(String str);

    @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
    public IBinder getBinder() {
        return this.mCallbackBinder;
    }

    @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
    public void setExecutor(Executor executor) {
        this.mCallbackBinder.setExecutor(executor);
    }

    class CallbackBinder extends IImsTextSessionCallback.Stub {
        private Executor mExecutor;
        private final TextSessionCallback mLocalCallback;

        CallbackBinder(TextSessionCallback textSessionCallback) {
            this.mLocalCallback = textSessionCallback;
        }

        @Override // android.telephony.imsmedia.IImsTextSessionCallback
        public void onOpenSessionSuccess(final IImsTextSession iImsTextSession) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.TextSessionCallback$CallbackBinder$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onOpenSessionSuccess$0(iImsTextSession);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onOpenSessionSuccess$0(IImsTextSession iImsTextSession) {
            this.mLocalCallback.onOpenSessionSuccess(new ImsTextSession(iImsTextSession));
        }

        @Override // android.telephony.imsmedia.IImsTextSessionCallback
        public void onOpenSessionFailure(final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.TextSessionCallback$CallbackBinder$$ExternalSyntheticLambda1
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

        @Override // android.telephony.imsmedia.IImsTextSessionCallback
        public void onSessionClosed() {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.TextSessionCallback$CallbackBinder$$ExternalSyntheticLambda4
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

        @Override // android.telephony.imsmedia.IImsTextSessionCallback
        public void onModifySessionResponse(final TextConfig textConfig, final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.TextSessionCallback$CallbackBinder$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onModifySessionResponse$3(textConfig, i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onModifySessionResponse$3(TextConfig textConfig, int i) {
            this.mLocalCallback.onModifySessionResponse(textConfig, i);
        }

        @Override // android.telephony.imsmedia.IImsTextSessionCallback
        public void notifyMediaInactivity(final int i) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.TextSessionCallback$CallbackBinder$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyMediaInactivity$4(i);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyMediaInactivity$4(int i) {
            this.mLocalCallback.notifyMediaInactivity(i);
        }

        @Override // android.telephony.imsmedia.IImsTextSessionCallback
        public void onRttReceived(final String str) {
            if (this.mLocalCallback == null) {
                return;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.TextSessionCallback$CallbackBinder$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onRttReceived$5(str);
                    }
                });
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onRttReceived$5(String str) {
            this.mLocalCallback.onRttReceived(str);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setExecutor(Executor executor) {
            this.mExecutor = executor;
        }
    }
}
