package com.example.revolution.rune.service;

import com.example.revolution.player.repository.PlayerRepository;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneDamageChannel;
import com.example.revolution.rune.definition.RuneEffectContractCatalog;
import com.example.revolution.rune.repository.RuneCollectionStateRepository;
import com.example.revolution.rune.repository.RuneEnhancementRepository;
import com.example.revolution.rune.repository.RuneRecord;
import com.example.revolution.rune.state.RuneCombatState;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class RuneFoundationRuntimeBoundaryTest {
    @Test
    void fixedRepositoryC01CombatAndRewardsAreStableAcrossSelectionAndUnlockChanges() {
        UUID player = UUID.randomUUID();
        int[] active = {0};
        java.util.Set<RuneCollectionId>[] unlocked = new java.util.Set[]{
                EnumSet.of(RuneCollectionId.COLLECTION_01, RuneCollectionId.COLLECTION_02)};
        PlayerRepository players = (PlayerRepository) Proxy.newProxyInstance(
                PlayerRepository.class.getClassLoader(),
                new Class<?>[]{PlayerRepository.class, RuneCollectionStateRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getUnlockedCollections": return unlocked[0];
                        case "getActiveCollection": return active[0];
                        case "getRunesInCollection":
                            int c = (int) args[1];
                            return c == 0
                                    ? Arrays.asList(new RuneRecord(0, 0, 1, 1), new RuneRecord(25, 25, 1, 1))
                                    : c == 1
                                        ? Arrays.asList(new RuneRecord(0, 0, 3, 1), new RuneRecord(16, 16, 3, 1))
                                        : Collections.emptyList();
                        default: return defaultValue(method.getReturnType());
                    }
                });
        RuneEnhancementRepository enhancements = enhancements();
        RuneCombatService combat = new RuneCombatService(players, enhancements, new RuneCombatState());
        RuneRewardBonusService rewards = new RuneRewardBonusService(players, enhancements);
        double click = combat.resolveStable(player).clickFlat;
        double coins = rewards.percentFor(player, "coins");
        assertTrue(click > 0.0D);
        assertTrue(coins > 0.0D);
        assertNotNull(combat.resolveDamageStable(player).existing(RuneDamageChannel.DECAY));
        active[0] = 1;
        assertEquals(click, combat.resolveStable(player).clickFlat, 0.000001D);
        assertEquals(coins, rewards.percentFor(player, "coins"), 0.000001D);
        unlocked[0] = EnumSet.of(RuneCollectionId.COLLECTION_02);
        assertEquals(0.0D, combat.resolveStable(player).clickFlat, 0.000001D);
        assertEquals(0.3D, rewards.percentFor(player, "coins"), 0.000001D,
                "C02 rank-3 PROVISIONAL gold remains when C01 is locked");
    }

    @Test
    void legacyRepositoryUsesAcquiredCollectionNamesNotTheSelectedTab() {
        UUID player = UUID.randomUUID();
        int[] active = {0};
        PlayerRepository players = (PlayerRepository) Proxy.newProxyInstance(
                PlayerRepository.class.getClassLoader(), new Class<?>[]{PlayerRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getCollectionNames": return Arrays.asList("Primary", "Secondary");
                        case "getActiveCollection": return active[0];
                        case "getRunesInCollection":
                            return (int) args[1] == 0
                                    ? Arrays.asList(new RuneRecord(0, 0, 1, 1), new RuneRecord(25, 25, 1, 1))
                                    : Collections.singletonList(new RuneRecord(16, 16, 3, 1));
                        default: return defaultValue(method.getReturnType());
                    }
                });
        RuneCombatService combat = new RuneCombatService(players, enhancements(), new RuneCombatState());
        RuneRewardBonusService rewards = new RuneRewardBonusService(players, enhancements());
        double click = combat.resolveStable(player).clickFlat;
        double coins = rewards.percentFor(player, "coins");
        assertTrue(click > 0.0D);
        assertTrue(coins > 0.0D);
        active[0] = 1;
        assertEquals(click, combat.resolveStable(player).clickFlat, 0.000001D);
        assertEquals(coins, rewards.percentFor(player, "coins"), 0.000001D);
    }

    @Test
    void qualitativeContractsRemainPendingWithoutNumericalApproval() {
        assertTrue(RuneEffectContractCatalog.numericRuntimeApproved(RuneCollectionId.COLLECTION_01));
        for (RuneCollectionId id : RuneCollectionId.values()) {
            if (id != RuneCollectionId.COLLECTION_01) {
                assertFalse(RuneEffectContractCatalog.numericRuntimeApproved(id));
            }
        }
    }

    private static RuneEnhancementRepository enhancements() {
        return (RuneEnhancementRepository) Proxy.newProxyInstance(
                RuneEnhancementRepository.class.getClassLoader(),
                new Class<?>[]{RuneEnhancementRepository.class},
                (proxy, method, args) -> method.getName().equals("getLevels")
                        ? new int[26] : defaultValue(method.getReturnType()));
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
