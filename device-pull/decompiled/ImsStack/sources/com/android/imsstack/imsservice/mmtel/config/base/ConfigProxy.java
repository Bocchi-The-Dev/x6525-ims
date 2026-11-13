package com.android.imsstack.imsservice.mmtel.config.base;

import android.content.SharedPreferences;
import android.os.PersistableBundle;
import android.telephony.ims.stub.ImsConfigImplBase;
import android.util.SparseArray;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.IContext;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class ConfigProxy {
    private final ImsConfigImplBase mConfig;
    private final IContext mContext;
    private PersistableBundle mImsCarrierConfigs;
    private ExecutorService mRequestExecutor;
    private final Set mConfigurationListeners = new CopyOnWriteArraySet();
    private Queue mData = null;

    public ConfigProxy(IContext iContext, ImsConfigImplBase imsConfigImplBase) {
        this.mContext = iContext;
        this.mConfig = imsConfigImplBase;
    }

    public final void init() {
        this.mRequestExecutor = Executors.newSingleThreadExecutor();
        this.mData = new ConcurrentLinkedQueue();
        if (hasSharedPreference()) {
            return;
        }
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return;
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.clear();
        editorEdit.commit();
        loadDefaultProvisionValues();
        loadOperatorSpecificDefaults();
    }

    public void clear() {
        this.mConfigurationListeners.clear();
        this.mData = null;
        this.mRequestExecutor.shutdown();
    }

    public void addListener(ConfigurationListener configurationListener) {
        this.mConfigurationListeners.add(configurationListener);
    }

    public void removeListener(ConfigurationListener configurationListener) {
        this.mConfigurationListeners.remove(configurationListener);
    }

    public int getValueInt(int i) {
        ProvisioningItem provisioningItem = ConfigUtils.getProvisioningItem(i);
        if (provisioningItem == null || (!provisioningItem.isIntegerFormat() && !provisioningItem.isBooleanFormat())) {
            ImsLog.w("Not an integer item or item not found:" + i);
            return -1;
        }
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return -1;
        }
        return sharedPreferences.getInt(provisioningItem.getName(), -1);
    }

    public String getValueString(int i) {
        ProvisioningItem provisioningItem = ConfigUtils.getProvisioningItem(i);
        if (provisioningItem == null || !provisioningItem.isStringFormat()) {
            ImsLog.w("Not a string item or item not found:" + i);
            return null;
        }
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return null;
        }
        return sharedPreferences.getString(provisioningItem.getName(), null);
    }

    public final void updateCarrierConfigData(PersistableBundle persistableBundle) {
        this.mImsCarrierConfigs = persistableBundle;
    }

    public boolean setValueInt(int i, int i2) {
        ProvisioningItem provisioningItem = ConfigUtils.getProvisioningItem(i);
        if (provisioningItem == null || (!provisioningItem.isIntegerFormat() && !provisioningItem.isBooleanFormat())) {
            ImsLog.w("Not an integer item or item not found :" + i);
            return false;
        }
        if (provisioningItem.isBooleanFormat() && i2 != 1 && i2 != 0) {
            ImsLog.w("Not a valid boolean value for item:" + i + ", value:" + i2);
            return false;
        }
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return false;
        }
        if (sharedPreferences.getInt(provisioningItem.getName(), -1) == i2) {
            return true;
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putInt(provisioningItem.getName(), i2);
        editorEdit.apply();
        this.mData.offer(Integer.valueOf(i));
        if (this.mData.size() == 1) {
            this.mRequestExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.config.base.ConfigProxy$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setValueInt$0();
                }
            });
        }
        return true;
    }

    public boolean setValueString(int i, String str) {
        ProvisioningItem provisioningItem = ConfigUtils.getProvisioningItem(i);
        if (provisioningItem == null || !provisioningItem.isStringFormat()) {
            ImsLog.w("Not a string item or item not found:" + i);
            return false;
        }
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return false;
        }
        String string = sharedPreferences.getString(provisioningItem.getName(), null);
        if (string != null && string.equals(str)) {
            return true;
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putString(provisioningItem.getName(), str);
        editorEdit.apply();
        this.mData.offer(Integer.valueOf(i));
        if (this.mData.size() == 1) {
            this.mRequestExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.config.base.ConfigProxy$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setValueString$1();
                }
            });
        }
        return true;
    }

    public final void loadDefaultProvisionValues() {
        String carrierConfigKey;
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return;
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        SparseArray provisioningItems = ConfigUtils.getProvisioningItems();
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mContext.getSlotId());
        if (configInterface != null) {
            CarrierConfig carrierConfig = configInterface.getCarrierConfig();
            for (int i = 0; i < provisioningItems.size(); i++) {
                ProvisioningItem provisioningItem = (ProvisioningItem) provisioningItems.get(i);
                if (provisioningItem != null && (carrierConfigKey = provisioningItem.getCarrierConfigKey()) != null) {
                    if (provisioningItem.isStringFormat()) {
                        editorEdit.putString(provisioningItem.getName(), carrierConfig.getString(carrierConfigKey));
                    } else if (provisioningItem.isBooleanFormat()) {
                        editorEdit.putInt(provisioningItem.getName(), carrierConfig.getBoolean(carrierConfigKey) ? 1 : 0);
                    } else {
                        editorEdit.putInt(provisioningItem.getName(), carrierConfig.getInt(carrierConfigKey));
                    }
                }
            }
            ProvisioningItem provisioningItem2 = (ProvisioningItem) provisioningItems.get(42);
            editorEdit.putInt(provisioningItem2.getName(), carrierConfig.getInt(provisioningItem2.getCarrierConfigKey()) * 64);
            editorEdit.putInt(((ProvisioningItem) provisioningItems.get(10)).getName(), 1);
            editorEdit.putInt(((ProvisioningItem) provisioningItems.get(11)).getName(), 1);
            editorEdit.putInt(((ProvisioningItem) provisioningItems.get(28)).getName(), 1);
            editorEdit.putInt(((ProvisioningItem) provisioningItems.get(14)).getName(), 1);
        }
        editorEdit.apply();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX INFO: renamed from: notifyConfigItemsChanged, reason: merged with bridge method [inline-methods] and merged with bridge method [inline-methods] */
    public void lambda$setValueString$1() {
        while (!this.mData.isEmpty()) {
            int iIntValue = ((Integer) this.mData.peek()).intValue();
            Iterator it = this.mConfigurationListeners.iterator();
            while (it.hasNext()) {
                ((ConfigurationListener) it.next()).onImsConfigurationChanged(iIntValue);
            }
            this.mData.poll();
        }
    }

    private void loadOperatorSpecificDefaults() {
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        if (sharedPreferences == null) {
            ImsLog.w("Shared Preference obj is null.");
            return;
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        if (editorEdit == null) {
            ImsLog.w("Editor is null");
            return;
        }
        SparseArray provisioningItems = ConfigUtils.getProvisioningItems();
        editorEdit.putInt(((ProvisioningItem) provisioningItems.get(4)).getName(), 6);
        editorEdit.putInt(((ProvisioningItem) provisioningItems.get(5)).getName(), 5);
        editorEdit.putInt(((ProvisioningItem) provisioningItems.get(6)).getName(), 1);
        editorEdit.putString(((ProvisioningItem) provisioningItems.get(12)).getName(), "vzims.com");
        editorEdit.putInt(((ProvisioningItem) provisioningItems.get(25)).getName(), 1);
        editorEdit.apply();
    }

    private boolean hasSharedPreference() {
        SharedPreferences sharedPreferences = this.mContext.getContext().getSharedPreferences(getPreferenceName(), 0);
        return (sharedPreferences == null || sharedPreferences.getAll().isEmpty()) ? false : true;
    }

    private String getPreferenceName() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mContext.getSlotId());
        return "imsconfig_sub" + (simInterface != null ? simInterface.getSubId() : -1);
    }
}
