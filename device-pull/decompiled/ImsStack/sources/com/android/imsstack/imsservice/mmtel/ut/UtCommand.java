package com.android.imsstack.imsservice.mmtel.ut;

import android.telephony.ims.ImsReasonInfo;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.Usat$CallControlCommandResponse;
import com.android.imsstack.core.agents.Usat$CommandResponse;
import com.android.imsstack.core.agents.Usat$Listener;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.ssc.SscServiceClassUtil;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtListener;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;

/* JADX INFO: loaded from: classes.dex */
public final class UtCommand {
    private static final boolean DBG = ImsLog.isDebuggable();
    private final int mAction;
    private String[] mBarringList;
    private int mClirMode;
    private int mColrPresentation;
    private final int mCommand;
    private int mCondition;
    private final IBaseContext mContext;
    private boolean mEnable;
    private final IUtListener mListener;
    private int mNoReplyTimer;
    private String mPassword;
    private int mServiceClass;
    private String mTargetNumber;
    private final int mTransactionId;

    private UtCommand(IBaseContext iBaseContext, int i, int i2, int i3, IUtListener iUtListener) {
        this.mCondition = -1;
        this.mServiceClass = 0;
        this.mNoReplyTimer = 0;
        this.mTargetNumber = null;
        this.mPassword = null;
        this.mBarringList = null;
        this.mEnable = false;
        this.mClirMode = 0;
        this.mColrPresentation = -1;
        this.mContext = iBaseContext;
        this.mTransactionId = i;
        this.mCommand = i2;
        this.mAction = i3;
        this.mListener = iUtListener;
    }

    public void startTransaction() {
        UsatInterface usatInterface = this.mContext.getUsatInterface();
        if (usatInterface != null && usatInterface.isServiceAvailable(29)) {
            startCallControl(usatInterface);
        } else {
            doUtTransaction();
        }
    }

    private void startCallControl(UsatInterface usatInterface) {
        usatInterface.sendCommand(usatInterface.createCallControlCommand(2, convertToDialString(), getNetworkTypeForUsat(), -1, new Usat$Listener() { // from class: com.android.imsstack.imsservice.mmtel.ut.UtCommand.1
            @Override // com.android.imsstack.core.agents.Usat$Listener
            public void onCommandResponse(Usat$CommandResponse usat$CommandResponse) {
                if (usat$CommandResponse.getResult() == 1) {
                    UtCommand.this.handleUsatNotAllowed();
                    return;
                }
                int result = usat$CommandResponse.getResult();
                UtCommand utCommand = UtCommand.this;
                if (result == 2) {
                    utCommand.handleUsatAllowedWithModification(usat$CommandResponse);
                } else {
                    utCommand.handleUsatAllowed();
                }
            }
        }));
    }

