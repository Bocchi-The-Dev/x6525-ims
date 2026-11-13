package com.android.imsstack.enabler.mtc;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import androidx.core.view.RoundedCornerCompat$$ExternalSyntheticBUOutline0;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.imsservice.mmtel.ut.UtFactory;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.util.ImsLog;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber$PhoneNumber;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class MtcTerminalBasedSupplementaryServiceNotifier {
    private MtcApp.MtcAppHandler mMtcAppHandler;
    private final int mSlotId;
    private final TbssHandler mTbssHandler;
    private final MmtelFeatureListener mMmtelFeatureListener = new MmtelFeatureListener();
    private final SscConfigChangeListener mSscConfigChangeListener = new SscConfigChangeListener();
    private final PermanentSuppInfo mTbSuppInfo = new PermanentSuppInfo();
    private final PermanentSuppInfo mTbOutgoingCallBarringInfo = new PermanentSuppInfo();

    public MtcTerminalBasedSupplementaryServiceNotifier(int i, Looper looper) {
        this.mSlotId = i;
        this.mTbssHandler = new TbssHandler(looper);
    }

    public void init() {
        log("init");
        MmTelFeatureRegistry mmTelFeatureRegistry = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeatureRegistry();
        if (mmTelFeatureRegistry != null) {
            mmTelFeatureRegistry.addListener(this.mMmtelFeatureListener);
        }
        IUtInterface utInterface = UtFactory.getInstance().getUtInterface(this.mSlotId);
        if (utInterface == null) {
            return;
        }
        utInterface.addTbSscChangeListener(this.mSscConfigChangeListener);
    }

    public void deinit() {
        log("deinit");
        MmTelFeatureRegistry mmTelFeatureRegistry = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeatureRegistry();
        if (mmTelFeatureRegistry != null) {
            mmTelFeatureRegistry.removeListener(this.mMmtelFeatureListener);
        }
        IUtInterface utInterface = UtFactory.getInstance().getUtInterface(this.mSlotId);
        if (utInterface != null) {
            utInterface.removeTbSscChangeListener(this.mSscConfigChangeListener);
        }
    }

    public void notifyInfo() {
        if (this.mMtcAppHandler == null || this.mTbSuppInfo.getServicesSize() == 0) {
            return;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1006);
        this.mTbSuppInfo.writeToParcel(parcelObtain, 1);
        Message.obtain(this.mMtcAppHandler, 2, parcelObtain).sendToTarget();
        this.mTbSuppInfo.getServices().clear();
    }

    public void setHandler(MtcApp.MtcAppHandler mtcAppHandler) {
        this.mMtcAppHandler = mtcAppHandler;
    }

    public boolean isOutgoingCallBarringActivated(int i, String str) {
        if (i == 2 || i == 4) {
            return isOutgoingBarringActivatedByCallType(3, 5, str);
        }
        return isOutgoingBarringActivatedByCallType(2, 4, str);
    }

    private boolean isOutgoingBarringActivatedByCallType(int i, int i2, String str) {
        if (isOutgoingBarringActivated(i)) {
            return true;
        }
        return isInternationalCall(str) && isOutgoingBarringActivated(i2);
    }

    private boolean isOutgoingBarringActivated(int i) {
        SuppServiceUtils.SuppService service = this.mTbOutgoingCallBarringInfo.getService(i);
        return service != null && service.boolValue;
    }

    private boolean isInternationalCall(String str) {
        if (!str.startsWith("+")) {
            return false;
        }
        String networkCountryIso = getNetworkCountryIso();
        if (networkCountryIso.isEmpty()) {
            log("Network country is unknown, can't determine if call is international.");
            return false;
        }
        try {
            PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
            Phonenumber$PhoneNumber phonenumber$PhoneNumber = phoneNumberUtil.parse(str, networkCountryIso);
            String regionCodeForNumber = phoneNumberUtil.getRegionCodeForNumber(phonenumber$PhoneNumber);
            if (!phoneNumberUtil.isValidNumberForRegion(phonenumber$PhoneNumber, regionCodeForNumber)) {
                log("Invalid number: ".concat(str));
                return false;
            }
            log("Checking number: " + str + ", network country: " + networkCountryIso + ", number region: " + regionCodeForNumber);
            return !networkCountryIso.equals(regionCodeForNumber);
        } catch (NumberParseException e) {
            ImsLog.e(this, this.mSlotId, "Error parsing phone number : callee " + e.toString());
            return false;
        }
    }

    private String getNetworkCountryIso() {
        String networkCountryIso;
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null && (networkCountryIso = telephonyInterface.getNetworkCountryIso()) != null && !networkCountryIso.isEmpty()) {
            StringBuilder sb = new StringBuilder("Network country : ");
            Locale locale = Locale.ROOT;
            sb.append(networkCountryIso.toUpperCase(locale));
            log(sb.toString());
            return networkCountryIso.toUpperCase(locale);
        }
        log("Could not determine device network country.");
        return "";
    }

    void sendMessageToTbssHandler(int i, Object obj) {
        Message.obtain(this.mTbssHandler, i, obj).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTbssInfo(int i, Object obj) {
        PermanentSuppInfo permanentSuppInfo;
        if (i == 2 || i == 4 || i == 3 || i == 5) {
            permanentSuppInfo = this.mTbOutgoingCallBarringInfo;
        } else {
            permanentSuppInfo = this.mTbSuppInfo;
        }
        if (obj instanceof Integer) {
            permanentSuppInfo.addServiceInt(i, ((Integer) obj).intValue());
        } else if (obj instanceof Boolean) {
            permanentSuppInfo.addServiceBool(i, ((Boolean) obj).booleanValue());
        } else if (obj instanceof String) {
            permanentSuppInfo.addServiceStr(i, String.valueOf(obj));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getTbcbType(int i, int i2) {
        if (i2 == 1) {
            switch (i) {
                case 1:
                    return 8;
                case 2:
                    return 2;
                case 3:
                    return 4;
                case 4:
                    return 6;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    return 10;
                case 6:
                    return 12;
                default:
                    RoundedCornerCompat$$ExternalSyntheticBUOutline0.m("Unsupported condition: ", i);
                    return 0;
            }
        }
        if (i2 == 80) {
            switch (i) {
                case 1:
                    return 9;
                case 2:
                    return 3;
                case 3:
                    return 5;
                case 4:
                    return 7;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    return 11;
                case 6:
                    return 13;
                default:
                    RoundedCornerCompat$$ExternalSyntheticBUOutline0.m("Unsupported condition: ", i);
                    return 0;
            }
        }
        RoundedCornerCompat$$ExternalSyntheticBUOutline0.m("Unsupported service class: ", i2);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    public class MmtelFeatureListener implements MmTelFeatureRegistry.Listener {
        protected MmtelFeatureListener() {
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.Listener
        public void onTerminalBasedCallWaitingStatusChanged() {
            MmTelFeatureRegistry mmTelFeatureRegistry = ImsServiceRegistry.getInstance(MtcTerminalBasedSupplementaryServiceNotifier.this.mSlotId).getMmTelFeatureRegistry();
            if (mmTelFeatureRegistry != null) {
                Message.obtain(MtcTerminalBasedSupplementaryServiceNotifier.this.mTbssHandler, 1, Boolean.valueOf(mmTelFeatureRegistry.isTerminalBasedCallWaitingEnabled())).sendToTarget();
            }
        }
    }

    class SscConfigChangeListener implements IUtInterface.TerminalBasedSupplementaryServiceConfigurationChangeListener {
        private SscConfigChangeListener() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface.TerminalBasedSupplementaryServiceConfigurationChangeListener
        public void onSupplementaryServiceConfigurationChanged(List list) {
            Message.obtain(MtcTerminalBasedSupplementaryServiceNotifier.this.mTbssHandler, 2, list).sendToTarget();
        }
    }

    class TbssHandler extends Handler {
        TbssHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 1) {
                MtcTerminalBasedSupplementaryServiceNotifier.log("MSG_ON_TBCW_CHANGED");
                MtcTerminalBasedSupplementaryServiceNotifier.this.updateTbssInfo(0, message.obj);
            } else if (i == 2) {
                MtcTerminalBasedSupplementaryServiceNotifier.log("MSG_ON_TBTIR_TBCB_CHANGED");
                Object obj = message.obj;
                if (!(obj instanceof List)) {
                    ImsLog.e(this, MtcTerminalBasedSupplementaryServiceNotifier.this.mSlotId, "Invalid object type for MSG_ON_TBTIR_TBCB_CHANGED: " + message.obj);
                } else {
                    for (Object obj2 : (List) obj) {
                        if (obj2 instanceof IUtInterface.SupplementaryServiceConfiguration) {
                            IUtInterface.SupplementaryServiceConfiguration supplementaryServiceConfiguration = (IUtInterface.SupplementaryServiceConfiguration) obj2;
                            if (supplementaryServiceConfiguration.getType() == 4) {
                                MtcTerminalBasedSupplementaryServiceNotifier.this.updateTbssInfo(1, Boolean.valueOf(supplementaryServiceConfiguration.getStatus() == 1));
                            } else if (supplementaryServiceConfiguration.getType() == 0) {
                                try {
                                    MtcTerminalBasedSupplementaryServiceNotifier mtcTerminalBasedSupplementaryServiceNotifier = MtcTerminalBasedSupplementaryServiceNotifier.this;
                                    mtcTerminalBasedSupplementaryServiceNotifier.updateTbssInfo(mtcTerminalBasedSupplementaryServiceNotifier.getTbcbType(((IUtInterface.CbData) supplementaryServiceConfiguration).getCondition(), ((IUtInterface.CbData) supplementaryServiceConfiguration).getServiceClass()), Boolean.valueOf(supplementaryServiceConfiguration.getStatus() == 1));
                                } catch (IllegalArgumentException e) {
                                    MtcTerminalBasedSupplementaryServiceNotifier.log("Invalid TBCB condition or service class: " + e.getMessage());
                                }
                            }
                        }
                    }
                }
            }
            MtcTerminalBasedSupplementaryServiceNotifier.this.notifyInfo();
        }
    }
}
