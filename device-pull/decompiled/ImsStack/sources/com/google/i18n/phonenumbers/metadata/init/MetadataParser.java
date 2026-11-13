package com.google.i18n.phonenumbers.metadata.init;

import java.io.Externalizable;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutput;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import kotlin.ranges.IntProgression$$ExternalSyntheticBUOutline0;

/* JADX INFO: loaded from: classes.dex */
public final class MetadataParser {
    private static final Logger logger = Logger.getLogger(MetadataParser.class.getName());
    private final boolean strictMode;

    public static MetadataParser newLenientParser() {
        return new MetadataParser(false);
    }

    private MetadataParser(boolean z) {
        this.strictMode = z;
    }

    /* JADX WARN: Code duplicated, block: B:25:0x0046  */
    /* JADX WARN: Code duplicated, block: B:26:0x004a  */
    /* JADX WARN: Type inference failed for: r0v7, types: [com.google.i18n.phonenumbers.Phonemetadata$PhoneMetadataCollection] */
    public Collection parse(InputStream inputStream) throws Throwable {
        Throwable th;
        IOException e;
        if (inputStream == null) {
            return handleNullSource();
        }
        try {
            try {
                ObjectInputStream objectInputStream = new ObjectInputStream(inputStream);
                try {
                    ?? r0 = new Externalizable() { // from class: com.google.i18n.phonenumbers.Phonemetadata$PhoneMetadataCollection
                        private static final long serialVersionUID = 1;
                        private List metadata_ = new ArrayList();

                        public List getMetadataList() {
                            return this.metadata_;
                        }

                        public int getMetadataCount() {
                            return this.metadata_.size();
                        }

                        @Override // java.io.Externalizable
                        public void writeExternal(ObjectOutput objectOutput) {
                            int metadataCount = getMetadataCount();
                            objectOutput.writeInt(metadataCount);
                            for (int i = 0; i < metadataCount; i++) {
                                ((Phonemetadata$PhoneMetadata) this.metadata_.get(i)).writeExternal(objectOutput);
                            }
                        }

                        @Override // java.io.Externalizable
                        public void readExternal(ObjectInput objectInput) {
                            int i = objectInput.readInt();
                            for (int i2 = 0; i2 < i; i2++) {
                                Phonemetadata$PhoneMetadata phonemetadata$PhoneMetadata = new Phonemetadata$PhoneMetadata();
                                phonemetadata$PhoneMetadata.readExternal(objectInput);
                                this.metadata_.add(phonemetadata$PhoneMetadata);
                            }
                        }
                    };
                    r0.readExternal(objectInputStream);
                    if (r0.getMetadataList().isEmpty()) {
                        throw new IllegalStateException("Empty metadata");
                    }
                    List metadataList = r0.getMetadataList();
                    close(objectInputStream);
                    return metadataList;
                } catch (IOException e2) {
                    e = e2;
                    throw new IllegalStateException("Unable to parse metadata file", e);
                }
            } catch (Throwable th2) {
                th = th2;
                if (0 != 0) {
                    close(null);
                } else {
                    close(inputStream);
                }
                throw th;
            }
        } catch (IOException e3) {
            e = e3;
        } catch (Throwable th3) {
            th = th3;
            if (0 != 0) {
                close(null);
            } else {
                close(inputStream);
            }
            throw th;
        }
    }

    private List handleNullSource() {
        if (this.strictMode) {
            IntProgression$$ExternalSyntheticBUOutline0.m("Source cannot be null");
            return null;
        }
        return Collections.EMPTY_LIST;
    }

    private void close(InputStream inputStream) {
        try {
            inputStream.close();
        } catch (IOException e) {
            logger.log(Level.WARNING, "Error closing input stream (ignored)", (Throwable) e);
        }
    }
}
