package com.google.android.iwlan.epdg;

import android.net.ipsec.ike.IkeSaProposal;
import android.util.Pair;
import java.util.Comparator;
import java.util.LinkedHashSet;

/* JADX INFO: loaded from: classes.dex */
public class EpdgIkeSaProposal extends EpdgSaProposal {
    protected final LinkedHashSet mProposedPrfAlgos = new LinkedHashSet();

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedAeadAlgorithm(int i, int[] iArr) {
        super.addProposedAeadAlgorithm(i, iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedDhGroups(int[] iArr) {
        super.addProposedDhGroups(iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedEncryptionAlgorithm(int i, int[] iArr) {
        super.addProposedEncryptionAlgorithm(i, iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedIntegrityAlgorithm(int[] iArr) {
        super.addProposedIntegrityAlgorithm(iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void enableReorderingSaferProposals() {
        super.enableReorderingSaferProposals();
    }

    public void addProposedPrfAlgorithm(int[] iArr) {
        for (int i : iArr) {
            if (EpdgSaProposal.validateConfig(i, EpdgSaProposal.VALID_PRF_ALGOS, "prf algorithm")) {
                this.mProposedPrfAlgos.add(Integer.valueOf(i));
            }
        }
    }

    private int[] getPrfAlgos() {
        boolean zIsSaferProposalsPrioritized = isSaferProposalsPrioritized();
        LinkedHashSet linkedHashSet = this.mProposedPrfAlgos;
        if (zIsSaferProposalsPrioritized) {
            return linkedHashSet.stream().sorted(new Comparator() { // from class: com.google.android.iwlan.epdg.EpdgIkeSaProposal$$ExternalSyntheticLambda0
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return this.f$0.lambda$getPrfAlgos$0((Integer) obj, (Integer) obj2);
                }
            }).mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
        }
        return linkedHashSet.stream().mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ int lambda$getPrfAlgos$0(Integer num, Integer num2) {
        return compareTransformPriority(EpdgSaProposal.VALID_PRF_ALGOS, num.intValue(), num2.intValue());
    }

    private int[] getSupportedPrfAlgos() {
        return EpdgSaProposal.VALID_PRF_ALGOS.stream().mapToInt(new EpdgIkeSaProposal$$ExternalSyntheticLambda1()).toArray();
    }

    public IkeSaProposal buildProposedIkeSaProposal() {
        return buildProposal(false, true);
    }

    public IkeSaProposal buildProposedIkeSaAeadProposal() {
        return buildProposal(true, true);
    }

    public IkeSaProposal buildSupportedIkeSaProposal() {
        return buildProposal(false, false);
    }

    public IkeSaProposal buildSupportedIkeSaAeadProposal() {
        return buildProposal(true, false);
    }

    private IkeSaProposal buildProposal(boolean z, boolean z2) {
        Pair[] encryptionAlgos;
        IkeSaProposal.Builder builder = new IkeSaProposal.Builder();
        for (int i : z2 ? getDhGroups() : getSupportedDhGroups()) {
            builder.addDhGroup(i);
        }
        if (z) {
            encryptionAlgos = z2 ? getAeadAlgos() : getSupportedAeadAlgos();
        } else {
            encryptionAlgos = z2 ? getEncryptionAlgos() : getSupportedEncryptionAlgos();
        }
        for (Pair pair : encryptionAlgos) {
            builder.addEncryptionAlgorithm(((Integer) pair.first).intValue(), ((Integer) pair.second).intValue());
        }
        if (!z) {
            for (int i2 : z2 ? getIntegrityAlgos() : getSupportedIntegrityAlgos()) {
                builder.addIntegrityAlgorithm(i2);
            }
        }
        for (int i3 : z2 ? getPrfAlgos() : getSupportedPrfAlgos()) {
            builder.addPseudorandomFunction(i3);
        }
        return builder.build();
    }
}
