package com.android.imsstack.imsservice.mmtel;

import android.telephony.ims.stub.ImsSmsImplBase;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.imsservice.mmtel.sms.SmsTransferLayer;
import com.android.imsstack.imsservice.mmtel.sms.SmsUtils;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;

/* JADX INFO: loaded from: classes.dex */
public final class ImsSmsImpl extends ImsSmsImplBase {
    private final ImsCallContext mCallContext;
    private final Object mLock;
    private boolean mReady;
    private String mScAddress;
    private SmsTransferLayer mSmsTL;
    private final SmsTLListenerProxy mSmsTLListener;

    public ImsSmsImpl(ImsCallContext imsCallContext) {
        this.mSmsTL = null;
        this.mScAddress = null;
        this.mSmsTLListener = new SmsTLListenerProxy();
        this.mReady = false;
        this.mLock = new Object();
        this.mCallContext = imsCallContext;
        init();
    }

    public ImsSmsImpl(ImsCallContext imsCallContext, SmsTransferLayer smsTransferLayer, String str) {
        this.mSmsTL = null;
        this.mScAddress = null;
        SmsTLListenerProxy smsTLListenerProxy = new SmsTLListenerProxy();
        this.mSmsTLListener = smsTLListenerProxy;
        this.mReady = false;
        this.mLock = new Object();
        this.mCallContext = imsCallContext;
        this.mScAddress = str;
        this.mSmsTL = smsTransferLayer;
        if (smsTransferLayer != null) {
            smsTransferLayer.setListener(smsTLListenerProxy);
        }
    }

    public void dispose() {
        clear();
    }

    public void init() {
        if (this.mSmsTL == null) {
            log("init");
            SmsTransferLayer smsTransferLayer = new SmsTransferLayer(this.mCallContext);
            this.mSmsTL = smsTransferLayer;
            smsTransferLayer.setListener(this.mSmsTLListener);
        }
        onReady();
    }

