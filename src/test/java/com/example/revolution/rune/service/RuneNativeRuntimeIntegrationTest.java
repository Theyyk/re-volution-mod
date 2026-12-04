package com.example.revolution.rune.service;

import com.example.revolution.balance.service.BalanceBootstrap;
import com.example.revolution.effect.EffectResolver;
import com.example.revolution.player.repository.PlayerRepository;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneDamageChannel;
import com.example.revolution.rune.repository.RuneCollectionStateRepository;
import com.example.revolution.rune.repository.RuneEnhancementRepository;
import com.example.revolution.rune.repository.RuneRecord;
import com.example.revolution.rune.rules.RuneCombatMath;
import com.example.revolution.rune.state.RuneCombatState;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** RCI-MAP-03-B: C01 unchanged, all unlocked native collections contribute simultaneously. */
public final class RuneNativeRuntimeIntegrationTest {
    @Test
    void criticalProcPetGodDelayedAndRewardsCoexistAcrossUnlockedCollections() {
        UUID uuid = UUID.randomUUID();
        @SuppressWarnings("unchecked")
        final java.util.Set<RuneCollectionId>[] unlocked = new java.util.Set[]{
                EnumSet.allOf(RuneCollectionId.class)};
        PlayerRepository players = (PlayerRepository) Proxy.newProxyInstance(
                PlayerRepository.class.getClassLoader(),
                new Class<?>[]{PlayerRepository.class, RuneCollectionStateRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getUnlockedCollections": return unlocked[0];
                        case "getRunesInCollection":
                            switch ((int) args[1]) {
                                case 1: return Arrays.asList(record(10), record(13), record(22), record(23));
                                case 2: return Collections.singletonList(record(24));
                                case 3: return Collections.singletonList(record(16));
                                case 4: return Collections.singletonList(record(2));
                                case 5: return Collections.singletonList(record(18));
                                case 6: return Arrays.asList(record(0), record(10));
                                default: return Collections.emptyList();
                            }
                        default: return defaultValue(method.getReturnType());
                    }
                });
        RuneEnhancementRepository enhancements = (RuneEnhancementRepository) Proxy.newProxyInstance(
                RuneEnhancementRepository.class.getClassLoader(),
                new Class<?>[]{RuneEnhancementRepository.class},
                (proxy, method, args) -> method.getName().equals("getLevels")
                        ? new int[26] : defaultValue(method.getReturnType()));
        RuneEffectBalanceService balance = new RuneEffectBalanceService(BalanceBootstrap.activateBundledDefaults());
        assertTrue(balance.nativeDiagnostics().isEmpty(), balance.nativeDiagnostics().toString());
        RuneCombatService combat = new RuneCombatService(players, enhancements, new RuneCombatState(), balance);
        RuneCombatMath.Snapshot click = combat.resolveStable(uuid);
        assertEquals(0.5D, click.critChancePercent, 0.000001D);
        assertEquals(1.01D, click.critDamageMultiplier, 0.000001D);
        assertEquals(0.5D, click.procChancePercent, 0.000001D);
        assertEquals(1.01D, click.procDamageMultiplier, 0.000001D);
        double baseClick = RuneCombatMath.clickDamage(100.0D, click, false, false);
        assertEquals(baseClick * click.procDamageMultiplier * click.critDamageMultiplier,
                RuneCombatMath.clickDamage(100.0D, click, true, true), 0.000001D);

        RuneNativeModifierService nativeModifiers = new RuneNativeModifierService(players, enhancements, balance);
        assertEquals(0, new BigDecimal("1.03").compareTo(nativeModifiers.petXpMultiplier(uuid)));
        assertEquals(0, new BigDecimal("1.02").compareTo(nativeModifiers.godBuffDurationMultiplier(uuid)));
        EffectResolver common = new EffectResolver();
        common.register(nativeModifiers);
        assertEquals(0, new BigDecimal("1.03").compareTo(
                common.multiplier(uuid, EffectResolver.Stat.PET_XP_MULTIPLIER)));

        RuneTransientEffectRuntime delayed = new RuneTransientEffectRuntime(
                players, enhancements, balance, combat);
        List<RuneTransientEffectRuntime.DelayedEffectDescriptor> scheduled = delayed.resolveDelayedEffects(uuid);
        assertEquals(1, scheduled.size());
        assertEquals(RuneDamageChannel.DECAY, scheduled.get(0).channel);
        assertEquals(40L, scheduled.get(0).delayTicks);
        assertEquals("HIT_MOB", scheduled.get(0).trigger);
        assertEquals("TARGET_ALIVE", scheduled.get(0).condition);

        RuneRewardBonusService rewards = new RuneRewardBonusService(players, enhancements, balance);
        assertTrue(rewards.percentFor(uuid, "rune_dust") > 0);
        assertEquals(0.0D, rewards.percentFor(uuid, "crystals"), 0.0D);
        assertEquals(0.0D, rewards.percentFor(uuid, "aura_key"), 0.0D);

        unlocked[0] = EnumSet.of(RuneCollectionId.COLLECTION_01);
        assertEquals(0.0D, combat.resolveStable(uuid).critChancePercent, 0.0D);
        assertEquals(0.0D, combat.resolveStable(uuid).procChancePercent, 0.0D);
        assertEquals(BigDecimal.ONE, nativeModifiers.petXpMultiplier(uuid));
        assertEquals(BigDecimal.ONE, nativeModifiers.godBuffDurationMultiplier(uuid));
        assertTrue(delayed.resolveDelayedEffects(uuid).isEmpty());
    }

    @Test
    void durationMathSaturatesWithoutChangingPermanentBonusSemantics() {
        assertEquals(1_020L, com.example.revolution.god.GodWorshipRules.scaledBuffMillis(
                1_000L, new BigDecimal("1.02")));
        assertEquals(Long.MAX_VALUE, com.example.revolution.god.GodWorshipRules.scaledBuffMillis(
                Long.MAX_VALUE, new BigDecimal("1.2")));
    }

    private static RuneRecord record(int slot) {
        return new RuneRecord(slot, slot, 1, 1);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0.0F;
        if (type == double.class) return 0.0D;
        if (type == char.class) return '\0';
        return null;
    }
}
