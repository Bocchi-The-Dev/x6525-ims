package com.google.android.iwlan.epdg;

import android.net.DnsResolver;
import android.net.Network;
import android.net.ParseException;
import android.os.CancellationSignal;
import android.util.Log;
import com.android.net.module.util.DnsPacket;
import com.android.net.module.util.DnsPacketUtils;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
abstract class NaptrDnsResolver {

    class NaptrTarget {
        public final String mName;
        public final int mType;

        public NaptrTarget(String str, int i) {
            this.mName = str;
            this.mType = i;
        }
    }

    class NaptrResponse extends DnsPacket {
        private final int mQueryType;

        class NaptrRecord {
            public final String flag;
            public final int order;
            public final int preference;
            public final String regex;
            public final String replacement;
            public final String service;

            private String parseNextField(ByteBuffer byteBuffer) {
                int i = byteBuffer.get();
                byte[] bArr = new byte[i];
                byteBuffer.get(bArr, 0, i);
                return new String(bArr, StandardCharsets.UTF_8);
            }

            /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.net.module.util.DnsPacket$ParseException */
            public int getTypeFromFlagString() throws DnsPacket.ParseException {
                String str = this.flag;
                str.hashCode();
                switch (str) {
                    case "A":
                    case "a":
                        return 0;
                    case "S":
                    case "s":
                        return 1;
                    default:
                        throw new DnsPacket.ParseException("Unsupported flag type: " + this.flag);
                }
            }

            /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.net.module.util.DnsPacket$ParseException */
            NaptrRecord(byte[] bArr) throws DnsPacket.ParseException {
                ByteBuffer byteBufferWrap = ByteBuffer.wrap(bArr);
                try {
                    this.order = Short.toUnsignedInt(byteBufferWrap.getShort());
                    this.preference = Short.toUnsignedInt(byteBufferWrap.getShort());
                    this.flag = parseNextField(byteBufferWrap);
                    this.service = parseNextField(byteBufferWrap);
                    String nextField = parseNextField(byteBufferWrap);
                    this.regex = nextField;
                    if (nextField.length() != 0) {
                        throw new DnsPacket.ParseException("NAPTR: regex field expected to be empty!");
                    }
                    String name = DnsPacketUtils.DnsRecordParser.parseName(byteBufferWrap, 0, true);
                    this.replacement = name;
                    if (name == null) {
                        throw new DnsPacket.ParseException("NAPTR: replacement field not expected to be empty!");
                    }
                    if (name.length() > 255) {
                        throw new DnsPacket.ParseException("Parse name fail, replacement name size is too long: " + name.length());
                    }
                    if (byteBufferWrap.hasRemaining()) {
                        throw new DnsPacket.ParseException("Parsing NAPTR record data failed: more bytes than expected!");
                    }
                } catch (BufferUnderflowException e) {
                    throw new DnsPacket.ParseException("Parsing NAPTR Record data failed with cause", e);
                }
            }
        }

        /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.net.module.util.DnsPacket$ParseException */
        NaptrResponse(byte[] bArr) throws DnsPacket.ParseException {
            super(bArr);
            if (!((DnsPacket) this).mHeader.isResponse()) {
                throw new DnsPacket.ParseException("Not an answer packet");
            }
            int recordCount = ((DnsPacket) this).mHeader.getRecordCount(0);
            if (recordCount != 1) {
                throw new DnsPacket.ParseException("Unexpected query count: " + recordCount);
            }
            int i = ((DnsPacket.DnsRecord) ((DnsPacket) this).mRecords[0].get(0)).nsType;
            this.mQueryType = i;
            if (i == 35) {
                return;
            }
            throw new DnsPacket.ParseException("Unexpected query type: " + i);
        }

        /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.net.module.util.DnsPacket$ParseException */
        public List parseNaptrRecords() throws DnsPacket.ParseException {
            ArrayList arrayList = new ArrayList();
            if (((DnsPacket) this).mHeader.getRecordCount(1) != 0) {
                for (DnsPacket.DnsRecord dnsRecord : ((DnsPacket) this).mRecords[1]) {
                    int i = dnsRecord.nsType;
                    if (i != 35) {
                        throw new DnsPacket.ParseException("Unexpected DNS record type in ANSECTION: " + i);
                    }
                    NaptrRecord naptrRecord = new NaptrRecord(dnsRecord.getRR());
                    arrayList.add(naptrRecord);
                    Log.d("NaptrDnsResolver", "NaptrRecord name: " + dnsRecord.dName + " replacement field: " + naptrRecord.replacement);
                }
            }
            return arrayList;
        }
    }

    class NaptrRecordAnswerAccumulator implements DnsResolver.Callback {
        private final DnsResolver.Callback mUserCallback;
        private final Executor mUserExecutor;

        abstract class LazyExecutor {
            static final Executor INSTANCE = Executors.newSingleThreadExecutor();
        }

        static Executor getInternalExecutor() {
            return LazyExecutor.INSTANCE;
        }

        NaptrRecordAnswerAccumulator(DnsResolver.Callback callback, Executor executor) {
            this.mUserCallback = callback;
            this.mUserExecutor = executor;
        }

        private List composeNaptrRecordResult(List list) {
            ArrayList arrayList = new ArrayList();
            if (!list.isEmpty()) {
                Iterator it = list.iterator();
                while (it.hasNext()) {
                    NaptrResponse.NaptrRecord naptrRecord = (NaptrResponse.NaptrRecord) it.next();
                    arrayList.add(new NaptrTarget(naptrRecord.replacement, naptrRecord.getTypeFromFlagString()));
                }
            }
            return arrayList;
        }

        @Override // android.net.DnsResolver.Callback
        public void onAnswer(byte[] bArr, final int i) {
            try {
                final List listComposeNaptrRecordResult = composeNaptrRecordResult(new NaptrResponse(bArr).parseNaptrRecords());
                this.mUserExecutor.execute(new Runnable() { // from class: com.google.android.iwlan.epdg.NaptrDnsResolver$NaptrRecordAnswerAccumulator$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAnswer$0(listComposeNaptrRecordResult, i);
                    }
                });
            } catch (DnsPacket.ParseException e) {
                final ParseException parseException = new ParseException(e.reason, e.getCause());
                parseException.setStackTrace(e.getStackTrace());
                Log.e("NaptrRecordAnswerAccum", "ParseException", parseException);
                this.mUserExecutor.execute(new Runnable() { // from class: com.google.android.iwlan.epdg.NaptrDnsResolver$NaptrRecordAnswerAccumulator$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAnswer$1(parseException);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onAnswer$0(List list, int i) {
            this.mUserCallback.onAnswer(list, i);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onAnswer$1(ParseException parseException) {
            this.mUserCallback.onError(new DnsResolver.DnsException(0, parseException));
        }

        @Override // android.net.DnsResolver.Callback
        public void onError(final DnsResolver.DnsException dnsException) {
            Log.e("NaptrRecordAnswerAccum", "onError: " + dnsException);
            this.mUserExecutor.execute(new Runnable() { // from class: com.google.android.iwlan.epdg.NaptrDnsResolver$NaptrRecordAnswerAccumulator$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onError$2(dnsException);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onError$2(DnsResolver.DnsException dnsException) {
            this.mUserCallback.onError(dnsException);
        }
    }

    public static void query(Network network, String str, Executor executor, CancellationSignal cancellationSignal, DnsResolver.Callback callback) {
        DnsResolver.getInstance().rawQuery(network, str, 1, 35, 0, NaptrRecordAnswerAccumulator.getInternalExecutor(), cancellationSignal, new NaptrRecordAnswerAccumulator(callback, executor));
    }
}
