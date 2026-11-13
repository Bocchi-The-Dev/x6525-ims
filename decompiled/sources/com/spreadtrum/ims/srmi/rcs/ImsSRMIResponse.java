package com.spreadtrum.ims.srmi.rcs;

import android.os.AsyncResult;
import android.os.Message;
import android.util.Log;
import com.android.ims.internal.GbaAuthResult;
import com.spreadtrum.ims.OptionsResult;
import com.spreadtrum.ims.PublishAndSubscribeResult;
import com.spreadtrum.ims.SetUceCapabilitiesResult;
import com.spreadtrum.ims.srmi.SRMIRequest;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsSRMIResponse {
    private static final String TAG = "[RCS_SRMI] " + ImsSRMIResponse.class.getSimpleName();
    private Boolean DEBUG = true;
    private SrmiServiceProxy.SrmiChannel mChannelSim1;
    private SrmiServiceProxy.SrmiChannel mChannelSim2;
    ImsSRMIInterface mSil;

    public ImsSRMIResponse(ImsSRMIInterface sil) {
        Log.d(TAG, "create request resolver.");
        this.mSil = sil;
        this.mChannelSim1 = this.mSil.getRCSSRChannel(0);
        RCSSRMsgReqReceiver receiverSIM1 = new RCSSRMsgReqReceiver(0);
        this.mChannelSim1.registerRequestMsgReceiver(receiverSIM1);
        this.mChannelSim2 = this.mSil.getRCSSRChannel(1);
        RCSSRMsgReqReceiver receiverSIM2 = new RCSSRMsgReqReceiver(1);
        this.mChannelSim2.registerRequestMsgReceiver(receiverSIM2);
    }

    public class RCSSRMsgReqReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        private int mPhoneId;

        public RCSSRMsgReqReceiver(int phoneId) {
            super(11, 15, 19, 24, 5);
            this.mPhoneId = phoneId;
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            if (ImsSRMIResponse.this.getchannel(this.mPhoneId) != null) {
                Log.i(ImsSRMIResponse.TAG, "RCSSRMsgReqReceiver chennel: " + ImsSRMIResponse.this.getchannel(this.mPhoneId).getName() + " RCSSRMsgReqReceiver recieve the message: " + msgId);
            }
            switch (msgId) {
                case 5:
                    ImsSRMIResponse.this.responsetUceCapabilities(this.mPhoneId, msgId);
                    break;
                case 7:
                    ImsSRMIResponse.this.responseSendSipMessage(this.mPhoneId, msgId);
                    break;
                case 11:
                    ImsSRMIResponse.this.responseOptionsCapability(this.mPhoneId, msgId);
                    break;
                case 15:
                case 19:
                    ImsSRMIResponse.this.responsePublishAndSubscribe(this.mPhoneId, msgId);
                    break;
                case 24:
                    ImsSRMIResponse.this.responsebootstrapAuthentication(this.mPhoneId, msgId);
                    break;
                default:
                    Log.i(ImsSRMIResponse.TAG, "Unexpected msgId: " + msgId);
                    break;
            }
        }
    }

    public void responseSendSipMessage(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            int serial = channel.getIntExtra(msgId, 16);
            SRMIRequest sr = this.mSil.processResponse(serial);
            if (sr == null) {
                Log.d(TAG, "SRMIRequest is null, serialid: " + serial);
            } else {
                String[] response = {" " + channel.getIntExtra(msgId, 8), " " + channel.getStringExtra(msgId, 13), " " + channel.getInt8Extra(msgId, 15)};
                sendMessageResponse(sr.mResult, response);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to responseSendSipMessage as ex: " + e.toString());
        }
    }

    public void responseOptionsCapability(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            int serial = channel.getIntExtra(msgId, 16);
            SRMIRequest sr = this.mSil.processResponse(serial);
            if (sr == null) {
                Log.d(TAG, "SRMIRequest is null, serialid: " + serial);
            } else {
                OptionsResult optionsResult = getOptionsResult(channel, msgId);
                sendMessageResponse(sr.mResult, optionsResult);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to responseOptionsCapability as ex: " + e.toString());
        }
    }

    public void responsePublishAndSubscribe(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            int serial = channel.getIntExtra(msgId, 16);
            SRMIRequest sr = this.mSil.processResponse(serial);
            if (sr == null) {
                Log.d(TAG, "SRMIRequest is null, serialid: " + serial);
            } else {
                PublishAndSubscribeResult ret = getPublishAndSubscribeResult(channel, msgId);
                sendMessageResponse(sr.mResult, ret);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to responsePublishAndSubscribe as ex: " + e.toString());
        }
    }

    public void responsebootstrapAuthentication(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            int serial = channel.getIntExtra(msgId, 16);
            SRMIRequest sr = this.mSil.processResponse(serial);
            if (sr == null) {
                Log.d(TAG, "SRMIRequest is null, serialid: " + serial);
            } else {
                GbaAuthResult mGbaAuthResult = getGbaAuthResult(channel, msgId);
                sendMessageResponse(sr.mResult, mGbaAuthResult);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to responsebootstrapAuthentication as ex: " + e.toString());
        }
    }

    public void responsetUceCapabilities(int phoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel channel = getchannel(phoneId);
        if (channel == null) {
            return;
        }
        try {
            int serial = channel.getIntExtra(msgId, 16);
            SRMIRequest sr = this.mSil.processResponse(serial);
            if (sr != null) {
                ArrayList<String> radioTechs = this.mSil.splitString(channel.getStringExtra(msgId, 6), ";");
                ArrayList<String> capabilities = this.mSil.splitString(channel.getStringExtra(msgId, 5), ";");
                ArrayList<String> reasons = this.mSil.splitString(channel.getStringExtra(msgId, 7), ";");
                if (radioTechs != null && capabilities != null && reasons != null) {
                    if (radioTechs.size() == capabilities.size() && radioTechs.size() == reasons.size()) {
                        ArrayList<SetUceCapabilitiesResult> results = new ArrayList<>(radioTechs.size());
                        for (int i = 0; i < radioTechs.size(); i++) {
                            SetUceCapabilitiesResult result = new SetUceCapabilitiesResult(Integer.valueOf(radioTechs.get(i)).intValue(), Integer.valueOf(capabilities.get(i)).intValue(), Integer.valueOf(reasons.get(i)).intValue());
                            results.add(result);
                        }
                        sendMessageResponse(sr.mResult, results);
                    } else {
                        Log.i(TAG, "responsetUceCapabilities failed to get data: radioTechs size: " + radioTechs.size() + " capabilities size: " + capabilities.size() + " reasons size: " + reasons.size());
                    }
                    return;
                }
                Log.d(TAG, "radioTechs, capabilities or reasons is null!");
                return;
            }
            Log.d(TAG, "SRMIRequest is null, serialid: " + serial);
        } catch (Exception e) {
            Log.e(TAG, "Failed to responsetUceCapabilities as ex: " + e.toString());
        }
    }

    private OptionsResult getOptionsResult(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            int errorCode = channel.getInt8Extra(msgId, 19);
            int sipCode = channel.getInt8Extra(msgId, 20);
            String sipReason = channel.getStringExtra(msgId, 21);
            String uceCaps = channel.getStringExtra(msgId, 19);
            ArrayList<String> uceCapsArray = this.mSil.splitString(uceCaps, ";");
            OptionsResult optionsResult = new OptionsResult(errorCode, sipCode, sipReason, uceCapsArray);
            return optionsResult;
        } catch (Exception e) {
            Log.e(TAG, "Failed to get values from getOptionsResult as ex: " + e.toString());
            return null;
        }
    }

    private PublishAndSubscribeResult getPublishAndSubscribeResult(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            int errorCode = channel.getInt8Extra(msgId, 19);
            int sipCode = channel.getInt8Extra(msgId, 20);
            String sipReason = channel.getStringExtra(msgId, 21);
            int headerCause = getReasonHeaderCause(channel, msgId);
            String headerText = getReasonHeaderText(channel, msgId);
            PublishAndSubscribeResult ret = new PublishAndSubscribeResult(errorCode, sipCode, sipReason, headerCause, headerText);
            return ret;
        } catch (Exception e) {
            Log.e(TAG, "Failed to get values from getPublishAndSubscribeResult as ex: " + e.toString());
            return null;
        }
    }

    private int getReasonHeaderCause(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            return channel.getIntExtra(msgId, 22);
        } catch (Exception e) {
            Log.e(TAG, "Failed to get values from getReasonHeaderCause: " + e.toString());
            return -1;
        }
    }

    private String getReasonHeaderText(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            return channel.getStringExtra(msgId, 23);
        } catch (Exception e) {
            Log.e(TAG, "Failed to get values from getReasonHeaderText: " + e.toString());
            return null;
        }
    }

    private GbaAuthResult getGbaAuthResult(SrmiServiceProxy.SrmiChannel channel, int msgId) {
        try {
            int token = channel.getIntExtra(msgId, 36);
            int errorCode = channel.getIntExtra(msgId, 37);
            String gbakey = channel.getStringExtra(msgId, 38);
            if (gbakey == null) {
                gbakey = "";
            }
            byte[] gbakeyByte = gbakey.getBytes();
            String btid = channel.getStringExtra(msgId, 39);
            GbaAuthResult ret = new GbaAuthResult(token, errorCode, gbakeyByte, btid);
            return ret;
        } catch (Exception e) {
            Log.e(TAG, "Failed to get values from getGbaAuthResult as ex: " + e.toString());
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

    public static void sendMessageResponse(Message msg, Object ret) {
        if (msg != null) {
            AsyncResult.forMessage(msg, ret, (Throwable) null);
            msg.sendToTarget();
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
}
