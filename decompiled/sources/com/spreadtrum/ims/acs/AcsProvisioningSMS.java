package com.spreadtrum.ims.acs;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Random;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class AcsProvisioningSMS {
    private static final String LOG_TAG = "AcsProvisioningSMS";
    private static final String OTP_SMS_ENCODING_FORMAT = "UCS2";
    private final Context mContext;
    private AcsProvisioningManager mManager;
    private BroadcastReceiver mOtpSmsReceiver;

    public AcsProvisioningSMS(AcsProvisioningManager provisioningManager, Context context) {
        this.mManager = provisioningManager;
        this.mContext = context;
    }

    protected static String generateSmsPortForProvisioning() {
        return String.valueOf(new Random().nextInt(40000 - 10000) + 10000);
    }

    public void registerSmsProvisioningReceiver(String smsPort, final String requestUri) {
        unregisterSmsProvisioningReceiver();
        log("Registering SMS provider receiver in port: ".concat(smsPort));
        this.mOtpSmsReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.acs.AcsProvisioningSMS.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context ctx, final Intent intent) {
                AcsProvisioningSMS.this.mManager.scheduleProvisioningOperation(new Runnable() { // from class: com.spreadtrum.ims.acs.AcsProvisioningSMS.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Bundle bundle;
                        try {
                            String action = intent.getAction();
                            AcsProvisioningSMS.this.log("SMS provider receiver - Received broadcast: " + action);
                            if (!"android.intent.action.DATA_SMS_RECEIVED".equals(action) || (bundle = intent.getExtras()) == null) {
                                return;
                            }
                            Object[] pdus = (Object[]) bundle.get(AcsProvisioningManager.PDUS);
                            if (pdus != null && pdus.length != 0) {
                                AcsProvisioningSMS.this.log("Receiving binary SMS");
                                SmsMessage[] msgs = new SmsMessage[pdus.length];
                                byte[] smsBuffer = new byte[0];
                                for (int i = 0; i < msgs.length; i++) {
                                    msgs[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
                                    byte[] data = msgs[i].getUserData();
                                    byte[] smsBufferTemp = new byte[smsBuffer.length + data.length];
                                    System.arraycopy(smsBuffer, 0, smsBufferTemp, 0, smsBuffer.length);
                                    System.arraycopy(data, 0, smsBufferTemp, smsBuffer.length, data.length);
                                    smsBuffer = smsBufferTemp;
                                }
                                String smsData = new String(smsBuffer, AcsProvisioningSMS.OTP_SMS_ENCODING_FORMAT);
                                AcsProvisioningSMS.this.log("Binary SMS received with :".concat(smsData));
                                AcsProvisioningSMS.this.mManager.updateConfigWithOTP(smsData, requestUri);
                                AcsProvisioningSMS.this.unregisterSmsProvisioningReceiver();
                                return;
                            }
                            AcsProvisioningSMS.this.log("Bundle contains no raw PDUs");
                        } catch (UnsupportedEncodingException e) {
                            AcsProvisioningSMS.this.log("'UCS2'format not supported for requestUri : " + requestUri + e);
                        } catch (IOException e2) {
                            AcsProvisioningSMS.this.log("Failed to update Config with OTP for requestUri : " + requestUri + ", Message=" + e2.getMessage());
                            if (AcsProvisioningSMS.this.mManager.isFirstProvisioningAfterBoot()) {
                                AcsProvisioningSMS.this.mManager.provisioningFails();
                                AcsProvisioningSMS.this.mManager.retry();
                            }
                        } catch (RuntimeException e3) {
                            AcsProvisioningSMS.this.log("Failed to update Config with OTP for requestUri : " + requestUri + e3);
                        }
                    }
                });
            }
        };
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.DATA_SMS_RECEIVED");
        intentFilter.addDataScheme("sms");
        intentFilter.addDataAuthority("*", smsPort);
        intentFilter.setPriority(1000);
        this.mContext.registerReceiver(this.mOtpSmsReceiver, intentFilter);
    }

    public void unregisterSmsProvisioningReceiver() {
        if (this.mOtpSmsReceiver == null) {
            return;
        }
        log("Unregistering SMS provider receiver");
        try {
            this.mContext.unregisterReceiver(this.mOtpSmsReceiver);
        } catch (IllegalArgumentException e) {
        }
        this.mOtpSmsReceiver = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String info) {
        Log.i(LOG_TAG, info);
    }
}
