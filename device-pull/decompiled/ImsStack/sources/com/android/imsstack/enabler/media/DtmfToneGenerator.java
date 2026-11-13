package com.android.imsstack.enabler.media;

import android.media.ToneGenerator;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class DtmfToneGenerator {
    private final IBaseContext mContext;
    private boolean mIsToneGeneratorCreationFailed = false;
    private ToneGenerator mToneGenerator;

    public DtmfToneGenerator(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
    }

    public void play(int i, int i2) {
        if (this.mIsToneGeneratorCreationFailed) {
            ImsLog.d(this, "ToneGeneration has failed, skipping playback.");
            return;
        }
        try {
            if (this.mToneGenerator == null) {
                ImsLog.d(this, "Creating ToneGenerator instance.");
                this.mToneGenerator = createToneGenerator();
            }
            if (i2 <= 0) {
                i2 = 300;
            }
            ImsLog.d(this, "startTone: tone=" + i + ", duration=" + i2);
            this.mToneGenerator.startTone(i, i2);
        } catch (RuntimeException e) {
            ImsLog.e(this, this.mContext.getSlotId(), "Exception caught while playing tone: " + e);
            this.mIsToneGeneratorCreationFailed = true;
            ToneGenerator toneGenerator = this.mToneGenerator;
            if (toneGenerator != null) {
                toneGenerator.release();
                this.mToneGenerator = null;
            }
        }
    }

    public void release() {
        ToneGenerator toneGenerator = this.mToneGenerator;
        if (toneGenerator != null) {
            toneGenerator.release();
            this.mToneGenerator = null;
        }
        this.mIsToneGeneratorCreationFailed = false;
    }

    public ToneGenerator createToneGenerator() {
        return new ToneGenerator(0, 80);
    }

    public boolean isToneGeneratorCreationFailed() {
        return this.mIsToneGeneratorCreationFailed;
    }
}
