package com.example.revolution.balance.service;

import com.example.revolution.balance.config.BalanceConfigCodec;
import com.example.revolution.balance.config.BalanceConfigParser;
import com.example.revolution.balance.curve.BalanceCurveEngine;
import com.example.revolution.balance.definition.BalanceConfig;
import com.example.revolution.balance.definition.BalanceCurveDefinition;
import com.example.revolution.balance.validation.BalanceConfigValidator;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Creates the runtime BalanceService from the bundled canonical baseline plus version overlays. */
public final class BalanceBootstrap {
    private static final String DEFAULT_RESOURCE = "/balance/default-balance.json";
    private static final String[] VERSION_OVERLAYS = {
            "/balance/v2.3.0-rune-collections.json",
            "/balance/v2.3.0-rune-status-template.json",
            "/balance/v2.3.0-rune-generic-effects.json",
            "/balance/v2.4.0-pets.json",
            "/balance/v2.5.0-mastery-reset.json",
            "/balance/v2.6.0-run-exchange.json",
            "/balance/v2.7.0-quests.json",
            "/balance/v2.8.0-god-worship.json",
            "/balance/v2.9.0-auras.json",
            "/balance/v2.10.0-achievements.json",
            "/balance/v2.11.0-unique-runes.json",
            "/balance/v2.12.0-mechanic-unlocks.json",
            "/balance/v2.13.0-rune-native-provisional.json"
    };

    private BalanceBootstrap() {}

    public static BalanceService activateBundledDefaults() {
        BalanceConfigParser parser = new BalanceConfigParser();
        BalanceConfigValidator validator = new BalanceConfigValidator();
        BalanceConfigCodec codec = new BalanceConfigCodec();
        BalanceService service = new BalanceService(parser, validator, codec, new BalanceCurveEngine());
        BalanceConfig merged = parser.parse(readResource(DEFAULT_RESOURCE));
        for (String overlayPath : VERSION_OVERLAYS) merged = merge(merged, parser.parse(readResource(overlayPath)));
        service.activate(codec.canonicalJson(merged));
        return service;
    }

    static BalanceConfig merge(BalanceConfig baseline, BalanceConfig overlay) {
        if (baseline == null || overlay == null) throw new IllegalArgumentException("balance configs are required");
        if (baseline.getBalanceSchemaVersion() != overlay.getBalanceSchemaVersion()) throw new IllegalStateException("balance overlay schema version mismatch");
        Map<String, String> values = new LinkedHashMap<>(baseline.getValues()); values.putAll(overlay.getValues());
        Map<String, BalanceCurveDefinition> curves = new LinkedHashMap<>(baseline.getCurves()); curves.putAll(overlay.getCurves());
        return new BalanceConfig(baseline.getBalanceSchemaVersion(), values, curves);
    }

    static String readResource(String path) {
        try (InputStream input = BalanceBootstrap.class.getResourceAsStream(path)) {
            if (input == null) throw new IllegalStateException("balance resource is missing: " + path);
            ByteArrayOutputStream output = new ByteArrayOutputStream(); byte[] buffer = new byte[4096]; int read;
            while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) { throw new IllegalStateException("failed to read balance resource: " + path, e); }
    }
}