    private void doUtTransaction() {
        log("doUtTransaction()");
        IUtInterface utInterface = UtFactory.getInstance().getUtInterface(this.mContext.getSlotId());
        if (utInterface == null) {
            sendFailResponse(802, null);
        }
        boolean zIsValid = SscServiceClassUtil.isValid(this.mServiceClass);
        int i = this.mServiceClass;
        if (!zIsValid) {
            log("invalid service class : " + i);
            sendFailResponse(803, null);
            return;
        }
        int iRemoveInvalidServiceClass = SscServiceClassUtil.removeInvalidServiceClass(i);
        this.mServiceClass = iRemoveInvalidServiceClass;
        int i2 = this.mAction;
        int i3 = this.mCommand;
        if (i2 == 5) {
            switch (i3) {
                case 0:
                    utInterface.queryCallBarringForServiceClass(this.mTransactionId, this.mCondition, iRemoveInvalidServiceClass);
                    break;
                case 1:
                    utInterface.queryCallForward(this.mTransactionId, this.mCondition, this.mTargetNumber);
                    break;
                case 2:
                    utInterface.queryCallWaiting(this.mTransactionId);
                    break;
                case 3:
                    utInterface.queryCLIR(this.mTransactionId);
                    break;
                case 4:
                    utInterface.queryCLIP(this.mTransactionId);
                    break;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    utInterface.queryCOLR(this.mTransactionId);
                    break;
                case 6:
                    utInterface.queryCOLP(this.mTransactionId);
                    break;
            }
        }
        switch (i3) {
            case 0:
                utInterface.updateCallBarringWithPassword(this.mTransactionId, this.mCondition, i2, this.mBarringList, iRemoveInvalidServiceClass, this.mPassword);
                break;
            case 1:
                utInterface.updateCallForward(this.mTransactionId, i2, this.mCondition, this.mTargetNumber, iRemoveInvalidServiceClass, this.mNoReplyTimer);
                break;
            case 2:
                utInterface.updateCallWaiting(this.mTransactionId, this.mEnable, iRemoveInvalidServiceClass);
                break;
            case 3:
                utInterface.updateCLIR(this.mTransactionId, this.mClirMode);
                break;
            case 4:
                utInterface.updateCLIP(this.mTransactionId, this.mEnable);
                break;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                utInterface.updateCOLR(this.mTransactionId, this.mColrPresentation);
                break;
            case 6:
                utInterface.updateCOLP(this.mTransactionId, this.mEnable);
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUsatAllowed() {
        if (DBG) {
            log("Transaction ID : " + this.mTransactionId + " allowed by UICC");
        }
        doUtTransaction();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUsatNotAllowed() {
        if (DBG) {
            log("Transaction " + this.mTransactionId + " not allowed by UICC");
        }
        sendFailResponse(803, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUsatAllowedWithModification(Usat$CommandResponse usat$CommandResponse) {
        Usat$CallControlCommandResponse usat$CallControlCommandResponse = (Usat$CallControlCommandResponse) usat$CommandResponse;
        int ccType = usat$CallControlCommandResponse.getCcType();
        String dialedString = usat$CallControlCommandResponse.getDialedString();
        if (DBG) {
            log("Transaction " + this.mTransactionId + " modified to CC : " + ccType + " and dial string : " + dialedString);
        }
        if (ImsUtils.hasWildValueForDialString(dialedString)) {
            sendFailResponse(803, null);
            return;
        }
        if (ccType == 1) {
            if (usat$CallControlCommandResponse.getMediaType() == 1) {
                sendFailResponse(825, dialedString);
                return;
            } else {
                sendFailResponse(822, dialedString);
                return;
            }
        }
        if (ccType == 2) {
            sendFailResponse(824, dialedString);
        } else if (ccType == 3) {
            sendFailResponse(823, dialedString);
        } else {
            doUtTransaction();
        }
    }

    private void sendFailResponse(int i, String str) {
        if (this.mListener == null) {
            return;
        }
        ImsReasonInfo imsReasonInfo = new ImsReasonInfo(i, 0, str);
        int i2 = this.mAction;
        IUtListener iUtListener = this.mListener;
        if (i2 == 5) {
            iUtListener.utConfigurationQueryFailed(this.mTransactionId, imsReasonInfo);
        } else {
            iUtListener.utConfigurationUpdateFailed(this.mTransactionId, imsReasonInfo);
        }
    }

    private String convertToDialString() {
        int i = this.mCommand;
        switch (i) {
            case 0:
                int i2 = this.mAction;
                int i3 = this.mCondition;
                if (i2 == 5) {
                    return UtMmiConverter.getMmiCode(i, i2, i3);
                }
                return UtMmiConverter.getMmiCodeSiaSib(i, i2, i3, this.mPassword, this.mServiceClass);
            case 1:
                int i4 = this.mAction;
                int i5 = this.mCondition;
                if (i4 == 5) {
                    return UtMmiConverter.getMmiCode(i, i4, i5);
                }
                return UtMmiConverter.getMmiCodeSiaSibSic(i, i4, i5, this.mTargetNumber, this.mServiceClass, this.mNoReplyTimer);
            case 2:
                int i6 = this.mAction;
                if (i6 == 5) {
                    return UtMmiConverter.getMmiCode(i, i6);
                }
                return UtMmiConverter.getMmiCodeSia(i, i6, this.mServiceClass);
            case 3:
            case 4:
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
            case 6:
                return UtMmiConverter.getMmiCode(i, this.mAction);
            default:
                return null;
        }
    }

    private int getNetworkTypeForUsat() {
        IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mContext.getSlotId());
        int networkType = iDcNetWatcher != null ? iDcNetWatcher.getNetworkType() : 0;
        if (networkType == 0) {
            return 18;
        }
        return networkType;
    }

    public final class Builder {
        private final UtCommand mUtCommand;

        public Builder(IBaseContext iBaseContext, int i, int i2, int i3, IUtListener iUtListener) {
            this.mUtCommand = new UtCommand(iBaseContext, i, i2, i3, iUtListener);
        }

        public Builder setCondition(int i) {
            this.mUtCommand.mCondition = i;
            return this;
        }

        public Builder setServiceClass(int i) {
            this.mUtCommand.mServiceClass = i;
            return this;
        }

        public Builder setNoReplyTimer(int i) {
            this.mUtCommand.mNoReplyTimer = i;
            return this;
        }

        public Builder setTargetNumber(String str) {
            this.mUtCommand.mTargetNumber = str;
            return this;
        }

        public Builder setPassword(String str) {
            this.mUtCommand.mPassword = str;
            return this;
        }

        public Builder setBarringList(String[] strArr) {
            this.mUtCommand.mBarringList = strArr;
            return this;
        }

        public Builder setEnable(boolean z) {
            this.mUtCommand.mEnable = z;
            return this;
        }

        public Builder setClirMode(int i) {
            this.mUtCommand.mClirMode = i;
            return this;
        }

        public Builder setColrPresentation(int i) {
            this.mUtCommand.mColrPresentation = i;
            return this;
        }

        public UtCommand build() {
            return this.mUtCommand;
        }
    }

    private void log(String str) {
        ImsLog.d(this.mContext.getSlotId(), "[ISIL] " + str);
    }
}
