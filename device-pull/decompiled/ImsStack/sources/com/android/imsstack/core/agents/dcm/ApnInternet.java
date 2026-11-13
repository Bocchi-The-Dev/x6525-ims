package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.os.Message;
import com.android.imsstack.core.agents.MsgProcInterface;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class ApnInternet extends Apn {
    public ApnInternet(Context context, int i) {
        super(context, i, EApnType.INTERNET);
        registerHandler(101, new HandleNetworkAvailable());
        registerHandler(107, new HandleNetworkLost());
        registerCallback(65535);
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public void cleanup() {
        super.cleanup();
    }

    final class HandleNetworkAvailable implements MsgProcInterface {
        private HandleNetworkAvailable() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            if (ApnInternet.this.mDataState != 2) {
                ImsLog.w("data state :: " + ApnInternet.this.mDataState + " >> 2");
                ApnInternet.this.setDataState(2);
                ApnInternet.this.sendDataStateUpdateMessage(EApnType.INTERNET, EDataState.DATA_STATE_CONNECTED);
            }
        }
    }

    final class HandleNetworkLost implements MsgProcInterface {
        private HandleNetworkLost() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            if (ApnInternet.this.mDataState != 0) {
                ImsLog.w("data state :: " + ApnInternet.this.mDataState + " >> 0");
                ApnInternet.this.setDataState(0);
                ApnInternet.this.sendDataStateUpdateMessage(EApnType.INTERNET, EDataState.DATA_STATE_DISCONNECTED);
            }
        }
    }
}
