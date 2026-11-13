package com.spreadtrum.ims.srmi;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.TextUtils;
import android.util.Log;
import com.android.unisoc.telephony.RadioInteractorListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import vendor.unisoc.frameworks.srmi.ISrmiCallback;
import vendor.unisoc.frameworks.srmi.ISrmiChannel;
import vendor.unisoc.frameworks.srmi.ISrmiManager;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class SrmiServiceProxy {
    private static final int RES_SRMI_FAILURE = -1;
    private static final int RES_SRMI_SUCCESS = 0;
    public static final int SRMI_COMM_APCP = 0;
    public static final int SRMI_COMM_APCP2 = 1;
    public static final int SRMI_COMM_CPCP2 = 2;
    public static final int SRMI_COMM_LOOP1 = 3;
    public static final int SRMI_COMM_LOOP2 = 4;
    private static final int SRMI_MSG_SEND_DELAY = 2000;
    private static final int SRMI_RETRY_COUNT = 5;
    private static final String TAG = Utils.getTag(SrmiServiceProxy.class.getSimpleName());
    public static ISrmiManager mISrmiManager = null;
    private static SrmiServiceProxy sInstance;
    private Context mContext;
    private final AtomicLong mServiceCookies;
    final BinderServiceDeathRecipient mSrmiServiceDeathRecipients;
    private boolean mReady = false;
    private Intent mIntent = null;
    private ConcurrentHashMap<String, SrmiChannel> mSrmiChannels = new ConcurrentHashMap<>();

    public static class SrmiMsgAttr<T> {
        public static final int VALUE_TYPE_INT = 0;
        public static final int VALUE_TYPE_INT8 = 1;
        public static final int VALUE_TYPE_STRING = 2;
        public static final int VALUE_TYPE_TLV = 3;
        private final int mAttrId;
        private final String mAttrName;
        private final int mType;
        private Object mValue;

        public SrmiMsgAttr(String attrName, int attrId, int valueType) {
            this.mValue = null;
            this.mAttrId = attrId;
            this.mAttrName = attrName;
            this.mType = valueType;
        }

        public SrmiMsgAttr(String attrName, int attrId, int valueType, T value) {
            this(attrName, attrId, valueType);
            this.mValue = value;
        }

        public synchronized boolean updateValue(T newValue) {
            if (newValue != null) {
                if (!newValue.equals(this.mValue)) {
                    this.mValue = newValue;
                    return true;
                }
            }
            return false;
        }

        public synchronized String getAttrName() {
            return this.mAttrName;
        }

        public synchronized int getAttrId() {
            return this.mAttrId;
        }

        public synchronized int getType() {
            return this.mType;
        }

        public synchronized Object getValue() {
            return this.mValue;
        }

        public String toString() {
            return "[" + this.mAttrName + "(" + this.mAttrId + "):" + this.mValue + "]";
        }
    }

    public static class SrmiMsg {
        private static final String TAG = Utils.getTag(SrmiMsg.class.getSimpleName());
        private ArrayList<String> mAcceptAttrs;
        private SrmiChannel mChannel;
        private Integer mKey;
        private final int mMsgId;
        private ArrayList<SrmiMsgAttr> mAttrs = new ArrayList<>();
        private Integer mRetryCount = 5;

        public SrmiMsg(int msgId, String[] classesSimpleName) {
            this.mAcceptAttrs = null;
            this.mMsgId = msgId;
            if (classesSimpleName != null && classesSimpleName.length > 0) {
                this.mAcceptAttrs = new ArrayList<>();
                for (String clsName : classesSimpleName) {
                    if (!TextUtils.isEmpty(clsName)) {
                        this.mAcceptAttrs.add(clsName);
                    }
                }
            }
        }

        public void setChannel(SrmiChannel channel) {
            this.mChannel = channel;
        }

        public void sendout() {
            if (this.mChannel != null) {
                Log.d(TAG, "Maybe send the msg: " + this.mMsgId);
                this.mChannel.sendMsg(this);
            }
        }

        public int getMsgId() {
            return this.mMsgId;
        }

        public Integer getKey() {
            return this.mKey;
        }

        public void setKey(Integer key) {
            this.mKey = key;
        }

        public Integer getRetryCount() {
            return this.mRetryCount;
        }

        public void decreaseRetryCount() {
            this.mRetryCount = Integer.valueOf(this.mRetryCount.intValue() - 1);
        }

        public boolean addAttr(SrmiMsgAttr attr) {
            boolean acceptAttr;
            if (attr == null) {
                Log.e(TAG, "Failed to add srmi message's attr as it is null.");
                return false;
            }
            if (this.mAcceptAttrs != null && this.mAcceptAttrs.size() > 0) {
                acceptAttr = this.mAcceptAttrs.contains(attr.getClass().getSimpleName());
            } else {
                acceptAttr = true;
            }
            if (acceptAttr) {
                this.mAttrs.add(attr);
                return true;
            }
            Log.e(TAG, "Failed to add the attr " + attr + " as it do not acceptable.");
            return false;
        }

        public ArrayList<SrmiMsgAttr> getAttrs() {
            return this.mAttrs;
        }

        public boolean hasAttribute() {
            return this.mAttrs != null && this.mAttrs.size() > 0;
        }

        public String toString() {
            StringBuilder builder = new StringBuilder("SrmiMessage[" + this.mMsgId + "]");
            for (int i = 0; i < this.mAttrs.size(); i++) {
                if (i == 0) {
                    builder.append("{");
                } else {
                    builder.append("; ");
                }
                SrmiMsgAttr attr = this.mAttrs.get(i);
                builder.append("[" + attr.getAttrName() + ":" + attr.getValue() + "]");
                if (i == this.mAttrs.size() - 1) {
                    builder.append("}");
                }
            }
            return builder.toString();
        }
    }

    public static class SrmiChannel {
        private static final int MSG_SEND = 1;
        private static final int MSG_SRMI_MESSAGE_RECEIVED = 3;
        private static final int PROCESS_PENDING_MSG = 2;
        private final MySrmiCallback mCallback;
        private boolean mChannelCreated;
        private AtomicInteger mCmdKeyMgr;
        private LinkedList<Integer> mCmds;
        private final int mCommType;
        private MyHandler mHandler;
        ISrmiChannel mISrmiChannel;
        private ArrayList<RequestMsgReceiver> mMsgReceivers;
        private final String mName;
        private final int mRetryCount;
        private boolean mSendingMsg;
        private HashMap<Integer, SrmiMsg> mSrmiMsgs;
        private SrmiServiceProxy mSrmiProxy;
        private final String mTag;

        public static abstract class RequestMsgReceiver {
            private ArrayList<Integer> mMonitorMsgIds = new ArrayList<>();

            public abstract void onReceive(int i);

            public RequestMsgReceiver(int... monitorMsgIds) {
                if (monitorMsgIds == null || monitorMsgIds.length < 1) {
                    Log.w(SrmiServiceProxy.TAG, "Do not provider the monitor message id.");
                    throw new IllegalArgumentException("Should be more than one monitor msg id.");
                }
                for (int msgId : monitorMsgIds) {
                    this.mMonitorMsgIds.add(Integer.valueOf(msgId));
                }
            }

            public boolean needNotify(int msgId) {
                return this.mMonitorMsgIds.contains(Integer.valueOf(msgId));
            }
        }

        private class MyHandler extends Handler {
            public MyHandler(Looper looper) {
                super(looper);
            }

            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                if (msg.what == 1) {
                    SrmiChannel.this.send((SrmiMsg) msg.obj);
                    return;
                }
                if (msg.what == 2) {
                    SrmiChannel.this.processPendingMsg();
                } else if (msg.what == 3) {
                    try {
                        SrmiChannel.this.onMsgReceived(msg.arg2);
                    } catch (IllegalArgumentException e) {
                        Log.e(SrmiServiceProxy.TAG, "Failed to handle the srmi message received as name[" + ((String) msg.obj) + "] or type[" + msg.arg1 + "] is invalid.");
                    }
                }
            }
        }

        private SrmiChannel(SrmiServiceProxy srmiProxy, String name, int commType) {
            this.mChannelCreated = false;
            this.mSendingMsg = false;
            this.mHandler = null;
            this.mSrmiProxy = null;
            this.mCmdKeyMgr = null;
            this.mCmds = null;
            this.mSrmiMsgs = null;
            this.mMsgReceivers = null;
            this.mTag = Utils.getTag(SrmiChannel.class.getSimpleName() + "(" + name + ")");
            this.mName = name;
            this.mCommType = commType;
            this.mSrmiProxy = srmiProxy;
            this.mRetryCount = 5;
            this.mCallback = new MySrmiCallback();
            this.mCmdKeyMgr = new AtomicInteger(1);
            this.mCmds = new LinkedList<>();
            this.mSrmiMsgs = new HashMap<>();
            HandlerThread thread = new HandlerThread(this.mTag);
            thread.start();
            Looper looper = thread.getLooper();
            if (looper == null) {
                Log.d(SrmiServiceProxy.TAG, "thread.getLooper is null");
            } else {
                this.mHandler = new MyHandler(looper);
            }
            this.mMsgReceivers = new ArrayList<>();
            nativeCreateChannel();
        }

        protected void finalize() throws Throwable {
            this.mSrmiProxy.removeChannel(this.mName);
            if (this.mChannelCreated) {
                Log.d(SrmiServiceProxy.TAG, "finalize, destroySrmiChannel");
            }
            super.finalize();
        }

        public String getName() {
            return this.mName;
        }

        public void onReady(boolean isReady) {
            if (isReady) {
                nativeCreateChannel();
            } else {
                this.mChannelCreated = false;
            }
        }

        public boolean isReady() {
            return this.mChannelCreated;
        }

        public void registerRequestMsgReceiver(RequestMsgReceiver receiver) {
            if (receiver == null) {
                Log.w(SrmiServiceProxy.TAG, "Failed to add this message receiver as it is null.");
            } else {
                this.mMsgReceivers.add(receiver);
            }
        }

        public void unregisterRequestMsgReceiver(RequestMsgReceiver receiver) {
            if (receiver == null) {
                Log.w(SrmiServiceProxy.TAG, "Failed to remove this message receiver as it is null.");
            } else if (this.mMsgReceivers.size() > 0) {
                this.mMsgReceivers.remove(receiver);
            }
        }

        public void sendMsg(SrmiMsg srmiMsg) {
            if (srmiMsg == null) {
                Log.e(this.mTag, "Failed to send message as srmi message is null.");
                return;
            }
            Integer key = Integer.valueOf(this.mCmdKeyMgr.getAndIncrement());
            Log.d(this.mTag, "The new msg will be added to cmd list with key: " + key);
            synchronized (this) {
                this.mCmds.add(key);
                this.mSrmiMsgs.put(key, srmiMsg);
                srmiMsg.setKey(key);
            }
            processPendingMsg();
        }

        private void nativeCreateChannel() {
            if (this.mSrmiProxy.isReady()) {
                int res = createSrmiChannelWithCb(this.mName, this.mCommType, this.mCallback);
                if (res != 0) {
                    Log.e(SrmiServiceProxy.TAG, "Failed to create SrmiChannel[" + this.mName + ", " + this.mCommType + "].");
                    return;
                }
                this.mChannelCreated = true;
                this.mISrmiChannel = getISrmiChannel(this.mName, this.mCommType);
                processPendingMsg();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public synchronized void processPendingMsg() {
            if (!this.mSrmiProxy.isReady()) {
                Log.w(this.mTag, "SrmiMgr do not ready, can not process the other cmds.");
                return;
            }
            if (!isReady()) {
                Log.w(this.mTag, "Channel " + this.mName + " is not created, can not process the other cmds.");
                return;
            }
            if (this.mSendingMsg) {
                Log.w(this.mTag, "There is cmd in processing, can not process the other cmds.");
                return;
            }
            if (this.mCmds.size() < 1) {
                Log.d(this.mTag, "There isn't any pending action, Do nothing.");
                return;
            }
            Integer key = this.mCmds.getFirst();
            SrmiMsg srmiMsg = this.mSrmiMsgs.get(key);
            if (this.mHandler != null) {
                this.mHandler.sendMessage(this.mHandler.obtainMessage(1, srmiMsg));
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public synchronized void send(SrmiMsg srmiMsg) {
            if (Utils.DEBUG) {
                Log.i(this.mTag, "Send srmi message: " + srmiMsg);
            }
            this.mSendingMsg = true;
            if (this.mISrmiChannel == null) {
                Log.i(this.mTag, "Failed to send the message, mISrmiChannel is null!");
                return;
            }
            if (this.mHandler == null) {
                Log.i(this.mTag, "Failed to send the message, mHandler is null!");
                return;
            }
            try {
                int ret = this.mISrmiChannel.allocTxMessage(srmiMsg.getMsgId());
                if (ret == -1) {
                    Log.e(this.mTag, "Failed to alloc the message: " + srmiMsg);
                    return;
                }
                if (srmiMsg.hasAttribute()) {
                    int msgId = srmiMsg.getMsgId();
                    for (SrmiMsgAttr attr : srmiMsg.getAttrs()) {
                        switch (attr.getType()) {
                            case 0:
                                putIntExtra(msgId, attr.getAttrId(), ((Integer) attr.getValue()).intValue());
                                break;
                            case 1:
                                if (((Integer) attr.getValue()).intValue() < 0 || ((Integer) attr.getValue()).intValue() > 255) {
                                    Log.w(SrmiServiceProxy.TAG, "Maybe error if the value[" + ((Integer) attr.getValue()) + "] convert as int8.");
                                }
                                putByteExtra(msgId, attr.getAttrId(), ((Integer) attr.getValue()).byteValue());
                                break;
                            case 2:
                                putStringExtra(msgId, attr.getAttrId(), (String) attr.getValue());
                                break;
                        }
                    }
                }
                srmiMsg.decreaseRetryCount();
                int ret2 = this.mISrmiChannel.sendMessage(srmiMsg.getMsgId());
                if (ret2 != 0) {
                    Log.e(this.mTag, "Failed to send srmi message: " + srmiMsg);
                }
                this.mISrmiChannel.freeTxMessage(srmiMsg.getMsgId());
                this.mSrmiMsgs.remove(srmiMsg.getKey());
                this.mCmds.remove(srmiMsg.getKey());
                this.mSendingMsg = false;
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2, srmiMsg));
            } catch (RemoteException ex) {
                Log.e(SrmiServiceProxy.TAG, "Failed to send srmi message[" + srmiMsg + "] as catch the ex: " + ex.toString());
                if (srmiMsg.getRetryCount().intValue() > 0) {
                    Message delayMsg = this.mHandler.obtainMessage(1, srmiMsg);
                    this.mHandler.sendMessageDelayed(delayMsg, 2000L);
                } else {
                    Log.d(SrmiServiceProxy.TAG, "Failed to send srmi message for 5 times, ignore it.");
                    this.mSrmiMsgs.remove(srmiMsg.getKey());
                    this.mCmds.remove(srmiMsg.getKey());
                    this.mSendingMsg = false;
                    this.mHandler.sendMessage(this.mHandler.obtainMessage(2, srmiMsg));
                }
            }
        }

        public void onMsgReceived(int msgId) {
            if (this.mMsgReceivers == null) {
                return;
            }
            for (RequestMsgReceiver receiver : this.mMsgReceivers) {
                if (receiver != null && receiver.needNotify(msgId)) {
                    Log.d(SrmiServiceProxy.TAG, "Receive the monitor message: " + msgId);
                    receiver.onReceive(msgId);
                }
            }
            try {
                this.mISrmiChannel.freeRxMessage(msgId);
            } catch (RemoteException e) {
                Log.e(SrmiServiceProxy.TAG, "Failed to free the rx message[" + msgId + "] as catch the ex: " + e);
            }
        }

        public int createSrmiChannelWithCb(String name, int srmiCommType, MySrmiCallback callback) {
            if (SrmiServiceProxy.mISrmiManager == null) {
                return -1;
            }
            try {
                return SrmiServiceProxy.mISrmiManager.createSrmiChannelWithCb(srmiCommType, name, callback);
            } catch (RemoteException e) {
                Log.e(SrmiServiceProxy.TAG, "Failed to create srmi channel for name[" + name + "] with type[" + srmiCommType + "] as catch the ex: " + e.toString());
                return -1;
            }
        }

        public void destroySrmiChannel(String name, int srmiCommType) {
            if (SrmiServiceProxy.mISrmiManager == null) {
                return;
            }
            try {
                SrmiServiceProxy.mISrmiManager.destroySrmiChannel(srmiCommType, name);
            } catch (RemoteException e) {
                Log.e(SrmiServiceProxy.TAG, "Failed to destroy srmi channel for name[" + name + "] with type[" + srmiCommType + "] as catch the ex: " + e.toString());
            }
        }

        public ISrmiChannel getISrmiChannel(String name, int srmiCommType) {
            if (SrmiServiceProxy.mISrmiManager == null) {
                return null;
            }
            try {
                return SrmiServiceProxy.mISrmiManager.getSrmiChannel(srmiCommType, name);
            } catch (Exception e) {
                return null;
            }
        }

        private void putIntExtra(int msgId, int attrId, int value) throws RemoteException {
            if (this.mISrmiChannel == null) {
                return;
            }
            this.mISrmiChannel.putIntExtra(msgId, attrId, value);
        }

        private void putByteExtra(int msgId, int attrId, byte value) throws RemoteException {
            if (this.mISrmiChannel == null) {
                return;
            }
            this.mISrmiChannel.putByteExtra(msgId, attrId, value);
        }

        private void putStringExtra(int msgId, int attrId, String value) throws RemoteException {
            if (this.mISrmiChannel == null) {
                return;
            }
            this.mISrmiChannel.putStringExtra(msgId, attrId, value);
        }

        private void putTLVExtra(int msgId, int attrId, String value) throws RemoteException {
            if (this.mISrmiChannel == null) {
                return;
            }
            this.mISrmiChannel.putTLV(msgId, attrId, value);
        }

        public int getIntExtra(int msgId, int attrId) throws RemoteException {
            return this.mISrmiChannel == null ? RadioInteractorListener.LISTEN_REG_REJECTED_SCENE_INFO_EVENT : this.mISrmiChannel.getIntExtra(msgId, attrId);
        }

        public int getInt8Extra(int msgId, int attrId) throws RemoteException {
            if (this.mISrmiChannel == null) {
                return 0;
            }
            return this.mISrmiChannel.getByteExtra(msgId, attrId);
        }

        public String getStringExtra(int msgId, int attrId) throws RemoteException {
            String ret;
            return (this.mISrmiChannel == null || (ret = this.mISrmiChannel.getStringExtra(msgId, attrId)) == null) ? "" : ret;
        }

        public String getTLVExtra(int msgId, int attrId) throws RemoteException {
            String ret;
            return (this.mISrmiChannel == null || (ret = this.mISrmiChannel.getTLV(msgId, attrId)) == null) ? "" : ret;
        }

        public class MySrmiCallback extends ISrmiCallback.Stub {
            public MySrmiCallback() {
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiCallback
            public void onMsgReceived(int msgId, String msg) {
                Log.i(SrmiServiceProxy.TAG, "Received the srmi message, msgId: " + msgId);
                if (SrmiChannel.this.mHandler != null) {
                    SrmiChannel.this.mHandler.sendMessage(SrmiChannel.this.mHandler.obtainMessage(3, SrmiChannel.this.mCommType, msgId, SrmiChannel.this.mName));
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiCallback
            public String getInterfaceHash() {
                return "151b4855369d15ef4d9be5bb9ec3c3559c87a191";
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiCallback
            public int getInterfaceVersion() {
                return 1;
            }
        }
    }

    private SrmiServiceProxy(Context context) {
        this.mContext = null;
        this.mContext = context;
        HandlerThread thread = new HandlerThread("SrmiServiceProxy");
        thread.start();
        thread.getLooper();
        this.mServiceCookies = new AtomicLong(0L);
        this.mSrmiServiceDeathRecipients = new BinderServiceDeathRecipient();
        Log.i(TAG, "SrmiServiceProxy create.");
        new Thread(new Runnable() { // from class: com.spreadtrum.ims.srmi.SrmiServiceProxy.1
            @Override // java.lang.Runnable
            public void run() {
                SrmiServiceProxy.mISrmiManager = SrmiServiceProxy.this.getSrmiService();
                if (SrmiServiceProxy.mISrmiManager == null) {
                    Log.i(SrmiServiceProxy.TAG, "mISrmiManager is null");
                    SrmiServiceProxy.this.mReady = false;
                } else {
                    SrmiServiceProxy.this.mReady = true;
                }
                SrmiServiceProxy.this.notifyReadyStateUpdate();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ISrmiManager getSrmiService() {
        if (mISrmiManager != null) {
            return mISrmiManager;
        }
        try {
            IBinder binder = ServiceManager.waitForDeclaredService(ISrmiManager.DESCRIPTOR + "/default");
            Log.d(TAG, "getSrmiService binder: " + binder);
            if (binder != null) {
                mISrmiManager = ISrmiManager.Stub.asInterface(binder);
            }
            if (mISrmiManager != null) {
                this.mSrmiServiceDeathRecipients.linkToDeath(mISrmiManager.asBinder());
            } else {
                Log.d(TAG, "Can not get srmi hal servce.");
            }
        } catch (Exception e) {
            mISrmiManager = null;
            Log.d(TAG, "Get srmi hal service with error: " + e);
        }
        return mISrmiManager;
    }

    private final class BinderServiceDeathRecipient implements IBinder.DeathRecipient {
        private IBinder mBinder;

        private BinderServiceDeathRecipient() {
        }

        public void linkToDeath(IBinder service) throws RemoteException {
            if (service != null) {
                this.mBinder = service;
                this.mBinder.linkToDeath(this, (int) SrmiServiceProxy.this.mServiceCookies.incrementAndGet());
            }
        }

        public synchronized void unlinkToDeath() {
            if (this.mBinder != null) {
                this.mBinder.unlinkToDeath(this, 0);
                this.mBinder = null;
            }
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            Log.d(SrmiServiceProxy.TAG, "Srmi service has died.");
            unlinkToDeath();
        }
    }

    public static synchronized SrmiServiceProxy getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new SrmiServiceProxy(context);
        }
        return sInstance;
    }

    public static SrmiChannel getSrmiChannel(Context context, String name, int srmiCommType) {
        if (TextUtils.isEmpty(name) || srmiCommType < 0 || srmiCommType > 4) {
            Log.e(TAG, "Failed to get the srmi channel as name is null, or the type is invalid.");
            return null;
        }
        return getInstance(context).getChannel(name, srmiCommType);
    }

    public SrmiChannel getChannel(String name, int srmiCommType) {
        if (TextUtils.isEmpty(name) || srmiCommType < 0 || srmiCommType > 4) {
            Log.e(TAG, "Failed to get the srmi channel as name is: " + name + ", type: " + srmiCommType);
            throw new IllegalArgumentException("Channel's name or type is invalid.");
        }
        SrmiChannel channel = this.mSrmiChannels.get(name);
        if (channel == null) {
            SrmiChannel channel2 = new SrmiChannel(name, srmiCommType);
            this.mSrmiChannels.put(name, channel2);
            return channel2;
        }
        return channel;
    }

    public void removeChannel(String name) {
        this.mSrmiChannels.remove(name);
    }

    public boolean isReady() {
        return this.mReady;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyReadyStateUpdate() {
        if (this.mSrmiChannels.size() < 1) {
            return;
        }
        for (Map.Entry<String, SrmiChannel> entry : this.mSrmiChannels.entrySet()) {
            entry.getValue().onReady(this.mReady);
        }
    }
}
