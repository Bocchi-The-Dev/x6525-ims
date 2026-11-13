package com.spreadtrum.ims.acs;

import android.text.TextUtils;
import vendor.unisoc.hardware.radio.ims.DataCallFailCauseExt;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class RcsServiceException extends Exception {
    static final char DELIMITER_PIPE = '|';
    static final long serialVersionUID = 1;

    public RcsServiceException(String message) {
        super(message);
    }

    public RcsServiceException(Throwable cause) {
        super(cause);
    }

    public RcsServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    protected static boolean isIntendedException(Exception e, Class<?> clazz) {
        String message = e.getMessage();
        return !TextUtils.isEmpty(message) && message.startsWith(clazz.getName());
    }

    protected static String extractServerException(Exception e) {
        String message = e.getMessage();
        int delimiterIndex = message.indexOf(DataCallFailCauseExt.INVALID_PCSCF_OR_DNS_ADDRESS);
        if (delimiterIndex > 0 && delimiterIndex < message.length() - 1) {
            return message.substring(delimiterIndex + 1);
        }
        return message;
    }
}
