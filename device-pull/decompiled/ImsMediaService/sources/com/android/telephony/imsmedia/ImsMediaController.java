package com.android.telephony.imsmedia;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.telephony.imsmedia.IImsAudioSession;
import android.telephony.imsmedia.IImsAudioSessionCallback;
import android.telephony.imsmedia.IImsMedia;
import android.telephony.imsmedia.IImsMediaCallback;
import android.telephony.imsmedia.IImsTextSession;
import android.telephony.imsmedia.IImsTextSessionCallback;
import android.telephony.imsmedia.IImsVideoSession;
import android.telephony.imsmedia.IImsVideoSessionCallback;
import android.telephony.imsmedia.RtpConfig;
import android.telephony.imsmedia.VideoConfig;
import android.util.SparseArray;
import com.android.internal.util.DumpUtils;
import com.android.telephony.imsmedia.util.Log;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public class ImsMediaController extends Service {
    private AtomicInteger mSessionId = new AtomicInteger();
    private OpenSessionCallback mCallback = new OpenSessionCallback();
    private final SparseArray mSessions = new SparseArray();
    private IImsMedia.Stub mImsMediaBinder = new ImsMediaBinder();

    class ImsMediaBinder extends IImsMedia.Stub {
        private ImsMediaBinder() {
        }

        @Override // android.telephony.imsmedia.IImsMedia
        public void openSession(ParcelFileDescriptor parcelFileDescriptor, ParcelFileDescriptor parcelFileDescriptor2, int i, RtpConfig rtpConfig, IBinder iBinder) {
            IMediaSession audioSession;
            int andIncrement = ImsMediaController.this.mSessionId.getAndIncrement();
            Log.d("ImsMediaController", "openSession: sessionId = " + andIncrement + ", type=" + i + "," + Log.hidePii(String.valueOf(rtpConfig)));
            synchronized (ImsMediaController.this.mSessions) {
                try {
                    if (i == 0) {
                        audioSession = new AudioSession(andIncrement, IImsAudioSessionCallback.Stub.asInterface(iBinder));
                    } else if (i == 1) {
                        JNIImsMediaService.setAssetManager(ImsMediaController.this.getAssets());
                        audioSession = new VideoSession(andIncrement, IImsVideoSessionCallback.Stub.asInterface(iBinder));
                    } else {
                        audioSession = i != 2 ? null : new TextSession(andIncrement, IImsTextSessionCallback.Stub.asInterface(iBinder));
                    }
                    if (audioSession != null) {
                        ImsMediaController.this.mSessions.append(andIncrement, audioSession);
                        audioSession.openSession(new Utils.OpenSessionParams(parcelFileDescriptor, parcelFileDescriptor2, rtpConfig, ImsMediaController.this.mCallback));
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        @Override // android.telephony.imsmedia.IImsMedia
        public void closeSession(IBinder iBinder) {
            Log.d("ImsMediaController", "closeSession: " + iBinder);
            synchronized (ImsMediaController.this.mSessions) {
                try {
                    if (iBinder instanceof AudioSession) {
                        ((AudioSession) IImsAudioSession.Stub.asInterface(iBinder)).closeSession();
                    } else if (iBinder instanceof VideoSession) {
                        ((VideoSession) IImsVideoSession.Stub.asInterface(iBinder)).closeSession();
                    } else if (iBinder instanceof TextSession) {
                        ((TextSession) IImsTextSession.Stub.asInterface(iBinder)).closeSession();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        @Override // android.telephony.imsmedia.IImsMedia
        public void generateVideoSprop(VideoConfig[] videoConfigArr, IBinder iBinder) {
            if (videoConfigArr == null || iBinder == null) {
                Log.w("ImsMediaController", "[SPROP] Invalid params");
                return;
            }
            try {
                String[] strArr = new String[videoConfigArr.length];
                int i = 0;
                for (VideoConfig videoConfig : videoConfigArr) {
                    Parcel parcelObtain = Parcel.obtain();
                    videoConfig.writeToParcel(parcelObtain, 0);
                    parcelObtain.setDataPosition(0);
                    strArr[i] = ((int) videoConfig.getTxPayloadTypeNumber()) + ":" + JNIImsMediaService.generateSprop(parcelObtain.marshall());
                    parcelObtain.recycle();
                    i++;
                }
                IImsMediaCallback.Stub.asInterface(iBinder).onVideoSpropResponse(strArr);
            } catch (Exception e) {
                Log.e("ImsMediaController", "[SPROP] Error: " + e.toString());
            }
        }

        @Override // android.telephony.imsmedia.IImsMedia
        public void setTestMode(int i) {
            Log.d("ImsMediaController", "setTestMode: " + i);
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        Log.d("ImsMediaController", Thread.currentThread().getName() + " onBind");
        return this.mImsMediaBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        Log.d("ImsMediaController", Thread.currentThread().getName() + " onUnbind");
        try {
            synchronized (this.mSessions) {
                while (this.mSessions.size() > 0) {
                    try {
                        this.mImsMediaBinder.closeSession((IBinder) this.mSessions.valueAt(0));
                        this.mSessions.removeAt(0);
                    } catch (Throwable th) {
                        throw th;
                    }
                }
                JNIImsMediaService.clearListener();
                this.mSessions.clear();
            }
            return true;
        } catch (Exception e) {
            Log.e("ImsMediaController", "onUnbind: e = " + e);
            return true;
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        Log.d("ImsMediaController", "onCreate");
    }

    @Override // android.app.Service
    public void onDestroy() {
        Log.d("ImsMediaController", "onDestroy");
        WakeLockManager.getInstance().cleanup();
    }

    @Override // android.app.Service
    protected void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        if (DumpUtils.checkDumpAndUsageStatsPermission(this, "ImsMediaController", printWriter)) {
            printWriter.println("===== ImsMedia Service dump =====");
            printWriter.println("\n--- ImsMediaController ---\n");
            synchronized (this.mSessions) {
                try {
                    printWriter.println("Session List: \n\tCount: " + this.mSessions.size());
                    for (int i = 0; i < this.mSessions.size(); i++) {
                        int iKeyAt = this.mSessions.keyAt(i);
                        printWriter.println("\tSession Id: " + iKeyAt + "\tObj:" + this.mSessions.get(iKeyAt));
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            printWriter.println("\n--- END: ImsMediaController ---\n");
            WakeLockManager.getInstance().dump(printWriter);
            printWriter.println("===== END : ImsMedia Service dump =====");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IMediaSession getSession(int i) {
        IMediaSession iMediaSession;
        synchronized (this.mSessions) {
            iMediaSession = (IMediaSession) this.mSessions.get(i);
        }
        return iMediaSession;
    }

    public class OpenSessionCallback {
        public OpenSessionCallback() {
        }

        public void onOpenSessionSuccess(int i, Object obj) {
            Log.d("ImsMediaController", "onOpenSessionSuccess: sessionId = " + i);
            ImsMediaController.this.getSession(i).onOpenSessionSuccess(obj);
        }

        public void onOpenSessionFailure(int i, int i2) {
            synchronized (ImsMediaController.this.mSessions) {
                Log.e("ImsMediaController", "onOpenSessionFailure: sessionId = " + i + " error = " + i2);
                ImsMediaController.this.getSession(i).onOpenSessionFailure(i2);
                ImsMediaController.this.mSessions.remove(i);
            }
        }

        public void onSessionClosed(int i) {
            synchronized (ImsMediaController.this.mSessions) {
                try {
                    Log.d("ImsMediaController", "onSessionClosed: sessionId = " + i);
                    ImsMediaController.this.getSession(i).onSessionClosed();
                    ImsMediaController.this.mSessions.remove(i);
                    if (ImsMediaController.this.mSessions.size() <= 0) {
                        WakeLockManager.getInstance().cleanup();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }
}
