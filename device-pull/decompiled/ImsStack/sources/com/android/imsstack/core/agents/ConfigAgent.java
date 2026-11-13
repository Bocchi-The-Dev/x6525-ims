package com.android.imsstack.core.agents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.XmlResourceParser;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.text.TextUtils;
import android.util.ArraySet;
import com.android.imsstack.R;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.carrier.SimCarrierId;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.core.config.ConfigXmlUtils;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import com.android.imsstack.util.IndentingPrintWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import kotlin.ranges.IntProgression$$ExternalSyntheticBUOutline0;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes.dex */
public class ConfigAgent implements ConfigInterface {
    protected static final String ACTION_CLEAR_CONFIG = "com.android.imsstack.action.CLEAR_CONFIG";
    protected static final String ACTION_GET_CONFIG = "com.android.imsstack.action.GET_CONFIG";
    protected static final String ACTION_GET_PROP = "com.android.imsstack.action.GET_PROP";
    protected static final String ACTION_SET_CONFIG = "com.android.imsstack.action.SET_CONFIG";
    protected static final String ACTION_SET_PROP = "com.android.imsstack.action.SET_PROP";
    protected static final String KEY_COMMITTABLE = "committable";
    protected static final String KEY_CONFIG_FROM_XML = "config_from_xml";
    protected static final String KEY_CONFIG_KEYS = "config_keys";
    protected static final String KEY_NAME = "name";
    protected static final String KEY_SLOT_ID = "slot_id";
    protected static final String KEY_VALUE = "value";
    protected static final int RESULT_COMMITTABLE_OK = 12;
    protected static final int RESULT_OK = 1;
    private SimCarrierId mCarrierId;
    private volatile boolean mConfigLoaded;
    private XmlPullParserFactory mFactory;
    private final int mSlotId;
    private PersistableBundle mTestConfig;
    private final Set mListeners = new CopyOnWriteArraySet();
    private final PersistableBundle mDefaultInternalConfig = new PersistableBundle();
    private final PersistableBundle mCarrierInternalConfig = new PersistableBundle();
    private final PersistableBundle mCarrierInternalOverrideConfig = new PersistableBundle();
    private final PersistableBundle mDefaultPublicConfig = new PersistableBundle();
    private final PersistableBundle mCarrierPublicConfig = new PersistableBundle();
    private final CarrierConfig mCarrierConfig = new CarrierConfig();
    private final IntentReceiver mIntentReceiver = new IntentReceiver();

    public ConfigAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mDefaultInternalConfig.putAll(readCarrierConfigFromAsset("carrier_config/carrier_config.xml", null));
        this.mDefaultPublicConfig.putAll(readCarrierConfigFromAsset("carrier_config/public/carrier_config.xml", null));
        this.mIntentReceiver.register();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        this.mIntentReceiver.unregister();
        this.mListeners.clear();
        this.mDefaultInternalConfig.clear();
        this.mCarrierInternalConfig.clear();
        this.mCarrierInternalOverrideConfig.clear();
        this.mDefaultPublicConfig.clear();
        this.mCarrierPublicConfig.clear();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void dump(IndentingPrintWriter indentingPrintWriter) {
        if (this.mSlotId == 0) {
            dumpCarrierConfig(indentingPrintWriter, "DefaultInternalConfig", this.mDefaultInternalConfig);
            dumpCarrierConfig(indentingPrintWriter, "DefaultPublicConfig", this.mDefaultPublicConfig);
            indentingPrintWriter.flush();
        }
        indentingPrintWriter.println("Slot" + this.mSlotId + ":");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("configLoaded=" + this.mConfigLoaded);
        StringBuilder sb = new StringBuilder("carrierId=");
        Object obj = this.mCarrierId;
        if (obj == null) {
            obj = "unknown";
        }
        sb.append(obj);
        indentingPrintWriter.println(sb.toString());
        indentingPrintWriter.println("cachedConfig=" + getFileNameForLogging(getCachedConfigFile(this.mSlotId)));
        indentingPrintWriter.println();
        dumpCarrierConfig(indentingPrintWriter, "CarrierInternalConfig", this.mCarrierInternalConfig);
        dumpCarrierConfig(indentingPrintWriter, "CarrierPublicConfig", this.mCarrierPublicConfig);
        dumpCarrierConfig(indentingPrintWriter, "CarrierInternalOverrideConfig", this.mCarrierInternalOverrideConfig);
        dumpCarrierConfig(indentingPrintWriter, "TestOverrideConfig", this.mTestConfig);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.println();
    }

    @Override // com.android.imsstack.core.agents.ConfigInterface
    public CarrierConfig getCarrierConfig() {
        return this.mCarrierConfig;
    }

