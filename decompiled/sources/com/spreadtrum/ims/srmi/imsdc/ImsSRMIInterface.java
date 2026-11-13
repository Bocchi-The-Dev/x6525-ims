package com.spreadtrum.ims.srmi.imsdc;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.os.Registrant;
import android.os.RegistrantList;
import android.os.SystemClock;
import android.os.WorkSource;
import android.util.Log;
import android.util.SparseArray;
import com.spreadtrum.ims.datachannel.ImsDataChannelConfiguration;
import com.spreadtrum.ims.srmi.SRMIRequest;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsSRMIInterface {
    private static final String TAG = "[IMSDC_SRMI] " + ImsSRMIInterface.class.getSimpleName();
    public static ImsSRMIInterface sInstance;
    private SrmiServiceProxy.SrmiChannel mChannel;
    private SrmiServiceProxy.SrmiChannel mChannelSim1;
    private SrmiServiceProxy.SrmiChannel mChannelSim2;
    private Context mContext;
    private WorkSource mSRMIDefaultWorkSource;
    private boolean DEBUG = true;
    protected RegistrantList mUnsolNegotiateResultRegistrants = new RegistrantList();
    protected RegistrantList mUnsolDataChannelStateRegistrants = new RegistrantList();
    protected RegistrantList mUnsolDCNegotiateRegistrants = new RegistrantList();
    SparseArray<SRMIRequest> mRequestList = new SparseArray<>();
    ImsSRMIIndication mSRMIIndication = new ImsSRMIIndication(this);
    ImsSRMIResponse mSRMIResponse = new ImsSRMIResponse(this);

    public ImsSRMIInterface(Context context) {
        this.mContext = context;
        this.mChannelSim1 = SrmiServiceProxy.getSrmiChannel(this.mContext, Constants.IMSDC_SRMI_SIM1_NAME, 0);
        this.mChannelSim2 = SrmiServiceProxy.getSrmiChannel(this.mContext, Constants.IMSDC_SRMI_SIM2_NAME, 0);
        this.mSRMIDefaultWorkSource = new WorkSource(this.mContext.getApplicationInfo().uid, this.mContext.getPackageName());
    }

    public static ImsSRMIInterface getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new ImsSRMIInterface(context);
        }
        return sInstance;
    }

    public void setFingerPrinter(int phoneId, String fingerprinter, Message result) {
        Utilities.IMSDCMsgSendFingerPrinterReq mSendFingerPrinterReq = new Utilities.IMSDCMsgSendFingerPrinterReq();
        SRMIRequest sr = obtainRequest(mSendFingerPrinterReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + mSendFingerPrinterReq.getMsgId());
        }
        mSendFingerPrinterReq.setChannel(getIMSDCChannel(phoneId));
        mSendFingerPrinterReq.addAttr(new Utilities.IMSDCAttrSerial(Integer.valueOf(sr.getSerial())));
        mSendFingerPrinterReq.addAttr(new Utilities.IMSDCAttrFingerPrinter(fingerprinter));
        mSendFingerPrinterReq.sendout();
    }

    public void requestDataChannelNegotiate(int i, String str, String str2, ImsDataChannelConfiguration imsDataChannelConfiguration, boolean z, Message message) {
        Utilities.IMSDCMsgDataChannelNegotiateReq iMSDCMsgDataChannelNegotiateReq = new Utilities.IMSDCMsgDataChannelNegotiateReq();
        SRMIRequest sRMIRequestObtainRequest = obtainRequest(iMSDCMsgDataChannelNegotiateReq.getMsgId(), message, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sRMIRequestObtainRequest.serialString() + " > " + iMSDCMsgDataChannelNegotiateReq.getMsgId());
        }
        iMSDCMsgDataChannelNegotiateReq.setChannel(getIMSDCChannel(i));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrSerial(Integer.valueOf(sRMIRequestObtainRequest.getSerial())));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrCallId(Integer.valueOf(Integer.parseInt(str))));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrStreamId(str2));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrIsOrdered(Integer.valueOf(imsDataChannelConfiguration.getOrdered())));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrMaxRetr(imsDataChannelConfiguration.getMaxretr()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrMaxTime(imsDataChannelConfiguration.getMaxtime()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrPriority(imsDataChannelConfiguration.getPriority()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrBandWidth(imsDataChannelConfiguration.getBandwidth()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrMaxMessageSize(imsDataChannelConfiguration.getMaxMessageSize()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrdcLable(imsDataChannelConfiguration.getLabel()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrSubProtocol(imsDataChannelConfiguration.getSubprotocol()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttr3gppQosHint(imsDataChannelConfiguration.getQos_hint()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrContent(imsDataChannelConfiguration.getContent() == null ? "" : imsDataChannelConfiguration.getContent()));
        iMSDCMsgDataChannelNegotiateReq.addAttr(new Utilities.IMSDCAttrIsReqEnd(Integer.valueOf(z ? 1 : 0)));
        iMSDCMsgDataChannelNegotiateReq.sendout();
    }

    public void closeDataChannel(int phoneId, String callId, String streamId, Message result) {
        Utilities.IMSDCMsgCloseDataChannelReq mCloseDataChannelReq = new Utilities.IMSDCMsgCloseDataChannelReq();
        SRMIRequest sr = obtainRequest(mCloseDataChannelReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + mCloseDataChannelReq.getMsgId());
        }
        mCloseDataChannelReq.setChannel(getIMSDCChannel(phoneId));
        mCloseDataChannelReq.addAttr(new Utilities.IMSDCAttrSerial(Integer.valueOf(sr.getSerial())));
        mCloseDataChannelReq.addAttr(new Utilities.IMSDCAttrCallId(Integer.valueOf(Integer.parseInt(callId))));
        mCloseDataChannelReq.addAttr(new Utilities.IMSDCAttrStreamId(streamId));
        mCloseDataChannelReq.sendout();
    }

    public void registerForDataChannelStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolDataChannelStateRegistrants.add(r);
    }

    public void unregisterForDataChannelStateChanged(Handler h) {
        if (this.mUnsolDataChannelStateRegistrants != null) {
            this.mUnsolDataChannelStateRegistrants.remove(h);
        }
    }

    public void registerForUnsolicitedDCNegotiate(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolDCNegotiateRegistrants.add(r);
    }

    public void unregisterForUnsolicitedDCNegotiate(Handler h) {
        if (this.mUnsolDCNegotiateRegistrants != null) {
            this.mUnsolDCNegotiateRegistrants.remove(h);
        }
    }

    public SRMIRequest processResponse(int serial) {
        SRMIRequest sr = findAndRemoveRequestFromList(serial);
        return sr;
    }

    private SRMIRequest obtainRequest(int request, Message result, WorkSource workSource) {
        SRMIRequest sr = SRMIRequest.obtain(request, result, workSource);
        if (sr.mResult != null) {
            addRequest(sr);
        }
        return sr;
    }

    private void addRequest(SRMIRequest sr) {
        synchronized (this.mRequestList) {
            sr.mStartTimeMs = SystemClock.elapsedRealtime();
            this.mRequestList.append(sr.mSerial, sr);
        }
    }

    private SRMIRequest findAndRemoveRequestFromList(int serial) {
        SRMIRequest sr;
        synchronized (this.mRequestList) {
            sr = this.mRequestList.get(serial);
            if (sr != null) {
                Log.d(TAG, "old RequestList: " + this.mRequestList.toString() + " remove:[sr.mSerial:" + sr.mSerial + " sr.mResult：" + sr.mResult.what + "]");
                this.mRequestList.remove(serial);
            } else {
                Log.d(TAG, "IMSDCRequestList." + serial + " is null");
            }
        }
        return sr;
    }

    public SrmiServiceProxy.SrmiChannel getIMSDCChannel(int phoneId) {
        if (phoneId == 0) {
            return this.mChannelSim1;
        }
        if (phoneId == 1) {
            return this.mChannelSim2;
        }
        Log.d(TAG, "Do not support TSTS now!!!");
        return null;
    }
}
