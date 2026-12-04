package com.example.revolution.rune.definition;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class RuneTechnicalCatalogTest {
    @Test
    void legacyTechnicalFacadeMatchesNewCanonicalDefinitions() {
        for (RuneCollectionId collection : RuneCollectionId.values()) {
            if (collection == RuneCollectionId.COLLECTION_01) continue;
            for (int i = 0; i < 26; i++) {
                RuneDefinition rune = RuneCollectionCatalog.get(collection)
                        .rune(RuneSlotId.fromLegacyIndex(i));
                assertEquals(rune.effects.size(), RuneTechnicalCatalog.effects(collection, i).size());
                for (int j = 0; j < rune.effects.size(); j++) {
                    RuneEffectDefinition effect = rune.effects.get(j);
                    RuneTechnicalCatalog.EffectLabel label = RuneTechnicalCatalog.effects(collection, i).get(j);
                    assertEquals(effect.type.name(), label.type);
                    assertEquals(effect.damageChannel, label.channel);
                    assertEquals(RuneEffectContractCatalog.pendingRuntime(effect.type),
                            label.runtimeNoOp, "only unsupported mechanics remain runtime pending");
                }
            }
        }
    }

    @Test
    void sourceThemeIsNotMandatoryEffectChannel() {
        assertEquals(RuneDamageChannel.POISON,
                RuneTechnicalCatalog.primaryChannel(RuneCollectionId.COLLECTION_02));
        RuneEffectDefinition first = RuneCollectionCatalog.get(RuneCollectionId.COLLECTION_02)
                .rune(RuneSlotId.ofOrdinal(1)).effects.get(0);
        assertEquals(RuneDamageChannel.DECAY, first.damageChannel);
    }
}
