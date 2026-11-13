package com.android.imsstack.enabler.mtc;

import android.os.Bundle;
import android.os.SystemClock;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.util.ImsLog;
import java.io.Closeable;

/* JADX INFO: loaded from: classes.dex */
public abstract class Call implements Closeable {
    private final int mCallIndex;
    protected final IBaseContext mContext;
    private final String mLogTag;
    protected final Details mCallDetails = new Details();
    private final Bundle mCallExtras = new Bundle();
    private int mCallType = 1;
    private int mCallState = 0;
    private int mUpdateState = 0;
    private String mCallId = createCallId();
    private long mNativeCallObject = 0;

    public Call(IBaseContext iBaseContext, int i, String str) {
        this.mContext = iBaseContext;
        this.mCallIndex = i;
        if (str.isEmpty()) {
            this.mLogTag = createLogTag();
        } else {
            this.mLogTag = str;
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        this.mNativeCallObject = 0L;
    }

    public boolean equals(Object obj) {
        if (obj instanceof Call) {
            return this.mCallId.equals(((Call) obj).mCallId);
        }
        return false;
    }

    public int hashCode() {
        return this.mCallId.hashCode();
    }

    public String getCallerId() {
        return getCallExtraInt("oir", -1) != 2 ? getCallExtra("oi", "") : "";
    }

    public String getCallExtra(String str, String str2) {
        return this.mCallExtras.getString(str, str2);
    }

    public boolean getCallExtraBoolean(String str, boolean z) {
        return this.mCallExtras.getBoolean(str, z);
    }

    public int getCallExtraInt(String str, int i) {
        return this.mCallExtras.getInt(str, i);
    }

    public String getCallId() {
        return this.mCallId;
    }

    public int getCallState() {
        return this.mCallState;
    }

    public String getConferenceUserId() {
        return getCallExtra("conference_user_id", "anonymous");
    }

    public long getNativeCallId() {
        return this.mNativeCallObject;
    }

    public int getCallType() {
        return this.mCallType;
    }

    public int getCallIndex() {
        return this.mCallIndex;
    }

    public String getLogTag() {
        return this.mLogTag;
    }

    public boolean isConference() {
        return getCallExtraBoolean("conference", false);
    }

    public boolean isEmergencyCall() {
        return getCallExtraBoolean("e_call", false);
    }

    public boolean isInCall() {
        return getCallState() == 2;
    }

    public boolean isOnceInCall() {
        return this.mCallDetails.is(64);
    }

    public boolean isOnHeld() {
        return isInCall() && this.mCallDetails.is(4);
    }

    public boolean isOnHold() {
        return isInCall() && this.mCallDetails.is(2);
    }

    public boolean isMO() {
        return this.mCallDetails.is(128);
    }

    public boolean isCallValid() {
        return this.mNativeCallObject != 0;
    }

    public boolean isTerminated() {
        return this.mCallDetails.is(1);
    }

    public boolean isTerminatedByAutoRejectedCall() {
        return this.mCallDetails.is(256);
    }

    public boolean isOnPreIncoming() {
        return this.mCallDetails.is(512);
    }

    public void setCallConnectionId(int i) {
        setCallExtraInt("call_connection_id", i);
    }

    public int getCallConnectionId() {
        return getCallExtraInt("call_connection_id", 0);
    }

    public void setRemoteNumber(String str) {
        setCallExtra("remote_number", str);
    }

    public String getRemoteNumber() {
        return getCallExtra("remote_number", "");
    }

    public static String callStateToString(int i) {
        if (i == 0) {
            return "IDLE";
        }
        if (i == 1) {
            return "RINGING";
        }
        if (i == 2) {
            return "OFFHOOK";
        }
        if (i == 3) {
            return "RINGBACK";
        }
        return "__UNKNOWN__";
    }

    public static String getCallId(Call call, long j) {
        if (call != null) {
            return call.getCallId();
        }
        if (j != 0) {
            return String.valueOf(j);
        }
        return null;
    }

    public static boolean isCallExtraBoolean(String str) {
        return str.equalsIgnoreCase("conference") || str.equalsIgnoreCase("e_call") || str.equalsIgnoreCase("vms") || str.equalsIgnoreCase("call_mode_changeable") || str.equalsIgnoreCase("conference_avail") || str.equalsIgnoreCase("mmc") || str.equalsIgnoreCase("gtt") || str.equalsIgnoreCase("conference_event");
    }

    public static boolean isCallExtraInt(String str) {
        return str.equalsIgnoreCase("oir") || str.equalsIgnoreCase("cnap") || str.equalsIgnoreCase("cdiv_cause");
    }

    protected void updateNativeCallObject(long j) {
        this.mNativeCallObject = j;
    }

    protected String createCallId() {
        return Integer.toHexString(super.hashCode()) + "-" + Long.toHexString(SystemClock.elapsedRealtime()) + "$" + Long.toHexString(this.mNativeCallObject) + ":" + this.mNativeCallObject;
    }

    protected boolean hasDetails(int i) {
        return this.mCallDetails.is(i);
    }

    protected int getUpdateState() {
        return this.mUpdateState;
    }

    protected void removeCallExtra(String str) {
        this.mCallExtras.remove(str);
    }

    protected void setCallExtra(String str, String str2) {
        this.mCallExtras.putString(str, str2);
    }

    protected void setCallExtraBoolean(String str, boolean z) {
        this.mCallExtras.putBoolean(str, z);
    }

    protected void setCallExtraInt(String str, int i) {
        this.mCallExtras.putInt(str, i);
    }

    protected void setAdhocGroup() {
        this.mCallDetails.set(8);
    }

    protected void setCallTerminated() {
        this.mCallDetails.set(1);
    }

    protected void setDetails(int i, boolean z) {
        Details details = this.mCallDetails;
        if (z) {
            details.set(i);
        } else {
            details.clear(i);
        }
    }

    protected void setOnHeld(boolean z) {
        Details details = this.mCallDetails;
        if (z) {
            details.set(4);
        } else {
            details.clear(4);
        }
    }

    protected void setOnHold(boolean z) {
        Details details = this.mCallDetails;
        if (z) {
            details.set(2);
        } else {
            details.clear(2);
        }
    }

    protected void setCallType(int i) {
        this.mCallType = i;
    }

    protected void setCallState(int i) {
        if (this.mCallState != i) {
            logi("Call#setCallState :: " + callStateToString(this.mCallState) + " >> " + callStateToString(i));
            this.mCallState = i;
            if (isInCall()) {
                this.mCallDetails.set(64);
            }
        }
    }

    protected void setUpdateState(int i) {
        if (this.mUpdateState != i) {
            logi("Call#setUpdateState :: " + updateStateToString(this.mUpdateState) + " >> " + updateStateToString(i));
            this.mUpdateState = i;
        }
    }

    protected static String updateStateToString(int i) {
        switch (i) {
            case 0:
                return "UPDATE_IDLE";
            case 1:
                return "UPDATE_SENT";
            case 2:
                return "UPDATE_RECEIVED";
            case 3:
                return "UPDATE_RESUME_RECEIVED";
            case 4:
                return "UPDATE_ACCEPTED";
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return "UPDATE_REJECTED";
            case 6:
                return "UPDATE_RESUME_ACCEPTED";
            default:
                return "__UNKNOWN__";
        }
    }

    private String createLogTag() {
        String str;
        int slotId = this.mContext.getSlotId();
        int i = this.mCallIndex;
        if (slotId == 0) {
            str = i + "x";
        } else {
            str = "x" + i;
        }
        return "MO_".concat(str);
    }

    private void logi(String str) {
        ImsLog.i("[ISIL][" + this.mLogTag + "] " + str);
    }

    public class Details {
        private int mDetails = 0;

        public boolean is(int i) {
            return (this.mDetails & i) != 0;
        }

        public void clear(int i) {
            this.mDetails = (~i) & this.mDetails;
        }

        public void set(int i) {
            this.mDetails = i | this.mDetails;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[ Details: onHold=");
            sb.append(is(2) ? "Y" : "N");
            sb.append(", onHeld=");
            sb.append(is(4) ? "Y" : "N");
            sb.append(", terminated=");
            sb.append(is(1) ? "Y" : "N");
            sb.append(", adhocGroup=");
            sb.append(is(8) ? "Y" : "N");
            sb.append(", detached=");
            sb.append(is(16) ? "Y" : "N");
            sb.append(", terminatedByCSRetry=");
            sb.append(is(32) ? "Y" : "N");
            sb.append(", onceInCall=");
            sb.append(is(64) ? "Y" : "N");
            sb.append(", mo=");
            sb.append(is(128) ? "Y" : "N");
            sb.append(", onPreIncoming=");
            sb.append(is(512) ? "Y" : "N");
            sb.append(" ]");
            return sb.toString();
        }
    }
}
