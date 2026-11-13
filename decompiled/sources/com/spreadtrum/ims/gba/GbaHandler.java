package com.spreadtrum.ims.gba;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import com.android.ims.internal.GbaAuthResult;
import com.spreadtrum.ims.ImsService;
import com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class GbaHandler extends Handler {
    private static final int EVENT_BOOTSTRAP_AUTHENTICATION = 1;
    private static final String TAG = "GbaHandler";
    private Context mContext;
    private ImsSRMIInterface mImsSRMIInterface;
    private ImsService mImsService;

    public GbaHandler(Context context, ImsService imsService) {
        this.mImsService = imsService;
        this.mContext = context;
        this.mImsSRMIInterface = ImsSRMIInterface.getInstance(this.mContext);
    }

    @Override // android.os.Handler
    public void handleMessage(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        ThreadRequest request = (ThreadRequest) ar.userObj;
        switch (msg.what) {
            case 1:
                log("EVENT_BOOTSTRAP_AUTHENTICATION");
                synchronized (request) {
                    if (ar.exception == null && ar.result != null) {
                        request.result = (GbaAuthResult) ar.result;
                    } else {
                        request.result = null;
                        log("GbaAuthResult fail: " + ar.exception);
                    }
                    request.notifyAll();
                    break;
                }
                return;
            default:
                return;
        }
    }

    public GbaAuthResult onAuthenticationRequest(int phoneId, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) {
        ThreadRequest request = new ThreadRequest("bootstrapAuthenticationRequest");
        Message response = obtainMessage(1, request);
        this.mImsSRMIInterface.bootstrapAuthenticationRequest(phoneId, token, appType, nafUrl, securityProtocol, Boolean.valueOf(forceBootStrapping), response);
        waitForResult(request);
        try {
            return (GbaAuthResult) request.result;
        } catch (ClassCastException e) {
            return null;
        } catch (NullPointerException e2) {
            log("bootstrapAuthenticationRequest NullPointerException happen." + e2);
            return null;
        }
    }

    private void waitForResult(ThreadRequest request) {
        synchronized (request) {
            while (request.result == null) {
                try {
                    request.wait();
                } catch (InterruptedException e) {
                    log("waitForResult error");
                }
            }
        }
    }

    private void log(String info) {
        Log.i(TAG, "info");
    }

    public static final class ThreadRequest {
        public Object argument;
        public Object result;

        public ThreadRequest(Object argument) {
            this.argument = argument;
        }
    }
}
