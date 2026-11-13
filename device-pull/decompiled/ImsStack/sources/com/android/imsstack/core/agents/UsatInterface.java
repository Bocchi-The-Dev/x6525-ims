package com.android.imsstack.core.agents;

import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface UsatInterface {
    void cancelCommand(Usat$Command usat$Command);

    Usat$CallControlCommand createCallControlCommand(int i, String str, int i2, int i3, Usat$Listener usat$Listener);

    Usat$MoSmsControlCommand createMoSmsControlCommand(String str, String str2, int i, Usat$Listener usat$Listener);

    Usat$RegEventDownloadCommand createRegEventDownloadCommand(int i, Set set, Usat$Listener usat$Listener);

    boolean isInSetupEventList(int i);

    boolean isServiceAvailable(int i);

    void sendCommand(Usat$Command usat$Command);

    void updateSetupEventList(int[] iArr);
}
