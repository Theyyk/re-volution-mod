package com.example.revolution.rune.definition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Deprecated compatibility view of the canonical RE-native structural catalog.
 * Never reconstructs the old 26-slot technical scaffold.
 */
@Deprecated
public final class RuneTechnicalCatalog {
    public static final class EffectLabel {
        public final String type;
        public final RuneDamageChannel channel;
        public final boolean runtimeNoOp;
        private EffectLabel(String type, RuneDamageChannel channel, boolean runtimeNoOp) {
            this.type = type;
            this.channel = channel;
            this.runtimeNoOp = runtimeNoOp;
        }
    }

    private RuneTechnicalCatalog() {}

    /** Historical source-theme metadata only; NOT a restriction on slot effect channels. */
    public static RuneDamageChannel primaryChannel(RuneCollectionId id) {
        if (id == null) return null;
        switch (id) {
            case COLLECTION_02: return RuneDamageChannel.POISON;
            case COLLECTION_03: return RuneDamageChannel.DECAY;
            case COLLECTION_04: return RuneDamageChannel.WITHER;
            case COLLECTION_05: return RuneDamageChannel.BLEEDING;
            case COLLECTION_06: return RuneDamageChannel.BURNING;
            case COLLECTION_07: return RuneDamageChannel.CURSE;
            default: return null;
        }
    }

    public static List<EffectLabel> effects(RuneCollectionId id, int runeIndex) {
        if (id == null || id == RuneCollectionId.COLLECTION_01 || runeIndex < 0
                || runeIndex >= RuneLayoutDefinition.SLOTS_PER_COLLECTION) return Collections.emptyList();
        List<EffectLabel> labels = new ArrayList<>();
        for (RuneEffectDefinition effect : RuneEffectContractCatalog.effects(id, RuneSlotId.fromLegacyIndex(runeIndex))) {
            labels.add(new EffectLabel(effect.type.name(), effect.damageChannel,
                    !RuneEffectContractCatalog.numericRuntimeApproved(id)
                            || RuneEffectContractCatalog.pendingRuntime(effect.type)));
        }
        return Collections.unmodifiableList(labels);
    }
}
