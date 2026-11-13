package android.telephony.imsmedia;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.util.Log;
import java.net.DatagramSocket;
import java.util.Objects;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsMediaManager {
    protected static final String MEDIA_SERVICE_CLASS = "com.android.telephony.imsmedia.ImsMediaController";
    protected static final String MEDIA_SERVICE_PACKAGE = "com.android.telephony.imsmedia";
    private ImsMediaManagerCallback mCallback;
    private final ServiceConnection mConnection;
    private final Context mContext;
    private final Executor mExecutor;
    private volatile IImsMedia mImsMedia;
    private final OnConnectedCallback mOnConnectedCallback;

    public interface ImsMediaManagerCallback {
        void onVideoSpropResponse(String[] strArr);
    }

    public interface OnConnectedCallback {
        void onConnected();

        void onDisconnected();
    }

    public abstract class SessionCallback {
        public abstract IBinder getBinder();

        public abstract void onOpenSessionFailure(int i);

        public abstract void onOpenSessionSuccess(ImsMediaSession imsMediaSession);

        public abstract void onSessionClosed();

        public abstract void setExecutor(Executor executor);
    }

    public void openSession(DatagramSocket datagramSocket, DatagramSocket datagramSocket2, int i, RtpConfig rtpConfig, Executor executor, SessionCallback sessionCallback) {
        if (isConnected()) {
            try {
                sessionCallback.setExecutor(executor);
                this.mImsMedia.openSession(ParcelFileDescriptor.fromDatagramSocket(datagramSocket), ParcelFileDescriptor.fromDatagramSocket(datagramSocket2), i, rtpConfig, sessionCallback.getBinder());
            } catch (RemoteException e) {
                Log.e("ImsMediaManager", "Failed to openSession", e);
            }
        }
    }

    public void closeSession(ImsMediaSession imsMediaSession) {
        if (isConnected()) {
            try {
                this.mImsMedia.closeSession(imsMediaSession.getBinder());
            } catch (RemoteException e) {
                Log.e("ImsMediaManager", "Failed to closeSession", e);
            }
        }
    }

    public void generateVideoSprop(VideoConfig[] videoConfigArr, ImsMediaManagerCallback imsMediaManagerCallback) {
        if (isConnected()) {
            try {
                this.mCallback = imsMediaManagerCallback;
                this.mImsMedia.generateVideoSprop(videoConfigArr, new IImsMediaCallback.Stub() { // from class: android.telephony.imsmedia.ImsMediaManager.1
                    @Override // android.telephony.imsmedia.IImsMediaCallback
                    public void onVideoSpropResponse(String[] strArr) {
                        ImsMediaManager.this.mCallback.onVideoSpropResponse(strArr);
                        ImsMediaManager.this.mCallback = null;
                    }
                });
            } catch (RemoteException e) {
                Log.e("ImsMediaManager", "Failed to closeSession", e);
            }
        }
    }

    public void release() {
        if (isConnected()) {
            try {
                this.mContext.unbindService(this.mConnection);
            } catch (IllegalArgumentException e) {
                Log.e("ImsMediaManager", "IllegalArgumentException", e);
            }
            this.mImsMedia = null;
        }
    }

    public ImsMediaManager(Context context, Executor executor, OnConnectedCallback onConnectedCallback) {
        Objects.requireNonNull(context, "context cannot be null");
        this.mContext = context;
        Objects.requireNonNull(executor, "executor cannot be null");
        this.mExecutor = executor;
        Objects.requireNonNull(onConnectedCallback, "callback cannot be null");
        this.mOnConnectedCallback = onConnectedCallback;
        ServiceConnection serviceConnection = new ServiceConnection() { // from class: android.telephony.imsmedia.ImsMediaManager.2
            @Override // android.content.ServiceConnection
            public synchronized void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                ImsMediaManager.this.mImsMedia = IImsMedia.Stub.asInterface(iBinder);
                Log.d("ImsMediaManager", "onServiceConnected");
                ImsMediaManager.this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.ImsMediaManager.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ImsMediaManager.this.mOnConnectedCallback.onConnected();
                    }
                });
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                Log.d("ImsMediaManager", "onServiceDisconnected");
                ImsMediaManager.this.mImsMedia = null;
                ImsMediaManager.this.mExecutor.execute(new Runnable() { // from class: android.telephony.imsmedia.ImsMediaManager.2.2
                    @Override // java.lang.Runnable
                    public void run() {
                        ImsMediaManager.this.mOnConnectedCallback.onDisconnected();
                    }
                });
            }
        };
        this.mConnection = serviceConnection;
        Intent intent = new Intent(IImsMedia.class.getName());
        intent.setClassName(MEDIA_SERVICE_PACKAGE, MEDIA_SERVICE_CLASS);
        boolean zBindService = context.bindService(intent, serviceConnection, 1);
        Log.d("ImsMediaManager", "binding: " + zBindService);
        if (zBindService) {
            Log.d("ImsMediaManager", "bindService successful");
        }
    }

    private boolean isConnected() {
        return this.mImsMedia != null;
    }
}
