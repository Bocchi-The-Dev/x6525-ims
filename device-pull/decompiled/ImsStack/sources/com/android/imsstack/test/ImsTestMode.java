package com.android.imsstack.test;

import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class ImsTestMode {
    private static ImsTestMode sImsTestMode = new ImsTestMode();
    private static Map sTestModes = new HashMap(DeviceConfig.getSupportedSimCount());

    public static ImsTestMode getInstance() {
        return sImsTestMode;
    }

    private ImsTestMode() {
    }

    public synchronized void init(int i) {
        ImsLog.d("SLOT = " + i);
        if (((IImsTestMode) sTestModes.get(Integer.valueOf(i))) != null) {
            return;
        }
        TestMode testMode = new TestMode(i);
        testMode.init();
        sTestModes.put(Integer.valueOf(i), testMode);
    }

    public synchronized void cleanUp(int i) {
        ImsLog.d("SLOT = " + i);
        TestMode testMode = (TestMode) sTestModes.get(Integer.valueOf(i));
        if (testMode == null) {
            return;
        }
        testMode.cleanup();
        sTestModes.remove(Integer.valueOf(i));
    }

    public synchronized IImsTestMode getTestMode(int i) {
        IImsTestMode iImsTestMode = (IImsTestMode) sTestModes.get(Integer.valueOf(i));
        if (iImsTestMode != null) {
            return iImsTestMode;
        }
        TestMode testMode = new TestMode(i);
        testMode.init();
        sTestModes.put(Integer.valueOf(i), testMode);
        return testMode;
    }

    class TestMode implements IImsTestMode {
        private final int mSlotId;
        private int mTestmodes = 0;
        private int mExtraTestmask = 0;

        public void cleanup() {
        }

        TestMode(int i) {
            this.mSlotId = i;
        }

        public void init() {
            initFromConfig();
            if (isGenericTestMode() && isDebugEnabled()) {
                enableTestmode(256);
            }
            ImsLog.i("[ ImsTestMode(" + this.mSlotId + ") : testmodes=" + String.format("%08x", Integer.valueOf(this.mTestmodes)) + ", extraTestmask=" + String.format("%08x", Integer.valueOf(this.mExtraTestmask)) + " ]");
        }

        public boolean isDebugEnabled() {
            return isConfigEnabled(2);
        }

        @Override // com.android.imsstack.test.IImsTestMode
        public boolean isLocalHoldToneEnabled() {
            return isConfigEnabled(256);
        }

        @Override // com.android.imsstack.test.IImsTestMode
        public boolean isGenericTestMode() {
            return isConfigEnabled(4);
        }

        private void initFromConfig() {
            ImsLog.i("ImsTestMode(" + this.mSlotId + ") : init");
            if (ImsPrivateProperties.Persistent.getBoolean("test_ims_disabled", this.mSlotId)) {
                enableTestmode(1);
            }
            if (ImsPrivateProperties.Persistent.getBoolean("test_testmode_enabled", this.mSlotId)) {
                enableTestmode(4);
            }
            if (ImsPrivateProperties.Persistent.getBoolean("test_debug_enabled", this.mSlotId)) {
                enableTestmode(2);
            }
        }

        private void enableTestmode(int i) {
            this.mTestmodes = i | this.mTestmodes;
        }

        private boolean isConfigEnabled(int i) {
            return (this.mTestmodes & i) == i;
        }
    }
}
