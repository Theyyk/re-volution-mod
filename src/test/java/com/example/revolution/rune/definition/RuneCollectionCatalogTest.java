package com.example.revolution.rune.definition;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class RuneCollectionCatalogTest {
    @Test
    void catalogHasExactLoreOrderAnd182StableSlots() {
        List<RuneCollectionDefinition> collections = RuneCollectionCatalog.all();
        assertEquals(7, collections.size());
        Set<String> ids = new HashSet<>();
        for (int c = 0; c < 7; c++) {
            RuneCollectionDefinition collection = collections.get(c);
            assertEquals(RuneCollectionId.values()[c], collection.id);
            assertEquals(26, collection.runes.size());
            for (int slot = 1; slot <= 26; slot++) {
                RuneDefinition rune = collection.rune(RuneSlotId.ofOrdinal(slot));
                assertNotNull(rune);
                assertTrue(ids.add(rune.identity()), rune.identity());
                assertFalse(rune.effects.isEmpty(), rune.identity());
            }
        }
        assertEquals(182, ids.size());
    }

    @Test
    void collectionOneRemainsOnPrimaryGameplayContract() {
        RuneCollectionDefinition primary = RuneCollectionCatalog.get(RuneCollectionId.COLLECTION_01);
        assertEquals("Кинжал убийцы", primary.rune(RuneSlotId.ofOrdinal(1)).displayName);
        assertEquals("Реликвия охотника", primary.rune(RuneSlotId.ofOrdinal(26)).displayName);
        assertEquals(RuneEffectType.DAMAGE_FLAT, primary.rune(RuneSlotId.ofOrdinal(1)).effects.get(0).type);
        assertEquals(RuneDamageChannel.CLICK, primary.rune(RuneSlotId.ofOrdinal(1)).effects.get(0).damageChannel);
    }

    @Test
    void individualMultiChannelLoreEffectsAreRetained() {
        RuneDefinition c02 = RuneCollectionCatalog.get(RuneCollectionId.COLLECTION_02)
                .rune(RuneSlotId.ofOrdinal(1));
        assertEquals(2, c02.effects.size());
        assertEquals(RuneEffectType.DAMAGE_FLAT, c02.effects.get(0).type);
        assertEquals(RuneDamageChannel.DECAY, c02.effects.get(0).damageChannel);
        assertEquals(RuneEffectType.DAMAGE_MULTIPLIER, c02.effects.get(1).type);

        RuneDefinition c03 = RuneCollectionCatalog.get(RuneCollectionId.COLLECTION_03)
                .rune(RuneSlotId.ofOrdinal(1));
        assertEquals(3, c03.effects.size());
        assertEquals(RuneDamageChannel.POISON, c03.effects.get(0).damageChannel);
        assertEquals(RuneDamageChannel.DECAY, c03.effects.get(1).damageChannel);
        assertEquals(RuneDamageChannel.WITHER, c03.effects.get(2).damageChannel);

        RuneDefinition c06 = RuneCollectionCatalog.get(RuneCollectionId.COLLECTION_06)
                .rune(RuneSlotId.ofOrdinal(19));
        assertEquals(2, c06.effects.size());
        assertEquals(RuneEffectType.VULNERABILITY, c06.effects.get(0).type);
        assertEquals(RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER, c06.effects.get(1).type);
    }

    @Test
    void structuralNumbersAreNeutralAndMissingMechanicsMarkedPending() {
        RuneDefinition c07 = RuneCollectionCatalog.get(RuneCollectionId.COLLECTION_07)
                .rune(RuneSlotId.ofOrdinal(11));
        assertEquals(RuneEffectType.PROC_CHANCE, c07.effects.get(0).type);
        assertTrue(RuneEffectContractCatalog.pendingRuntime(c07.effects.get(0).type));
        assertEquals(0.0D, c07.effects.get(0).value);
        assertTrue(RuneEffectContractCatalog.pendingRuntime(RuneEffectType.PET_XP_MULTIPLIER));
        assertTrue(RuneEffectContractCatalog.pendingRuntime(RuneEffectType.CLICK_CRIT_CHANCE));
        assertTrue(RuneEffectContractCatalog.pendingRuntime(RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER));
    }
}
