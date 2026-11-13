package com.android.telephony.imsmedia;

import android.content.Context;
import android.os.PowerManager;
import com.android.telephony.imsmedia.util.Log;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class WakeLockManager {
    private static WakeLockManager sWakeLockManager;
    protected PowerManager.WakeLock mWakeLock;
    private HashSet mWakeLockAcquiredSessions = new HashSet();

    private WakeLockManager() {
        Context appContext = ImsMediaApplication.getAppContext();
        if (appContext == null) {
            Log.e("WakeLockManager", "WakeLockManager not initialized. Context is null");
            return;
        }
        PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) appContext.getSystemService(PowerManager.class)).newWakeLock(1, "imsmedia.insession_lock");
        this.mWakeLock = wakeLockNewWakeLock;
        wakeLockNewWakeLock.setReferenceCounted(true);
        Log.d("WakeLockManager", "WakeLockManager - initialized. Wakelock:" + this.mWakeLock.toString());
    }

    public static WakeLockManager getInstance() {
        if (sWakeLockManager == null) {
            sWakeLockManager = new WakeLockManager();
        }
        return sWakeLockManager;
    }

    public static void setInstance(WakeLockManager wakeLockManager) {
        sWakeLockManager = wakeLockManager;
    }

    private void acquireLock() {
        PowerManager.WakeLock wakeLock = this.mWakeLock;
        if (wakeLock != null) {
            wakeLock.acquire();
            Log.d("WakeLockManager", "acquireLock. " + this.mWakeLock.toString());
            return;
        }
        Log.e("WakeLockManager", "acquireLock - WakeLockManager not initialized");
    }

    private void releaseLock() {
        PowerManager.WakeLock wakeLock = this.mWakeLock;
        if (wakeLock != null && wakeLock.isHeld()) {
            this.mWakeLock.release();
            Log.d("WakeLockManager", "releaseLock. " + this.mWakeLock.toString());
            return;
        }
        if (this.mWakeLock == null) {
            Log.e("WakeLockManager", "releaseLock - WakeLockManager not initialized");
        }
    }

    public synchronized void cleanup() {
        try {
            Log.d("WakeLockManager", "cleanup");
            if (this.mWakeLockAcquiredSessions.size() > 0) {
                Iterator it = this.mWakeLockAcquiredSessions.iterator();
                while (it.hasNext()) {
                    Log.e("WakeLockManager", "LEAKED session-id: " + ((Integer) it.next()));
                }
                this.mWakeLockAcquiredSessions.clear();
            }
            PowerManager.WakeLock wakeLock = this.mWakeLock;
            if (wakeLock != null && wakeLock.isHeld()) {
                Log.e("WakeLockManager", "LEAKED wakelock: " + this.mWakeLock);
                while (this.mWakeLock.isHeld()) {
                    this.mWakeLock.release();
                }
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void manageWakeLockOnMediaDirectionUpdate(int i, int i2) {
        try {
            try {
                boolean zContains = this.mWakeLockAcquiredSessions.contains(Integer.valueOf(i));
                Log.dc("WakeLockManager", "manageWakeLockOnMediaDirectionUpdate - SessionId:" + i + ", mediaDirection:" + i2);
                if (zContains && i2 == 0) {
                    releaseLock();
                    this.mWakeLockAcquiredSessions.remove(Integer.valueOf(i));
                    if (this.mWakeLock.isHeld()) {
                        Log.d("WakeLockManager", "Wakelock still held for other sessions. SessionCount:" + this.mWakeLockAcquiredSessions.size() + ", Wakelock:" + this.mWakeLock.toString());
                        if (this.mWakeLockAcquiredSessions.size() <= 0) {
                            cleanup();
                        }
                    }
                } else if (!zContains && i2 != 0) {
                    acquireLock();
                    this.mWakeLockAcquiredSessions.add(Integer.valueOf(i));
                }
            } catch (Exception e) {
                Log.e("WakeLockManager", "Exception in manageWakeLockOnMediaDirectionUpdate", e);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    void dump(PrintWriter printWriter) {
        printWriter.println("\n--- WakeLockManager ---\n");
        printWriter.println(this.mWakeLock.toString());
        printWriter.println("Sessions holding wakelock:\n\tCount: " + this.mWakeLockAcquiredSessions.size());
        Iterator it = this.mWakeLockAcquiredSessions.iterator();
        while (it.hasNext()) {
            printWriter.println("\tSession Id:" + it.next());
        }
        printWriter.println("\n--- END : WakeLockManager ---\n");
    }
}
