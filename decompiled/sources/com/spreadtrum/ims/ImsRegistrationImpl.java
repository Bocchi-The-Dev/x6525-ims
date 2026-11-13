package com.spreadtrum.ims;

import android.content.Context;
import android.net.Uri;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsRegistrationAttributes;
import android.telephony.ims.stub.ImsRegistrationImplBase;
import android.util.ArraySet;
import android.util.Log;
import com.spreadtrum.ims.sip.SipTransportImpl;
import com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsRegistrationImpl extends ImsRegistrationImplBase {
    public static final String MMTEL_FEATURE_TAG = "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.mmtel\"";
    private static final String TAG = ImsRegistrationImpl.class.getSimpleName();
    private Context mContext;
    private ImsSRMIInterface mImsSRMIInterface;
    private ImsService mImsService;
    private ImsServiceImpl mImsServiceImpl;
    private int mPhoneId;
    private int mServiceId;

    public void triggerSipDelegateDeregistration() {
        this.mImsSRMIInterface.triggerSipDelegateDeregistration(this.mPhoneId, null);
    }

    public void updateSipDelegateRegistration() {
        SipTransportImpl sipTransport = this.mImsService.getSipTransport(this.mPhoneId);
        if (sipTransport != null) {
            this.mImsSRMIInterface.updateSipDelegateRegistration(this.mPhoneId, sipTransport.getAllFeatureTags(), null);
        }
    }

    public void triggerFullNetworkRegistration(int sipCode, String sipReason) {
        this.mImsSRMIInterface.triggerFullNetworkRegistration(this.mPhoneId, sipCode, sipReason, null);
    }

    public ImsRegistrationImpl(int phoneId, Context context, ImsService imsService, ImsServiceImpl imsServiceImpl) {
        this.mPhoneId = phoneId;
        this.mServiceId = phoneId + 1;
        this.mContext = context;
        this.mImsService = imsService;
        this.mImsServiceImpl = imsServiceImpl;
        this.mImsSRMIInterface = ImsSRMIInterface.getInstance(this.mContext);
    }

    public void notifyImsRegistration(boolean isRegistered, boolean isVolte) {
        if (isRegistered) {
            if (isVolte) {
                onRegistered(0);
                return;
            }
            ArraySet<String> featureTags = new ArraySet<>();
            featureTags.add(MMTEL_FEATURE_TAG);
            onRegistered(new ImsRegistrationAttributes.Builder(1).setFeatureTags(featureTags).build());
            return;
        }
        onDeregistered(new ImsReasonInfo());
    }

    public void notifySubscriberAssociatedUriChanged(String[] uriStrs) {
        if (uriStrs == null || uriStrs.length == 0) {
            log("notifySubscriberAssociatedUriChanged-uris is null!");
            return;
        }
        Uri[] uris = new Uri[uriStrs.length];
        for (int i = 0; i < uriStrs.length; i++) {
            uris[i] = Uri.parse(uriStrs[i].trim());
        }
        onSubscriberAssociatedUriChanged(uris);
    }

    public int getServiceId() {
        return this.mServiceId;
    }

    public void log(String info) {
        Log.i(TAG, "[" + this.mServiceId + "]:" + info);
    }
}
