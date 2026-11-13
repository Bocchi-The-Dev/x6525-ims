package com.google.android.iwlan.epdg;

import android.util.Log;
import android.util.Pair;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;

/* JADX INFO: loaded from: classes.dex */
abstract class EpdgSaProposal {
    private static final String TAG = "EpdgSaProposal";
    private static final Set VALID_DH_GROUPS = Collections.unmodifiableSet(new LinkedHashSet(List.of(16, 15, 14, 5, 2)));
    private static final Set VALID_KEY_LENGTHS = Collections.unmodifiableSet(new LinkedHashSet(List.of(256, 192, 128)));
    private static final Set VALID_ENCRYPTION_ALGOS = Collections.unmodifiableSet(new LinkedHashSet(List.of(12, 13)));
    private static final Set VALID_INTEGRITY_ALGOS = Collections.unmodifiableSet(new LinkedHashSet(List.of(14, 13, 12, 2, 5)));
    private static final Set VALID_AEAD_ALGOS = Collections.unmodifiableSet(new LinkedHashSet(List.of(20, 19, 18)));
    protected static final Set VALID_PRF_ALGOS = Collections.unmodifiableSet(new LinkedHashSet(List.of(7, 6, 5, 2, 4)));
    private boolean mSaferAlgosPrioritized = false;
    protected final LinkedHashSet mProposedDhGroups = new LinkedHashSet();
    protected final LinkedHashSet mProposedIntegrityAlgos = new LinkedHashSet();
    protected final LinkedHashSet mProposedEncryptAlgos = new LinkedHashSet();
    protected final LinkedHashSet mProposedAeadAlgos = new LinkedHashSet();

    EpdgSaProposal() {
    }

    public void addProposedDhGroups(int[] iArr) {
        for (int i : iArr) {
            if (validateConfig(i, VALID_DH_GROUPS, "dh group")) {
                this.mProposedDhGroups.add(Integer.valueOf(i));
            }
        }
    }

    public void addProposedIntegrityAlgorithm(int[] iArr) {
        for (int i : iArr) {
            if (validateConfig(i, VALID_INTEGRITY_ALGOS, "integrity algorithm")) {
                this.mProposedIntegrityAlgos.add(Integer.valueOf(i));
            }
        }
    }

    public void addProposedEncryptionAlgorithm(int i, int[] iArr) {
        if (validateConfig(i, VALID_ENCRYPTION_ALGOS, "encryption algorithm")) {
            for (int i2 : iArr) {
                if (validateConfig(i2, VALID_KEY_LENGTHS, "algorithm key length")) {
                    this.mProposedEncryptAlgos.add(new Pair(Integer.valueOf(i), Integer.valueOf(i2)));
                }
            }
        }
    }

    public void addProposedAeadAlgorithm(int i, int[] iArr) {
        if (validateConfig(i, VALID_AEAD_ALGOS, "AEAD algorithm")) {
            for (int i2 : iArr) {
                if (validateConfig(i2, VALID_KEY_LENGTHS, "algorithm key length")) {
                    this.mProposedAeadAlgos.add(new Pair(Integer.valueOf(i), Integer.valueOf(i2)));
                }
            }
        }
    }

    public void enableReorderingSaferProposals() {
        this.mSaferAlgosPrioritized = true;
    }

    protected boolean isSaferProposalsPrioritized() {
        return this.mSaferAlgosPrioritized;
    }

    protected int getIndexOf(Set set, int i) {
        Iterator it = set.iterator();
        int i2 = 0;
        while (it.hasNext()) {
            if (((Integer) it.next()).equals(Integer.valueOf(i))) {
                return i2;
            }
            i2++;
        }
        return -1;
    }

    protected int compareTransformPriority(Set set, int i, int i2) {
        return getIndexOf(set, i) - getIndexOf(set, i2);
    }

    protected int compareEncryptionTransformPriority(Set set, Set set2, Pair pair, Pair pair2) {
        if (((Integer) pair.first).equals(pair2.first)) {
            return getIndexOf(set2, ((Integer) pair.second).intValue()) - getIndexOf(set2, ((Integer) pair2.second).intValue());
        }
        return getIndexOf(set, ((Integer) pair.first).intValue()) - getIndexOf(set, ((Integer) pair2.first).intValue());
    }

    protected int[] getDhGroups() {
        boolean zIsSaferProposalsPrioritized = isSaferProposalsPrioritized();
        LinkedHashSet linkedHashSet = this.mProposedDhGroups;
        if (zIsSaferProposalsPrioritized) {
            return linkedHashSet.stream().sorted(new Comparator() { // from class: com.google.android.iwlan.epdg.EpdgSaProposal$$ExternalSyntheticLambda2
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return this.f$0.lambda$getDhGroups$0((Integer) obj, (Integer) obj2);
                }
            }).mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
        }
        return linkedHashSet.stream().mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ int lambda$getDhGroups$0(Integer num, Integer num2) {
        return compareTransformPriority(VALID_DH_GROUPS, num.intValue(), num2.intValue());
    }

    protected int[] getSupportedDhGroups() {
        return VALID_DH_GROUPS.stream().mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
    }

