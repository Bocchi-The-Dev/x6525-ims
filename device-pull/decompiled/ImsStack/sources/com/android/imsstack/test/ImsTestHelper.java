package com.android.imsstack.test;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Parcel;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.enabler.aos.AosFactory;
import com.android.imsstack.enabler.aos.IAosRegistration;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.enabler.mtc.IncomingMtcCall;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.enabler.mtc.MtcApp;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.enabler.mtc.MtcJniProxy;
import com.android.imsstack.enabler.mtc.SuppInfo;
import com.android.imsstack.imsservice.mmtel.ImsCallApp;
import com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl;
import com.android.imsstack.imsservice.mmtel.ImsServiceManager;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class ImsTestHelper {
    private static ImsTestHelper sImsTestHelper;
    private static MtcCall sTempCall;
    private ImsTestHelperReceiver mReceiver;

    public static ImsTestHelper getInstance() {
        if (sImsTestHelper == null) {
            sImsTestHelper = new ImsTestHelper();
        }
        return sImsTestHelper;
    }

    public void init() {
        ImsLog.d("init");
        ImsTestHelperReceiver imsTestHelperReceiver = this.mReceiver;
        if (imsTestHelperReceiver != null) {
            imsTestHelperReceiver.unregister();
        }
        ImsTestHelperReceiver imsTestHelperReceiver2 = new ImsTestHelperReceiver();
        this.mReceiver = imsTestHelperReceiver2;
        imsTestHelperReceiver2.register();
    }

    public void cleanup() {
        ImsLog.d("cleanup");
        ImsTestHelperReceiver imsTestHelperReceiver = this.mReceiver;
        if (imsTestHelperReceiver != null) {
            imsTestHelperReceiver.unregister();
            this.mReceiver = null;
        }
    }

    public class ImsTestHelperReceiver extends BroadcastReceiver {
        protected ImsTestHelperReceiver() {
        }

        public void register() {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("com.android.imsstack.action.INTENT_AOS_TEST");
            intentFilter.addAction("com.android.imsstack.action.INTENT_SRVCC_TEST");
            intentFilter.addAction("com.android.imsstack.action.INTENT_MTC_TEST");
            intentFilter.addAction("com.android.imsstack.action.INTENT_QOS_TEST");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            try {
                String action = intent.getAction();
                ImsLog.d(ImsLog.lastSubString(action, "."));
                if (action.equals("com.android.imsstack.action.INTENT_AOS_TEST")) {
                    String stringExtra = intent.getStringExtra("event");
                    if ("capa".equalsIgnoreCase(stringExtra)) {
                        sendCapabilitiesChanged(intent.getIntExtra("slotid", 0), intent.getStringExtra("network"), intent.getStringExtra("voice"), intent.getStringExtra("video"), intent.getStringExtra("sms"), intent.getStringExtra("text"), intent.getStringExtra("call_composer"), intent.getStringExtra("call_composer_business_only"));
                    } else if ("vops".equalsIgnoreCase(stringExtra)) {
                        sendVopsChanged(intent.getIntExtra("state", 0));
                    }
                } else if (action.equals("com.android.imsstack.action.INTENT_SRVCC_TEST")) {
                    sendSrvccEvent(intent.getIntExtra("type", -1));
                } else if (action.equals("com.android.imsstack.action.INTENT_MTC_TEST")) {
                    sendMtcTestCommand(intent.getIntExtra("command", -1), intent.getIntExtra("slotid", 0), intent.getStringExtra("callee"), intent.getIntArrayExtra("extras"));
                } else if (action.equals("com.android.imsstack.action.INTENT_QOS_TEST")) {
                    sendQosChanged(intent.getIntExtra("call", -1), intent.getIntExtra("media", -1), intent.getStringExtra("ipaddress"), intent.getIntExtra("port", -1), intent.getIntExtra("result", -1));
                }
            } catch (Throwable th) {
                throw th;
            }
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r2v10 */
        /* JADX WARN: Type inference failed for: r2v11 */
        /* JADX WARN: Type inference failed for: r2v12 */
        /* JADX WARN: Type inference failed for: r2v26 */
        /* JADX WARN: Type inference failed for: r2v27 */
        /* JADX WARN: Type inference failed for: r2v28 */
        /* JADX WARN: Type inference failed for: r2v29 */
        /* JADX WARN: Type inference failed for: r2v30 */
        /* JADX WARN: Type inference failed for: r2v31 */
        private void sendCapabilitiesChanged(int i, String str, String str2, String str3, String str4, String str5, String str6, String str7) {
            ImsLog.d("sendCapabilitiesChanged :: slot id=" + i + ", network=" + str + ", voice=" + str2 + ", video=" + str3 + ", sms=" + str4 + ", text=" + str5 + ", call_composer=" + str6 + ", call_composer_business_only=" + str7);
            IAosRegistration aosRegistration = AosFactory.getInstance().getAosRegistration(i);
            String[] strArrSplit = str.split(",");
            String[] strArrSplit2 = str2.split(",");
            String[] strArrSplit3 = str3.split(",");
            String[] strArrSplit4 = str4.split(",");
            String[] strArrSplit5 = str5.split(",");
            String[] strArrSplit6 = str6.split(",");
            String[] strArrSplit7 = str7.split(",");
            IAosRegistration.CapabilityPairs capabilityPairs = new IAosRegistration.CapabilityPairs();
            for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                IAosRegistrationListener.NetworkType networkType = IAosRegistrationListener.NetworkType.NONE;
                if (strArrSplit[i2].equalsIgnoreCase("LTE")) {
                    networkType = IAosRegistrationListener.NetworkType.LTE;
                } else if (strArrSplit[i2].equalsIgnoreCase("NR")) {
                    networkType = IAosRegistrationListener.NetworkType.NR;
                } else if (strArrSplit[i2].equalsIgnoreCase("UTRAN")) {
                    networkType = IAosRegistrationListener.NetworkType.UTRAN;
                } else if (strArrSplit[i2].equalsIgnoreCase("IWLAN")) {
                    networkType = IAosRegistrationListener.NetworkType.IWLAN;
                }
                boolean zEquals = strArrSplit2[i2].equals("1");
                ?? r2 = zEquals;
                if (strArrSplit3[i2].equals("1")) {
                    r2 = (zEquals ? 1 : 0) | 2;
                }
                ?? r3 = r2;
                if (strArrSplit4[i2].equals("1")) {
                    r3 = (r2 == true ? 1 : 0) | 8;
                }
                ?? r4 = r3;
                if (strArrSplit5[i2].equals("1")) {
                    r4 = (r3 == true ? 1 : 0) | 2048;
                }
                int i3 = r4;
                if (strArrSplit6[i2].equals("1")) {
                    i3 = (r4 == true ? 1 : 0) | 16;
                }
                if (strArrSplit7[i2].equals("1")) {
                    i3 = (i3 == true ? 1 : 0) | ' ';
                }
                capabilityPairs.addCapability(networkType, Integer.valueOf(i3));
            }
            aosRegistration.changeCapabilities(capabilityPairs);
        }

        private void sendVopsChanged(int i) {
            ISystem system = SystemInterface.getInstance().getSystem(0);
            if (system == null) {
                return;
            }
            ImsLog.d("sendVopsChanged :: nState=" + i);
            system.notifyEvent(64, i, 0);
        }

        private void sendSrvccEvent(int i) {
            ImsLog.d("sendSrvccEvent :: nState=" + i);
            MmTelFeatureRegistry mmTelFeatureRegistry = getMmTelFeatureRegistry();
            if (mmTelFeatureRegistry == null) {
                return;
            }
            mmTelFeatureRegistry.setSrvccState(i);
        }

        private void sendMtcTestCommand(int i, int i2, String str, int[] iArr) {
            final MtcApp mtcApp;
            ImsLog.d("sendMtcTestCommand :: command=" + i);
            ImsCallApp callApp = ImsServiceManager.getDefault().getCallApp(i2);
            if (callApp == null || (mtcApp = callApp.getCallManager().getMtcApp()) == null) {
                return;
            }
            if (i == 100) {
                ImsLog.d("sendMtcTestCommand :: open emergency service");
                ImsTestHelper.sTempCall = mtcApp.createMtcCallAndAttach(iArr[0]);
                mtcApp.openEmergencyService(ImsTestHelper.sTempCall, iArr[1]);
                return;
            }
            if (i == 101) {
                ImsLog.d("sendMtcTestCommand :: open call");
                ImsTestHelper.sTempCall = mtcApp.createMtcCallAndAttach(iArr[0]);
                ImsTestHelper.sTempCall.open(iArr[1], iArr[2], iArr[3] != 0, iArr[4] != 0, false);
                return;
            }
            if (i == 102) {
                ImsLog.d("sendMtcTestCommand :: start call");
                if (ImsTestHelper.sTempCall == null) {
                    return;
                }
                MediaInfo mediaInfo = new MediaInfo();
                mediaInfo.audioDir = iArr[1];
                mediaInfo.videoDir = iArr[2];
                mediaInfo.textDir = iArr[3];
                ImsTestHelper.sTempCall.start(iArr[0], str, str, mediaInfo, new SuppInfo());
                return;
            }
            if (i == 103) {
                ImsLog.d("sendMtcTestCommand :: terminate call");
                if (ImsTestHelper.sTempCall == null) {
                    return;
                }
                ImsTestHelper.sTempCall.terminate(iArr[0], true);
                return;
            }
            if (i == 104) {
                ImsLog.d("sendMtcTestCommand :: close call");
                if (ImsTestHelper.sTempCall == null) {
                    return;
                }
                ImsTestHelper.sTempCall.close();
                return;
            }
            if (i == 105) {
                ImsLog.d("sendMtcTestCommand :: accept call");
                if (ImsTestHelper.sTempCall == null) {
                    ImsLog.e("call is null");
                    return;
                }
                MediaInfo mediaInfo2 = new MediaInfo();
                mediaInfo2.audioDir = iArr[1];
                mediaInfo2.videoDir = iArr[2];
                mediaInfo2.textDir = iArr[3];
                ImsTestHelper.sTempCall.accept(iArr[0], mediaInfo2);
                return;
            }
            if (i == 106) {
                ImsLog.d("sendMtcTestCommand :: setCallListener");
                mtcApp.setCallListener(new MtcApp.CallListener(this) { // from class: com.android.imsstack.test.ImsTestHelper.ImsTestHelperReceiver.1
                    @Override // com.android.imsstack.enabler.mtc.MtcApp.CallListener
                    public void onPreIncomingCallReceived(MtcApp mtcApp2, long j) {
                        ImsLog.d("onPreIncomingCallReceived");
                        ImsTestHelper.sTempCall = mtcApp.getPendingCall(j);
                        if (ImsTestHelper.sTempCall == null) {
                            ImsLog.e("call is null");
                        } else {
                            ImsTestHelper.sTempCall.setListener(new MtcCall.Listener(this) { // from class: com.android.imsstack.test.ImsTestHelper.ImsTestHelperReceiver.1.1
                                @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
                                public void onCallIncomingReceived(MtcCall mtcCall, IncomingMtcCall incomingMtcCall) {
                                    ImsLog.d("onCallIncomingReceived");
                                    mtcCall.alertUser();
                                }
                            });
                        }
                    }
                });
                return;
            }
            if (i == 107) {
                ImsLog.d("sendMtcTestCommand :: setTerminalBasedCallWaiting");
                MmTelFeatureRegistry mmTelFeatureRegistry = getMmTelFeatureRegistry();
                if (mmTelFeatureRegistry == null) {
                    return;
                }
                mmTelFeatureRegistry.setTerminalBasedCallWaitingStatus(iArr[0] == 1);
                return;
            }
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1009);
            parcelObtain.writeInt(i);
            if (iArr != null && iArr.length > 1) {
                parcelObtain.writeInt(iArr[0]);
                parcelObtain.writeInt(iArr[1]);
            } else {
                parcelObtain.writeInt(0);
                parcelObtain.writeInt(0);
            }
            MtcJniProxy.getInstance().sendDataToNative(mtcApp.getJNIService(), parcelObtain);
        }

        private void sendQosChanged(int i, int i2, String str, int i3, int i4) {
            ImsCallSessionImpl holdSession;
            MtcCall mtcCall;
            ImsLog.d("sendQosChanged :: call=" + i + ", media=" + i2 + ", ipAddress=" + str + ", port=" + i3 + ", result=" + i4);
            ImsCallApp callApp = ImsServiceManager.getDefault().getCallApp(0);
            if (callApp == null) {
                return;
            }
            if (i == 0) {
                holdSession = callApp.getCallManager().getConnectingSession();
                if (holdSession == null) {
                    holdSession = callApp.getCallManager().getActiveSession();
                }
            } else {
                holdSession = callApp.getCallManager().getHoldSession();
            }
            if (holdSession == null || (mtcCall = holdSession.getMtcCall()) == null) {
                return;
            }
            ImsLog.d("sendQosChanged :: call=" + i + ", media=" + i2);
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1518);
            parcelObtain.writeInt(i2);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i3);
            parcelObtain.writeBoolean(i4 == 1);
            MtcJniProxy.getInstance().sendDataToNative(mtcCall.getNativeCallId(), parcelObtain);
        }

        private MmTelFeatureRegistry getMmTelFeatureRegistry() {
            MmTelFeatureRegistry mmTelFeatureRegistry;
            ImsCallApp callApp = ImsServiceManager.getDefault().getCallApp(0);
            if (callApp == null || (mmTelFeatureRegistry = ImsServiceRegistry.getInstance(callApp.getPhoneId()).getMmTelFeatureRegistry()) == null) {
                return null;
            }
            return mmTelFeatureRegistry;
        }
    }
}
