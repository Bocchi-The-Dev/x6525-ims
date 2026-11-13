package com.android.imsstack.enabler.mtc;

import com.android.imsstack.util.ImsLog;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class ConferenceInfoHelper {
    private static int sAnonymousId = 1;

    public static int getAnonymousId() {
        return sAnonymousId;
    }

    public static void setAnonymousId(int i) {
        sAnonymousId = i;
        if (i == Integer.MAX_VALUE) {
            sAnonymousId = 1;
        }
    }

    public static ConferenceInfo createConferenceInfo(String str) {
        if (str == null) {
            str = "immature_ccid";
        }
        ConferenceInfoManager conferenceInfoManager = ConferenceInfoManager.getInstance();
        ConferenceInfo conferenceInfo = conferenceInfoManager.getConferenceInfo(str);
        if (conferenceInfo == null) {
            return conferenceInfoManager.createConferenceInfo(str);
        }
        if ("immature_ccid".equals(str)) {
            log("Immature ConferenceInfo already exists");
        }
        return conferenceInfo;
    }

    public static void destroyConferenceInfo(String str) {
        ConferenceInfoManager conferenceInfoManager = ConferenceInfoManager.getInstance();
        if (conferenceInfoManager.hasConferenceInfo()) {
            if (str == null) {
                str = "immature_ccid";
            }
            conferenceInfoManager.destroyConferenceInfo(str);
            if (conferenceInfoManager.hasConferenceInfo()) {
                return;
            }
            setAnonymousId(1);
        }
    }

    public static void destroyAllConferenceInfos() {
        ConferenceInfoManager conferenceInfoManager = ConferenceInfoManager.getInstance();
        setAnonymousId(1);
        conferenceInfoManager.destroyAllConferenceInfos();
    }

    public static boolean addConferenceUser(String str, String str2, int i) {
        ConferenceInfo conferenceInfo = getConferenceInfo(str);
        if (conferenceInfo == null) {
            loge("No ConferenceInfo");
            return false;
        }
        if (conferenceInfo.addUserForInterimStatus(i, str2, "", 0, 0)) {
            return true;
        }
        loge("User already exists; peer - peerCallConnectionId=" + i + ", confUserId=" + dbgLog(str2));
        return true;
    }

    public static ConferenceInfo getConferenceInfo(String str) {
        return ConferenceInfoManager.getInstance().getConferenceInfo(str);
    }

    public static boolean isConferenceUserRemovable(String str) {
        ConferenceInfo.User user;
        ConferenceInfo conferenceInfoByUser = ConferenceInfoManager.getInstance().getConferenceInfoByUser(null, str);
        return (conferenceInfoByUser == null || (user = conferenceInfoByUser.getUser(null, str)) == null || !user.isRemovable()) ? false : true;
    }

    public static void removeConferenceUser(String str, String str2) {
        ConferenceInfo conferenceInfoByUser = ConferenceInfoManager.getInstance().getConferenceInfoByUser(str, str2);
        if (conferenceInfoByUser != null) {
            int userCount = conferenceInfoByUser.getUserCount();
            conferenceInfoByUser.removeUser(str, str2);
            if (userCount != conferenceInfoByUser.getUserCount()) {
                logi("removeConferenceUser :: userCount=" + conferenceInfoByUser.getUserCount());
            }
        }
    }

    public static int removeConferenceUsersByStatus(String str, String str2) {
        ConferenceInfo conferenceInfo;
        if (str2 == null || (conferenceInfo = getConferenceInfo(str)) == null) {
            return 0;
        }
        List users = conferenceInfo.getUsers();
        if (users.isEmpty()) {
            return 0;
        }
        int i = 0;
        for (ConferenceInfo.User user : (ConferenceInfo.User[]) users.toArray(new ConferenceInfo.User[users.size()])) {
            if (str2.equals(user.getStatus())) {
                conferenceInfo.removeUser(user.getCallId(), user.getId());
                i++;
            }
        }
        if (i > 0) {
            logi("removeConferenceUsersByStatus :: userCount=" + conferenceInfo.getUserCount() + ", removed=" + i);
        }
        return i;
    }

    public static void removeConferenceUsersOnInvitationFailed(String str) {
        ConferenceInfo conferenceInfo = getConferenceInfo(str);
        if (conferenceInfo == null) {
            return;
        }
        List users = conferenceInfo.getUsers();
        if (users.isEmpty()) {
            return;
        }
        for (ConferenceInfo.User user : (ConferenceInfo.User[]) users.toArray(new ConferenceInfo.User[users.size()])) {
            if ("pending".equals(user.getStatus())) {
                conferenceInfo.removeUser(user.getCallId(), user.getId());
            }
        }
        log("removeConferenceUsersOnInvitationFailed :: userCount=" + conferenceInfo.getUserCount());
    }

    public static void setListenerForConferenceUser(String str, String str2, ConferenceInfo.User.Listener listener) {
        ConferenceInfo.User user;
        ConferenceInfo conferenceInfoByUser = ConferenceInfoManager.getInstance().getConferenceInfoByUser(str, str2);
        if (conferenceInfoByUser == null || (user = conferenceInfoByUser.getUser(str, str2)) == null) {
            return;
        }
        user.setListener(listener);
    }

    public static void updateAndNotifyDisconnectedForAllConferenceUsers(String str) {
        ConferenceInfo conferenceInfo = getConferenceInfo(str);
        if (conferenceInfo == null) {
            return;
        }
        for (ConferenceInfo.User user : conferenceInfo.getUsers()) {
            user.setSIPStatusCode(0);
            user.updateStatus("disconnected");
        }
        conferenceInfo.notifyUserStatusIfChanged();
    }

    public static boolean updateConferenceUser(ConferenceInfo conferenceInfo, String str, String str2, String str3, String str4, String str5, String str6, int i, int i2) {
        if (conferenceInfo == null) {
            return false;
        }
        if (ConferenceInfo.isInterimUser(str, str2, str3, str4)) {
            if (!conferenceInfo.updateUserForInterimStatus(str, str2, str6, i, i2)) {
                if ("disconnected".equals(str6) || "disconnecting".equals(str6)) {
                    log("updateConferenceUser(addInterim) :: Ignored status=" + str6);
                    return false;
                }
                conferenceInfo.addUserForInterimStatus(0, str2, str6, i, i2);
                log("updateConferenceUser(addInterim) :: userCount=" + conferenceInfo.getUserCount());
                return true;
            }
        } else if (!conferenceInfo.updateUser(str, str2, str3, str4, str5, str6, i, i2)) {
            if ("disconnected".equals(str6) || "disconnecting".equals(str6)) {
                log("updateConferenceUser(add) :: Ignored status=" + str6);
                return false;
            }
            conferenceInfo.addUser(str, str2, str3, str4, str5, str6, i, i2);
            log("updateConferenceUser(add) :: userCount=" + conferenceInfo.getUserCount());
            return true;
        }
        log("updateConferenceUser :: userCount=" + conferenceInfo.getUserCount());
        return true;
    }

    public static void updateConferenceUsersOnRemoval(String str) {
        ConferenceInfo conferenceInfo = getConferenceInfo(str);
        if (conferenceInfo == null) {
            return;
        }
        for (ConferenceInfo.User user : conferenceInfo.getUsers()) {
            if ("disconnecting".equals(user.getStatus())) {
                user.updateStatus("disconnected");
                user.setSIPStatusCode(0);
            }
        }
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void loge(String str) {
        ImsLog.e("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    private static String dbgLog(String str) {
        return ImsLog.hiddenString(str);
    }
}
