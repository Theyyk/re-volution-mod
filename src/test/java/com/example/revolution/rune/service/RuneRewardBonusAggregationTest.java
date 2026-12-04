package com.example.revolution.rune.service;

import com.example.revolution.player.repository.PlayerRepository;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.repository.RuneCollectionStateRepository;
import com.example.revolution.rune.repository.RuneEnhancementRepository;
import com.example.revolution.rune.repository.RuneRecord;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class RuneRewardBonusAggregationTest {
    @Test
    void provisionalNativeC02RewardsStackWithoutLegacyGenericLeak() {
        UUID player = UUID.randomUUID();
        int[] active = {0};
        Set<RuneCollectionId>[] unlocked = new Set[]{EnumSet.of(
                RuneCollectionId.COLLECTION_01, RuneCollectionId.COLLECTION_02)};
        PlayerRepository players = (PlayerRepository) Proxy.newProxyInstance(
                PlayerRepository.class.getClassLoader(),
                new Class<?>[]{PlayerRepository.class, RuneCollectionStateRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getUnlockedCollections": return unlocked[0];
                        case "getActiveCollection": return active[0];
                        case "getRunesInCollection":
                            return (int) args[1] == 0
                                    ? Collections.singletonList(new RuneRecord(25, 25, 1, 1))
                                    : (int) args[1] == 1
                                        ? Collections.singletonList(new RuneRecord(16, 16, 1, 1))
                                        : Collections.emptyList();
                        default: return defaultValue(method.getReturnType());
                    }
                });
        RuneEnhancementRepository enhancements = (RuneEnhancementRepository) Proxy.newProxyInstance(
                RuneEnhancementRepository.class.getClassLoader(),
                new Class<?>[]{RuneEnhancementRepository.class},
                (proxy, method, args) -> method.getName().equals("getLevels")
                        ? new int[26] : defaultValue(method.getReturnType()));
        RuneRewardBonusService rewards = new RuneRewardBonusService(players, enhancements);
        RuneEffectBalanceService balance = new RuneEffectBalanceService(
                com.example.revolution.balance.service.BalanceBootstrap.activateBundledDefaults());
        double c01 = balance.effects(RuneCollectionId.COLLECTION_01, 25, 1, 0).get(0).primaryValue;
        org.junit.jupiter.api.Assertions.assertFalse(balance.effects(RuneCollectionId.COLLECTION_02, 16, 1, 0).isEmpty());
        assertEquals(1, balance.runtimeEffects(RuneCollectionId.COLLECTION_02, 16, 1, 0).size());
        double c02 = balance.runtimeEffects(RuneCollectionId.COLLECTION_02, 16, 1, 0).get(0).primaryValue;

        assertEquals(c01 + c02, rewards.percentFor(player, "coins"), 0.000001D);
        active[0] = 1;
        assertEquals(c01 + c02, rewards.percentFor(player, "coins"), 0.000001D);
        unlocked[0] = EnumSet.of(RuneCollectionId.COLLECTION_01);
        assertEquals(c01, rewards.percentFor(player, "coins"), 0.000001D);
        unlocked[0] = EnumSet.of(RuneCollectionId.COLLECTION_02);
        assertEquals(c02, rewards.percentFor(player, "coins"), 0.000001D);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0.0D;
        if (type == float.class) return 0.0F;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == char.class) return '\0';
        return null;
    }
}
