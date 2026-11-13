package com.spreadtrum.ims.acs;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class RcsPermissionDeniedException extends RcsServiceException {
    static final long serialVersionUID = 1;

    public RcsPermissionDeniedException(String message) {
        super(message);
    }

    public RcsPermissionDeniedException(String message, Throwable cause) {
        super(message, cause);
    }

    public static void assertException(Exception e) throws RcsPermissionDeniedException {
        if (isIntendedException(e, RcsPermissionDeniedException.class)) {
            throw new RcsPermissionDeniedException(extractServerException(e), e);
        }
    }
}
