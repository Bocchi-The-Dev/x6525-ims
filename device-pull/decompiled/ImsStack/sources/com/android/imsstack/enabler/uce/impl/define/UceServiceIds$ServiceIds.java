package com.android.imsstack.enabler.uce.impl.define;

/* JADX INFO: loaded from: classes.dex */
public enum UceServiceIds$ServiceIds {
    SERVICE_ID_PRESENCE("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcse.dp", "1.0"),
    SERVICE_ID_IPCALL("org.3gpp.urn:urn-7:3gpp-service.ims.icsi.mmtel", "1.0"),
    SERVICE_ID_STANDALONE_MESSAGING("org.openmobilealliance:StandaloneMsg", "2.0"),
    SERVICE_ID_CHAT_SESSION("org.openmobilealliance:ChatSession", "2.0"),
    SERVICE_ID_IM_SESSION("org.openmobilealliance:IM-session", "1.0"),
    SERVICE_ID_FILE_TRANSFER("org.openmobilealliance:File-Transfer", "1.0"),
    SERVICE_ID_FT_STORE_FORWARD("org.openmobilealliance:File-Transfer", "2.0"),
    SERVICE_ID_FULL_STORE_FORWARD_GROUP_CHAT("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.fullsfgroupchat", "1.0"),
    SERVICE_ID_FILE_TRANSFER_THUMBNAIL("org.openmobilealliance:File-Transfer-thumb", "2.0"),
    SERVICE_ID_FILE_TRANSFER_HTTP("org.openmobilealliance:File-Transfer-HTTP", "1.0"),
    SERVICE_ID_GEOLOCATION_PUSH("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.geopush", "1.0"),
    SERVICE_ID_SHARED_MAP("org.3gpp.urn:urn-7:3gpp-service.ims.icsi.gsma.sharedmap", "1.0"),
    SERVICE_ID_SHARED_SKETCH("org.3gpp.urn:urn-7:3gpp-service.ims.icsi.gsma.sharedsketch", "1.0"),
    SERVICE_ID_CALL_COMPOSER_V1("org.3gpp.urn:urn-7:3gpp-service.ims.icsi.gsma.callcomposer", "1.0"),
    SERVICE_ID_CALL_COMPOSER_V2("org.3gpp.urn:urn-7:3gpp-service.ims.icsi.gsma.callcomposer", "2.0"),
    SERVICE_ID_POST_CALL("org.3gpp.urn:urn-7:3gpp-service.ims.icsi.gsma.callunanswered", "1.0"),
    SERVICE_ID_CHATBOT_COMMUNICATION_SESSION("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.chatbot", "1.0"),
    SERVICE_ID_CHATBOT_STADNALONE_MESSAGING("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.chatbot.sa", "1.0"),
    SERVICE_ID_CHATBOT_EXTEND_MESSAGE("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.chatbot.xbotmessage", "1.2"),
    SERVICE_ID_GEOLOCATION_PUSH_VIA_SMS("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.geosms", "1.0"),
    SERVICE_ID_FILE_TRANSFER_VIA_SMS("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.ftsms", "1.0"),
    SERVICE_ID_CANCEL_MESSAGE("org.3gpp.urn:urn-7:3gpp-application.ims.iari.rcs.cancelmessage", "1.0");

    private final String mId;
    private final String mVersion;

    UceServiceIds$ServiceIds(String str, String str2) {
        this.mId = str;
        this.mVersion = str2;
    }

    public String getId() {
        return this.mId;
    }

    public String getVersion() {
        return this.mVersion;
    }
}