    public void clear() {
        synchronized (this.mLock) {
            try {
                this.mReady = false;
                if (this.mSmsTL != null) {
                    log("clear");
                    this.mSmsTL.setListener(null);
                    this.mSmsTL.clear();
                    this.mSmsTL = null;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void onMemoryAvailable(int i) {
        log("SMMA token = " + i);
        if (!this.mReady) {
            throw new RuntimeException("Sms Not Ready!");
        }
        try {
            if (this.mScAddress == null) {
                this.mScAddress = ((SystemServiceProxy.SmsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.SmsManagerProxy.class)).getSmscAddress();
            }
            log("SMMA smsc = " + this.mScAddress);
            this.mSmsTL.sendMemoryAvailabilityNotification(i, this.mScAddress);
        } catch (RuntimeException e) {
            loge("onMemoryAvailable :: Can not send smma: " + e.getMessage());
        }
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    public void sendSms(int i, int i2, String str, String str2, boolean z, byte[] bArr) {
        int i3;
        int i4;
        ImsSmsImpl imsSmsImpl;
        log("sendSms: token = " + i + " format = " + str + " smsc = " + str2 + " isRetry = " + z);
        synchronized (this.mLock) {
            boolean z2 = true;
            int i5 = 1;
            if (this.mReady) {
                i3 = i2;
                i4 = i;
                imsSmsImpl = this;
                SmsTransferLayer smsTransferLayer = imsSmsImpl.mSmsTL;
                if (smsTransferLayer != null) {
                    try {
                        if (!str.equals("3gpp")) {
                            if (!str.equals("3gpp2")) {
                                loge("Invalid SMS Format");
                                imsSmsImpl.onSendSmsResultError(i4, i3, 2, 14, -1);
                                return;
                            }
                            i5 = 2;
                        }
                        if (bArr == null) {
                            loge("Pdu is null");
                            imsSmsImpl.onSendSmsResultError(i4, i3, 2, 3, -1);
                            return;
                        }
                        if (str2 == null || str2.length() == 0) {
                            loge("Smsc is null");
                            imsSmsImpl.onSendSmsResultError(i4, i3, 2, 19, -1);
                            return;
                        }
                        int iSendMoTPdu = smsTransferLayer.sendMoTPdu(i4, i5, i3, str2, bArr, z);
                        if (iSendMoTPdu == 8) {
                            loge("Can not send sms - Invalid smsc");
                            imsSmsImpl.onSendSmsResultError(i4, i3, 2, 19, -1);
                            return;
                        } else if (iSendMoTPdu == 5) {
                            loge("Can not send sms - Encoding Failed");
                            imsSmsImpl.onSendSmsResultError(i4, i3, 2, 18, -1);
                            return;
                        } else {
                            if (iSendMoTPdu == 4) {
                                loge("Can not send sms - Failure from MtsController");
                                imsSmsImpl.onSendSmsResultError(i4, i3, 2, 1, -1);
                                return;
                            }
                            return;
                        }
                    } catch (RuntimeException e) {
                        loge("sendSms failed: " + e.getMessage());
                        return;
                    }
                }
            } else {
                i3 = i2;
                i4 = i;
                imsSmsImpl = this;
            }
            StringBuilder sb = new StringBuilder("sendSms failed: mReady=");
            sb.append(imsSmsImpl.mReady);
            sb.append(", mSmsTL is null: ");
            if (imsSmsImpl.mSmsTL != null) {
                z2 = false;
            }
            sb.append(z2);
            loge(sb.toString());
            imsSmsImpl.onSendSmsResultError(i4, i3, 3, 1, -1);
        }
    }

    public void acknowledgeSms(int i, int i2, int i3) {
        acknowledgeSms(i, i2, i3, null);
    }

    public void acknowledgeSms(int i, int i2, int i3, byte[] bArr) {
        log("acknowledgeSms: token = " + i + " messageRef = " + i2 + " result = " + i3);
        if (!this.mReady) {
            throw new RuntimeException("Sms Not Ready!");
        }
        try {
            if (this.mSmsTL.sendReportTPdu(i, i2, i3, bArr) != 0) {
                loge("Sending Acknowledge Failed");
            }
        } catch (RuntimeException e) {
            loge("acknowledgeSmsWithPdu Failed: " + e.getMessage());
        }
    }

    public void acknowledgeSmsReport(int i, int i2, int i3) {
        log("acknowledgeSmsReport: token = " + i + " messageRef = " + i2 + " result = " + i3);
        if (!this.mReady) {
            throw new RuntimeException("Sms Not Ready!");
        }
        try {
            if (this.mSmsTL.sendReportTPdu(i, i2, i3, null) != 0) {
                loge("Sending Acknowledge Failed");
            }
        } catch (RuntimeException e) {
            loge("acknowledgeSmsReport Failed: " + e.getMessage());
        }
    }

    public void onReady() {
        synchronized (this.mLock) {
            this.mReady = true;
            log("Sms Ready");
        }
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("Sms:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.decreaseIndent();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[GII-ImsSmsImpl]" + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[GII-ImsSmsImpl]" + str);
    }

    class SmsTLListenerProxy implements SmsTransferLayer.Listener {
        private SmsTLListenerProxy() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.sms.SmsTransferLayer.Listener
        public void notifySmsResult(int i, int i2, int i3, int i4, int i5) {
            ImsSmsImpl.log("notifySmsResult: token = " + i + " TP message Reference = " + i2 + " result = " + i3 + " reason =  cause = " + i5);
            ImsSmsImpl imsSmsImpl = ImsSmsImpl.this;
            try {
                if (i3 == 1) {
                    imsSmsImpl.onSendSmsResultSuccess(i, i2);
                } else {
                    imsSmsImpl.onSendSmsResultError(i, i2, i3, i4, i5);
                }
            } catch (RuntimeException e) {
                ImsSmsImpl.loge("notifySmsResult Failed: " + e.getMessage());
            }
        }

        @Override // com.android.imsstack.imsservice.mmtel.sms.SmsTransferLayer.Listener
        public int notifySmsReceived(int i, int i2, int i3, byte[] bArr) {
            ImsSmsImpl.log("notifySmsReceived: format = " + i2 + " token = " + i + " messageType = " + i3);
            try {
                int i4 = bArr[2] & 255;
                if (i3 == 103) {
                    ImsSmsImpl.this.onSmsReceived(i, SmsUtils.getFormatString(i2), bArr);
                    return 0;
                }
                if (i3 == 105) {
                    ImsSmsImpl.this.onSmsStatusReportReceived(i, SmsUtils.getFormatString(i2), bArr);
                    return 0;
                }
                ImsSmsImpl.loge("Invalid Message Type");
                return ImsSmsImpl.this.mSmsTL.sendReportTPdu(i, i4, 4, null);
            } catch (RuntimeException e) {
                ImsSmsImpl.loge("notifySmsReceived Failed : " + e.getMessage());
                return 1;
            }
        }

        @Override // com.android.imsstack.imsservice.mmtel.sms.SmsTransferLayer.Listener
        public void notifyMemoryAvailableResult(int i, int i2, int i3) {
            ImsSmsImpl.log("notifyMemoryAvailableResult: token = " + i + " result = " + i2 + " cause = " + i3);
            try {
                ImsSmsImpl.this.onMemoryAvailableResult(i, i2, i3);
            } catch (RuntimeException e) {
                ImsSmsImpl.loge("notifyMemoryAvailableResult error: " + e.getMessage());
            }
        }
    }
}
