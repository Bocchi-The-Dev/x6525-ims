package com.android.imsstack.test.menu;

import android.content.Intent;
import android.os.Bundle;
import android.preference.Preference;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import com.android.imsstack.R;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.core.carrier.CarrierInfo;
import com.android.imsstack.core.carrier.ImsCarrierResolver;
import com.android.imsstack.core.carrier.SimCarrierId;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ImsConfigMenu extends AppCompatActivity {
    private ArrayList mSimList;
    private AdapterView.OnItemClickListener mSimSelectionListener = new AdapterView.OnItemClickListener() { // from class: com.android.imsstack.test.menu.ImsConfigMenu.1
        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView adapterView, View view, int i, long j) {
            String[] strArr = {"", "", "SIM1", "SIM2", "SIM3"};
            String str = (String) ImsConfigMenu.this.mSimList.get(i);
            for (int i2 = 2; i2 < 5; i2++) {
                if (str.contains(strArr[i2])) {
                    ImsConfigMenu.this.setSlotId(i2 - 2);
                    break;
                }
            }
            ImsConfigMenu.this.initConfigMenu();
        }
    };
    private int mSlotId;

    @Override // com.android.imsstack.test.menu.AppCompatActivity, android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (ImsUtils.IS_USER) {
            finish();
        } else {
            ImsLog.d("");
            showSimList();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initConfigMenu() {
        Intent intent;
        Intent intent2;
        ImsLog.i(this.mSlotId, "initConfigMenu");
        addPreferencesFromResource(R.xml.ims_config_menu);
        Preference preferenceFindPreference = findPreference("carrier_config_menu");
        if (preferenceFindPreference != null && (intent2 = preferenceFindPreference.getIntent()) != null) {
            intent2.putExtra("SLOT_ID", this.mSlotId);
        }
        Preference preferenceFindPreference2 = findPreference("test_config_menu");
        if (preferenceFindPreference2 == null || (intent = preferenceFindPreference2.getIntent()) == null) {
            return;
        }
        intent.putExtra("SLOT_ID", this.mSlotId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSlotId(int i) {
        this.mSlotId = i;
    }

    private void showSimList() {
        ArrayList arrayList = new ArrayList();
        this.mSimList = arrayList;
        arrayList.add("");
        this.mSimList.add("");
        int activeSimCount = DeviceConfig.getActiveSimCount();
        int i = 0;
        while (i < activeSimCount) {
            SimCarrierId carrierId = CarrierInfo.getInstance().getCarrierId(i);
            StringBuilder sb = new StringBuilder("SIM");
            i++;
            sb.append(i);
            if (carrierId != null) {
                ImsCarrierResolver.Carrier carrierFromCarrierId = ImsCarrierResolver.getCarrierFromCarrierId(carrierId);
                sb.append(" - ");
                sb.append(carrierFromCarrierId.getOperator());
                sb.append(" / ");
                sb.append(carrierFromCarrierId.getCountry());
            }
            this.mSimList.add(sb.toString());
        }
        ImsLog.d("showSimList: sims=" + activeSimCount);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, this.mSimList);
        ListView listView = getListView();
        if (listView != null) {
            listView.setAdapter((ListAdapter) arrayAdapter);
            listView.setOnItemClickListener(this.mSimSelectionListener);
        }
    }
}
