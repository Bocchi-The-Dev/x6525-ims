package com.android.imsstack.core.agents;

import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import android.telephony.PhoneNumberUtils;
import android.text.TextUtils;
import android.util.SparseArray;
import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/* JADX INFO: loaded from: classes.dex */
public class UsatAgent extends Handler implements UsatInterface {
    private final SparseArray mCommands;
    private int mGlobalCommandId;
    private final Object mLock;
    private List mSetupEventList;
    private final SimInterface mSim;

    private static int sizeOfLengthField(byte b) {
        if (b <= 127) {
            return 1;
        }
        return b == -127 ? 2 : 0;
    }

    final class DataObject {
        public int tag;
        public byte[] value;

        DataObject() {
        }

        public String toString() {
            Object objValueOf;
            StringBuilder sb = new StringBuilder("[ DataObject: tag=0x");
            sb.append(Integer.toHexString(this.tag));
            sb.append(", len=");
            sb.append(this.value.length);
            sb.append(", value=");
            byte[] bArr = this.value;
            if (bArr.length == 0) {
                objValueOf = "(null)";
            } else if (ImsLog.DBG) {
                objValueOf = ImsUtils.bytesToHexString(bArr);
            } else {
                objValueOf = Integer.valueOf(bArr.length);
            }
            sb.append(objValueOf);
            sb.append(" ]");
            return sb.toString();
        }
    }

    final class UsatResult {
        public int sw1 = 147;
        public int sw2 = 0;
        public byte[] data = null;

        UsatResult() {
        }

        boolean isOk() {
            int i = this.sw1;
            return i == 144 || i == 145 || i == 158 || i == 159;
        }

        boolean isValidForClass2Sms() {
            int i = this.sw1;
            return i == 111 || i == 98 || i == 99 || isOk();
        }

        public String toString() {
            Object objValueOf;
            StringBuilder sb = new StringBuilder("[ UsatResult: sw1=0x");
            sb.append(Integer.toHexString(this.sw1));
            sb.append(", sw2=0x");
            sb.append(Integer.toHexString(this.sw2));
            sb.append(", data=");
            byte[] bArr = this.data;
            if (bArr == null) {
                objValueOf = "(null)";
            } else if (ImsLog.DBG) {
                objValueOf = ImsUtils.bytesToHexString(bArr);
            } else {
                objValueOf = Integer.valueOf(bArr.length);
            }
            sb.append(objValueOf);
            sb.append(" ]");
            return sb.toString();
        }
    }

