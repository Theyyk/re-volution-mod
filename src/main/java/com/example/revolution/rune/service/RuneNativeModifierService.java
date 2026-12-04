package com.example.revolution.rune.service;

import com.example.revolution.effect.EffectResolver;
import com.example.revolution.player.repository.PlayerRepository;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneStatType;
import com.example.revolution.rune.repository.RuneCollectionStateRepository;
import com.example.revolution.rune.repository.RuneEnhancementRepository;
import com.example.revolution.rune.repository.RuneRecord;
import com.example.revolution.rune.state.RuneInventory;
import com.example.revolution.rune.rules.RuneEffectStacking;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Shared RE-native scalar consumers; all values originate from the active Balance Core. */
public final class RuneNativeModifierService implements EffectResolver.Source {
    private final PlayerRepository players;
    private final RuneEnhancementRepository enhancements;
    private final RuneEffectBalanceService balance;

    public RuneNativeModifierService(PlayerRepository players,
                                     RuneEnhancementRepository enhancements,
                                     RuneEffectBalanceService balance) {
        if (players == null || enhancements == null || balance == null)
            throw new IllegalArgumentException("native rune modifier dependencies are required");
        this.players = players;
        this.enhancements = enhancements;
        this.balance = balance;
    }

    /** SUM_BONUS: sum each unlocked rune's delta from the neutral x1 baseline. */
    public BigDecimal petXpMultiplier(UUID uuid) {
        return sumBonus(uuid, RuneStatType.PET_XP_MULTIPLIER, null);
    }

    public BigDecimal godBuffDurationMultiplier(UUID uuid) {
        return sumBonus(uuid, null, RuneEffectBalanceService.EffectType.GOD_BUFF_DURATION_MULTIPLIER);
    }

    private BigDecimal sumBonus(UUID uuid, RuneStatType stat,
                                RuneEffectBalanceService.EffectType type) {
        if (uuid == null) return BigDecimal.ONE;
        BigDecimal total = BigDecimal.ONE;
        for (RuneCollectionId collection : eligibleCollections(uuid)) {
            // C01 retains its original Effect Resolver semantics.
            if (collection == RuneCollectionId.COLLECTION_01) continue;
            RuneInventory inventory = new RuneInventory();
            List<RuneRecord> runes = players.getRunesInCollection(uuid, collection.legacyIndex());
            if (runes == null) continue;
            for (RuneRecord record : runes) {
                if (record != null) inventory.set(record.slot, record.runeIndex, record.layer);
            }
            int[] levels = enhancements.getLevels(uuid, collection.legacyIndex());
            for (int slot = 0; slot < RuneInventory.BOOST_TYPE_COUNT; slot++) {
                RuneInventory.Entry owned = inventory.getBoost(slot);
                if (owned == null) continue;
                int enhancement = levels == null || slot >= levels.length
                        ? 0 : Math.max(0, levels[slot]);
                for (RuneEffectBalanceService.ResolvedEffect effect :
                        balance.runtimeEffects(collection, slot, owned.layer, enhancement)) {
                    boolean matches = type == null
                            ? effect.type == RuneEffectBalanceService.EffectType.STAT && effect.statType == stat
                            : effect.type == type;
                    if (matches) total = RuneEffectStacking.apply(
                            effect.stacking, total, BigDecimal.valueOf(effect.primaryValue));
                }
            }
        }
        return total.max(BigDecimal.ZERO);
    }

    @Override
    public List<EffectResolver.Contribution> contributions(UUID playerUuid, EffectResolver.Stat stat) {
        if (stat != EffectResolver.Stat.PET_XP_MULTIPLIER) return Collections.emptyList();
        BigDecimal bonus = petXpMultiplier(playerUuid).subtract(BigDecimal.ONE);
        if (bonus.signum() == 0) return Collections.emptyList();
        return Collections.singletonList(new EffectResolver.Contribution(
                stat, bonus, "rune_native_balance"));
    }

    private List<RuneCollectionId> eligibleCollections(UUID uuid) {
        List<RuneCollectionId> result = new ArrayList<>();
        if (players instanceof RuneCollectionStateRepository) {
            Set<RuneCollectionId> unlocked =
                    ((RuneCollectionStateRepository) players).getUnlockedCollections(uuid);
            if (unlocked == null) return result;
            for (RuneCollectionId id : RuneCollectionId.values()) if (unlocked.contains(id)) result.add(id);
        } else {
            List<String> names = players.getCollectionNames(uuid);
            if (names == null) return result;
            for (int i = 0; i < Math.min(names.size(), RuneCollectionId.values().length); i++)
                result.add(RuneCollectionId.fromLegacyIndex(i));
        }
        return result;
    }
}
