package com.example.revolution.rune.definition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Approved qualitative RE-native effect identities for C02-C07 (RCI-MAP-03-A).
 * C01 stays authoritative in PrimaryRuneCatalog. Values here are neutral SHAPE ONLY;
 * they must never be read as approved Balance or applied directly by gameplay.
 * Pending runtime families are intentionally descriptive, not no-op implementations.
 */
public final class RuneEffectContractCatalog {
    private static final Map<RuneCollectionId, Map<RuneSlotId, List<RuneEffectDefinition>>> BY_SLOT = build();

    private RuneEffectContractCatalog() {}

    public static List<RuneEffectDefinition> effects(RuneCollectionId collection, RuneSlotId slot) {
        Map<RuneSlotId, List<RuneEffectDefinition>> slots = BY_SLOT.get(collection);
        return slots == null ? Collections.emptyList() : slots.getOrDefault(slot, Collections.emptyList());
    }

    /** No new numeric values are authorized for C02-C07 yet. */
    public static boolean numericRuntimeApproved(RuneCollectionId collectionId) {
        return collectionId == RuneCollectionId.COLLECTION_01;
    }

    public static boolean pendingRuntime(RuneEffectType type) {
        return type == RuneEffectType.CLICK_CRIT_CHANCE
                || type == RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER
                || type == RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER
                || type == RuneEffectType.PET_XP_MULTIPLIER
                || type == RuneEffectType.MONSTER_RESOURCE_MULTIPLIER
                || type == RuneEffectType.DELAYED_DAMAGE_BONUS
                || type == RuneEffectType.PROC_CHANCE
                || type == RuneEffectType.PROC_DAMAGE_MULTIPLIER
                || type == RuneEffectType.ENHANCEMENT_EFFECTIVENESS;
    }

    private static RuneEffectDefinition effect(RuneEffectType type, RuneDamageChannel channel) {
        double neutral = type == RuneEffectType.DAMAGE_MULTIPLIER
                || type == RuneEffectType.PET_XP_MULTIPLIER
                || type == RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER
                || type == RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER
                || type == RuneEffectType.PROC_DAMAGE_MULTIPLIER ? 1.0D : 0.0D;
        return new RuneEffectDefinition(type, channel, null, null, null, neutral, 0.0D, 0.0D);
    }

    private static void add(
            Map<RuneCollectionId, Map<RuneSlotId, List<RuneEffectDefinition>>> result,
            RuneCollectionId collection, int ordinal, RuneEffectDefinition... effects) {
        RuneSlotId slot = RuneSlotId.ofOrdinal(ordinal);
        List<RuneEffectDefinition> values = new ArrayList<>();
        for (RuneEffectDefinition effect : effects) {
            if (effect == null) throw new IllegalArgumentException("null slot effect");
            for (RuneEffectDefinition existing : values) {
                if (existing.type == effect.type && existing.damageChannel == effect.damageChannel) {
                    throw new IllegalStateException("duplicate effect within " + collection.id() + "/" + slot.id());
                }
            }
            values.add(effect);
        }
        if (values.isEmpty() || result.get(collection).put(slot, Collections.unmodifiableList(values)) != null) {
            throw new IllegalStateException("invalid or duplicate contract " + collection.id() + "/" + slot.id());
        }
    }

