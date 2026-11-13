package com.spreadtrum.ims.srmi.rcs;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import android.os.Registrant;
import android.os.RegistrantList;
import android.os.SystemClock;
import android.os.WorkSource;
import android.telephony.ims.RcsContactUceCapability;
import android.telephony.ims.SipMessage;
import android.telephony.ims.feature.RcsFeature;
import android.util.Log;
import android.util.SparseArray;
import com.spreadtrum.ims.srmi.SRMIRequest;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsSRMIInterface {
    private static final int SIM1_ID = 0;
    private static final int SIM2_ID = 1;
    private static final String TAG = "[RCS_SRMI] " + ImsSRMIInterface.class.getSimpleName();
    public static ImsSRMIInterface sInstance;
    private SrmiServiceProxy.SrmiChannel mChannelSim1;
    private SrmiServiceProxy.SrmiChannel mChannelSim2;
    private Context mContext;
    private WorkSource mSRMIDefaultWorkSource;
    ImsSRMIIndication mSRMIIndication;
    ImsSRMIResponse mSRMIResponse;
    private boolean DEBUG = true;
    SparseArray<SRMIRequest> mRequestList = new SparseArray<>();
    Map<Integer, RegistrantList> mUnsolSendSipMessageResultRegistrants = new HashMap();
    Map<Integer, RegistrantList> mUnsolReceiveSipMessageRegistrants = new HashMap();
    Map<Integer, RegistrantList> mUnsolImsConfigurationChangedRegistrants = new HashMap();
    Map<Integer, RegistrantList> mUnsolFeatureTagRegistrationChangedRegistrants = new HashMap();
    Map<Integer, RegistrantList> mUnsolRemoteCapabilitiesRequest = new HashMap();
    Map<Integer, RegistrantList> mUnsolCapabilitiesChanged = new HashMap();
    Map<Integer, RegistrantList> mUnsolTerminated = new HashMap();
    Map<Integer, RegistrantList> mUnsolUnpublishRegistrants = new HashMap();
    Map<Integer, RegistrantList> mUnsolResourceTerminated = new HashMap();
    Map<Integer, RegistrantList> mUnsolPublishUpdateChangedRegistrants = new HashMap();

    public ImsSRMIInterface(Context context) {
        Log.d(TAG, "create ImsSRMIInterface");
        this.mContext = context;
        this.mChannelSim1 = SrmiServiceProxy.getSrmiChannel(this.mContext, Constants.RCSSR_SRMI_SIM1_NAME, 0);
        this.mChannelSim2 = SrmiServiceProxy.getSrmiChannel(this.mContext, Constants.RCSSR_SRMI_SIM2_NAME, 0);
        this.mSRMIIndication = new ImsSRMIIndication(this);
        this.mSRMIResponse = new ImsSRMIResponse(this);
        initRegistrant(0);
        initRegistrant(1);
        this.mSRMIDefaultWorkSource = new WorkSource(this.mContext.getApplicationInfo().uid, this.mContext.getPackageName());
    }

    public static ImsSRMIInterface getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new ImsSRMIInterface(context);
        }
        return sInstance;
    }

    public void initRegistrant(int phoneId) {
        this.mUnsolSendSipMessageResultRegistrants.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolReceiveSipMessageRegistrants.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolImsConfigurationChangedRegistrants.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolFeatureTagRegistrationChangedRegistrants.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolRemoteCapabilitiesRequest.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolCapabilitiesChanged.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolTerminated.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolUnpublishRegistrants.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolResourceTerminated.put(Integer.valueOf(phoneId), new RegistrantList());
        this.mUnsolPublishUpdateChangedRegistrants.put(Integer.valueOf(phoneId), new RegistrantList());
    }

    public void registerForSendSipMessageResult(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolSendSipMessageResultRegistrants.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolSendSipMessageResultRegistrants.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unregisterForSendSipMessageResult(int phoneId, Handler h) {
        if (this.mUnsolSendSipMessageResultRegistrants.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolSendSipMessageResultRegistrants.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerForReceiveSipMessage(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolReceiveSipMessageRegistrants.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolReceiveSipMessageRegistrants.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unregisterForReceiveSipMessage(int phoneId, Handler h) {
        if (this.mUnsolReceiveSipMessageRegistrants.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolReceiveSipMessageRegistrants.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerForImsConfigurationChanged(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolImsConfigurationChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolImsConfigurationChangedRegistrants.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unregisterForImsConfigurationChanged(int phoneId, Handler h) {
        if (this.mUnsolImsConfigurationChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolImsConfigurationChangedRegistrants.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerForFeatureTagRegistrationChanged(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolFeatureTagRegistrationChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolFeatureTagRegistrationChangedRegistrants.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unregisterForFeatureTagRegistrationChanged(int phoneId, Handler h) {
        if (this.mUnsolFeatureTagRegistrationChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolFeatureTagRegistrationChangedRegistrants.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerRemoteCapabilitiesRequest(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolRemoteCapabilitiesRequest.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolRemoteCapabilitiesRequest.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unRegisterRemoteCapabilitiesRequest(int phoneId, Handler h) {
        if (this.mUnsolRemoteCapabilitiesRequest.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolRemoteCapabilitiesRequest.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerCapabilitiesChanged(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolCapabilitiesChanged.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolCapabilitiesChanged.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unRegisterCapabilitiesChanged(int phoneId, Handler h) {
        if (this.mUnsolCapabilitiesChanged.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolCapabilitiesChanged.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerUnpublish(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolUnpublishRegistrants.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolUnpublishRegistrants.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unRegisterUnpublish(int phoneId, Handler h) {
        if (this.mUnsolUnpublishRegistrants.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolUnpublishRegistrants.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerResourceTerminated(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolResourceTerminated.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolResourceTerminated.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unRegisterResourceTerminated(int phoneId, Handler h) {
        if (this.mUnsolResourceTerminated.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolResourceTerminated.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerTerminated(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolTerminated.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolTerminated.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unRegisterTerminated(int phoneId, Handler h) {
        if (this.mUnsolTerminated.get(Integer.valueOf(phoneId)) != null) {
            this.mUnsolTerminated.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void registerPublishUpdateChanged(int phoneId, Handler h, int what, Object obj) {
        if (this.mUnsolPublishUpdateChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
            Registrant r = new Registrant(h, what, obj);
            this.mUnsolPublishUpdateChangedRegistrants.get(Integer.valueOf(phoneId)).add(r);
        }
    }

    public void unregisterPublishUpdateChanged(int phoneId, Handler h) {
        if (this.mUnsolPublishUpdateChangedRegistrants != null) {
            this.mUnsolPublishUpdateChangedRegistrants.get(Integer.valueOf(phoneId)).remove(h);
        }
    }

    public void sendSipMessage(int phoneId, int delegate, SipMessage message, Message result) {
        Utilities.RCSSRMsgSendSipReq sendSipReq = new Utilities.RCSSRMsgSendSipReq();
        SRMIRequest sr = obtainRequest(sendSipReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + sendSipReq.getMsgId());
        }
        sendSipReq.setChannel(getRCSSRChannel(phoneId));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipDelegateId(Integer.valueOf(delegate)));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipStartLine(message.getStartLine()));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipHeader(message.getHeaderSection()));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipContent(new String(message.getContent())));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipContentLen(Integer.valueOf(message.getContent().length)));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipBranch(message.getViaBranchParameter()));
        sendSipReq.addAttr(new Utilities.RCSSRAttrSipCallId(message.getCallIdParameter()));
        sendSipReq.sendout();
    }

    public void updateSipDelegateRegistration(int phoneId, ArrayList<String> featureTagList, Message result) {
        Utilities.RCSSRMsgUpdateRegInd updateRegInd = new Utilities.RCSSRMsgUpdateRegInd();
        SRMIRequest sr = obtainRequest(updateRegInd.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + updateRegInd.getMsgId());
        }
        updateRegInd.setChannel(getRCSSRChannel(phoneId));
        String featureTagListString = (String) featureTagList.stream().map(new Function() { // from class: com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface$$ExternalSyntheticLambda3
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((String) obj).toString();
            }
        }).collect(Collectors.joining(";"));
        updateRegInd.addAttr(new Utilities.RCSSRAttrFeatureTags(featureTagListString));
        updateRegInd.sendout();
    }

    public void triggerSipDelegateDeregistration(int phoneId, Message result) {
        Utilities.RCSSRMsgUpdateRegInd updateRegInd = new Utilities.RCSSRMsgUpdateRegInd();
        SRMIRequest sr = obtainRequest(updateRegInd.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + updateRegInd.getMsgId());
        }
        updateRegInd.setChannel(getRCSSRChannel(phoneId));
        updateRegInd.sendout();
    }

    public void triggerFullNetworkRegistration(int phoneId, int sipCode, String sipReason, Message result) {
        Utilities.RCSSRMsgRegAllInd regAllInd = new Utilities.RCSSRMsgRegAllInd();
        SRMIRequest sr = obtainRequest(regAllInd.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + regAllInd.getMsgId());
        }
        regAllInd.setChannel(getRCSSRChannel(phoneId));
        regAllInd.sendout();
    }

    public void closeDialog(int phoneId, String callId, Message result) {
        Utilities.RCSSRMsgCloseDialogInd closeDialogInd = new Utilities.RCSSRMsgCloseDialogInd();
        SRMIRequest sr = obtainRequest(closeDialogInd.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + closeDialogInd.getMsgId());
        }
        closeDialogInd.setChannel(getRCSSRChannel(phoneId));
        closeDialogInd.addAttr(new Utilities.RCSSRAttrSipCallId(callId));
        closeDialogInd.sendout();
    }

    public void sendOptionsCapabilityRequest(int phoneId, Uri contactUri, Set<String> myCapabilities, Message result) {
        Utilities.RCSSRMsgUceSendOptionsReq sendOptionsReq = new Utilities.RCSSRMsgUceSendOptionsReq();
        SRMIRequest sr = obtainRequest(sendOptionsReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + sendOptionsReq.getMsgId());
        }
        sendOptionsReq.setChannel(getRCSSRChannel(phoneId));
        sendOptionsReq.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        sendOptionsReq.addAttr(new Utilities.RCSSRAttrUceUri(contactUri.toString()));
        String ownCaps = (String) myCapabilities.stream().map(new Function() { // from class: com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((String) obj).toString();
            }
        }).collect(Collectors.joining(";"));
        sendOptionsReq.addAttr(new Utilities.RCSSRAttrUceCaps(ownCaps));
        sendOptionsReq.sendout();
    }

    public void sendRespondForCapabilityRequest(int phoneId, RcsContactUceCapability capabilities, boolean isBlocked, Message result) {
        ArrayList<String> uceCapsArray = new ArrayList<>(capabilities.getFeatureTags());
        Utilities.RCSSRMsgUceRemoteOptionsRsp remoteOptionsRsp = new Utilities.RCSSRMsgUceRemoteOptionsRsp();
        SRMIRequest sr = obtainRequest(remoteOptionsRsp.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + remoteOptionsRsp.getMsgId());
        }
        remoteOptionsRsp.setChannel(getRCSSRChannel(phoneId));
        String ownCaps = (String) uceCapsArray.stream().map(new Function() { // from class: com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((String) obj).toString();
            }
        }).collect(Collectors.joining(";"));
        remoteOptionsRsp.addAttr(new Utilities.RCSSRAttrUceCaps(ownCaps));
        remoteOptionsRsp.sendout();
    }

    public void sendRespondForCapabilityRequestWithError(int phoneId, int sipCode, String sipreason, Message result) {
        Utilities.RCSSRMsgUceRemoteOptionsRsp remoteOptionsRsp = new Utilities.RCSSRMsgUceRemoteOptionsRsp();
        SRMIRequest sr = obtainRequest(remoteOptionsRsp.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + remoteOptionsRsp.getMsgId());
        }
        remoteOptionsRsp.setChannel(getRCSSRChannel(phoneId));
        remoteOptionsRsp.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        remoteOptionsRsp.addAttr(new Utilities.RCSSRAttrUceSipResponseCode(Integer.valueOf(sipCode)));
        remoteOptionsRsp.addAttr(new Utilities.RCSSRAttrUceSipResponseReason(sipreason));
        remoteOptionsRsp.sendout();
    }

    public void publishCapabilities(int phoneId, String pidfXml, Message result) {
        Utilities.RCSSRMsgUcePublishReq publishReq = new Utilities.RCSSRMsgUcePublishReq();
        SRMIRequest sr = obtainRequest(publishReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + publishReq.getMsgId());
        }
        publishReq.setChannel(getRCSSRChannel(phoneId));
        publishReq.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        publishReq.addAttr(new Utilities.RCSSRAttrUcePidfXml(pidfXml));
        publishReq.sendout();
    }

    public void subscribeForCapabilities(int phoneId, Collection<Uri> uris, Message result) {
        Utilities.RCSSRMsgUceSubscribeReq subscribeReq = new Utilities.RCSSRMsgUceSubscribeReq();
        SRMIRequest sr = obtainRequest(subscribeReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + subscribeReq.getMsgId());
        }
        subscribeReq.setChannel(getRCSSRChannel(phoneId));
        subscribeReq.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        String uriList = "";
        Iterator<Uri> it = uris.iterator();
        while (it.hasNext()) {
            uriList = uriList + it.next().toString() + ",";
        }
        subscribeReq.addAttr(new Utilities.RCSSRAttrUceUriList(trimBothEndsChars(uriList, ",")));
        subscribeReq.sendout();
    }

    public void setUceCapabilities(int phoneId, ConcurrentHashMap<Integer, RcsFeature.RcsImsCapabilities> rcsUceCapabilities, Message result) {
        Utilities.RCSSRMsgChangeUceConfigReq uceConfigReq = new Utilities.RCSSRMsgChangeUceConfigReq();
        SRMIRequest sr = obtainRequest(uceConfigReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + uceConfigReq.getMsgId());
        }
        uceConfigReq.setChannel(getRCSSRChannel(phoneId));
        uceConfigReq.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        String radioTech = "";
        String capabilities = "";
        for (Map.Entry<Integer, RcsFeature.RcsImsCapabilities> entry : rcsUceCapabilities.entrySet()) {
            radioTech = radioTech + entry.getKey() + ";";
            capabilities = capabilities + entry.getValue().getMask() + ";";
        }
        uceConfigReq.addAttr(new Utilities.RCSSRAttrUceRadioTech(radioTech));
        uceConfigReq.addAttr(new Utilities.RCSSRAttrUceCapType(capabilities));
        uceConfigReq.sendout();
    }

    public void bootstrapAuthenticationRequest(int phoneId, int token, int appType, String nafUrl, byte[] securityProtocol, Boolean forceBootStrapping, Message result) {
        Utilities.RCSSRMsgGbaBsfAuthReq gbaBsfAuthReq = new Utilities.RCSSRMsgGbaBsfAuthReq();
        SRMIRequest sr = obtainRequest(gbaBsfAuthReq.getMsgId(), result, this.mSRMIDefaultWorkSource);
        if (this.DEBUG) {
            Log.d(TAG, sr.serialString() + " > " + gbaBsfAuthReq.getMsgId());
        }
        gbaBsfAuthReq.setChannel(getRCSSRChannel(phoneId));
        gbaBsfAuthReq.addAttr(new Utilities.RCSSRAttrSerialId(Integer.valueOf(sr.getSerial())));
        String msecurityProtocol = (String) primitiveArrayToArrayList(securityProtocol).stream().map(new Function() { // from class: com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((Byte) obj).toString();
            }
        }).collect(Collectors.joining(","));
        gbaBsfAuthReq.addAttr(new Utilities.RCSSRAttrBsfAuthReqToken(Integer.valueOf(token)));
        gbaBsfAuthReq.addAttr(new Utilities.RCSSRAttrBsfAuthReqAppType(Integer.valueOf(appType)));
        gbaBsfAuthReq.addAttr(new Utilities.RCSSRAttrBsfAuthReqNafUrl(nafUrl));
        gbaBsfAuthReq.addAttr(new Utilities.RCSSRAttrBsfAuthReqSecProto(msecurityProtocol));
        gbaBsfAuthReq.addAttr(new Utilities.RCSSRAttrBsfAuthReqForceBootStrapping(Integer.valueOf(!forceBootStrapping.booleanValue() ? 0 : 1)));
        gbaBsfAuthReq.sendout();
    }

    public static ArrayList<Byte> primitiveArrayToArrayList(byte[] arr) {
        ArrayList<Byte> arrayList = new ArrayList<>(arr.length);
        for (byte b : arr) {
            arrayList.add(Byte.valueOf(b));
        }
        return arrayList;
    }

    public SRMIRequest processResponse(int serial) {
        SRMIRequest sr = findAndRemoveRequestFromList(serial);
        return sr;
    }

    public SRMIRequest obtainRequest(int request, Message result, WorkSource workSource) {
        SRMIRequest sr = SRMIRequest.obtain(request, result, workSource);
        if (sr.mResult != null) {
            addRequest(sr);
        }
        return sr;
    }

    private void addRequest(SRMIRequest sr) {
        synchronized (this.mRequestList) {
            Log.d(TAG, "old RequestList: " + this.mRequestList.toString() + " add:[sr.mSerial:" + sr.mSerial + " sr.mResult：" + sr.mResult.what + "]");
            sr.mStartTimeMs = SystemClock.elapsedRealtime();
            this.mRequestList.append(sr.mSerial, sr);
        }
    }

    public SparseArray<SRMIRequest> getRequestList() {
        SparseArray<SRMIRequest> sparseArray;
        synchronized (this.mRequestList) {
            sparseArray = this.mRequestList;
        }
        return sparseArray;
    }

    private SRMIRequest findAndRemoveRequestFromList(int serial) {
        SRMIRequest sr;
        synchronized (this.mRequestList) {
            sr = this.mRequestList.get(serial);
            if (sr != null) {
                Log.d(TAG, "old RequestList: " + this.mRequestList.toString() + " remove:[sr.mSerial:" + sr.mSerial + " sr.mResult：" + sr.mResult.what + "]");
                this.mRequestList.remove(serial);
            } else {
                Log.d(TAG, "RCSRequestList." + serial + " is null");
            }
        }
        return sr;
    }

    public ArrayList<String> splitString(String pendingString, String regex) {
        if (pendingString == null || pendingString.length() == 0) {
            return null;
        }
        ArrayList<String> arrayList = new ArrayList<>();
        String[] strings = pendingString.split(regex);
        for (String s : strings) {
            if (s.length() > 0) {
                arrayList.add(s);
            }
        }
        return arrayList;
    }

    public static String trimBothEndsChars(String srcStr, String splitter) {
        if (srcStr == null || srcStr.length() == 0) {
            return "";
        }
        String regex = "^[" + splitter + "]*|[" + splitter + "]*$";
        return srcStr.replaceAll(regex, "");
    }

    public SrmiServiceProxy.SrmiChannel getRCSSRChannel(int phoneId) {
        if (phoneId == 0) {
            return this.mChannelSim1;
        }
        if (phoneId == 1) {
            return this.mChannelSim2;
        }
        Log.d(TAG, "Valid PhoneId: " + phoneId);
        return null;
    }
}
