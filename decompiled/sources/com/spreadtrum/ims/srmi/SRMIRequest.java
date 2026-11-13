package com.spreadtrum.ims.srmi;

import android.os.Message;
import android.os.SystemClock;
import android.os.WorkSource;
import android.util.Log;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class SRMIRequest {
    private static final int EVENT_OPTIONS_CAPABILITIES = 3;
    private static final String TAG = Utils.getTag(SrmiServiceProxy.class.getSimpleName());
    static AtomicInteger sNextSerial = new AtomicInteger(0);
    static Random sRandom = new Random();
    public String mClientId;
    public int mRequest;
    public Message mResult;
    public int mSerial;
    public long mStartTimeMs;
    public WorkSource mWorkSource;

    public int getSerial() {
        return this.mSerial;
    }

    public int getRequest() {
        return this.mRequest;
    }

    public Message getResult() {
        return this.mResult;
    }

    private static SRMIRequest obtain(int request, Message result) {
        SRMIRequest sr = new SRMIRequest();
        sr.mSerial = sNextSerial.getAndUpdate(new IntUnaryOperator() { // from class: com.spreadtrum.ims.srmi.SRMIRequest$$ExternalSyntheticLambda0
            @Override // java.util.function.IntUnaryOperator
            public final int applyAsInt(int i) {
                return SRMIRequest.lambda$obtain$0(i);
            }
        });
        sr.mRequest = request;
        sr.mResult = result;
        sr.mStartTimeMs = SystemClock.elapsedRealtime();
        sr.mWorkSource = null;
        if (result != null && result.getTarget() == null) {
            throw new NullPointerException("Message target must not be null");
        }
        return sr;
    }

    static /* synthetic */ int lambda$obtain$0(int n) {
        return (n + 1) % Integer.MAX_VALUE;
    }

    public static SRMIRequest obtain(int request, Message result, WorkSource workSource) {
        SRMIRequest sr = obtain(request, result);
        if (workSource != null) {
            sr.mWorkSource = workSource;
            sr.mClientId = sr.getWorkSourceClientId();
        } else {
            Log.d(TAG, "null workSource " + request);
        }
        return sr;
    }

    public String getWorkSourceClientId() {
        if (this.mWorkSource == null || this.mWorkSource.isEmpty()) {
            return null;
        }
        if (this.mWorkSource.size() > 0) {
            return this.mWorkSource.get(0) + ":" + this.mWorkSource.getName(0);
        }
        List<WorkSource.WorkChain> workChains = this.mWorkSource.getWorkChains();
        if (workChains == null || workChains.isEmpty()) {
            return null;
        }
        WorkSource.WorkChain workChain = workChains.get(0);
        return workChain.getAttributionUid() + ":" + workChain.getTags()[0];
    }

    public String serialString() {
        StringBuilder sb = new StringBuilder(8);
        int adjustedSerial = this.mSerial % 10000;
        String sn = Integer.toString(adjustedSerial);
        sb.append('[');
        int s = sn.length();
        for (int i = 0; i < 4 - s; i++) {
            sb.append('0');
        }
        sb.append(sn);
        sb.append(']');
        return sb.toString();
    }

    static void resetSerial() {
        sNextSerial.set(sRandom.nextInt(Integer.MAX_VALUE));
    }
}
