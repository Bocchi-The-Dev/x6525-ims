package com.google.android.iwlan;

import android.net.ipsec.ike.exceptions.IkeIOException;
import android.net.ipsec.ike.exceptions.IkeInternalException;
import android.net.ipsec.ike.exceptions.IkeNetworkLostException;
import android.net.ipsec.ike.exceptions.IkeProtocolException;
import java.io.IOException;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class IwlanError {
    private static final Map sErrorTypeStrings = Map.ofEntries(Map.entry(0, "IWLAN_NO_ERROR"), Map.entry(1, "IWLAN_IKE_PROTOCOL_EXCEPTION"), Map.entry(2, "IWLAN_IKE_INTERNAL_IO_EXCEPTION"), Map.entry(3, "IWLAN_IKE_GENERIC_EXCEPTION"), Map.entry(4, "IWLAN_EPDG_SELECTOR_SERVER_SELECTION_FAILED"), Map.entry(5, "IWLAN_TUNNEL_TRANSFORM_FAILED"), Map.entry(6, "IWLAN_SIM_NOT_READY_EXCEPTION"), Map.entry(7, "IKE_SESSION_CLOSED_BEFORE_CHILD_SESSION_OPENED"), Map.entry(8, "IWLAN_IKE_NETWORK_LOST_EXCEPTION"), Map.entry(9, "IWLAN_TUNNEL_NOT_FOUND"), Map.entry(12, "IKE_INIT_TIMEOUT"), Map.entry(13, "IKE_MOBILITY_TIMEOUT"), Map.entry(14, "IKE_DPD_TIMEOUT"), Map.entry(10, "EPDG_ADDRESS_ONLY_IPV4_ALLOWED"), Map.entry(11, "EPDG_ADDRESS_ONLY_IPV6_ALLOWED"));
    private int mErrorType;
    private Exception mException;

    public IwlanError(int i) {
        this.mErrorType = i;
    }

    public IwlanError(int i, Exception exc) {
        this.mErrorType = i;
        this.mException = exc;
    }

    public IwlanError(Exception exc) {
        if (exc instanceof IkeProtocolException) {
            IwlanErrorIkeProtocolException((IkeProtocolException) exc);
            return;
        }
        if (exc instanceof IkeIOException) {
            IwlanErrorIkeIOException((IkeIOException) exc);
            return;
        }
        if (exc instanceof IkeInternalException) {
            IwlanErrorIkeInternalException((IkeInternalException) exc);
        } else if (exc instanceof IkeNetworkLostException) {
            IwlanErrorIkeNetworkLostException((IkeNetworkLostException) exc);
        } else {
            this.mErrorType = 3;
            this.mException = exc;
        }
    }

    private void IwlanErrorIkeProtocolException(IkeProtocolException ikeProtocolException) {
        this.mErrorType = 1;
        this.mException = ikeProtocolException;
    }

    private void IwlanErrorIkeInternalException(IkeInternalException ikeInternalException) {
        if (ikeInternalException.getCause() instanceof IOException) {
            this.mErrorType = 2;
        } else {
            this.mErrorType = 3;
        }
        this.mException = ikeInternalException;
    }

    private void IwlanErrorIkeIOException(IkeIOException ikeIOException) {
        this.mErrorType = 2;
        this.mException = ikeIOException;
    }

    private void IwlanErrorIkeNetworkLostException(IkeNetworkLostException ikeNetworkLostException) {
        this.mErrorType = 8;
        this.mException = ikeNetworkLostException;
    }

    public int getErrorType() {
        return this.mErrorType;
    }

    public Exception getException() {
        return this.mException;
    }

    private static String getErrorTypeString(int i) {
        String str = (String) sErrorTypeStrings.get(Integer.valueOf(i));
        return str == null ? "IWLAN_UNKNOWN_ERROR_TYPE" : str;
    }

    public String toString() {
        return "TYPE: " + getErrorTypeString(this.mErrorType) + " " + errorDetailsString();
    }

    private String errorDetailsString() {
        StringBuilder sb = new StringBuilder();
        if (this.mException == null) {
            return "";
        }
        int i = this.mErrorType;
        if (i == 1) {
            sb.append("ERR: ");
            sb.append(((IkeProtocolException) this.mException).getErrorType());
            sb.append("\nDATA:");
            for (byte b : ((IkeProtocolException) this.mException).getErrorData()) {
                sb.append(String.format("%02x ", Byte.valueOf(b)));
            }
        } else if (i == 3) {
            sb.append("MSG: ");
            sb.append(this.mException.getMessage());
            sb.append("\n CAUSE: ");
            sb.append(this.mException.getCause());
        } else if (i == 8) {
            sb.append("ERR: ");
            sb.append(this.mException.getMessage());
            sb.append("\n CAUSE: ");
            sb.append(this.mException.getCause());
            sb.append("\n NETWORK: ");
            sb.append(((IkeNetworkLostException) this.mException).getNetwork());
        } else {
            sb.append("-No Details-");
        }
        return sb.toString();
    }

    public boolean equals(Object obj) {
        if (obj instanceof IwlanError) {
            IwlanError iwlanError = (IwlanError) obj;
            if (this.mErrorType == iwlanError.getErrorType()) {
                if (this.mException != null && iwlanError.getException() != null) {
                    boolean zEquals = this.mException.getClass().equals(iwlanError.getException().getClass());
                    if (zEquals) {
                        Exception exc = this.mException;
                        if (exc instanceof IkeProtocolException) {
                            return ((IkeProtocolException) exc).getErrorType() == ((IkeProtocolException) iwlanError.getException()).getErrorType();
                        }
                    }
                    return zEquals;
                }
                if (this.mException == null && iwlanError.getException() == null) {
                    return true;
                }
            }
        }
        return false;
    }

    public int hashCode() {
        int iHashCode = Integer.hashCode(this.mErrorType);
        Exception exc = this.mException;
        if (exc == null) {
            return iHashCode;
        }
        int iHashCode2 = (iHashCode * 31) + exc.getClass().hashCode();
        Exception exc2 = this.mException;
        return exc2 instanceof IkeProtocolException ? (iHashCode2 * 31) + Integer.hashCode(((IkeProtocolException) exc2).getErrorType()) : iHashCode2;
    }
}