    UsatAgent(SimInterface simInterface) {
        super(AppContext.getInstance().getMainLooper());
        this.mLock = new Object();
        this.mSetupEventList = Collections.EMPTY_LIST;
        this.mGlobalCommandId = 1;
        this.mSim = simInterface;
        this.mCommands = new SparseArray();
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public void updateSetupEventList(int[] iArr) {
        Message.obtain(this, 2, iArr).sendToTarget();
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public boolean isInSetupEventList(int i) {
        return this.mSetupEventList.contains(Integer.valueOf(i));
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public boolean isServiceAvailable(int i) {
        byte[] usimServiceTable = this.mSim.getUsimServiceTable();
        return usimServiceTable.length != 0 && isServiceAvailable(usimServiceTable, i);
    }

    public boolean isUiccImsAccessEnabled() {
        return isServiceAvailable(this.mSim.getIsimServiceTable(), 9) || isServiceAvailable(94);
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public Usat$CallControlCommand createCallControlCommand(int i, String str, int i2, int i3, Usat$Listener usat$Listener) {
        return new Usat$CallControlCommand(getNewCommandId(), usat$Listener, i, str, i2, i3);
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public Usat$MoSmsControlCommand createMoSmsControlCommand(String str, String str2, int i, Usat$Listener usat$Listener) {
        return new Usat$MoSmsControlCommand(getNewCommandId(), usat$Listener, str, str2, i);
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public Usat$RegEventDownloadCommand createRegEventDownloadCommand(int i, Set set, Usat$Listener usat$Listener) {
        return new Usat$RegEventDownloadCommand(getNewCommandId(), usat$Listener, i, set);
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public void cancelCommand(Usat$Command usat$Command) {
        if (usat$Command == null) {
            return;
        }
        logd(this, "cancelCommand - " + usat$Command);
        synchronized (this.mLock) {
            try {
                if (this.mCommands.contains(usat$Command.getCid())) {
                    usat$Command.markAsAborted();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.UsatInterface
    public void sendCommand(Usat$Command usat$Command) {
        if (usat$Command == null) {
            return;
        }
        logi(this, "sendCommand - " + usat$Command);
        synchronized (this.mLock) {
            this.mCommands.put(usat$Command.getCid(), usat$Command);
        }
        Message.obtain(this, 1, usat$Command).sendToTarget();
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        logi(this, "handleMessage - msg=" + message.what);
        int i = message.what;
        if (i == 1) {
            handleUsatCommand((Usat$Command) message.obj);
        } else {
            if (i != 2) {
                return;
            }
            this.mSetupEventList = IntStream.of((int[]) message.obj).boxed().toList();
        }
    }

    private void handleUsatCommand(Usat$Command usat$Command) {
        int serviceType = usat$Command.getServiceType();
        if (serviceType == 27) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(usat$Command);
            handleSmsPpDownloadCommand(null);
            return;
        }
        if (serviceType == 200) {
            handleRegEventDownloadCommand((Usat$RegEventDownloadCommand) usat$Command);
            return;
        }
        if (serviceType == 29) {
            handleCallControlCommand((Usat$CallControlCommand) usat$Command);
        } else {
            if (serviceType == 30) {
                handleMoSmsControlCommand((Usat$MoSmsControlCommand) usat$Command);
                return;
            }
            logd(this, "unknown command - " + usat$Command);
        }
    }

    private boolean isCommandAborted(Usat$Command usat$Command) {
        synchronized (this.mLock) {
            try {
                return usat$Command.isAborted();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void notifyCommandResponse(Usat$CommandResponse usat$CommandResponse) {
        removeCommand(usat$CommandResponse.getCommand());
        if (isCommandAborted(usat$CommandResponse.getCommand())) {
            logi(this, "command is already aborted - " + usat$CommandResponse.getCommand());
        } else {
            Usat$Listener listener = usat$CommandResponse.getCommand().getListener();
            if (listener != null) {
                listener.onCommandResponse(usat$CommandResponse);
            }
        }
    }

    private void handleCallControlCommand(Usat$CallControlCommand usat$CallControlCommand) {
        String strSendEnvelopeWithStatus;
        logd(this, "handleCallControlCommand");
        String strEncodeCommandForCallControl = encodeCommandForCallControl(usat$CallControlCommand);
        if (strEncodeCommandForCallControl == null) {
            strSendEnvelopeWithStatus = "";
        } else {
            strSendEnvelopeWithStatus = sendEnvelopeWithStatus(strEncodeCommandForCallControl);
        }
        UsatResult usatResultCreateUsatResult = createUsatResult(strSendEnvelopeWithStatus);
        if (ImsLog.DBG) {
            logd(this, "call-control - encodedCommand=" + strEncodeCommandForCallControl + ", response=" + strSendEnvelopeWithStatus + ", result=" + usatResultCreateUsatResult);
        }
        if (!usatResultCreateUsatResult.isOk()) {
            logw(this, "call-control failed - " + usatResultCreateUsatResult);
        }
        Usat$CallControlCommandResponse usat$CallControlCommandResponseDecodeCommandResponseForCallControl = decodeCommandResponseForCallControl(usat$CallControlCommand, usatResultCreateUsatResult);
        if (usat$CallControlCommandResponseDecodeCommandResponseForCallControl != null) {
            notifyCommandResponse(usat$CallControlCommandResponseDecodeCommandResponseForCallControl);
        } else {
            logi(this, "call-control command aborted");
        }
    }

    private String encodeCommandForCallControl(Usat$CallControlCommand usat$CallControlCommand) {
        int mediaType;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(212);
        byteArrayOutputStream.write(0);
        writeDeviceIdentities(byteArrayOutputStream, 130, 129);
        int ccType = usat$CallControlCommand.getCcType();
        if (ccType == 1) {
            if (!writeAddress(byteArrayOutputStream, usat$CallControlCommand.getDialedString())) {
                logw(this, "writing address failed");
                return null;
            }
        } else if (ccType == 2) {
            if (!writeSsString(byteArrayOutputStream, usat$CallControlCommand.getDialedString())) {
                logw(this, "writing SS string failed");
                return null;
            }
        } else if (ccType == 3 && !writeUssdString(byteArrayOutputStream, usat$CallControlCommand.getDialedString())) {
            logw(this, "writing USSD string failed");
            return null;
        }
        int networkType = usat$CallControlCommand.getNetworkType();
        if (networkType != 0 && networkType != 18) {
            byte[] locationInfo = getLocationInfo(networkType);
            byteArrayOutputStream.write(19);
            if (locationInfo != null) {
                byteArrayOutputStream.write(locationInfo.length);
                byteArrayOutputStream.writeBytes(locationInfo);
            } else {
                logd(this, "no location information.");
                byteArrayOutputStream.write(0);
            }
        }
        if (isServiceAvailable(102) && ((mediaType = usat$CallControlCommand.getMediaType()) == 0 || mediaType == 1)) {
            byteArrayOutputStream.write(126);
            byteArrayOutputStream.write(1);
            byteArrayOutputStream.write((byte) (1 << mediaType));
        }
        return ImsUtils.bytesToHexString(refineBerTlvDataObject(byteArrayOutputStream.toByteArray()));
    }

    /* JADX WARN: Code duplicated, block: B:20:0x003f  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r12v1 */
    /* JADX WARN: Type inference failed for: r12v12, types: [int] */
    /* JADX WARN: Type inference failed for: r12v13 */
    /* JADX WARN: Type inference failed for: r12v14 */
    private Usat$CallControlCommandResponse decodeCommandResponseForCallControl(Usat$CallControlCommand usat$CallControlCommand, UsatResult usatResult) {
        boolean z;
        char c;
        ?? r12;
        int i;
        int i2;
        String strCalledPartyBCDToString = null;
        if (isCommandAborted(usat$CallControlCommand)) {
            return null;
        }
        boolean z2 = !usatResult.isOk();
        byte[] bArr = usatResult.data;
        int i3 = -1;
        int i4 = (bArr == null || bArr.length <= 0) ? -1 : bArr[0] & 255;
        if (i4 == 0) {
            strCalledPartyBCDToString = null;
            i = -1;
            r12 = 0;
            i2 = 0;
        } else {
            if (i4 == 1) {
                z = true;
            } else if (i4 == 2) {
                ArrayList arrayList = new ArrayList();
                if (extractDataObjectFromBuffer(usatResult.data, arrayList)) {
                    logi(this, "response data objects=" + arrayList.size());
                    if (arrayList.isEmpty()) {
                        c = 1;
                    } else {
                        c = 2;
                    }
                } else {
                    c = 1;
                }
                int size = arrayList.size();
                int i5 = 0;
                int i6 = 0;
                while (i6 < size) {
                    Object obj = arrayList.get(i6);
                    i6++;
                    DataObject dataObject = (DataObject) obj;
                    int i7 = dataObject.tag;
                    byte[] bArr2 = dataObject.value;
                    if (i7 == 6 || i7 == 134) {
                        if (bArr2.length != 0) {
                            strCalledPartyBCDToString = PhoneNumberUtils.calledPartyBCDToString(bArr2, 0, bArr2.length, 1);
                        }
                        i5 = 1;
                    } else if (i7 == 9 || i7 == 137) {
                        if (bArr2.length != 0) {
                            strCalledPartyBCDToString = PhoneNumberUtils.calledPartyBCDToString(bArr2, 0, bArr2.length, 1);
                        }
                        i5 = 2;
                    } else if (i7 == 10 || i7 == 138) {
                        if (bArr2.length != 0) {
                            strCalledPartyBCDToString = new String(bArr2, StandardCharsets.UTF_8);
                        }
                        i5 = 3;
                    } else if (i7 == 126 || i7 == 254) {
                        if (bArr2.length != 0) {
                            byte b = bArr2[0];
                            if ((b & 1) != 0) {
                                i3 = 0;
                            } else if ((b & 2) != 0) {
                                i3 = 1;
                            }
                        }
                    }
                }
                r12 = c;
                strCalledPartyBCDToString = strCalledPartyBCDToString;
                i = i3;
                i2 = i5;
            } else {
                z = z2;
            }
            i = -1;
            i2 = 0;
            r12 = z;
        }
        return new Usat$CallControlCommandResponse(usat$CallControlCommand, r12, i2, strCalledPartyBCDToString, i);
    }

    private void handleMoSmsControlCommand(Usat$MoSmsControlCommand usat$MoSmsControlCommand) {
        String strSendEnvelopeWithStatus;
        logd(this, "handleMoSmsControlCommand");
        String strEncodeCommandForMoSmsControl = encodeCommandForMoSmsControl(usat$MoSmsControlCommand);
        if (strEncodeCommandForMoSmsControl == null) {
            strSendEnvelopeWithStatus = "";
        } else {
            strSendEnvelopeWithStatus = sendEnvelopeWithStatus(strEncodeCommandForMoSmsControl);
        }
        UsatResult usatResultCreateUsatResult = createUsatResult(strSendEnvelopeWithStatus);
        if (ImsLog.DBG) {
            logd(this, "mo-sms-control - encodedCommand=" + strEncodeCommandForMoSmsControl + ", response=" + strSendEnvelopeWithStatus + ", result=" + usatResultCreateUsatResult);
        }
        if (!usatResultCreateUsatResult.isOk()) {
            logw(this, "mo-sms-control failed - " + usatResultCreateUsatResult);
        }
        Usat$MoSmsControlCommandResponse usat$MoSmsControlCommandResponseDecodeCommandResponseForMoSmsControl = decodeCommandResponseForMoSmsControl(usat$MoSmsControlCommand, usatResultCreateUsatResult);
        if (usat$MoSmsControlCommandResponseDecodeCommandResponseForMoSmsControl != null) {
            notifyCommandResponse(usat$MoSmsControlCommandResponseDecodeCommandResponseForMoSmsControl);
        } else {
            logi(this, "mo-sms-control command aborted");
        }
    }

    private String encodeCommandForMoSmsControl(Usat$MoSmsControlCommand usat$MoSmsControlCommand) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(213);
        byteArrayOutputStream.write(0);
        writeDeviceIdentities(byteArrayOutputStream, 130, 129);
        if (!writeAddress(byteArrayOutputStream, usat$MoSmsControlCommand.getRpDestinationAddress())) {
            logw(this, "writing RP_Destination_Address failed");
            return null;
        }
        if (!writeAddress(byteArrayOutputStream, usat$MoSmsControlCommand.getTpDestinationAddress())) {
            logw(this, "writing TP_Destination_Address failed");
            return null;
        }
        byte[] locationInfo = getLocationInfo(usat$MoSmsControlCommand.getNetworkType());
        byteArrayOutputStream.write(19);
        if (locationInfo != null) {
            byteArrayOutputStream.write(locationInfo.length);
            byteArrayOutputStream.writeBytes(locationInfo);
        } else {
            logd(this, "no location information.");
            byteArrayOutputStream.write(0);
        }
        return ImsUtils.bytesToHexString(refineBerTlvDataObject(byteArrayOutputStream.toByteArray()));
    }

    /* JADX WARN: Code duplicated, block: B:16:0x002c  */
    private Usat$MoSmsControlCommandResponse decodeCommandResponseForMoSmsControl(Usat$MoSmsControlCommand usat$MoSmsControlCommand, UsatResult usatResult) {
        if (isCommandAborted(usat$MoSmsControlCommand)) {
            return null;
        }
        if (!usatResult.isOk()) {
            return new Usat$MoSmsControlCommandResponse(usat$MoSmsControlCommand, 1, null, null);
        }
        int i = 2;
        String[] strArr = {null, null};
        byte[] bArr = usatResult.data;
        int i2 = (bArr == null || bArr.length <= 0) ? -1 : bArr[0] & 255;
        if (i2 == 0) {
            i = 0;
        } else if (i2 == 1) {
            i = 1;
        } else if (i2 == 2) {
            ArrayList arrayList = new ArrayList();
            if (!extractDataObjectFromBuffer(usatResult.data, arrayList)) {
                return new Usat$MoSmsControlCommandResponse(usat$MoSmsControlCommand, 1, null, null);
            }
            logi(this, "response data objects size = " + arrayList.size());
            for (int i3 = 0; i3 < arrayList.size() && i3 != 2; i3++) {
                DataObject dataObject = (DataObject) arrayList.get(i3);
                int i4 = dataObject.tag;
                byte[] bArr2 = dataObject.value;
                if ((i4 == 6 || i4 == 134) && bArr2.length != 0) {
                    strArr[i3] = PhoneNumberUtils.calledPartyBCDToString(bArr2, 0, bArr2.length, 1);
                }
            }
            if (strArr[0] == null || strArr[1] == null) {
                strArr[0] = null;
                strArr[1] = null;
                i = 1;
            }
        } else {
            i = 0;
        }
        return new Usat$MoSmsControlCommandResponse(usat$MoSmsControlCommand, i, strArr[0], strArr[1]);
    }

    private void handleSmsPpDownloadCommand(Usat$SmsPpDownloadCommand usat$SmsPpDownloadCommand) {
        String strSendEnvelopeWithStatus;
        logd(this, "handleSmsPpDownloadCommand");
        String strEncodeCommandForSmsPpDownload = encodeCommandForSmsPpDownload(usat$SmsPpDownloadCommand);
        if (strEncodeCommandForSmsPpDownload == null) {
            strSendEnvelopeWithStatus = "";
        } else {
            strSendEnvelopeWithStatus = sendEnvelopeWithStatus(strEncodeCommandForSmsPpDownload);
        }
        UsatResult usatResultCreateUsatResult = createUsatResult(strSendEnvelopeWithStatus);
        if (ImsLog.DBG) {
            logd(this, "sms-pp-download - encodedCommand=" + strEncodeCommandForSmsPpDownload + ", response=" + strSendEnvelopeWithStatus + ", result=" + usatResultCreateUsatResult);
        }
        if (!usatResultCreateUsatResult.isOk()) {
            logw(this, "sms-pp-download failed - " + usatResultCreateUsatResult);
        }
        Usat$SmsPpDownloadCommandResponse usat$SmsPpDownloadCommandResponseDecodeCommandResponseForSmsPpDownload = decodeCommandResponseForSmsPpDownload(usat$SmsPpDownloadCommand, usatResultCreateUsatResult);
        if (usat$SmsPpDownloadCommandResponseDecodeCommandResponseForSmsPpDownload != null) {
            notifyCommandResponse(usat$SmsPpDownloadCommandResponseDecodeCommandResponseForSmsPpDownload);
        } else {
            logi(this, "sms-pp-download command aborted");
        }
    }

    private String encodeCommandForSmsPpDownload(Usat$SmsPpDownloadCommand usat$SmsPpDownloadCommand) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(209);
        byteArrayOutputStream.write(0);
        writeDeviceIdentities(byteArrayOutputStream, 131, 129);
        throw null;
    }

    /* JADX WARN: Type inference failed for: r0v3, types: [com.android.imsstack.core.agents.Usat$SmsPpDownloadCommandResponse] */
    private Usat$SmsPpDownloadCommandResponse decodeCommandResponseForSmsPpDownload(final Usat$SmsPpDownloadCommand usat$SmsPpDownloadCommand, UsatResult usatResult) {
        final int i;
        if (isCommandAborted(usat$SmsPpDownloadCommand)) {
            return null;
        }
        if (usatResult.isValidForClass2Sms()) {
            logi(this, "sms-pp download ok");
            i = 11;
        } else {
            logi(this, "sms-pp download error");
            i = 12;
        }
        final byte[] bArr = usatResult.data;
        return new Usat$CommandResponse(usat$SmsPpDownloadCommand, i, bArr) { // from class: com.android.imsstack.core.agents.Usat$SmsPpDownloadCommandResponse
            private final byte[] mData;

            {
                this.mData = bArr;
            }

            @Override // com.android.imsstack.core.agents.Usat$CommandResponse
            public String toString() {
                StringBuilder sb = new StringBuilder("[ Usat.SmsPpDownload: ");
                sb.append(super.toString());
                sb.append(", data=");
                byte[] bArr2 = this.mData;
                sb.append(bArr2 != null ? bArr2.length : 0);
                sb.append(" ]");
                return sb.toString();
            }
        };
    }

    private byte[] getLocationInfo(int i) {
        int i2;
        IDcUtils iDcUtils = (IDcUtils) DcFactory.getDcAgent(IDcUtils.class, getSlotId());
        if (iDcUtils == null) {
            return null;
        }
        IDcUtils.AccessNetworkInfo accessNetworkInfo = iDcUtils.getAccessNetworkInfo(i);
        String[] strArr = accessNetworkInfo != null ? accessNetworkInfo.mAni : null;
        if (strArr == null) {
            return null;
        }
        int i3 = 4;
        if (strArr.length >= 4) {
            if (!TextUtils.isEmpty(strArr[0]) && !TextUtils.isEmpty(strArr[1]) && !TextUtils.isEmpty(strArr[2]) && !TextUtils.isEmpty(strArr[3])) {
                String str = strArr[0];
                if (strArr[1].length() == 2) {
                    str = str + "F";
                }
                StringBuilder sb = new StringBuilder(ImsUtils.stringToBcdString(str + strArr[1]));
                int i4 = accessNetworkInfo.mNetworkType;
                if (i4 == 20) {
                    i3 = 6;
                    i2 = 9;
                } else {
                    i2 = (i4 == 1 || i4 == 2) ? 4 : 7;
                }
                if (strArr[3].length() < i3) {
                    for (int i5 = 0; i5 < i3 - strArr[3].length(); i5++) {
                        sb.append("0");
                    }
                }
                sb.append(strArr[3]);
                if (strArr[2].length() < i2) {
                    for (int i6 = 0; i6 < i2 - strArr[2].length(); i6++) {
                        sb.append("0");
                    }
                }
                sb.append(strArr[2]);
                if (i2 % 2 != 0) {
                    sb.append("F");
                }
                return ImsUtils.hexStringToBytes(sb.toString());
            }
        }
        return null;
    }

    private void handleRegEventDownloadCommand(Usat$RegEventDownloadCommand usat$RegEventDownloadCommand) {
        String strSendEnvelopeWithStatus;
        logd(this, "handleRegEventDownloadCommand");
        String strEncodeCommandForRegEventDownload = encodeCommandForRegEventDownload(usat$RegEventDownloadCommand);
        if (strEncodeCommandForRegEventDownload == null) {
            strSendEnvelopeWithStatus = "";
        } else {
            strSendEnvelopeWithStatus = sendEnvelopeWithStatus(strEncodeCommandForRegEventDownload);
        }
        UsatResult usatResultCreateUsatResult = createUsatResult(strSendEnvelopeWithStatus);
        if (ImsLog.DBG) {
            logd(this, "reg-event-download - encodedCommand=" + strEncodeCommandForRegEventDownload + ", response=" + strSendEnvelopeWithStatus + ", result=" + usatResultCreateUsatResult);
        }
        if (!usatResultCreateUsatResult.isOk()) {
            logw(this, "reg-event-download failed - " + usatResultCreateUsatResult);
        }
        notifyCommandResponse(new Usat$CommandResponse(usat$RegEventDownloadCommand, usatResultCreateUsatResult.isOk() ? 13 : 14));
    }

    private String encodeCommandForRegEventDownload(Usat$RegEventDownloadCommand usat$RegEventDownloadCommand) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(214);
        byteArrayOutputStream.write(0);
        writeEventList(byteArrayOutputStream, 23);
        writeDeviceIdentities(byteArrayOutputStream, 131, 129);
        int statusCode = usat$RegEventDownloadCommand.getStatusCode();
        if (statusCode == 200) {
            try {
                writeImpuList(byteArrayOutputStream, usat$RegEventDownloadCommand.getImpus());
            } catch (IOException e) {
                loge(this, e.toString());
                return null;
            }
        } else {
            writeImsStatusCode(byteArrayOutputStream, statusCode);
        }
        return ImsUtils.bytesToHexString(refineBerTlvDataObject(byteArrayOutputStream.toByteArray()));
    }

    private void logd(Object obj, String str) {
        ImsLog.d(obj, getSlotId(), "USAT: " + str);
    }

    private void loge(Object obj, String str) {
        ImsLog.e(obj, getSlotId(), "USAT: " + str);
    }

    private void logi(Object obj, String str) {
        ImsLog.i(obj, getSlotId(), "USAT: " + str);
    }

    private void logw(Object obj, String str) {
        ImsLog.w(obj, getSlotId(), "USAT: " + str);
    }

    private static void loge(String str) {
        ImsLog.e((Object) null, "USAT: " + str);
    }

    private static void writeEventList(ByteArrayOutputStream byteArrayOutputStream, int i) {
        byteArrayOutputStream.write(25);
        byteArrayOutputStream.write(1);
        byteArrayOutputStream.write(i);
    }

    private static void writeImpuList(ByteArrayOutputStream byteArrayOutputStream, Set set) {
        ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
        Iterator it = set.iterator();
        while (it.hasNext()) {
            writeUriTlv(byteArrayOutputStream2, (Uri) it.next());
        }
        byteArrayOutputStream.write(119);
        byteArrayOutputStream.write(byteArrayOutputStream2.size());
        byteArrayOutputStream.write(byteArrayOutputStream2.toByteArray());
    }

    private static void writeUriTlv(ByteArrayOutputStream byteArrayOutputStream, Uri uri) {
        byteArrayOutputStream.write(128);
        byte[] bytes = uri.toString().getBytes(StandardCharsets.UTF_8);
        byteArrayOutputStream.write(bytes.length);
        byteArrayOutputStream.write(bytes);
    }

    private static void writeImsStatusCode(ByteArrayOutputStream byteArrayOutputStream, int i) {
        byteArrayOutputStream.write(120);
        String strValueOf = String.valueOf(i);
        if (TextUtils.isEmpty(strValueOf)) {
            byteArrayOutputStream.write(0);
            return;
        }
        int length = strValueOf.length();
        byteArrayOutputStream.write(length);
        for (int i2 = 0; i2 < length; i2++) {
            byteArrayOutputStream.write(strValueOf.charAt(i2));
        }
    }

    private String sendEnvelopeWithStatus(String str) {
        return AppContext.getTelephonyManagerProxy(MSimUtils.getSubId(getSlotId())).sendEnvelopeWithStatus(str);
    }

    private int getSlotId() {
        return this.mSim.getSlotId();
    }

    private int getNewCommandId() {
        int i;
        synchronized (this.mLock) {
            try {
                i = this.mGlobalCommandId;
                while (this.mCommands.contains(i)) {
                    i++;
                    if (i == Integer.MAX_VALUE) {
                        i = 1;
                    }
                }
                if (i > 0) {
                    int i2 = i + 1;
                    this.mGlobalCommandId = i2;
                    if (i2 == Integer.MAX_VALUE) {
                        resetGlobalCommandId();
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return i;
    }

    private void resetGlobalCommandId() {
        this.mGlobalCommandId = 1;
    }

    private void removeCommand(Usat$Command usat$Command) {
        if (usat$Command == null) {
            return;
        }
        synchronized (this.mLock) {
            try {
                this.mCommands.remove(usat$Command.getCid());
                if (this.mCommands.size() == 0) {
                    resetGlobalCommandId();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static boolean isServiceAvailable(byte[] bArr, int i) {
        int i2 = i / 8;
        return i2 < bArr.length && (bArr[i2] & (1 << (i % 8))) != 0;
    }

    private static byte[] refineBerTlvDataObject(byte[] bArr) {
        int length = bArr.length - 2;
        if (length <= 127) {
            bArr[1] = (byte) length;
            return bArr;
        }
        byte[] bArr2 = new byte[bArr.length + 1];
        bArr2[0] = bArr[0];
        bArr2[1] = -127;
        bArr2[2] = (byte) (length & 255);
        System.arraycopy(bArr, 2, bArr2, 3, length);
        return bArr2;
    }

    private static void writeDeviceIdentities(ByteArrayOutputStream byteArrayOutputStream, int i, int i2) {
        byteArrayOutputStream.write(2);
        byteArrayOutputStream.write(2);
        byteArrayOutputStream.write(i);
        byteArrayOutputStream.write(i2);
    }

    private static boolean writeAddress(ByteArrayOutputStream byteArrayOutputStream, String str) {
        return writeDataAsEfAdn(byteArrayOutputStream, 6, str);
    }

    private static boolean writeSsString(ByteArrayOutputStream byteArrayOutputStream, String str) {
        return writeDataAsEfAdn(byteArrayOutputStream, 9, str);
    }

    private static boolean writeUssdString(ByteArrayOutputStream byteArrayOutputStream, String str) {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        if (bytes == null) {
            return false;
        }
        byteArrayOutputStream.write(10);
        writeLength(byteArrayOutputStream, bytes.length + 2);
        byteArrayOutputStream.write(150);
        byteArrayOutputStream.write(0);
        byteArrayOutputStream.writeBytes(bytes);
        return true;
    }

    private static boolean writeDataAsEfAdn(ByteArrayOutputStream byteArrayOutputStream, int i, String str) {
        byte[] bArrNetworkPortionToCalledPartyBCD = PhoneNumberUtils.networkPortionToCalledPartyBCD(str);
        if (bArrNetworkPortionToCalledPartyBCD == null) {
            return false;
        }
        int length = bArrNetworkPortionToCalledPartyBCD.length;
        byteArrayOutputStream.write(i);
        writeLength(byteArrayOutputStream, length);
        byteArrayOutputStream.write(bArrNetworkPortionToCalledPartyBCD, 0, length);
        return true;
    }

    private static void writeLength(ByteArrayOutputStream byteArrayOutputStream, int i) {
        if (i <= 127) {
            byteArrayOutputStream.write(i);
        } else {
            byteArrayOutputStream.write(129);
            byteArrayOutputStream.write(i);
        }
    }

    private static UsatResult createUsatResult(String str) {
        byte[] bArrHexStringToBytes;
        UsatResult usatResult = new UsatResult();
        if (str != null && !str.isEmpty() && (bArrHexStringToBytes = ImsUtils.hexStringToBytes(str)) != null && bArrHexStringToBytes.length >= 2) {
            usatResult.sw1 = bArrHexStringToBytes[bArrHexStringToBytes.length - 2] & 255;
            usatResult.sw2 = bArrHexStringToBytes[bArrHexStringToBytes.length - 1] & 255;
            byte[] bArr = new byte[bArrHexStringToBytes.length - 2];
            usatResult.data = bArr;
            if (bArr.length != 0) {
                System.arraycopy(bArrHexStringToBytes, 0, bArr, 0, bArr.length);
            }
        }
        return usatResult;
    }

    /* JADX WARN: Code duplicated, block: B:32:0x009a  */
    /* JADX WARN: Code duplicated, block: B:34:0x009e  */
    /* JADX WARN: Code duplicated, block: B:36:0x00a6  */
    /* JADX WARN: Code duplicated, block: B:46:0x00af A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:48:0x0082 A[SYNTHETIC] */
    private static boolean extractDataObjectFromBuffer(byte[] bArr, List list) {
        int i;
        int i2;
        int i3;
        int i4;
        byte[] bArr2;
        int length = bArr.length;
        if (length <= 1) {
            return false;
        }
        int i5 = bArr[0] & 255;
        int iSizeOfLengthField = sizeOfLengthField(bArr[1]);
        if (iSizeOfLengthField == 1) {
            i = bArr[1] & 255;
            i2 = 1;
        } else {
            if (iSizeOfLengthField != 2) {
                loge("BER-TLV: Invalid length; tag=0x" + Integer.toHexString(i5));
                return false;
            }
            if (length > 2) {
                i = bArr[2] & 255;
                i2 = 2;
            } else {
                loge("BER-TLV: Invalid 2 bytes length; tag=0x" + Integer.toHexString(i5));
                return false;
            }
        }
        if (i != length - (iSizeOfLengthField + 1)) {
            loge("BER-TLV: Length mismatched; tag=0x" + Integer.toHexString(i5) + ", paramLen=" + i + ", totalLen=" + length + ", sizeOfLen=" + iSizeOfLengthField);
            return false;
        }
        int i6 = i2 + 1;
        while (i6 < length) {
            DataObject dataObject = new DataObject();
            int i7 = i6 + 1;
            dataObject.tag = bArr[i6] & 255;
            if (i7 < length) {
                int iSizeOfLengthField2 = sizeOfLengthField(bArr[i7]);
                if (iSizeOfLengthField2 == 1) {
                    i4 = bArr[i7];
                } else {
                    if (iSizeOfLengthField2 != 2 || (i7 = i6 + 2) >= length) {
                        i3 = -1;
                    } else {
                        i4 = bArr[i7];
                    }
                    if (i3 < 0) {
                        loge("COMPREHENSION-TLV: Invalid length; tag=0x" + Integer.toHexString(dataObject.tag));
                        return false;
                    }
                    if (i7 + i3 < length) {
                        i7++;
                        bArr2 = new byte[i3];
                        dataObject.value = bArr2;
                        if (i3 != 0) {
                            System.arraycopy(bArr, i7, bArr2, 0, i3);
                            i7 += i3;
                        }
                        list.add(dataObject);
                    } else {
                        loge("COMPREHENSION-TLV: Invalid value; tag=0x" + Integer.toHexString(dataObject.tag));
                        return false;
                    }
                }
                i3 = i4 & 255;
                if (i3 < 0) {
                    loge("COMPREHENSION-TLV: Invalid length; tag=0x" + Integer.toHexString(dataObject.tag));
                    return false;
                }
                if (i7 + i3 < length) {
                    i7++;
                    bArr2 = new byte[i3];
                    dataObject.value = bArr2;
                    if (i3 != 0) {
                        System.arraycopy(bArr, i7, bArr2, 0, i3);
                        i7 += i3;
                    }
                    list.add(dataObject);
                } else {
                    loge("COMPREHENSION-TLV: Invalid value; tag=0x" + Integer.toHexString(dataObject.tag));
                    return false;
                }
            }
            i6 = i7;
        }
        return true;
    }
}
