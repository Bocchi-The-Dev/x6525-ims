package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.PreferenceInterface;
import com.android.imsstack.util.ImsLog;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SscXui {
    protected static final String IMPU_FILE_NAME = "impu_list";
    protected static final String IMPU_LIST_SIZE = "size";
    private static final SscXui sSscXui = new SscXui();

    private SscXui() {
    }

    protected static SscXui getInstance() {
        return sSscXui;
    }

    protected String getXui(int i, String str) {
        int pAssociatedUriSize = getPAssociatedUriSize(i);
        String impu = null;
        if (pAssociatedUriSize > 0) {
            String str2 = !TextUtils.isEmpty(str) ? "sip" : "top";
            if ("top".equalsIgnoreCase(str2)) {
                impu = getPAssociatedUriValue(i, 0);
            } else {
                for (int i2 = 0; i2 < pAssociatedUriSize; i2++) {
                    String pAssociatedUriValue = getPAssociatedUriValue(i, i2);
                    if (pAssociatedUriValue != null && pAssociatedUriValue.toLowerCase(Locale.ROOT).startsWith(str2)) {
                        impu = pAssociatedUriValue;
                        break;
                    }
                }
                if (impu == null) {
                    impu = getPAssociatedUriValue(i, 0);
                }
            }
        }
        if (impu == null) {
            impu = SscUtils.getInstance().getImpu(i);
        }
        ImsLog.d("XUI :" + impu);
        return setUserInfoWithPassword(i, impu, str);
    }

    private String setUserInfoWithPassword(int i, String str, String str2) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        if (TextUtils.isEmpty(str2)) {
            return str;
        }
        if (!str.toLowerCase(Locale.ROOT).startsWith("sip")) {
            ImsLog.e("XUI isn't a SIP URI.");
            return str;
        }
        if (SscConfig.isUpdateCbWithoutPassword(i)) {
            ImsLog.d("Call Barring Password is omitted for this carrier.");
            return str;
        }
        String[] strArrSplit = str.split("@");
        if (strArrSplit.length < 2) {
            return str;
        }
        return strArrSplit[0] + ":" + str2 + "@" + strArrSplit[1];
    }

    private int getPAssociatedUriSize(int i) {
        PreferenceInterface preferenceInterface = (PreferenceInterface) AgentFactory.getInstance().getAgent(PreferenceInterface.class);
        int i2 = 0;
        if (preferenceInterface == null) {
            return 0;
        }
        try {
            i2 = Integer.parseInt(preferenceInterface.getString(IMPU_FILE_NAME, IMPU_LIST_SIZE, i));
        } catch (NumberFormatException e) {
            ImsLog.d(e.toString());
            e.printStackTrace();
        }
        ImsLog.d("slotId/numberOfImpu : " + i + "/" + i2);
        return i2;
    }

    private String getPAssociatedUriValue(int i, int i2) {
        PreferenceInterface preferenceInterface = (PreferenceInterface) AgentFactory.getInstance().getAgent(PreferenceInterface.class);
        if (preferenceInterface == null) {
            return null;
        }
        String string = preferenceInterface.getString(IMPU_FILE_NAME, Integer.toString(i2), i);
        ImsLog.d("SlotId/Index : " + i + "/" + i2 + ", Impu : " + string);
        return string;
    }
}
