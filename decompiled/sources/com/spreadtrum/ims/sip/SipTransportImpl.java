package com.spreadtrum.ims.sip;

import android.content.Context;
import android.telephony.ims.DelegateMessageCallback;
import android.telephony.ims.DelegateRequest;
import android.telephony.ims.DelegateStateCallback;
import android.telephony.ims.stub.SipDelegate;
import android.telephony.ims.stub.SipTransportImplBase;
import android.util.Log;
import com.spreadtrum.ims.ImsServiceImpl;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class SipTransportImpl extends SipTransportImplBase {
    private static final String TAG = SipTransportImpl.class.getSimpleName();
    private Context mContext;
    private int mDelegateCount;
    private final ArrayList<SipDelegateImpl> mDelegates;
    private ImsServiceImpl mImsServiceImpl;
    private final Object mLock;
    private int mPhoneId;
    private int mServiceId;

    public SipTransportImpl(int phoneId, Context context, ImsServiceImpl imsServiceImpl) {
        super(context.getMainExecutor());
        this.mDelegates = new ArrayList<>();
        this.mLock = new Object();
        this.mPhoneId = phoneId;
        this.mServiceId = phoneId + 1;
        this.mContext = context;
        this.mImsServiceImpl = imsServiceImpl;
        this.mDelegateCount = 0;
    }

    public int getServiceId() {
        return this.mServiceId;
    }

    public void createSipDelegate(int subscriptionId, DelegateRequest request, DelegateStateCallback dc, DelegateMessageCallback mc) {
        SipDelegateImpl delegate = new SipDelegateImpl(this.mContext, this.mImsServiceImpl, subscriptionId, request, dc, mc);
        this.mDelegateCount++;
        delegate.setId(this.mDelegateCount);
        synchronized (this.mLock) {
            this.mDelegates.add(delegate);
        }
    }

    public void destroySipDelegate(SipDelegate delegate, int reason) {
        if (delegate instanceof SipDelegateImpl) {
            synchronized (this.mLock) {
                this.mDelegates.remove(delegate);
            }
            ((SipDelegateImpl) delegate).destroyDelegate(reason);
            return;
        }
        log("unknown delegate passed in!");
    }

    public ArrayList<SipDelegateImpl> getDelegates() {
        ArrayList<SipDelegateImpl> arrayList;
        synchronized (this.mLock) {
            arrayList = this.mDelegates;
        }
        return arrayList;
    }

    public ArrayList<String> getAllFeatureTags() {
        ArrayList<String> features = new ArrayList<>();
        synchronized (this.mLock) {
            for (SipDelegateImpl delegate : this.mDelegates) {
                features.addAll(delegate.getFeatureTags());
            }
        }
        return features;
    }

    public void log(String info) {
        Log.i(TAG, "[" + this.mServiceId + "]:" + info);
    }
}
