package com.spreadtrum.ims.srmi.rcs;

import android.net.InetAddresses;
import android.net.Uri;
import android.os.AsyncResult;
import android.telephony.ims.FeatureTagState;
import android.telephony.ims.SipDelegateConfiguration;
import android.telephony.ims.SipMessage;
import android.text.TextUtils;
import android.util.Log;
import com.android.internal.telephony.SipMessageParsingUtils;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsSRMIIndication {
    private static final int SIM1_ID = 0;
    private static final int SIM2_ID = 1;
    private SrmiServiceProxy.SrmiChannel mChannelSim1;
    private SrmiServiceProxy.SrmiChannel mChannelSim2;
    ImsSRMIInterface mSil;
    private static final String TAG = "[RCS_SRMI] " + ImsSRMIIndication.class.getSimpleName();
    private static boolean DEBUG = true;
    private static int DELEGATE_REGISTRATION_REGISTERED = 2;

    public ImsSRMIIndication(ImsSRMIInterface sil) {
        Log.d(TAG, "create ImsSRMIIndication.");
        this.mSil = sil;
        this.mChannelSim1 = this.mSil.getRCSSRChannel(0);
        RCSSRMsgIndReceiver receiverSIM1 = new RCSSRMsgIndReceiver(0);
        this.mChannelSim1.registerRequestMsgReceiver(receiverSIM1);
        this.mChannelSim2 = this.mSil.getRCSSRChannel(1);
        RCSSRMsgIndReceiver receiverSIM2 = new RCSSRMsgIndReceiver(1);
        this.mChannelSim2.registerRequestMsgReceiver(receiverSIM2);
    }

    private class RCSSRMsgIndReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        private int mPhoneId;

        public RCSSRMsgIndReceiver(int phoneId) {
            super(7, 8, 2, 12, 20, 16, 21, 22, 17);
            this.mPhoneId = phoneId;
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            if (ImsSRMIIndication.this.getchannel(this.mPhoneId) != null) {
                Log.i(ImsSRMIIndication.TAG, "RCSSRMsgIndReceiver chennel: " + ImsSRMIIndication.this.getchannel(this.mPhoneId).getName() + " RCSSRMsgIndReceiver recieve the message: " + msgId);
                switch (msgId) {
                    case 2:
                        ImsSRMIIndication.this.featureTagRegistrationChangedInd(this.mPhoneId, msgId);
                        ImsSRMIIndication.this.ImsConfigurationChangedInd(this.mPhoneId, msgId);
                        break;
                    case 7:
                        ImsSRMIIndication.this.sendSipMessageResultInd(this.mPhoneId, msgId);
                        break;
                    case 8:
                        ImsSRMIIndication.this.receiveSipMessageInd(this.mPhoneId, msgId);
                        break;
                    case 12:
                        ImsSRMIIndication.this.onRemoteCapabilitiesDemandInd(this.mPhoneId, msgId);
                        break;
                    case 16:
                        ImsSRMIIndication.this.onUnpublishInd(this.mPhoneId, msgId);
                        break;
                    case 17:
                        ImsSRMIIndication.this.onPublishUpdateChanged(this.mPhoneId, msgId);
                        break;
                    case 20:
                        ImsSRMIIndication.this.notifyCapabilitiesChangedInd(this.mPhoneId, msgId);
                        break;
                    case 21:
                        ImsSRMIIndication.this.onResourceTerminatedInd(this.mPhoneId, msgId);
                        break;
                    case 22:
                        ImsSRMIIndication.this.onTerminatedInd(this.mPhoneId, msgId);
                        break;
                    default:
                        Log.i(ImsSRMIIndication.TAG, "Unexpected msgId: " + msgId);
                        break;
                }
                return;
            }
            Log.i(ImsSRMIIndication.TAG, "RCSSRMsgIndReceiver mPhoneId: " + this.mPhoneId + " channel is null!");
        }
    }

    public void sendSipMessageResultInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolSendSipMessageResultRegistrants.get(Integer.valueOf(phoneId)) != null) {
                String[] response = {" " + channel.getIntExtra(msgId, 8), " " + channel.getStringExtra(msgId, 13), " " + channel.getInt8Extra(msgId, 15)};
                this.mSil.mUnsolSendSipMessageResultRegistrants.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, response, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle sendSipMessageResultInd as ex: " + e.toString());
        }
    }

    public void receiveSipMessageInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolReceiveSipMessageRegistrants.get(Integer.valueOf(phoneId)) != null) {
                SipMessage message = convertSipMessage(channel, msgId);
                this.mSil.mUnsolReceiveSipMessageRegistrants.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, message, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle receiveSipMessageInd as ex: " + e.toString());
        }
    }

    public void featureTagRegistrationChangedInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolFeatureTagRegistrationChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
                ArrayList<FeatureTagState> featureTagStates = convertFeatureTagStateList(channel, msgId);
                this.mSil.mUnsolFeatureTagRegistrationChangedRegistrants.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, featureTagStates, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle featureTagRegistrationChangedInd as ex: " + e.toString());
        }
    }

    public void ImsConfigurationChangedInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolImsConfigurationChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
                SipDelegateConfiguration config = convertSipDelegateImsConfiguration(channel, msgId);
                this.mSil.mUnsolImsConfigurationChangedRegistrants.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, config, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle ImsConfigurationChangedInd as ex: " + e.toString());
        }
    }

    public void onRemoteCapabilitiesDemandInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolRemoteCapabilitiesRequest.get(Integer.valueOf(phoneId)) != null) {
                String contactUri = channel.getStringExtra(msgId, 17);
                String remoteCapabilitiesStr = channel.getStringExtra(msgId, 18);
                ArrayList<String> remoteCapabilities = this.mSil.splitString(remoteCapabilitiesStr, ";");
                Object[] result = {contactUri, remoteCapabilities};
                this.mSil.mUnsolRemoteCapabilitiesRequest.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, result, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle onRemoteCapabilitiesDemandInd as ex: " + e.toString());
        }
    }

    public void onUnpublishInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolUnpublishRegistrants.get(Integer.valueOf(phoneId)) != null) {
                this.mSil.mUnsolUnpublishRegistrants.get(Integer.valueOf(phoneId)).notifyRegistrants();
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle onUnpublishInd as ex: " + e.toString());
        }
    }

    public void notifyCapabilitiesChangedInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolCapabilitiesChanged.get(Integer.valueOf(phoneId)) != null) {
                String pidfXmlString = channel.getStringExtra(msgId, 26);
                ArrayList<String> pidfXmlArry = splitPidfXml(pidfXmlString);
                this.mSil.mUnsolCapabilitiesChanged.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, pidfXmlArry, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle notifyCapabilitiesChangedInd as ex: " + e.toString());
        }
    }

    private ArrayList<String> splitPidfXml(String pidfXmlString) {
        if (pidfXmlString == null || pidfXmlString.length() == 0) {
            Log.d(TAG, "splitPidfXml: pidfXml is null!");
            return null;
        }
        String[] pidfXmls = pidfXmlString.split("<\\?xml version=\"1.0\" encoding=\"UTF-8\"\\?>");
        String[] pidfXmls2 = (String[]) Arrays.copyOfRange(pidfXmls, 1, pidfXmls.length);
        ArrayList<String> pidfXmlArry = new ArrayList<>();
        for (String s : pidfXmls2) {
            if (s.length() > 0) {
                pidfXmlArry.add("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + s);
            }
        }
        return pidfXmlArry;
    }

    public void onResourceTerminatedInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolResourceTerminated.get(Integer.valueOf(phoneId)) != null) {
                String terminatedReasonStr = channel.getStringExtra(msgId, 28);
                ArrayList<String> terminatedReason = this.mSil.splitString(terminatedReasonStr, ",");
                this.mSil.mUnsolResourceTerminated.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, terminatedReason, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle onResourceTerminatedInd as ex: " + e.toString());
        }
    }

    public void onTerminatedInd(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolTerminated.get(Integer.valueOf(phoneId)) != null) {
                Object[] result = {channel.getStringExtra(msgId, 21), Integer.valueOf(channel.getIntExtra(msgId, 30))};
                this.mSil.mUnsolTerminated.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, result, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle onTerminatedInd as ex: " + e.toString());
        }
    }

    public void onPublishUpdateChanged(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            if (this.mSil.mUnsolPublishUpdateChangedRegistrants.get(Integer.valueOf(phoneId)) != null) {
                Object[] result = {Integer.valueOf(channel.getInt8Extra(msgId, 20)), channel.getStringExtra(msgId, 21), Integer.valueOf(channel.getIntExtra(msgId, 22)), channel.getStringExtra(msgId, 23)};
                this.mSil.mUnsolPublishUpdateChangedRegistrants.get(Integer.valueOf(phoneId)).notifyRegistrants(new AsyncResult((Object) null, result, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle onPublishUpdateChanged as ex: " + e.toString());
        }
    }

    private SipMessage convertSipMessage(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            String mSipContent = channel.getStringExtra(msgId, 11);
            byte[] mContent = mSipContent.getBytes();
            String mStartLine = channel.getStringExtra(msgId, 9);
            String mViaBranch = channel.getStringExtra(msgId, 13);
            String mHeaderSection = channel.getStringExtra(msgId, 10);
            String mCallId = channel.getStringExtra(msgId, 14);
            Log.d(TAG, "convertSipMessage, viaBranchParam from cp : " + mViaBranch + "viaBranchParam parsed : " + SipMessageParsingUtils.getTransactionId(mHeaderSection) + "callIdParam from cp : " + mCallId + "callIdParam parsed : " + SipMessageParsingUtils.getCallId(mHeaderSection));
            return new SipMessage(mStartLine, mHeaderSection, mContent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle convertSipMessage as ex: " + e.toString());
            return null;
        }
    }

    private SipDelegateConfiguration convertSipDelegateImsConfiguration(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        int transportType;
        try {
            if (channel.getStringExtra(msgId, 55) != null && channel.getStringExtra(msgId, 55).equals("UDP")) {
                transportType = 0;
            } else {
                transportType = 1;
            }
            SipDelegateConfiguration.Builder builder = new SipDelegateConfiguration.Builder(1L, transportType, getSocketAddr(channel.getStringExtra(msgId, 61), channel.getInt8Extra(msgId, 43)), getSocketAddr(channel.getStringExtra(msgId, 62), channel.getInt8Extra(msgId, 44)));
            builder.setSipCompactFormEnabled(channel.getInt8Extra(msgId, 40) == 1);
            builder.setSipKeepaliveEnabled(channel.getInt8Extra(msgId, 41) == 1);
            builder.setMaxUdpPayloadSizeBytes(channel.getIntExtra(msgId, 42));
            builder.setPublicUserIdentifier(channel.getStringExtra(msgId, 56));
            builder.setPrivateUserIdentifier(channel.getStringExtra(msgId, 57));
            builder.setHomeDomain(channel.getStringExtra(msgId, 58));
            builder.setImei(channel.getStringExtra(msgId, 59));
            builder.setSipAuthenticationHeader(channel.getStringExtra(msgId, 65));
            builder.setSipAuthenticationNonce(channel.getStringExtra(msgId, 66));
            builder.setSipServiceRouteHeader(channel.getStringExtra(msgId, 67));
            builder.setSipPathHeader(channel.getStringExtra(msgId, 69));
            builder.setSipUserAgentHeader(channel.getStringExtra(msgId, 70));
            builder.setSipContactUserParameter(channel.getStringExtra(msgId, 71));
            builder.setSipPaniHeader(channel.getStringExtra(msgId, 72));
            builder.setSipPlaniHeader(channel.getStringExtra(msgId, 73));
            builder.setSipCniHeader(channel.getStringExtra(msgId, 74));
            builder.setSipAssociatedUriHeader(channel.getStringExtra(msgId, 75));
            if (channel.getIntExtra(msgId, 47) == 1 && !TextUtils.isEmpty(channel.getStringExtra(msgId, 64))) {
                Uri gruuUri = Uri.parse(channel.getStringExtra(msgId, 64));
                builder.setPublicGruuUri(gruuUri);
            }
            if (channel.getIntExtra(msgId, 48) == 1) {
                builder.setIpSecConfiguration(new SipDelegateConfiguration.IpSecConfiguration(channel.getInt8Extra(msgId, 49), channel.getInt8Extra(msgId, 50), channel.getInt8Extra(msgId, 51), channel.getInt8Extra(msgId, 52), channel.getInt8Extra(msgId, 53), channel.getInt8Extra(msgId, 54), channel.getStringExtra(msgId, 68)));
            }
            if (channel.getInt8Extra(msgId, 45) == 1) {
                builder.setNatSocketAddress(getSocketAddr(channel.getStringExtra(msgId, 63), channel.getInt8Extra(msgId, 46)));
            }
            return builder.build();
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle convertSipDelegateImsConfiguration as ex: " + e.toString());
            return null;
        }
    }

    public static byte[] arrayListToByteArray(ArrayList<Byte> bytes) {
        byte[] ret = new byte[bytes.size()];
        for (int i = 0; i < ret.length; i++) {
            ret[i] = bytes.get(i).byteValue();
        }
        return ret;
    }

    public ArrayList<FeatureTagState> convertFeatureTagStateList(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            String featureTagsString = channel.getStringExtra(msgId, 1);
            ArrayList<String> featureTags = this.mSil.splitString(featureTagsString, ";");
            if (featureTags == null) {
                return null;
            }
            ArrayList<FeatureTagState> featureTagStateList = new ArrayList<>(featureTags.size());
            int regState = channel.getInt8Extra(msgId, 2);
            int deregReason = channel.getInt8Extra(msgId, 3);
            for (String featureTag : featureTags) {
                if (regState == DELEGATE_REGISTRATION_REGISTERED) {
                    featureTagStateList.add(new FeatureTagState(featureTag, -1));
                } else {
                    featureTagStateList.add(new FeatureTagState(featureTag, deregReason));
                }
            }
            return featureTagStateList;
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle convertFeatureTagStateList as ex: " + e.toString());
            return null;
        }
    }

    public SrmiServiceProxy.SrmiChannel getchannel(int phoneId) {
        if (phoneId == 0) {
            return this.mChannelSim1;
        }
        if (phoneId == 1) {
            return this.mChannelSim2;
        }
        Log.d(TAG, "Valid phoneId: " + phoneId);
        return null;
    }

    private InetSocketAddress getSocketAddr(String ipAddr, int port) {
        return new InetSocketAddress(InetAddresses.parseNumericAddress(ipAddr), port);
    }
}
