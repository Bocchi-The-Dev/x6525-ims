package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface GbaInterface extends IAgent {
    GbaCredentials getGbaKey(int i, int i2, boolean z, String str, String str2, boolean z2, int i3);

    public final class GbaCredentials {
        private final String mKey;
        private final int mReason;
        private final int mResult;
        private final String mTransactionId;

        public GbaCredentials(String str, String str2) {
            this.mResult = 0;
            this.mReason = SimAgent.IsimLoadedState.MAX_DELAY_MS;
            this.mTransactionId = str;
            this.mKey = str2;
        }

        public GbaCredentials(int i) {
            this.mResult = 1;
            this.mReason = i;
            this.mTransactionId = null;
            this.mKey = null;
        }

        public int getResult() {
            return this.mResult;
        }

        public int getReason() {
            return this.mReason;
        }

        public String getTransactionId() {
            return this.mTransactionId;
        }

        public String getKey() {
            return this.mKey;
        }
    }
}
