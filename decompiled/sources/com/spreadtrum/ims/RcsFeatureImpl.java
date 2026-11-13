package com.spreadtrum.ims;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.ims.aidl.IImsRcsFeature;
import android.telephony.ims.feature.CapabilityChangeRequest;
import android.telephony.ims.feature.ImsFeature;
import android.telephony.ims.feature.RcsFeature;
import android.telephony.ims.stub.CapabilityExchangeEventListener;
import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class RcsFeatureImpl extends RcsFeature {
    private static final boolean DBG = true;
    private static final int EVENT_CHANGE_ENABLED_CAPABILITIES = 1;
    private static final String TAG = RcsFeatureImpl.class.getSimpleName();
    private ImsFeature.CapabilityCallbackProxy mCapabilityCallbackProxy;
    private Context mContext;
    private ImsRadioInterface mImsRi;
    private ImsServiceImpl mImsServiceImpl;
    private int mPhoneId;
    private RcsHandler mRcsHandler;
    private int mServiceId;
    private ConcurrentHashMap<Integer, RcsFeature.RcsImsCapabilities> mRcsImsCapabilities = new ConcurrentHashMap<>();
    private HashSet<RcsCapabilityExchangeImpl> mRcsCapabilityExchangeImplSet = new HashSet<>();

    public RcsFeatureImpl(int phoneId, Context context, ImsServiceImpl imsServiceImpl, ImsRadioInterface radioInterface) {
        this.mPhoneId = phoneId;
        this.mServiceId = phoneId + 1;
        this.mContext = context;
        this.mImsServiceImpl = imsServiceImpl;
        this.mImsRi = radioInterface;
        this.mRcsHandler = new RcsHandler(this.mContext.getMainLooper());
    }

    public int getServiceId() {
        return this.mServiceId;
    }

    public IImsRcsFeature onCreateRcsFeature() {
        log("onCreateRcsFeature.");
        return getBinder();
    }

    public void changeEnabledCapabilities(CapabilityChangeRequest request, ImsFeature.CapabilityCallbackProxy callback) {
        List<CapabilityChangeRequest.CapabilityPair> enableCap = request.getCapabilitiesToEnable();
        List<CapabilityChangeRequest.CapabilityPair> disableCap = request.getCapabilitiesToDisable();
        log("changeEnabledCapabilities->enableCap:" + enableCap + "/n disableCap:" + disableCap);
        synchronized (this.mRcsImsCapabilities) {
            for (CapabilityChangeRequest.CapabilityPair pair : enableCap) {
                RcsFeature.RcsImsCapabilities capabilities = this.mRcsImsCapabilities.get(Integer.valueOf(pair.getRadioTech()));
                capabilities.addCapabilities(pair.getCapability());
                this.mRcsImsCapabilities.put(Integer.valueOf(pair.getRadioTech()), capabilities);
            }
            for (CapabilityChangeRequest.CapabilityPair pair2 : disableCap) {
                RcsFeature.RcsImsCapabilities capabilities2 = this.mRcsImsCapabilities.get(Integer.valueOf(pair2.getRadioTech()));
                capabilities2.removeCapabilities(pair2.getCapability());
                this.mRcsImsCapabilities.put(Integer.valueOf(pair2.getRadioTech()), capabilities2);
            }
            this.mImsRi.setUceCapabilities(this.mRcsImsCapabilities, this.mRcsHandler.obtainMessage(1, callback));
        }
    }

    public RcsCapabilityExchangeImplBase createCapabilityExchangeImpl(CapabilityExchangeEventListener listener) {
        RcsCapabilityExchangeImpl rcsCapabilityExchangeImpl = new RcsCapabilityExchangeImpl(this.mPhoneId, this.mContext, this.mImsRi, listener);
        this.mRcsCapabilityExchangeImplSet.add(rcsCapabilityExchangeImpl);
        return rcsCapabilityExchangeImpl;
    }

    public void destroyCapabilityExchangeImpl(RcsCapabilityExchangeImplBase capExchangeImpl) {
        this.mRcsCapabilityExchangeImplSet.remove(capExchangeImpl);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetUceCapabilities(AsyncResult ar) {
        if (ar.exception == null) {
            ArrayList<SetUceCapabilitiesResult> ret = (ArrayList) ar.result;
            if (ret != null) {
                ImsFeature.CapabilityCallbackProxy callback = (ImsFeature.CapabilityCallbackProxy) ar.userObj;
                for (int i = 0; i < ret.size(); i++) {
                    callback.onChangeCapabilityConfigurationError(ret.get(i).getCapabilities(), ret.get(i).getRadioTech(), ret.get(i).getReason());
                }
                return;
            }
            log("SetUceCapabilities: ret is null");
            return;
        }
        log("SetUceCapabilities: " + ar.exception);
    }

    public void log(String info) {
        Log.i(TAG, "[" + this.mServiceId + "]:" + info);
    }

    public class RcsHandler extends Handler {
        public RcsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            RcsFeatureImpl.this.log("handleMessage msg=" + msg);
            AsyncResult ar = (AsyncResult) msg.obj;
            switch (msg.what) {
                case 1:
                    RcsFeatureImpl.this.handleSetUceCapabilities(ar);
                    break;
            }
        }
    }
}
