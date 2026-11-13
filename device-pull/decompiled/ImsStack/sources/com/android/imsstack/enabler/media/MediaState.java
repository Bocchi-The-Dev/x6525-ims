package com.android.imsstack.enabler.media;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public abstract class MediaState {
    private int mMediaState = 0;
    private int mMediaType;

    public MediaState(int i) {
        this.mMediaType = i;
    }

    protected int getMediaState() {
        return this.mMediaState;
    }

    protected void setMediaState(int i) {
        if (this.mMediaState != i) {
            ImsLog.d("Media[" + getMediaType() + "] state updated :: " + mediaStateToString(this.mMediaState) + " >> " + mediaStateToString(i));
            this.mMediaState = i;
        }
    }

    protected int getMediaType() {
        return this.mMediaType;
    }

    protected boolean isIdle() {
        return getMediaState() == 0;
    }

    protected boolean isOpening() {
        return getMediaState() == 1;
    }

    protected boolean isLive() {
        return getMediaState() == 2;
    }

    protected boolean isClosed() {
        return getMediaState() == 3;
    }

    private String mediaStateToString(int i) {
        if (i == 0) {
            return "IDLE";
        }
        if (i == 1) {
            return "OPENING";
        }
        if (i == 2) {
            return "LIVE";
        }
        if (i == 3) {
            return "CLOSED";
        }
        return "__UNKNOWN__";
    }
}