    private static Map<RuneCollectionId, Map<RuneSlotId, List<RuneEffectDefinition>>> build() {
        Map<RuneCollectionId, Map<RuneSlotId, List<RuneEffectDefinition>>> result =
                new EnumMap<>(RuneCollectionId.class);
        for (RuneCollectionId id : RuneCollectionId.values()) {
            if (id != RuneCollectionId.COLLECTION_01) result.put(id, new HashMap<>());
        }
        add(result, RuneCollectionId.COLLECTION_02, 1, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 2, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 3, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 4, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 5, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 6, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 7, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 8, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 9, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 10, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 11, effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_02, 12, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 13, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 14, effect(RuneEffectType.ENHANCEMENT_EFFECTIVENESS, null), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON));
        add(result, RuneCollectionId.COLLECTION_02, 15, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_02, 16, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_02, 17, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_02, 18, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_02, 19, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_02, 20, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_02, 21, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_02, 22, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_02, 23, effect(RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_02, 24, effect(RuneEffectType.DELAYED_DAMAGE_BONUS, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 25, effect(RuneEffectType.DELAYED_DAMAGE_BONUS, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_02, 26, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 1, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 2, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 3, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 4, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 5, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 6, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 7, effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_03, 8, effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_03, 9, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 10, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 11, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 12, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.POISON));
        add(result, RuneCollectionId.COLLECTION_03, 13, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.POISON));
        add(result, RuneCollectionId.COLLECTION_03, 14, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 15, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 16, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 17, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 18, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 19, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 20, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 21, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 22, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 23, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 24, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_03, 25, effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_03, 26, effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_04, 1, effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_04, 2, effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_04, 3, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_04, 4, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_04, 5, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 6, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 7, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 8, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 9, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 10, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 11, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 12, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.WITHER), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 13, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_04, 14, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_04, 15, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 16, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 17, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER), effect(RuneEffectType.CLICK_CRIT_CHANCE, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_04, 18, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER), effect(RuneEffectType.CLICK_CRIT_CHANCE, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_04, 19, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 20, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 21, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 22, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER));
        add(result, RuneCollectionId.COLLECTION_04, 23, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_04, 24, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_04, 25, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_04, 26, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.DECAY));
        add(result, RuneCollectionId.COLLECTION_05, 1, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 2, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.DECAY), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 3, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 4, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 5, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_05, 6, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_05, 7, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 8, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 9, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_05, 10, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.WITHER), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_05, 11, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 12, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 13, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING));
        add(result, RuneCollectionId.COLLECTION_05, 14, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 15, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 16, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 17, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 18, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.CLICK_CRIT_CHANCE, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_05, 19, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.CLICK_CRIT_CHANCE, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_05, 20, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.CLICK_CRIT_CHANCE, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_05, 21, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_05, 22, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_05, 23, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_05, 24, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 25, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_05, 26, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 1, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 2, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 3, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 4, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 5, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 6, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 7, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 8, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 9, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 10, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 11, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 12, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_06, 13, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.CLICK_CRIT_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_06, 14, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_06, 15, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_06, 16, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 17, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 18, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING));
        add(result, RuneCollectionId.COLLECTION_06, 19, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.BURNING), effect(RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 20, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.BURNING), effect(RuneEffectType.GOD_BUFF_DURATION_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 21, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 22, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 23, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_06, 24, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_06, 25, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_06, 26, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 1, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 2, effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 3, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 4, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 5, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 6, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE), effect(RuneEffectType.PET_XP_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 7, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.BLEEDING), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 8, effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.BLEEDING), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 9, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 10, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 11, effect(RuneEffectType.PROC_CHANCE, RuneDamageChannel.CLICK), effect(RuneEffectType.PROC_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_07, 12, effect(RuneEffectType.PROC_CHANCE, RuneDamageChannel.CLICK), effect(RuneEffectType.PROC_DAMAGE_MULTIPLIER, RuneDamageChannel.CLICK));
        add(result, RuneCollectionId.COLLECTION_07, 13, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 14, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 15, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 16, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 17, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BLEEDING), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.BURNING), effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 18, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 19, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 20, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 21, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null), effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 22, effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null), effect(RuneEffectType.MONSTER_RESOURCE_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 23, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 24, effect(RuneEffectType.DAMAGE_FLAT, RuneDamageChannel.CURSE), effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.CURSE), effect(RuneEffectType.VULNERABILITY, RuneDamageChannel.CURSE));
        add(result, RuneCollectionId.COLLECTION_07, 25, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        add(result, RuneCollectionId.COLLECTION_07, 26, effect(RuneEffectType.DAMAGE_MULTIPLIER, RuneDamageChannel.POISON), effect(RuneEffectType.MONSTER_GOLD_MULTIPLIER, null));
        for (Map.Entry<RuneCollectionId, Map<RuneSlotId, List<RuneEffectDefinition>>> entry : result.entrySet()) {
            if (entry.getValue().size() != RuneLayoutDefinition.SLOTS_PER_COLLECTION) {
                throw new IllegalStateException("incomplete contract for " + entry.getKey().id());
            }
            entry.setValue(Collections.unmodifiableMap(entry.getValue()));
        }
        return Collections.unmodifiableMap(result);
    }
}
