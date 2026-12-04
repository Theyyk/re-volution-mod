package com.example.revolution.rune.service;

import com.example.revolution.player.repository.PlayerRepository;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneDamageChannel;
import com.example.revolution.rune.repository.RuneCollectionStateRepository;
import com.example.revolution.rune.repository.RuneEnhancementRepository;
import com.example.revolution.rune.repository.RuneRecord;
import com.example.revolution.rune.rules.RuneDamageMath;
import com.example.revolution.rune.state.RuneCombatState;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public final class RuneGenericCombatChannelsTest {
    @Test
    void unlockedPendingC06DoesNotExecuteHistoricGenericModifiers() {
        UUID player = UUID.randomUUID();
        PlayerRepository players = (PlayerRepository) Proxy.newProxyInstance(
                PlayerRepository.class.getClassLoader(),
                new Class<?>[]{PlayerRepository.class, RuneCollectionStateRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getUnlockedCollections":
                            return EnumSet.of(RuneCollectionId.COLLECTION_01, RuneCollectionId.COLLECTION_06);
                        case "getRunesInCollection":
                            int collection = (int) args[1];
                            if (collection == RuneCollectionId.COLLECTION_06.legacyIndex()) {
                                return Arrays.asList(
                                        new RuneRecord(0, 0, 1, 1),
                                        new RuneRecord(18, 18, 3, 1),
                                        new RuneRecord(20, 20, 1, 1),
                                        new RuneRecord(22, 22, 1, 1),
                                        new RuneRecord(23, 23, 1, 1));
                            }
                            return Collections.emptyList();
                        default:
                            return defaultValue(method.getReturnType());
                    }
                });
        RuneEnhancementRepository enhancements = (RuneEnhancementRepository) Proxy.newProxyInstance(
                RuneEnhancementRepository.class.getClassLoader(),
                new Class<?>[]{RuneEnhancementRepository.class},
                (proxy, method, args) -> {
                    if (!method.getName().equals("getLevels")) return defaultValue(method.getReturnType());
                    int[] levels = new int[26];
                    if ((int) args[1] == RuneCollectionId.COLLECTION_06.legacyIndex()) levels[0] = 2;
                    return levels;
                });

        RuneCombatService combat = new RuneCombatService(players, enhancements, new RuneCombatState());
        RuneDamageMath.Snapshot snapshot = combat.resolveDamageStable(player);

        assertNull(snapshot.existing(RuneDamageChannel.BURNING));
        assertNull(snapshot.existing(RuneDamageChannel.CLICK));
        assertNull(snapshot.existing(RuneDamageChannel.DECAY));
        assertEquals(0, snapshot.channels().size(),
                "pending C06 must not create active generic runtime stats");
        assertEquals(0.0D, RuneDamageMath.statusDamage(RuneDamageChannel.BURNING, snapshot), 0.000001D);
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
