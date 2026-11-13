package com.android.imsstack.enabler.mtc;

import android.text.TextUtils;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public final class ConferenceInfo {
    private String mCcid;
    private final List mUsers = new ArrayList();

    public class User {
        private final String mCallId;
        private String mId;
        private Listener mListener;
        private String mUuid;
        private String mIdForNative = "";
        private String mUserEntity = "";
        private String mEndpointEntity = "";
        private String mDisplayText = "";
        private String mStatus = "";
        private int mSIPStatusCode = 0;
        private int mDisconnectedCause = 0;
        private int mState = 0;
        private boolean mStatusChanged = false;

        public interface Listener {
            void onConferenceUserStatusUpdated(User user);
        }

        public User(String str, String str2) {
            this.mUuid = "";
            this.mCallId = str;
            this.mId = str2;
            updateIdForNative(str2);
            UUID uuidRandomUUID = UUID.randomUUID();
            this.mUuid = uuidRandomUUID != null ? uuidRandomUUID.toString() : "";
            if (ImsLog.isDebuggable()) {
                ConferenceInfo.log("User :: callId=" + str + ", id=" + ConferenceInfo.dbgLog(this.mId) + ", uuid=" + this.mUuid);
            }
        }

        public static boolean isDefaultCallId(String str) {
            return TextUtils.isEmpty(str) || str.equals("0");
        }

        public void init(String str, String str2, String str3, String str4) {
            this.mUserEntity = str;
            this.mEndpointEntity = str2;
            this.mDisplayText = str3;
            if (!TextUtils.isEmpty(str4)) {
                updateStatus(str4);
            }
            setState(2);
        }

        public void initForInterimEvent(String str, String str2, String str3, String str4, String str5) {
            this.mId = str;
            this.mUserEntity = str2;
            this.mEndpointEntity = str3;
            this.mDisplayText = str4;
            updateIdForNative(str);
            if (!TextUtils.isEmpty(str5)) {
                updateStatus(str5);
            }
            setState(1);
        }

        public String getCallId() {
            return this.mCallId;
        }

        public int getCallConnectionId() {
            return Integer.parseInt(getCallId());
        }

        public int getDisconnectedCause() {
            return this.mDisconnectedCause;
        }

        public String getDisplayText() {
            return this.mDisplayText;
        }

        public String getEndpoint() {
            return this.mEndpointEntity;
        }

        public String getId() {
            return this.mId;
        }

        public String getIdForNative() {
            return this.mIdForNative;
        }

        public int getSIPStatusCode() {
            return this.mSIPStatusCode;
        }

        public String getStatus() {
            return this.mStatus;
        }

        public String getUser() {
            return this.mUserEntity;
        }

        public String getUuid() {
            return this.mUuid;
        }

        public boolean isInitialized() {
            int i = this.mState;
            return i == 2 || i == 1;
        }

        public boolean isInterim() {
            return this.mState == 1;
        }

        public boolean isRemovable() {
            return "disconnected".equals(this.mStatus) || "disconnecting".equals(this.mStatus) || "connect-fail".equals(this.mStatus);
        }

        public boolean isReportable() {
            if (TextUtils.isEmpty(this.mStatus)) {
                return false;
            }
            int i = this.mState;
            return i == 2 || i == 1;
        }

        public void notifyStatusChange() {
            Listener listener;
            if (!this.mStatusChanged || (listener = this.mListener) == null) {
                return;
            }
            listener.onConferenceUserStatusUpdated(this);
            this.mStatusChanged = false;
        }

        public void setDisconnectedCause(int i) {
            this.mDisconnectedCause = i;
        }

        public void setListener(Listener listener) {
            this.mListener = listener;
        }

        public void setSIPStatusCode(int i) {
            this.mSIPStatusCode = i;
        }

        public void updateIdForNative(String str) {
            this.mIdForNative = str;
        }

        public void updateStatus(String str) {
            if (TextUtils.isEmpty(str)) {
                ConferenceInfo.log("User#updateStatus: Invalid status; callId=" + this.mCallId + ", id=" + ConferenceInfo.dbgLog(this.mId) + ", idForN=" + ConferenceInfo.dbgLog(this.mIdForNative));
                return;
            }
            if (this.mStatus.equalsIgnoreCase(str)) {
                return;
            }
            ConferenceInfo.logi("User#updateStatus: callId=" + this.mCallId + ", id=" + ConferenceInfo.dbgLog(this.mId) + ", idForN=" + ConferenceInfo.dbgLog(this.mIdForNative) + ", user=" + ConferenceInfo.dbgLog(this.mUserEntity) + ", oldStatus=" + this.mStatus + ", status=" + str);
            this.mStatus = str;
            this.mStatusChanged = true;
        }

        public String toString() {
            return "[ ConferenceInfo#User: uuid=" + ConferenceInfo.dbgLog(this.mUuid) + ", state=" + stateToString(this.mState) + ", callId=" + this.mCallId + ", id=" + ConferenceInfo.dbgLog(this.mId) + ", idForN=" + ConferenceInfo.dbgLog(this.mIdForNative) + ", user=" + ConferenceInfo.dbgLog(this.mUserEntity) + ", endpoint=" + ConferenceInfo.dbgLog(this.mEndpointEntity) + ", display-text=" + this.mDisplayText + ", status=" + this.mStatus + ", sipstatuscode=" + this.mSIPStatusCode + ", disconnectedCause=" + this.mDisconnectedCause + " ]";
        }

        private void setState(int i) {
            if (this.mState != i) {
                ConferenceInfo.logi("User#setState :: " + stateToString(this.mState) + " >> " + stateToString(i));
                this.mState = i;
            }
        }

        private static String stateToString(int i) {
            if (i == 2) {
                return "EVENT";
            }
            if (i == 1) {
                return "INTERIM_EVENT";
            }
            return "NONE";
        }
    }

    public ConferenceInfo(String str) {
        this.mCcid = str;
    }

    public String toString() {
        return "[ ConferenceInfo: ccid=" + this.mCcid + ", userCount=" + getUserCount() + " ]";
    }

    public boolean addUser(String str, String str2, String str3, String str4, String str5, String str6, int i, int i2) {
        if (str == null) {
            str = "0";
        }
        User user = new User(str, str2);
        user.init(str3, str4, str5, str6);
        user.setSIPStatusCode(i);
        user.setDisconnectedCause(i2);
        this.mUsers.add(user);
        log("addUser: callId=" + str + ", uid=" + dbgLog(str2) + ", status=" + str6);
        return true;
    }

    public boolean addUserForInterimStatus(int i, String str, String str2, int i2, int i3) {
        String strValueOf = String.valueOf(i);
        if (strValueOf == null) {
            strValueOf = "0";
        }
        User user = new User(strValueOf, str);
        user.initForInterimEvent(str, str, str, "", str2);
        user.setSIPStatusCode(i2);
        user.setDisconnectedCause(i3);
        this.mUsers.add(user);
        log("addUserForInterimStatus: callId=" + strValueOf + ", uid=" + dbgLog(str) + ", status=" + str2);
        return true;
    }

    public String getCcid() {
        return this.mCcid;
    }

    public int getUserCount() {
        return this.mUsers.size();
    }

    public List getUsers() {
        return this.mUsers;
    }

    public User getUser(String str, String str2) {
        if (!TextUtils.isEmpty(str) && !User.isDefaultCallId(str)) {
            User userForCallId = getUserForCallId(str);
            return userForCallId == null ? getUserForCallIdWithPartialMatch(str) : userForCallId;
        }
        return getUser(str2);
    }

    public User getUserForCallConnectionId(int i) {
        if (i <= 0) {
            return null;
        }
        for (User user : this.mUsers) {
            if (user.getCallConnectionId() == i) {
                return user;
            }
        }
        return null;
    }

    public User getUserForEntity(String str, String str2) {
        User userForUuid = getUserForUuid(str);
        if (userForUuid == null) {
            userForUuid = getUserForEndpointEntity(str);
        }
        return userForUuid != null ? userForUuid : getUserForUserEntity(str2);
    }

    public boolean hasActiveUser() {
        if (this.mUsers.isEmpty()) {
            return false;
        }
        Iterator it = this.mUsers.iterator();
        while (it.hasNext()) {
            if (((User) it.next()).isReportable()) {
                return true;
            }
        }
        return false;
    }

    public void notifyUserStatusIfChanged() {
        Iterator it = this.mUsers.iterator();
        while (it.hasNext()) {
            ((User) it.next()).notifyStatusChange();
        }
    }

    public void removeUser(String str, String str2) {
        User user = getUser(str, str2);
        if (user != null) {
            this.mUsers.remove(user);
        }
    }

    public boolean updateUser(String str, String str2, String str3) {
        User user = getUser(str, str2);
        if (user == null) {
            log("No user; callId=" + str + ", uid=" + dbgLog(str2) + ", status=" + str3);
            return false;
        }
        user.updateStatus(str3);
        return true;
    }

    public boolean updateUser(String str, String str2, String str3, String str4, String str5, String str6, int i, int i2) {
        User user = getUser(str, str2);
        if (user == null) {
            log("updateUser :: No user - callId=" + str + ", uid=" + dbgLog(str2) + ", status=" + str6);
            return false;
        }
        if (!user.isInitialized() || (user.isInterim() && !isInterimUser(str, str2, str3, str4))) {
            user.updateIdForNative(str2);
            user.init(str3, str4, str5, str6);
        } else {
            user.updateStatus(str6);
        }
        if (i >= 0) {
            user.setSIPStatusCode(i);
        }
        user.setDisconnectedCause(i2);
        return true;
    }

    public boolean updateUserForInterimStatus(String str, String str2, String str3, int i, int i2) {
        User user = getUser(str, str2);
        if (user == null) {
            log("updateUserForInterimStatus :: No user - callId=" + str + ", uid=" + dbgLog(str2) + ", status=" + str3);
            return false;
        }
        user.updateStatus(str3);
        if (i >= 0) {
            user.setSIPStatusCode(i);
        }
        user.setDisconnectedCause(i2);
        return true;
    }

    public static boolean isInterimUser(String str, String str2, String str3, String str4) {
        if (!TextUtils.isEmpty(str) && TextUtils.isEmpty(str2) && TextUtils.isEmpty(str3) && TextUtils.isEmpty(str4)) {
            return true;
        }
        return TextUtils.isEmpty(str) && !TextUtils.isEmpty(str2) && TextUtils.isEmpty(str3) && TextUtils.isEmpty(str4);
    }

    private User getUser(String str) {
        if (str == null) {
            return null;
        }
        for (User user : this.mUsers) {
            if (str.equals(user.getId())) {
                return user;
            }
        }
        return null;
    }

    private User getUserForCallId(String str) {
        if (str == null) {
            return null;
        }
        for (User user : this.mUsers) {
            if (str.equals(user.getCallId())) {
                return user;
            }
        }
        return null;
    }

    private User getUserForCallIdWithPartialMatch(String str) {
        if (str == null) {
            return null;
        }
        for (User user : this.mUsers) {
            String callId = user.getCallId();
            if (callId != null && callId.contains(str)) {
                return user;
            }
        }
        return null;
    }

    private User getUserForEndpointEntity(String str) {
        if (str == null) {
            return null;
        }
        for (User user : this.mUsers) {
            if (str.equals(user.getEndpoint())) {
                return user;
            }
        }
        return null;
    }

    private User getUserForUserEntity(String str) {
        if (str == null) {
            return null;
        }
        for (User user : this.mUsers) {
            if (str.equals(user.getUser())) {
                return user;
            }
        }
        return null;
    }

    private User getUserForUuid(String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        for (User user : this.mUsers) {
            if (str.equals(user.getUuid())) {
                return user;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String dbgLog(String str) {
        return ImsLog.hiddenString(str);
    }
}
