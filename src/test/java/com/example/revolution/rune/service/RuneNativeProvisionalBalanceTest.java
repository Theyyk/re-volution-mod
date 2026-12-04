package com.example.revolution.rune.service;

import com.example.revolution.balance.config.BalanceConfigCodec;
import com.example.revolution.balance.definition.BalanceConfig;
import com.example.revolution.balance.service.BalanceBootstrap;
import com.example.revolution.balance.service.BalanceService;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneEffectContractCatalog;
import com.example.revolution.rune.definition.RuneEffectDefinition;
import com.example.revolution.rune.definition.RuneSlotId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class RuneNativeProvisionalBalanceTest {
    @Test
    void all289NativeBindingsAreTypedAndCoverAllFourRanks() {
        RuneEffectBalanceService resolver = new RuneEffectBalanceService(BalanceBootstrap.activateBundledDefaults());
        assertTrue(resolver.nativeDiagnostics().isEmpty(), resolver.nativeDiagnostics().toString());
        int count = 0, executed = 0, pending = 0;
        for (RuneCollectionId id : RuneCollectionId.values()) {
            if (id == RuneCollectionId.COLLECTION_01) continue;
            for (int slot = 0; slot < 26; slot++) {
                List<RuneEffectDefinition> structure =
                        RuneEffectContractCatalog.effects(id, RuneSlotId.fromLegacyIndex(slot));
                List<RuneEffectBalanceService.ResolvedEffect> runtime =
                        resolver.runtimeEffects(id, slot, 1, 0);
                count += structure.size();
                executed += runtime.size();
                pending += structure.size() - runtime.size();
                for (RuneEffectBalanceService.ResolvedEffect effect : runtime) {
                    assertEquals("native,PROVISIONAL", effect.tags);
                    assertEquals(RuneEffectBalanceService.EffectType.STAT, effect.type);
                }
            }
        }
        assertEquals(289, count);
        assertEquals(255, executed);
        assertEquals(34, pending);
    }

    @Test
    void balanceCoreChangeControlsRuntimeWithoutJavaEdits() {
        BalanceService balance = BalanceBootstrap.activateBundledDefaults();
        RuneEffectBalanceService resolver = new RuneEffectBalanceService(balance);
        double initial = resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 0).get(0).primaryValue;
        assertEquals(0.2D, initial, 0.000001D);

        String valueKey = "runes.native.provisional.damage_flat.rank.1.primary";
        Map<String, String> changed = new HashMap<>(balance.getActiveSnapshot().getConfig().getValues());
        changed.put(valueKey, "0.7");
        activateValues(balance, changed);
        assertEquals(0.7D,
                resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 0).get(0).primaryValue, 0.000001D);
        assertEquals(0.7D,
                resolver.runtimeEffects(RuneCollectionId.COLLECTION_03, 22, 1, 0).get(0).primaryValue, 0.000001D,
                "shared typed template updates independently selected native slot");
    }

    @Test
    void wrongChannelOrMissingBalanceValueFailsClosedWithoutLegacyFallback() {
        BalanceService balance = BalanceBootstrap.activateBundledDefaults();
        RuneEffectBalanceService resolver = new RuneEffectBalanceService(balance);
        Map<String, String> changed = new HashMap<>(balance.getActiveSnapshot().getConfig().getValues());
        String key = "runes.collection_02.native.slot.0.effect.1.channel";
        changed.put(key, "POISON");
        activateValues(balance, changed);
        assertTrue(resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 0).isEmpty());
        assertFalse(resolver.nativeDiagnostics().isEmpty());
        // Historic values still exist for reference, but cannot be used by runtime.
        assertFalse(resolver.effects(RuneCollectionId.COLLECTION_02, 0, 1, 0).isEmpty());

        changed.put(key, "DECAY");
        changed.remove("runes.native.provisional.damage_multiplier.rank.1.primary");
        activateValues(balance, changed);
        assertTrue(resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 0).isEmpty());
    }

    @Test
    void enhancementScalingAndCapBelongToBalanceCore() {
        BalanceService balance = BalanceBootstrap.activateBundledDefaults();
        RuneEffectBalanceService resolver = new RuneEffectBalanceService(balance);
        double before = resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 10).get(0).primaryValue;
        assertEquals(0.22D, before, 0.000001D);
        Map<String, String> changed = new HashMap<>(balance.getActiveSnapshot().getConfig().getValues());
        changed.put("runes.native.provisional.damage_flat.enhancement_step", "0.10");
        changed.put("runes.native.provisional.damage_flat.cap", "0.3");
        activateValues(balance, changed);
        assertEquals(0.3D,
                resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 10).get(0).primaryValue, 0.000001D);
    }

    @Test
    void incompatibleStackingPolicyFailsClosedRatherThanRewritingBalanceRules() {
        BalanceService balance = BalanceBootstrap.activateBundledDefaults();
        RuneEffectBalanceService resolver = new RuneEffectBalanceService(balance);
        Map<String, String> changed = new HashMap<>(balance.getActiveSnapshot().getConfig().getValues());
        changed.put("runes.native.provisional.damage_multiplier.stacking", "MAX");
        activateValues(balance, changed);
        assertTrue(resolver.runtimeEffects(RuneCollectionId.COLLECTION_02, 0, 1, 0).isEmpty(),
                "existing PRODUCT consumer must not silently implement MAX");
        assertFalse(resolver.nativeDiagnostics().isEmpty());
    }

    @Test
    void originalC01EffectsStayUnchangedWithNativeOverlay() {
        RuneEffectBalanceService resolver = new RuneEffectBalanceService(BalanceBootstrap.activateBundledDefaults());
        assertEquals(8.0D, resolver.runtimeEffects(RuneCollectionId.COLLECTION_01, 0, 1, 0)
                .get(0).primaryValue, 0.000001D);
        assertEquals(15.0D, resolver.runtimeEffects(RuneCollectionId.COLLECTION_01, 25, 1, 0)
                .get(0).primaryValue, 0.000001D);
    }

    private static void activateValues(BalanceService service, Map<String, String> values) {
        BalanceConfig old = service.getActiveSnapshot().getConfig();
        BalanceConfig next = new BalanceConfig(old.getBalanceSchemaVersion(), values, old.getCurves());
        service.activate(new BalanceConfigCodec().canonicalJson(next));
    }
}
