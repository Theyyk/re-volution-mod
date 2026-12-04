package com.example.revolution.rune.service;

import com.example.revolution.balance.service.BalanceBootstrap;
import com.example.revolution.player.repository.PlayerRepository;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneStatType;
import com.example.revolution.rune.repository.RuneCollectionStateRepository;
import com.example.revolution.rune.repository.RuneEnhancementRepository;
import com.example.revolution.rune.repository.RuneRecord;
import com.example.revolution.rune.rules.MobRewardBonus;
import com.example.revolution.rune.state.RuneInventory;
import java.util.List;
import java.util.UUID;

/** Resolves server-authoritative rune reward stats for the player's unlocked collections. */
public final class RuneRewardBonusService {
    private final PlayerRepository players;
    private final RuneEnhancementRepository enhancements;
    private final RuneEffectBalanceService effectBalance;

    public RuneRewardBonusService(PlayerRepository players, RuneEnhancementRepository enhancements) {
        this(players, enhancements, new RuneEffectBalanceService(BalanceBootstrap.activateBundledDefaults()));
    }

    public RuneRewardBonusService(
            PlayerRepository players,
            RuneEnhancementRepository enhancements,
            RuneEffectBalanceService effectBalance) {
        if (players == null || enhancements == null || effectBalance == null) {
            throw new IllegalArgumentException("rune reward dependencies are required");
        }
        this.players = players;
        this.enhancements = enhancements;
        this.effectBalance = effectBalance;
    }

    /** All unlocked rune collections contribute; the active collection is display/selection only. */
    public double percentFor(UUID uuid, String resource) {
        RuneStatType targetType = MobRewardBonus.statTypeFor(resource);
        if (uuid == null || targetType == null) return 0.0D;

        double total = 0.0D;
        for (RuneCollectionId collectionId : eligibleCollections(uuid)) {
            int collectionIndex = collectionId.legacyIndex();
            RuneInventory inventory = new RuneInventory();
            List<RuneRecord> runes = players.getRunesInCollection(uuid, collectionIndex);
            if (runes == null) continue;
            for (RuneRecord rune : runes) {
                if (rune != null) inventory.set(rune.slot, rune.runeIndex, rune.layer);
            }

            int[] enhancementLevels = enhancements.getLevels(uuid, collectionIndex);
            for (int rune = 0; rune < RuneInventory.BOOST_TYPE_COUNT; rune++) {
                RuneInventory.Entry owned = inventory.getBoost(rune);
                if (owned == null) continue;
                int enhancementLevel = enhancementLevels != null && rune < enhancementLevels.length
                        ? Math.max(0, enhancementLevels[rune]) : 0;
                for (RuneEffectBalanceService.ResolvedEffect effect : effectBalance.runtimeEffects(
                        collectionId, rune, owned.layer, enhancementLevel)) {
                    if (effect.type != RuneEffectBalanceService.EffectType.STAT
                            || effect.statType != targetType) continue;
                    total += effect.primaryValue;
                }
            }
        }
        return Double.isFinite(total) ? Math.max(0.0D, total) : 0.0D;
    }

    private java.util.List<RuneCollectionId> eligibleCollections(UUID uuid) {
        java.util.List<RuneCollectionId> result = new java.util.ArrayList<>();
        if (players instanceof RuneCollectionStateRepository) {
            java.util.Set<RuneCollectionId> unlocked =
                    ((RuneCollectionStateRepository) players).getUnlockedCollections(uuid);
            if (unlocked == null) return result;
            for (RuneCollectionId id : RuneCollectionId.values()) {
                if (unlocked.contains(id)) result.add(id);
            }
            return result;
        }
        // Legacy collection presence is the only available acquired-collection
        // signal. Match Combat; activeDeck is selection/display only.
        java.util.List<String> names = players.getCollectionNames(uuid);
        if (names == null) return result;
        for (int i = 0; i < Math.min(names.size(), RuneCollectionId.values().length); i++) {
            result.add(RuneCollectionId.fromLegacyIndex(i));
        }
        return result;
    }
}