    protected int[] getIntegrityAlgos() {
        boolean zIsSaferProposalsPrioritized = isSaferProposalsPrioritized();
        LinkedHashSet linkedHashSet = this.mProposedIntegrityAlgos;
        if (zIsSaferProposalsPrioritized) {
            return linkedHashSet.stream().sorted(new Comparator() { // from class: com.google.android.iwlan.epdg.EpdgSaProposal$$ExternalSyntheticLambda5
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return this.f$0.lambda$getIntegrityAlgos$1((Integer) obj, (Integer) obj2);
                }
            }).mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
        }
        return linkedHashSet.stream().mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ int lambda$getIntegrityAlgos$1(Integer num, Integer num2) {
        return compareTransformPriority(VALID_INTEGRITY_ALGOS, num.intValue(), num2.intValue());
    }

    protected int[] getSupportedIntegrityAlgos() {
        return VALID_INTEGRITY_ALGOS.stream().mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
    }

    protected Pair[] getEncryptionAlgos() {
        boolean zIsSaferProposalsPrioritized = isSaferProposalsPrioritized();
        LinkedHashSet linkedHashSet = this.mProposedEncryptAlgos;
        if (zIsSaferProposalsPrioritized) {
            return (Pair[]) linkedHashSet.stream().sorted(new Comparator() { // from class: com.google.android.iwlan.epdg.EpdgSaProposal$$ExternalSyntheticLambda3
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return this.f$0.lambda$getEncryptionAlgos$2((Pair) obj, (Pair) obj2);
                }
            }).toArray(new IntFunction() { // from class: com.google.android.iwlan.epdg.EpdgSaProposal$$ExternalSyntheticLambda4
                @Override // java.util.function.IntFunction
                public final Object apply(int i) {
                    return EpdgSaProposal.$r8$lambda$YcpWw8IYNgw7TEji00Q6WWSlhFQ(i);
                }
            });
        }
        return (Pair[]) linkedHashSet.toArray(new Pair[linkedHashSet.size()]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ int lambda$getEncryptionAlgos$2(Pair pair, Pair pair2) {
        return compareEncryptionTransformPriority(VALID_ENCRYPTION_ALGOS, VALID_KEY_LENGTHS, pair, pair2);
    }

    public static /* synthetic */ Pair[] $r8$lambda$YcpWw8IYNgw7TEji00Q6WWSlhFQ(int i) {
        return new Pair[i];
    }

    protected Pair[] getSupportedEncryptionAlgos() {
        Set<Integer> set = VALID_ENCRYPTION_ALGOS;
        Pair[] pairArr = new Pair[set.size() * VALID_KEY_LENGTHS.size()];
        int i = 0;
        for (Integer num : set) {
            num.intValue();
            for (Integer num2 : VALID_KEY_LENGTHS) {
                num2.intValue();
                pairArr[i] = new Pair(num, num2);
                i++;
            }
        }
        return pairArr;
    }

    protected Pair[] getAeadAlgos() {
        boolean zIsSaferProposalsPrioritized = isSaferProposalsPrioritized();
        LinkedHashSet linkedHashSet = this.mProposedAeadAlgos;
        if (zIsSaferProposalsPrioritized) {
            return (Pair[]) linkedHashSet.stream().sorted(new Comparator() { // from class: com.google.android.iwlan.epdg.EpdgSaProposal$$ExternalSyntheticLambda0
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return this.f$0.lambda$getAeadAlgos$4((Pair) obj, (Pair) obj2);
                }
            }).toArray(new IntFunction() { // from class: com.google.android.iwlan.epdg.EpdgSaProposal$$ExternalSyntheticLambda1
                @Override // java.util.function.IntFunction
                public final Object apply(int i) {
                    return EpdgSaProposal.$r8$lambda$udQ2H9aTZ6NjFNYpTz_GEZaVewc(i);
                }
            });
        }
        return (Pair[]) linkedHashSet.toArray(new Pair[linkedHashSet.size()]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ int lambda$getAeadAlgos$4(Pair pair, Pair pair2) {
        return compareEncryptionTransformPriority(VALID_AEAD_ALGOS, VALID_KEY_LENGTHS, pair, pair2);
    }

    public static /* synthetic */ Pair[] $r8$lambda$udQ2H9aTZ6NjFNYpTz_GEZaVewc(int i) {
        return new Pair[i];
    }

    protected Pair[] getSupportedAeadAlgos() {
        Set<Integer> set = VALID_AEAD_ALGOS;
        Pair[] pairArr = new Pair[set.size() * VALID_KEY_LENGTHS.size()];
        int i = 0;
        for (Integer num : set) {
            num.intValue();
            for (Integer num2 : VALID_KEY_LENGTHS) {
                num2.intValue();
                pairArr[i] = new Pair(num, num2);
                i++;
            }
        }
        return pairArr;
    }

    protected static boolean validateConfig(int i, Set set, String str) {
        if (set.contains(Integer.valueOf(i))) {
            return true;
        }
        Log.e(TAG, "Invalid config value for " + str + ":" + i);
        return false;
    }
}