    @Override // com.android.imsstack.core.agents.ConfigInterface
    public PersistableBundle readTestConfig() {
        PersistableBundle persistableBundle = this.mTestConfig;
        if (persistableBundle != null) {
            return persistableBundle;
        }
        try {
            FileInputStream fileInputStreamOpenFileInput = AppContext.getInstance().openFileInput("test_carrier_config.xml");
            try {
                this.mTestConfig = PersistableBundle.readFromStream(fileInputStreamOpenFileInput);
                if (fileInputStreamOpenFileInput != null) {
                    fileInputStreamOpenFileInput.close();
                }
            } catch (Throwable th) {
                if (fileInputStreamOpenFileInput != null) {
                    try {
                        fileInputStreamOpenFileInput.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (FileNotFoundException unused) {
            ImsLog.d(this, this.mSlotId, "readTestConfig: not found");
            this.mTestConfig = new PersistableBundle();
        } catch (Exception e) {
            ImsLog.d(this, this.mSlotId, "readTestConfig: " + e.toString());
            this.mTestConfig = new PersistableBundle();
        }
        return this.mTestConfig;
    }

    @Override // com.android.imsstack.core.agents.ConfigInterface
    public boolean writeTestConfig(PersistableBundle persistableBundle) {
        if (persistableBundle == null) {
            return false;
        }
        AppContext.getInstance().deleteFile("test_carrier_config.xml");
        if (persistableBundle.isEmpty()) {
            return true;
        }
        try {
            FileOutputStream fileOutputStreamOpenFileOutput = AppContext.getInstance().openFileOutput("test_carrier_config.xml", 32768);
            try {
                persistableBundle.writeToStream(fileOutputStreamOpenFileOutput);
                ImsLog.d(this, this.mSlotId, "writeTestConfig: Ok");
                if (fileOutputStreamOpenFileOutput == null) {
                    return true;
                }
                fileOutputStreamOpenFileOutput.close();
                return true;
            } catch (Throwable th) {
                if (fileOutputStreamOpenFileOutput != null) {
                    try {
                        fileOutputStreamOpenFileOutput.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException e) {
            ImsLog.d(this, this.mSlotId, "writeTestConfig: " + e.toString());
            return false;
        }
    }

    @Override // com.android.imsstack.core.agents.ConfigInterface
    public void addListener(ConfigInterface.Listener listener) {
        if (listener == null) {
            IntProgression$$ExternalSyntheticBUOutline0.m("Listener must not be null.");
        } else {
            this.mListeners.add(listener);
        }
    }

    @Override // com.android.imsstack.core.agents.ConfigInterface
    public void removeListener(ConfigInterface.Listener listener) {
        if (listener == null) {
            IntProgression$$ExternalSyntheticBUOutline0.m("Listener must not be null.");
        } else {
            this.mListeners.remove(listener);
        }
    }

    @Override // com.android.imsstack.core.agents.ConfigInterface
    public void notifyCarrierConfigChangedForNative() {
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        if (system != null) {
            system.notifyConfigurationChanged(0);
        }
    }

    protected void notifyCarrierConfigChanged(final int i) {
        ImsLog.i(this, this.mSlotId, "notifyCarrierConfigChanged: subId=" + i);
        AppContext.runTask(new Runnable() { // from class: com.android.imsstack.core.agents.ConfigAgent$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyCarrierConfigChanged$0(i);
            }
        }, 0L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyCarrierConfigChanged$0(int i) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((ConfigInterface.Listener) it.next()).onCarrierConfigChanged(this.mSlotId, i);
        }
    }

    public void updateCarrierConfig(int i, SimCarrierId simCarrierId) {
        PersistableBundle persistableBundle = new PersistableBundle();
        persistableBundle.putAll(this.mDefaultInternalConfig);
        this.mCarrierInternalConfig.clear();
        PersistableBundle carrierConfig = readCarrierConfig(i, simCarrierId);
        int[] intArray = carrierConfig.getIntArray("ims.parent_carrier_ids_int_array");
        if (intArray != null && intArray.length > 0) {
            int length = intArray.length;
            for (int i2 = 0; i2 < length; i2 += RESULT_OK) {
                this.mCarrierInternalConfig.putAll(readCarrierConfig(i, new SimCarrierId.Builder().setCarrierId(intArray[i2]).build()));
            }
        }
        this.mCarrierInternalConfig.putAll(carrierConfig);
        this.mCarrierInternalConfig.putAll(readCarrierConfigFromRes(R.xml.carrier_config_override, simCarrierId));
        persistableBundle.putAll(this.mCarrierInternalConfig);
        persistableBundle.putAll(getCarrierConfig(i));
        this.mCarrierInternalOverrideConfig.clear();
        this.mCarrierInternalOverrideConfig.putAll(getCarrierInternalConfig(i));
        persistableBundle.putAll(this.mCarrierInternalOverrideConfig);
        this.mCarrierPublicConfig.clear();
        if (persistableBundle.getBoolean("ims.override_public_config_bool", true)) {
            ImsLog.d(this, this.mSlotId, "Overriding public configs...");
            persistableBundle.putAll(this.mDefaultPublicConfig);
            if (intArray != null && intArray.length > 0) {
                int length2 = intArray.length;
                for (int i3 = 0; i3 < length2; i3 += RESULT_OK) {
                    this.mCarrierPublicConfig.putAll(readCarrierConfig(i, new SimCarrierId.Builder().setCarrierId(intArray[i3]).build(), false));
                }
            }
            this.mCarrierPublicConfig.putAll(readCarrierConfig(i, simCarrierId, false));
            persistableBundle.putAll(this.mCarrierPublicConfig);
        }
        this.mIntentReceiver.setOriginalCarrierConfig(persistableBundle);
        overrideHiddenConfigs(i, persistableBundle);
        PersistableBundle testConfig = readTestConfig();
        if (simCarrierId.isSimLoaded()) {
            deleteCachedConfigFile(this.mSlotId);
            if (shouldUseCachedConfigWhenNoSim(persistableBundle) || shouldUseCachedConfigWhenNoSim(testConfig)) {
                saveCachedConfigToXml(simCarrierId, persistableBundle);
            }
        } else {
            PersistableBundle cachedConfigFromXml = readCachedConfigFromXml(simCarrierId);
            this.mCarrierInternalOverrideConfig.putAll(cachedConfigFromXml);
            persistableBundle.putAll(cachedConfigFromXml);
        }
        ImsLog.d(this, this.mSlotId, "updateCarrierConfig: " + persistableBundle.toString());
        overrideTestConfigs(persistableBundle, testConfig);
        this.mCarrierConfig.setConfig(persistableBundle, this.mSlotId);
        if (!this.mConfigLoaded) {
            this.mConfigLoaded = true;
        }
        this.mCarrierId = simCarrierId;
        notifyCarrierConfigChanged(i);
        notifyCarrierConfigChangedForNative();
    }

    protected void overrideHiddenConfigs(int i, PersistableBundle persistableBundle) {
        if (persistableBundle.containsKey("apims.carrier_config_bundle")) {
            PersistableBundle persistableBundle2 = persistableBundle.getPersistableBundle("apims.carrier_config_bundle");
            persistableBundle.remove("apims.carrier_config_bundle");
            if (persistableBundle2.isEmpty()) {
                return;
            }
            ImsLog.i(this, this.mSlotId, "Override internal settings for the hidden key");
            persistableBundle.putAll(persistableBundle2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void overrideTestConfigs(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        ImsLog.i(this, this.mSlotId, "overrideTestConfigs...");
        if (ImsPrivateProperties.Persistent.getBoolean("use_predefined_ua_string", false, this.mSlotId)) {
            String str = ImsPrivateProperties.Persistent.get("config_ua_string", this.mSlotId);
            if (!TextUtils.isEmpty(str)) {
                ImsLog.d(this, this.mSlotId, "Use predefined UA string: " + str);
                persistableBundle.putString("ims.ims_user_agent_string", str);
            }
        }
        if (persistableBundle2.isEmpty()) {
            return;
        }
        persistableBundle.putAll(persistableBundle2);
        for (String str2 : persistableBundle2.keySet()) {
            ImsLog.d(this, this.mSlotId, str2 + "=" + CarrierConfig.getValue(persistableBundle2, str2));
        }
    }

    private PersistableBundle getCarrierConfig(int i) {
        return ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).getConfigForSubId(i, (String[]) Stream.of((Object[]) new String[][]{CarrierConfig.IMS_COMMON_KEYS, CarrierConfig.IMS_PREFIX_KEYS, CarrierConfig.IMS_VOICE_PREFIX_KEYS, CarrierConfig.IMS_SMS_PREFIX_KEYS, CarrierConfig.IMS_RTT_PREFIX_KEYS, CarrierConfig.IMS_EMERGENCY_PREFIX_KEYS, CarrierConfig.IMS_VT_PREFIX_KEYS, CarrierConfig.IMS_WFC_PREFIX_KEYS, CarrierConfig.IMS_SS_PREFIX_KEYS, new String[]{"apims.carrier_config_bundle"}}).flatMap(new Function() { // from class: com.android.imsstack.core.agents.ConfigAgent$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Stream.of((Object[]) obj);
            }
        }).toArray(new IntFunction() { // from class: com.android.imsstack.core.agents.ConfigAgent$$ExternalSyntheticLambda2
            @Override // java.util.function.IntFunction
            public final Object apply(int i2) {
                return ConfigAgent.m103$r8$lambda$nznvVVXsV1iVeDgz6b8xpENeDU(i2);
            }
        }));
    }

    /* JADX INFO: renamed from: $r8$lambda$nznvVV-XsV1iVeDgz6b8xpENeDU, reason: not valid java name */
    public static /* synthetic */ String[] m103$r8$lambda$nznvVVXsV1iVeDgz6b8xpENeDU(int i) {
        return new String[i];
    }

    private PersistableBundle getCarrierInternalConfig(int i) {
        PersistableBundle configForSubId = ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).getConfigForSubId(i, (String[]) this.mDefaultInternalConfig.keySet().toArray(new String[0]));
        configForSubId.remove("carrier_config_applied_bool");
        configForSubId.remove("carrier_config_version_string");
        return configForSubId;
    }

    protected PersistableBundle readCarrierConfig(int i, SimCarrierId simCarrierId) {
        return readCarrierConfig(i, simCarrierId, true);
    }

    private PersistableBundle readCarrierConfig(int i, SimCarrierId simCarrierId, boolean z) {
        String carrierConfigFile = getCarrierConfigFile(i, simCarrierId, z ? "carrier_config" : "carrier_config/public");
        boolean zIsEmpty = TextUtils.isEmpty(carrierConfigFile);
        int i2 = this.mSlotId;
        if (zIsEmpty) {
            ImsLog.d(this, i2, "readCarrierConfig: No matched carrier configuration - " + simCarrierId);
            return new PersistableBundle();
        }
        ImsLog.d(this, i2, "readCarrierConfig: " + carrierConfigFile);
        return readCarrierConfigFromAsset(carrierConfigFile, simCarrierId);
    }

    private PersistableBundle readCarrierConfigFromAsset(String str, SimCarrierId simCarrierId) {
        try {
            InputStream inputStreamOpen = AppContext.getInstance().getAssets().open(str);
            try {
                synchronized (this) {
                    try {
                        if (this.mFactory == null) {
                            this.mFactory = XmlPullParserFactory.newInstance();
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
                XmlPullParser xmlPullParserNewPullParser = this.mFactory.newPullParser();
                xmlPullParserNewPullParser.setInput(inputStreamOpen, "utf-8");
                PersistableBundle configFromXml = readConfigFromXml(xmlPullParserNewPullParser, simCarrierId);
                if (inputStreamOpen == null) {
                    return configFromXml;
                }
                inputStreamOpen.close();
                return configFromXml;
            } catch (Throwable th2) {
                if (inputStreamOpen != null) {
                    try {
                        inputStreamOpen.close();
                    } catch (Throwable th3) {
                        th2.addSuppressed(th3);
                    }
                }
                throw th2;
            }
        } catch (IOException | IllegalArgumentException | XmlPullParserException e) {
            ImsLog.e(this, this.mSlotId, "readCarrierConfigFromAsset: " + e.toString());
            return new PersistableBundle();
        }
    }

    private PersistableBundle readCarrierConfigFromRes(int i, SimCarrierId simCarrierId) {
        try {
            XmlResourceParser xml = AppContext.getInstance().getResources().getXml(i);
            try {
                PersistableBundle configFromXml = readConfigFromXml(xml, simCarrierId);
                if (xml == null) {
                    return configFromXml;
                }
                xml.close();
                return configFromXml;
            } catch (Throwable th) {
                if (xml != null) {
                    try {
                        xml.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException | XmlPullParserException e) {
            ImsLog.e(this, this.mSlotId, "readCarrierConfigFromRes: " + e.toString());
            return new PersistableBundle();
        }
    }

    /* JADX WARN: Code duplicated, block: B:33:0x00c6  */
    private String getCarrierConfigFile(int i, SimCarrierId simCarrierId, String str) {
        String str2;
        if (simCarrierId.getCarrierId() == -1) {
            if (TextUtils.isEmpty(simCarrierId.getMcc()) || TextUtils.isEmpty(simCarrierId.getMnc())) {
                str2 = null;
            } else {
                str2 = "carrier_config_mccmnc_" + simCarrierId.getMcc() + simCarrierId.getMnc() + ".xml";
            }
        } else {
            try {
                String[] list = AppContext.getInstance().getAssets().list(str);
                TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(i);
                String str3 = "carrier_config_carrierid_" + simCarrierId.getSpecificCarrierId() + "_";
                String str4 = "carrier_config_carrierid_" + simCarrierId.getCarrierId() + "_";
                String str5 = "carrier_config_carrierid_" + telephonyManagerProxy.getCarrierIdFromSimMccMnc() + "_";
                int length = list.length;
                String str6 = null;
                int i2 = 0;
                String str7 = null;
                while (true) {
                    if (i2 >= length) {
                        str2 = null;
                        break;
                    }
                    String str8 = list[i2];
                    if (str8.startsWith(str3)) {
                        str2 = str8;
                        break;
                    }
                    if (str8.startsWith(str4)) {
                        str7 = str8;
                    } else if (str8.startsWith(str5)) {
                        str6 = str8;
                    }
                    i2 += RESULT_OK;
                }
                if (TextUtils.isEmpty(str2)) {
                    if (!TextUtils.isEmpty(str7)) {
                        str2 = str7;
                    } else if (TextUtils.isEmpty(str6)) {
                        str2 = null;
                    } else {
                        str2 = str6;
                    }
                }
            } catch (IOException e) {
                ImsLog.e(this, this.mSlotId, "getCarrierConfigFile: " + e);
                return null;
            }
        }
        if (TextUtils.isEmpty(str2)) {
            return null;
        }
        return str + "/" + str2;
    }

    private PersistableBundle readConfigFromXml(XmlPullParser xmlPullParser, SimCarrierId simCarrierId) throws XmlPullParserException, IOException {
        PersistableBundle persistableBundle = new PersistableBundle();
        while (true) {
            int next = xmlPullParser.next();
            if (next == RESULT_OK) {
                return persistableBundle;
            }
            if (next == 2 && "carrier_config".equals(xmlPullParser.getName()) && checkFilters(xmlPullParser, simCarrierId)) {
                persistableBundle.putAll(ConfigXmlUtils.readConfig(xmlPullParser));
            }
        }
    }

    private boolean checkFilters(XmlPullParser xmlPullParser, SimCarrierId simCarrierId) {
        int i = 0;
        while (true) {
            if (i >= xmlPullParser.getAttributeCount()) {
                return true;
            }
            String attributeName = xmlPullParser.getAttributeName(i);
            String attributeValue = xmlPullParser.getAttributeValue(i);
            attributeName.hashCode();
            switch (attributeName) {
                case "cid":
                    if (simCarrierId != null && !matchOnCarrierId(attributeValue, simCarrierId)) {
                        return false;
                    }
                    break;
                    break;
                case "mcc":
                    if (simCarrierId != null && !attributeValue.equals(simCarrierId.getMcc())) {
                        return false;
                    }
                    break;
                    break;
                case "mnc":
                    if (simCarrierId != null && !attributeValue.equals(simCarrierId.getMnc())) {
                        return false;
                    }
                    break;
                    break;
                case "spn":
                    if (simCarrierId != null && !matchOnSpn(attributeValue, simCarrierId)) {
                        return false;
                    }
                    break;
                    break;
                case "gid1":
                    if (simCarrierId != null && !attributeValue.equalsIgnoreCase(simCarrierId.getGid1())) {
                        return false;
                    }
                    break;
                    break;
                case "imsi":
                    if (simCarrierId != null && !matchOnImsi(attributeValue, simCarrierId)) {
                        return false;
                    }
                    break;
                    break;
                default:
                    ImsLog.w(this, this.mSlotId, "Unknown attribute: " + attributeName + "=" + attributeValue);
                    return false;
            }
            i += RESULT_OK;
        }
    }

    private static boolean matchOnCarrierId(String str, SimCarrierId simCarrierId) {
        try {
            int i = Integer.parseInt(str);
            return i == simCarrierId.getCarrierId() || i == simCarrierId.getSpecificCarrierId();
        } catch (NumberFormatException unused) {
            return false;
        }
    }

    private static boolean matchOnImsi(String str, SimCarrierId simCarrierId) {
        String imsi = simCarrierId.getImsi();
        if (imsi != null) {
            return Pattern.compile(str, 2).matcher(imsi).matches();
        }
        return false;
    }

    private static boolean matchOnSpn(String str, SimCarrierId simCarrierId) {
        String spn = simCarrierId.getSpn();
        if ("null".equalsIgnoreCase(str)) {
            return TextUtils.isEmpty(spn);
        }
        if (spn != null) {
            return Pattern.compile(str, 2).matcher(spn).matches();
        }
        return false;
    }

    private static void dumpCarrierConfig(IndentingPrintWriter indentingPrintWriter, String str, PersistableBundle persistableBundle) {
        indentingPrintWriter.println(str + ":");
        if (persistableBundle != null) {
            indentingPrintWriter.increaseIndent();
            indentingPrintWriter.increaseIndent();
            String[] keys = getKeys(persistableBundle);
            int length = keys.length;
            for (int i = 0; i < length; i += RESULT_OK) {
                String str2 = keys[i];
                indentingPrintWriter.println(str2 + "=" + CarrierConfig.getValue(persistableBundle, str2));
            }
            indentingPrintWriter.decreaseIndent();
            indentingPrintWriter.decreaseIndent();
        }
        indentingPrintWriter.println();
    }

    private static String[] getKeys(PersistableBundle persistableBundle) {
        String[] strArr = (String[]) persistableBundle.keySet().toArray(new String[0]);
        Arrays.sort(strArr);
        return strArr;
    }

    private static boolean shouldUseCachedConfigWhenNoSim(PersistableBundle persistableBundle) {
        return persistableBundle.getBoolean("ims.use_config_of_last_inserted_sim_when_no_sim_bool");
    }

    private PersistableBundle readCachedConfigFromXml(SimCarrierId simCarrierId) {
        String cachedConfigFile = getCachedConfigFile(this.mSlotId);
        if (cachedConfigFile == null) {
            ImsLog.d(this, this.mSlotId, "No cached config");
            return PersistableBundle.EMPTY;
        }
        if (simCarrierId.isSimLocked() && !cachedConfigFile.contains(simCarrierId.getIccId())) {
            ImsLog.d(this, this.mSlotId, "No cached config on SIM LOCKED");
            return PersistableBundle.EMPTY;
        }
        ImsLog.d(this, this.mSlotId, "readCachecConfig: " + getFileNameForLogging(cachedConfigFile));
        try {
            FileInputStream fileInputStreamOpenFileInput = AppContext.getInstance().openFileInput(cachedConfigFile);
            try {
                PersistableBundle fromStream = PersistableBundle.readFromStream(fileInputStreamOpenFileInput);
                if (fileInputStreamOpenFileInput == null) {
                    return fromStream;
                }
                fileInputStreamOpenFileInput.close();
                return fromStream;
            } catch (Throwable th) {
                if (fileInputStreamOpenFileInput != null) {
                    try {
                        fileInputStreamOpenFileInput.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Exception e) {
            ImsLog.d(this, this.mSlotId, "No cached config: " + e.toString());
            return PersistableBundle.EMPTY;
        }
    }

    private void saveCachedConfigToXml(SimCarrierId simCarrierId, PersistableBundle persistableBundle) {
        String fileNameForCachedConfig = getFileNameForCachedConfig(this.mSlotId, simCarrierId.getSpecificCarrierId(), simCarrierId.getMcc() + simCarrierId.getMnc(), simCarrierId.getIccId());
        try {
            FileOutputStream fileOutputStreamOpenFileOutput = AppContext.getInstance().openFileOutput(fileNameForCachedConfig, 32768);
            try {
                persistableBundle.writeToStream(fileOutputStreamOpenFileOutput);
                ImsLog.d(this, this.mSlotId, "saveCachecConfig: " + getFileNameForLogging(fileNameForCachedConfig));
                if (fileOutputStreamOpenFileOutput != null) {
                    fileOutputStreamOpenFileOutput.close();
                }
            } catch (Throwable th) {
                if (fileOutputStreamOpenFileOutput != null) {
                    try {
                        fileOutputStreamOpenFileOutput.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException e) {
            ImsLog.w(this, this.mSlotId, e.toString());
            deleteCachedConfigFile(this.mSlotId);
        }
    }

    private static String getCachedConfigFile(int i) {
        String fileNamePrefixForCachedConfig = getFileNamePrefixForCachedConfig(i);
        String[] strArrFileList = AppContext.getInstance().fileList();
        int length = strArrFileList.length;
        for (int i2 = 0; i2 < length; i2 += RESULT_OK) {
            String str = strArrFileList[i2];
            if (str.startsWith(fileNamePrefixForCachedConfig)) {
                return str;
            }
        }
        return null;
    }

    private static void deleteCachedConfigFile(int i) {
        String fileNamePrefixForCachedConfig = getFileNamePrefixForCachedConfig(i);
        String[] strArrFileList = AppContext.getInstance().fileList();
        int length = strArrFileList.length;
        for (int i2 = 0; i2 < length; i2 += RESULT_OK) {
            String str = strArrFileList[i2];
            if (str.startsWith(fileNamePrefixForCachedConfig)) {
                ImsLog.d(i, "deleteCachedConfig: " + getFileNameForLogging(str));
                AppContext.getInstance().deleteFile(str);
            }
        }
    }

    private static String getFileNameForCachedConfig(int i, int i2, String str, String str2) {
        StringBuilder sb = new StringBuilder();
        sb.append(getFileNamePrefixForCachedConfig(i));
        sb.append("_");
        sb.append(str2);
        sb.append("_");
        Object objValueOf = str;
        if (i2 != -1) {
            objValueOf = Integer.valueOf(i2);
        }
        sb.append(objValueOf);
        sb.append(".xml");
        return sb.toString();
    }

    private static String getFileNamePrefixForCachedConfig(int i) {
        return "carrier_config_slot" + i;
    }

    private static String getFileNameForLogging(String str) {
        String[] strArrSplit;
        return (TextUtils.isEmpty(str) || (strArrSplit = str.split("_")) == null || strArrSplit.length <= 2) ? str : getFileNameForLogging(str, strArrSplit[strArrSplit.length - 2]);
    }

    private static String getFileNameForLogging(String str, String str2) {
        if (ImsLog.isDebuggable()) {
            return str;
        }
        return ((str2 != null ? str2.length() : 0) <= 5 || str == null) ? str : str.replace(str2.substring(5), "***************");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String objectToString(Object obj) {
        if (obj == null) {
            return "(null)";
        }
        if (obj.getClass().isArray()) {
            if (obj instanceof int[]) {
                return Arrays.toString((int[]) obj);
            }
            if (obj instanceof long[]) {
                return Arrays.toString((long[]) obj);
            }
            if (obj instanceof String[]) {
                return Arrays.toString((String[]) obj);
            }
            if (obj instanceof double[]) {
                return Arrays.toString((double[]) obj);
            }
        }
        return String.valueOf(obj);
    }

    final class IntentReceiver extends BroadcastReceiver {
        private PersistableBundle mOriginalCarrierConfig;

        private IntentReceiver() {
        }

        public void register() {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ConfigAgent.ACTION_GET_CONFIG);
            intentFilter.addAction(ConfigAgent.ACTION_SET_CONFIG);
            intentFilter.addAction(ConfigAgent.ACTION_CLEAR_CONFIG);
            intentFilter.addAction(ConfigAgent.ACTION_GET_PROP);
            intentFilter.addAction(ConfigAgent.ACTION_SET_PROP);
            intentFilter.addAction("com.android.imsstack.TEST_CARRIER_CONFIG_PUT");
            intentFilter.addAction("com.android.imsstack.TEST_CARRIER_CONFIG_APPLY");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        public void setOriginalCarrierConfig(PersistableBundle persistableBundle) {
            if (ImsUtils.IS_USER) {
                return;
            }
            PersistableBundle persistableBundle2 = this.mOriginalCarrierConfig;
            if (persistableBundle2 == null) {
                this.mOriginalCarrierConfig = persistableBundle.deepCopy();
            } else {
                persistableBundle2.clear();
                this.mOriginalCarrierConfig.putAll(persistableBundle);
            }
        }

        /* JADX WARN: Code duplicated, block: B:65:0x01a5  */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (this.mOriginalCarrierConfig == null) {
                return;
            }
            String action = intent.getAction();
            int intExtra = intent.getIntExtra(ConfigAgent.KEY_SLOT_ID, -1);
            int targetSlotId = getTargetSlotId(intExtra);
            boolean z = false;
            boolean booleanExtra = intent.getBooleanExtra(ConfigAgent.KEY_COMMITTABLE, false);
            ImsLog.i(this, ConfigAgent.this.mSlotId, "onReceive: " + ImsLog.lastSubString(action, ".") + ", slotId=" + intExtra + ", targetSlotId=" + targetSlotId + ", committable=" + booleanExtra);
            if (targetSlotId != ConfigAgent.this.mSlotId) {
                return;
            }
            boolean zEquals = ConfigAgent.ACTION_SET_CONFIG.equals(action);
            int i = ConfigAgent.RESULT_OK;
            if (zEquals) {
                intent.removeExtra(ConfigAgent.KEY_SLOT_ID);
                intent.removeExtra(ConfigAgent.KEY_COMMITTABLE);
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    Set config = setConfig(extras);
                    if (!config.isEmpty()) {
                        setResultData("unprocessed-keys=" + config.toString());
                    }
                }
            } else if (ConfigAgent.ACTION_CLEAR_CONFIG.equals(action)) {
                clearConfig(intent.getStringArrayExtra(ConfigAgent.KEY_CONFIG_KEYS));
            } else {
                if (ConfigAgent.ACTION_GET_CONFIG.equals(action)) {
                    setResultData(getConfig(intent.getStringArrayExtra(ConfigAgent.KEY_CONFIG_KEYS)));
                } else {
                    if (ConfigAgent.ACTION_GET_PROP.equals(action)) {
                        String stringExtra = intent.getStringExtra(ConfigAgent.KEY_NAME);
                        if (stringExtra != null && !stringExtra.isEmpty()) {
                            String str = ImsPrivateProperties.Persistent.get(stringExtra, null, ConfigAgent.this.mSlotId);
                            StringBuilder sb = new StringBuilder();
                            sb.append(stringExtra);
                            sb.append("=");
                            sb.append(str != null ? str : "(null)");
                            setResultData(sb.toString());
                        }
                        setResultCode(ConfigAgent.RESULT_OK);
                        return;
                    }
                    if (ConfigAgent.ACTION_SET_PROP.equals(action)) {
                        String stringExtra2 = intent.getStringExtra(ConfigAgent.KEY_NAME);
                        if (stringExtra2 != null && !stringExtra2.isEmpty()) {
                            String stringExtra3 = intent.getStringExtra(ConfigAgent.KEY_VALUE);
                            ConfigAgent configAgent = ConfigAgent.this;
                            if (stringExtra3 == null) {
                                ImsPrivateProperties.Persistent.remove(stringExtra2, configAgent.mSlotId);
                            } else {
                                ImsPrivateProperties.Persistent.set(stringExtra2, stringExtra3, configAgent.mSlotId);
                            }
                            StringBuilder sb2 = new StringBuilder();
                            sb2.append(stringExtra2);
                            sb2.append("=");
                            sb2.append(stringExtra3 != null ? stringExtra3 : "(null)");
                            setResultData(sb2.toString());
                        }
                        setResultCode(ConfigAgent.RESULT_OK);
                        return;
                    }
                    if ("com.android.imsstack.TEST_CARRIER_CONFIG_PUT".equals(action)) {
                        String stringExtra4 = intent.getStringExtra(ConfigAgent.KEY_NAME);
                        if (ImsPrivateProperties.Persistent.isConfigProperty(stringExtra4)) {
                            String stringExtra5 = intent.getStringExtra(ConfigAgent.KEY_VALUE);
                            ImsLog.d(this, ConfigAgent.this.mSlotId, "TestCarrierConfigPut: [" + stringExtra4 + "=" + stringExtra5 + "]");
                            if (stringExtra5 == null) {
                                stringExtra5 = "";
                            }
                            ImsPrivateProperties.Persistent.set(stringExtra4, stringExtra5, ConfigAgent.this.mSlotId);
                        } else {
                            putConfig(stringExtra4, intent);
                        }
                    } else if ("com.android.imsstack.TEST_CARRIER_CONFIG_APPLY".equals(action)) {
                        ImsLog.d(this, ConfigAgent.this.mSlotId, "TestCarrierConfigApply");
                        z = ConfigAgent.RESULT_OK;
                    }
                }
                if (z) {
                    commitConfig();
                    i = ConfigAgent.RESULT_COMMITTABLE_OK;
                }
                setResultCode(i);
            }
            z = booleanExtra;
            if (z) {
                commitConfig();
                i = ConfigAgent.RESULT_COMMITTABLE_OK;
            }
            setResultCode(i);
        }

        private void putConfig(String str, Intent intent) {
            String strValueOf;
            String strValueOf2;
            if (str.endsWith("_string")) {
                String stringExtra = intent.getStringExtra(ConfigAgent.KEY_VALUE);
                strValueOf = stringExtra != null ? stringExtra : "(null)";
                ConfigAgent.this.mTestConfig.putString(str, stringExtra);
                ConfigAgent.this.mCarrierConfig.getConfig().putString(str, stringExtra);
            } else if (str.endsWith("_string_array")) {
                String[] stringArrayExtra = intent.getStringArrayExtra(ConfigAgent.KEY_VALUE);
                strValueOf = stringArrayExtra != null ? Arrays.toString(stringArrayExtra) : "(null)";
                ConfigAgent.this.mTestConfig.putStringArray(str, stringArrayExtra);
                ConfigAgent.this.mCarrierConfig.getConfig().putStringArray(str, stringArrayExtra);
            } else if (str.endsWith("_int")) {
                int intExtra = intent.getIntExtra(ConfigAgent.KEY_VALUE, -1);
                strValueOf = String.valueOf(intExtra);
                ConfigAgent.this.mTestConfig.putInt(str, intExtra);
                ConfigAgent.this.mCarrierConfig.getConfig().putInt(str, intExtra);
            } else {
                if (str.endsWith("_long")) {
                    long longExtra = intent.getLongExtra(ConfigAgent.KEY_VALUE, -1L);
                    strValueOf2 = String.valueOf(longExtra);
                    ConfigAgent.this.mTestConfig.putLong(str, longExtra);
                    ConfigAgent.this.mCarrierConfig.getConfig().putLong(str, longExtra);
                } else if (str.endsWith("_double")) {
                    double doubleExtra = intent.getDoubleExtra(ConfigAgent.KEY_VALUE, 0.0d);
                    strValueOf2 = String.valueOf(doubleExtra);
                    ConfigAgent.this.mTestConfig.putDouble(str, doubleExtra);
                    ConfigAgent.this.mCarrierConfig.getConfig().putDouble(str, doubleExtra);
                } else if (str.endsWith("_bool") || str.endsWith("_boolean")) {
                    boolean booleanExtra = intent.getBooleanExtra(ConfigAgent.KEY_VALUE, false);
                    strValueOf = String.valueOf(booleanExtra);
                    ConfigAgent.this.mTestConfig.putBoolean(str, booleanExtra);
                    ConfigAgent.this.mCarrierConfig.getConfig().putBoolean(str, booleanExtra);
                } else if (str.endsWith("_int_array")) {
                    int[] intArrayExtra = intent.getIntArrayExtra(ConfigAgent.KEY_VALUE);
                    strValueOf = intArrayExtra != null ? Arrays.toString(intArrayExtra) : "(null)";
                    ConfigAgent.this.mTestConfig.putIntArray(str, intArrayExtra);
                    ConfigAgent.this.mCarrierConfig.getConfig().putIntArray(str, intArrayExtra);
                } else if (str.endsWith("_double_array")) {
                    double[] doubleArrayExtra = intent.getDoubleArrayExtra(ConfigAgent.KEY_VALUE);
                    strValueOf = doubleArrayExtra != null ? Arrays.toString(doubleArrayExtra) : "(null)";
                    ConfigAgent.this.mTestConfig.putDoubleArray(str, doubleArrayExtra);
                    ConfigAgent.this.mCarrierConfig.getConfig().putDoubleArray(str, doubleArrayExtra);
                } else if (str.endsWith("_long_array")) {
                    long[] longArrayExtra = intent.getLongArrayExtra(ConfigAgent.KEY_VALUE);
                    strValueOf = longArrayExtra != null ? Arrays.toString(longArrayExtra) : "(null)";
                    ConfigAgent.this.mTestConfig.putLongArray(str, longArrayExtra);
                    ConfigAgent.this.mCarrierConfig.getConfig().putLongArray(str, longArrayExtra);
                } else if (!str.equals("ignore_data_enabled_changed_for_video_calls")) {
                    strValueOf = "(unknown)";
                } else {
                    boolean booleanExtra2 = intent.getBooleanExtra(ConfigAgent.KEY_VALUE, false);
                    strValueOf = String.valueOf(booleanExtra2);
                    ConfigAgent.this.mTestConfig.putBoolean(str, booleanExtra2);
                    ConfigAgent.this.mCarrierConfig.getConfig().putBoolean(str, booleanExtra2);
                }
                strValueOf = strValueOf2;
            }
            ImsLog.d(this, ConfigAgent.this.mSlotId, "TestCarrierConfigPut: [" + str + "=" + strValueOf + "]");
        }

        private void clearConfig(String[] strArr) {
            if (ConfigAgent.this.mTestConfig.isEmpty()) {
                return;
            }
            ImsLog.d(this, ConfigAgent.this.mSlotId, "clearConfig: " + Arrays.toString(strArr));
            if (strArr == null) {
                ConfigAgent.this.mTestConfig.clear();
                return;
            }
            int length = strArr.length;
            for (int i = 0; i < length; i += ConfigAgent.RESULT_OK) {
                ConfigAgent.this.mTestConfig.remove(strArr[i]);
            }
        }

        private String getConfig(String[] strArr) {
            ImsLog.d(this, ConfigAgent.this.mSlotId, "getConfig: " + Arrays.toString(strArr));
            if (strArr == null) {
                return null;
            }
            Bundle bundle = new Bundle(ConfigAgent.this.mCarrierConfig.getConfig());
            StringBuilder sb = new StringBuilder();
            int length = strArr.length;
            for (int i = 0; i < length; i += ConfigAgent.RESULT_OK) {
                String str = strArr[i];
                if (ImsPrivateProperties.Persistent.isConfigProperty(str)) {
                    sb.append(str);
                    sb.append("=");
                    sb.append(ImsPrivateProperties.Persistent.get(str, "", ConfigAgent.this.mSlotId));
                    sb.append(", ");
                } else {
                    Object parcelable = bundle.getParcelable(str, Object.class);
                    sb.append(str);
                    sb.append("=");
                    sb.append(ConfigAgent.objectToString(parcelable));
                    sb.append(", ");
                }
            }
            if (sb.length() > 2) {
                sb.delete(sb.length() - 2, sb.length());
            }
            return sb.toString();
        }

        private Set setConfig(Bundle bundle) {
            ArraySet arraySet = new ArraySet();
            for (String str : bundle.keySet()) {
                if (ImsPrivateProperties.Persistent.isConfigProperty(str)) {
                    setConfigProperty(str, bundle);
                } else {
                    Object parcelable = bundle.getParcelable(str, Object.class);
                    ImsLog.d(this, ConfigAgent.this.mSlotId, "setConfig: " + str + "=" + ConfigAgent.objectToString(parcelable));
                    if (parcelable instanceof Boolean) {
                        ConfigAgent.this.mTestConfig.putBoolean(str, ((Boolean) parcelable).booleanValue());
                    } else if (parcelable instanceof Integer) {
                        ConfigAgent.this.mTestConfig.putInt(str, ((Integer) parcelable).intValue());
                    } else if (parcelable instanceof Long) {
                        ConfigAgent.this.mTestConfig.putLong(str, ((Long) parcelable).longValue());
                    } else if (parcelable instanceof String) {
                        if (ConfigAgent.KEY_CONFIG_FROM_XML.equals(str)) {
                            if (!setConfigFromXml((String) parcelable)) {
                                arraySet.add(str);
                            }
                        } else {
                            ConfigAgent.this.mTestConfig.putString(str, (String) parcelable);
                        }
                    } else if (parcelable instanceof int[]) {
                        ConfigAgent.this.mTestConfig.putIntArray(str, (int[]) parcelable);
                    } else if (parcelable instanceof long[]) {
                        ConfigAgent.this.mTestConfig.putLongArray(str, (long[]) parcelable);
                    } else if (parcelable instanceof String[]) {
                        String[] strArr = (String[]) parcelable;
                        for (int i = 0; i < strArr.length; i += ConfigAgent.RESULT_OK) {
                            String str2 = strArr[i];
                            if (str2.contains("\\")) {
                                ImsLog.d(this, ConfigAgent.this.mSlotId, "Escaping character detected: ".concat(str2));
                                strArr[i] = str2.replace("\\", "");
                            }
                        }
                        ConfigAgent.this.mTestConfig.putStringArray(str, strArr);
                    } else if (parcelable instanceof Double) {
                        ConfigAgent.this.mTestConfig.putDouble(str, ((Double) parcelable).doubleValue());
                    } else if (parcelable instanceof double[]) {
                        ConfigAgent.this.mTestConfig.putDoubleArray(str, (double[]) parcelable);
                    } else {
                        arraySet.add(str);
                    }
                }
            }
            return arraySet;
        }

        private boolean setConfigFromXml(String str) {
            ImsLog.d(this, ConfigAgent.this.mSlotId, "setConfigFromXml: " + str);
            PersistableBundle fromStream = null;
            try {
                FileInputStream fileInputStream = new FileInputStream(str);
                try {
                    fromStream = PersistableBundle.readFromStream(fileInputStream);
                    fileInputStream.close();
                } catch (Throwable th) {
                    try {
                        fileInputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (FileNotFoundException unused) {
                ImsLog.d(this, ConfigAgent.this.mSlotId, "setConfigFromXml: not found");
            } catch (Exception e) {
                ImsLog.d(this, ConfigAgent.this.mSlotId, "setConfigFromXml: " + e.toString());
            }
            if (fromStream == null) {
                return false;
            }
            ConfigAgent.this.mTestConfig.putAll(fromStream);
            return true;
        }

        private void setConfigProperty(String str, Bundle bundle) {
            String string = bundle.getString(str, "");
            ImsLog.d(this, ConfigAgent.this.mSlotId, "setConfigProperty: " + str + "=" + string);
            ImsPrivateProperties.Persistent.set(str, string, ConfigAgent.this.mSlotId);
        }

        private void commitConfig() {
            ImsLog.d(this, ConfigAgent.this.mSlotId, "commitConfig");
            ConfigAgent configAgent = ConfigAgent.this;
            configAgent.writeTestConfig(configAgent.mTestConfig);
            PersistableBundle persistableBundleDeepCopy = this.mOriginalCarrierConfig.deepCopy();
            ConfigAgent configAgent2 = ConfigAgent.this;
            configAgent2.overrideTestConfigs(persistableBundleDeepCopy, configAgent2.mTestConfig);
            ConfigAgent.this.mCarrierConfig.setConfig(persistableBundleDeepCopy, ConfigAgent.this.mSlotId);
            ConfigAgent configAgent3 = ConfigAgent.this;
            configAgent3.notifyCarrierConfigChanged(MSimUtils.getSubId(configAgent3.mSlotId));
            ConfigAgent.this.notifyCarrierConfigChangedForNative();
        }

        private int getTargetSlotId(int i) {
            if (i != -1) {
                return i;
            }
            int activeSimCount = DeviceConfig.getActiveSimCount();
            for (int i2 = 0; i2 < activeSimCount; i2 += ConfigAgent.RESULT_OK) {
                if (MSimUtils.getSubId(i2) != -1) {
                    if (MSimUtils.getSubId(ConfigAgent.this.mSlotId) == MSimUtils.getDefaultVoiceSubId()) {
                        return ConfigAgent.this.mSlotId;
                    }
                    return -1;
                }
            }
            return 0;
        }
    }
}
