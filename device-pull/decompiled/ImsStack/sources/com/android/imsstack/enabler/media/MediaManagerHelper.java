package com.android.imsstack.enabler.media;

import android.content.Context;
import android.os.HandlerThread;
import android.os.Looper;
import android.telephony.imsmedia.ImsMediaManager;
import android.telephony.imsmedia.ImsMediaSession;
import android.telephony.imsmedia.RtpConfig;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.util.ImsLog;
import java.net.DatagramSocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
public class MediaManagerHelper {
    private static Executor sExecutor;
    private static ImsMediaManager sImsMediaManager;
    private static HandlerThread sMediaHandlerThread;
    private final Context mContext;
    private static AtomicBoolean sIsImsMediaConnected = new AtomicBoolean(false);
    private static final Object sLock = new Object();
    private static final Set sMediaObservers = Collections.newSetFromMap(new WeakHashMap());

    public MediaManagerHelper(IMediaConnectionObserver iMediaConnectionObserver) {
        if (iMediaConnectionObserver != null) {
            synchronized (sLock) {
                sMediaObservers.add(iMediaConnectionObserver);
            }
        }
        this.mContext = AppContext.getInstance();
        createImsMediaManagerInstance();
    }

    public MediaManagerHelper(Context context, IMediaConnectionObserver iMediaConnectionObserver, ImsMediaManager imsMediaManager, Executor executor) {
        this.mContext = context;
        if (iMediaConnectionObserver != null) {
            synchronized (sLock) {
                sMediaObservers.add(iMediaConnectionObserver);
            }
        }
        if (sImsMediaManager == null) {
            sImsMediaManager = imsMediaManager;
            sExecutor = executor;
            HandlerThread handlerThread = new HandlerThread(MediaManagerHelper.class.getSimpleName());
            sMediaHandlerThread = handlerThread;
            if (handlerThread.getState() == Thread.State.NEW) {
                sMediaHandlerThread.start();
            }
        }
    }

    private void createImsMediaManagerInstance() {
        HandlerThread handlerThread = sMediaHandlerThread;
        if (handlerThread == null || !handlerThread.isAlive()) {
            ImsLog.d("New media handler thread created");
            HandlerThread handlerThread2 = new HandlerThread(MediaManagerHelper.class.getSimpleName());
            sMediaHandlerThread = handlerThread2;
            handlerThread2.start();
        }
        if (sImsMediaManager == null) {
            ImsLog.d("ImsMediaManager instance created");
            sExecutor = Executors.newSingleThreadExecutor();
            setImsMediaConnected(false);
            sImsMediaManager = new ImsMediaManager(this.mContext, sExecutor, new ImsMediaManagerCallback());
        }
    }

    private ImsMediaManager getImsMediaManagerInstance() {
        createImsMediaManagerInstance();
        return sImsMediaManager;
    }

    private Executor getExecutor() {
        return sExecutor;
    }

    public static boolean isImsMediaConnected() {
        return sIsImsMediaConnected.get();
    }

    static void setImsMediaConnected(boolean z) {
        sIsImsMediaConnected.set(z);
        ImsLog.i("ImsMediaManager is connected[" + isImsMediaConnected() + "]");
        if (z) {
            Object obj = sLock;
            synchronized (obj) {
                obj.notifyAll();
            }
        }
    }

    public boolean waitForConnection(long j) {
        if (isImsMediaConnected()) {
            return true;
        }
        synchronized (sLock) {
            try {
                long jCurrentTimeMillis = System.currentTimeMillis();
                long jCurrentTimeMillis2 = j;
                while (!isImsMediaConnected() && jCurrentTimeMillis2 > 0) {
                    try {
                        sLock.wait(jCurrentTimeMillis2);
                        jCurrentTimeMillis2 = j - (System.currentTimeMillis() - jCurrentTimeMillis);
                    } catch (InterruptedException e) {
                        ImsLog.e("Interrupted while waiting for connection: " + e.getMessage());
                        Thread.currentThread().interrupt();
                        return isImsMediaConnected();
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return isImsMediaConnected();
    }

    void close() {
        if (sImsMediaManager != null) {
            ImsLog.i("ImsMediaManager - close");
            sImsMediaManager.release();
            sImsMediaManager = null;
            sExecutor = null;
            synchronized (sLock) {
                sMediaObservers.clear();
            }
            setImsMediaConnected(false);
        }
        if (sMediaHandlerThread != null) {
            ImsLog.i("ImsMediaManager - Quit media handler thread safely");
            sMediaHandlerThread.quitSafely();
            sMediaHandlerThread = null;
        }
    }

    public void openSession(DatagramSocket datagramSocket, DatagramSocket datagramSocket2, int i, RtpConfig rtpConfig, ImsMediaManager.SessionCallback sessionCallback) {
        getImsMediaManagerInstance().openSession(datagramSocket, datagramSocket2, i, rtpConfig, getExecutor(), sessionCallback);
    }

    public void closeSession(ImsMediaSession imsMediaSession) {
        getImsMediaManagerInstance().closeSession(imsMediaSession);
    }

    public void removeObserver(IMediaConnectionObserver iMediaConnectionObserver) {
        if (iMediaConnectionObserver == null) {
            return;
        }
        synchronized (sLock) {
            try {
                Set set = sMediaObservers;
                set.remove(iMediaConnectionObserver);
                if (!set.isEmpty()) {
                    ImsLog.i("removeObserver - current observers: " + set.size());
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    Looper getMediaLooper() {
        return sMediaHandlerThread.getLooper();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConnected() {
        ArrayList arrayList;
        if (isImsMediaConnected()) {
            return;
        }
        setImsMediaConnected(true);
        synchronized (sLock) {
            arrayList = new ArrayList(sMediaObservers);
        }
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            IMediaConnectionObserver iMediaConnectionObserver = (IMediaConnectionObserver) obj;
            if (iMediaConnectionObserver != null) {
                iMediaConnectionObserver.onMediaConnected();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDisconnected() {
        ArrayList arrayList;
        if (isImsMediaConnected()) {
            synchronized (sLock) {
                arrayList = new ArrayList(sMediaObservers);
            }
            int size = arrayList.size();
            int i = 0;
            while (i < size) {
                Object obj = arrayList.get(i);
                i++;
                IMediaConnectionObserver iMediaConnectionObserver = (IMediaConnectionObserver) obj;
                if (iMediaConnectionObserver != null) {
                    iMediaConnectionObserver.onMediaDisconnected();
                }
            }
            close();
        }
    }

    class ImsMediaManagerCallback implements ImsMediaManager.OnConnectedCallback {
        private ImsMediaManagerCallback() {
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.OnConnectedCallback
        public void onConnected() {
            ImsLog.i("ImsMediaManager - connected");
            MediaManagerHelper.this.handleConnected();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.OnConnectedCallback
        public void onDisconnected() {
            ImsLog.i("ImsMediaManager - disconnected");
            MediaManagerHelper.this.handleDisconnected();
        }
    }
}
