package com.example.revolution.rune.service;

import com.example.revolution.balance.service.BalanceService;
import com.example.revolution.rune.config.RuneStatusConfig;
import com.example.revolution.rune.definition.RuneCollectionId;
import com.example.revolution.rune.definition.RuneEffectContractCatalog;
import com.example.revolution.rune.definition.RuneEffectDefinition;
import com.example.revolution.rune.definition.RuneEffectType;
import com.example.revolution.rune.definition.RuneSlotId;
import com.example.revolution.rune.definition.RuneStatType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Resolves canonical rune-effect definitions from the active Balance Core snapshot. */
public final class RuneEffectBalanceService {
    public enum EffectType {
        STAT,
        TARGETED_POWER,
        CLICK_DAMAGE_PROC,
        TEMPORARY_ALL_DAMAGE_MULTIPLIER,
        EFFECTIVENESS,
        DELAYED_DAMAGE_BONUS,
        TEMPORARY_DAMAGE_MULTIPLIER,
        TEMPORARY_EFFECT_DURATION,
        ENHANCEMENT_EFFECTIVENESS,
        PROC_CHANCE,
        PROC_DAMAGE_MULTIPLIER,
        GOD_BUFF_DURATION_MULTIPLIER
    }

    public static final class ResolvedEffect {
        public final String group;
        public final int index;
        public final EffectType type;
        public final String tags;
        public final String stacking;
        public final String targetSelector;
        public final String trigger;
        public final String condition;
        public final RuneStatType statType;
        public final boolean acceptsTargetedPower;
        public final double targetedPowerScale;
        public final double primaryValue;
        public final double secondaryValue;
        public final double delaySeconds;
        public final double durationSeconds;
        public final int maxStacks;

        private ResolvedEffect(
                String group,
                int index,
                EffectType type,
                String tags,
                String stacking,
                String targetSelector,
                String trigger,
                String condition,
                RuneStatType statType,
                boolean acceptsTargetedPower,
                double targetedPowerScale,
                double primaryValue,
                double secondaryValue,
                double delaySeconds,
                double durationSeconds,
                int maxStacks) {
            this.group = group;
            this.index = index;
            this.type = type;
            this.tags = tags;
            this.stacking = stacking;
            this.targetSelector = targetSelector;
            this.trigger = trigger;
            this.condition = condition;
            this.statType = statType;
            this.acceptsTargetedPower = acceptsTargetedPower;
            this.targetedPowerScale = targetedPowerScale;
            this.primaryValue = primaryValue;
            this.secondaryValue = secondaryValue;
            this.delaySeconds = delaySeconds;
            this.durationSeconds = durationSeconds;
            this.maxStacks = maxStacks;
        }
    }

    private final BalanceService balance;

    public RuneEffectBalanceService(BalanceService balance) {
        if (balance == null) throw new IllegalArgumentException("balance service is required");
        this.balance = balance;
    }

    /** Legacy C1/status facade retained at the caller boundary. */
    public String group(int statusId, int slot) {
        return group(legacyNamespace(statusId), slot);
    }

    /** Stable v2.3.0 collection identity, independent from GUI position and legacy status ids. */
    public String group(RuneCollectionId collectionId, int slot) {
        return group(collectionNamespace(collectionId), slot);
    }

    private String group(String namespace, int slot) {
        if (slot < 0) throw new IllegalArgumentException("slot must be >= 0");
        return required(namespace, "slot." + slot + ".group");
    }

    public List<ResolvedEffect> effects(int statusId, int slot, int rank, int enhancementLevel) {
        return effects(legacyNamespace(statusId), slot, rank, enhancementLevel);
    }

    /**
     * Runtime execution gate: C02-C07 have approved structural identity but no
     * approved per-slot numeric mapping. Their old technical_status Balance groups
     * are retained for reference only; never execute them as new Lore-native effects.
     */
    public List<ResolvedEffect> runtimeEffects(
            RuneCollectionId collectionId, int slot, int rank, int enhancementLevel) {
        if (collectionId == RuneCollectionId.COLLECTION_01) {
            return effects(collectionId, slot, rank, enhancementLevel);
        }
        // Never fall back to technical_status: native components bind only to
        // explicit, stable Balance Core slot/type keys.
        try {
            return nativeEffects(collectionId, slot, rank, enhancementLevel);
        } catch (IllegalStateException invalidBalance) {
            warnNativeOnce(collectionId, slot, invalidBalance.getMessage());
            return Collections.emptyList();
        }
    }

    private static final java.util.Set<String> WARNED_NATIVE =
            java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static void warnNativeOnce(RuneCollectionId collectionId, int slot, String reason) {
        String id = collectionId.id() + "/slot_" + (slot + 1) + ": " + reason;
        if (WARNED_NATIVE.add(id)) System.err.println("[RCI-BAL-02] PROVISIONAL native effect disabled: " + id);
    }

    /** Validates the complete typed 289-component binding without executing gameplay effects. */
    public List<String> nativeDiagnostics() {
        List<String> result = new ArrayList<>();
        for (RuneCollectionId collection : RuneCollectionId.values()) {
            if (collection == RuneCollectionId.COLLECTION_01) continue;
            for (int slot = 0; slot < 26; slot++) {
                try {
                    for (int rank = 1; rank <= 4; rank++) {
                        nativeEffects(collection, slot, rank, 0);
                    }
                } catch (IllegalStateException invalid) {
                    result.add(collection.id() + "/slot_" + (slot + 1) + ": " + invalid.getMessage());
                }
            }
        }
        return Collections.unmodifiableList(result);
    }

    private List<ResolvedEffect> nativeEffects(
            RuneCollectionId collection, int slot, int rank, int enhancementLevel) {
        if (collection == null || slot < 0 || slot >= 26 || rank <= 0) return Collections.emptyList();
        if (rank > 4) throw new IllegalStateException("unsupported native rank " + rank);
        List<RuneEffectDefinition> structure = RuneEffectContractCatalog.effects(
                collection, RuneSlotId.fromLegacyIndex(slot));
        if (structure.isEmpty()) throw new IllegalStateException("missing native structural slot");
        List<ResolvedEffect> applied = new ArrayList<>();
        for (int i = 0; i < structure.size(); i++) {
            RuneEffectDefinition effect = structure.get(i);
            String binding = "runes." + collection.id() + ".native.slot." + slot + ".effect." + (i + 1) + ".";
            String type = nativeRequired(binding + "type");
            String channel = nativeRequired(binding + "channel");
            String template = nativeRequired(binding + "template");
            String expectedChannel = effect.damageChannel == null ? "NONE" : effect.damageChannel.name();
            if (!type.equals(effect.type.name()) || !channel.equals(expectedChannel)
                    || !template.equals(effect.type.name())) {
                throw new IllegalStateException("structural binding mismatch " + binding);
            }
            String key = "runes.native.provisional." + template.toLowerCase(Locale.ROOT) + ".";
            if (!"PROVISIONAL".equals(nativeRequired(key + "status"))) {
                throw new IllegalStateException("missing PROVISIONAL marker " + key);
            }
            String runtime = nativeRequired(key + "runtime");
            if (!"ACTIVE".equals(runtime) && !"PENDING".equals(runtime)) {
                throw new IllegalStateException("invalid runtime state " + key + runtime);
            }
            String stacking = nativeRequired(key + "stacking");
            nativeRequired(key + "units");
            nativeRequired(key + "trigger");
            nativeRequired(key + "condition");
            String mode = nativeRequired(key + "enhancement_mode");
            if (!"SCALE".equals(mode) && !"DELTA_FROM_ONE".equals(mode)) {
                throw new IllegalStateException("invalid enhancement mode " + key);
            }
            if (!"SUM".equals(stacking) && !"PRODUCT".equals(stacking)
                    && !"MAX".equals(stacking) && !"SUM_BONUS".equals(stacking)) {
                throw new IllegalStateException("unsupported stacking " + key);
            }
            double step = nativeNumber(key + "enhancement_step");
            double cap = nativeNumber(key + "cap");
            double raw = nativeNumber(key + "rank." + rank + ".primary");
            double delay = nativeNumber(key + "delay_seconds");
            double duration = nativeNumber(key + "duration_seconds");
            int maxStacks = nativeInteger(key + "max_stacks");
            if (step < 0 || cap <= 0 || raw < 0 || raw > cap || delay < 0 || duration < 0 || maxStacks < 1) {
                throw new IllegalStateException("invalid numeric bounds " + key);
            }
            // RCI-MAP-03-B: every native type has a concrete server-side consumer.
            // Reject unrecognised policies rather than inventing stacking behaviour.
            if (!"ACTIVE".equals(runtime)) {
                throw new IllegalStateException("native component is not runtime-ready " + key);
            }
            String supportedStacking;
            switch (effect.type) {
                case DAMAGE_MULTIPLIER: supportedStacking = "PRODUCT"; break;
                case PET_XP_MULTIPLIER:
                case GOD_BUFF_DURATION_MULTIPLIER: supportedStacking = "SUM_BONUS"; break;
                case CLICK_CRIT_CHANCE:
                case CLICK_CRIT_DAMAGE_MULTIPLIER:
                case PROC_CHANCE:
                case PROC_DAMAGE_MULTIPLIER:
                case DELAYED_DAMAGE_BONUS:
                case ENHANCEMENT_EFFECTIVENESS: supportedStacking = "MAX"; break;
                default: supportedStacking = "SUM"; break;
            }
            if (!supportedStacking.equals(stacking)) {
                throw new IllegalStateException("unsupported active stacking policy " + key + stacking);
            }
            double factor = 1.0D + Math.max(0, enhancementLevel) * step;
            double scaled = "DELTA_FROM_ONE".equals(mode)
                    ? 1.0D + (raw - 1.0D) * factor : raw * factor;
            double primary = Math.min(cap, scaled);
            if (!Double.isFinite(primary)) primary = cap;
            RuneStatType stat = null;
            EffectType runtimeType = EffectType.STAT;
            switch (effect.type) {
                case DAMAGE_FLAT:
                    stat = nativeChannelStat(effect, "_DAMAGE_FLAT");
                    break;
                case DAMAGE_MULTIPLIER:
                    stat = nativeChannelStat(effect, "_DAMAGE_MULTIPLIER");
                    break;
                case VULNERABILITY:
                    stat = nativeChannelStat(effect, "_VULNERABILITY");
                    break;
                case MONSTER_GOLD_MULTIPLIER:
                    stat = RuneStatType.COIN_REWARD_PERCENT;
                    break;
                case MONSTER_RESOURCE_MULTIPLIER:
                    stat = RuneStatType.RESOURCE_REWARD_PERCENT;
                    break;
                case CLICK_CRIT_CHANCE: stat = RuneStatType.CLICK_CRIT_CHANCE; break;
                case CLICK_CRIT_DAMAGE_MULTIPLIER: stat = RuneStatType.CLICK_CRIT_DAMAGE_MULTIPLIER; break;
                case PET_XP_MULTIPLIER: stat = RuneStatType.PET_XP_MULTIPLIER; break;
                case PROC_CHANCE: runtimeType = EffectType.PROC_CHANCE; break;
                case PROC_DAMAGE_MULTIPLIER: runtimeType = EffectType.PROC_DAMAGE_MULTIPLIER; break;
                case GOD_BUFF_DURATION_MULTIPLIER: runtimeType = EffectType.GOD_BUFF_DURATION_MULTIPLIER; break;
                case DELAYED_DAMAGE_BONUS: runtimeType = EffectType.DELAYED_DAMAGE_BONUS; break;
                case ENHANCEMENT_EFFECTIVENESS: runtimeType = EffectType.ENHANCEMENT_EFFECTIVENESS; break;
                default:
                    throw new IllegalStateException("unhandled native effect " + effect.type);
            }
            applied.add(new ResolvedEffect(
                    "native_" + collection.id() + "_" + slot, i + 1, runtimeType,
                    "native,PROVISIONAL", stacking, effect.damageChannel == null ? "SELF" : effect.damageChannel.name(),
                    nativeRequired(key + "trigger"), nativeRequired(key + "condition"),
                    stat, false, 1.0D, primary, 0.0D, delay, duration, maxStacks));
        }
        return Collections.unmodifiableList(applied);
    }

    private RuneStatType nativeChannelStat(RuneEffectDefinition effect, String suffix) {
        if (effect.damageChannel == null) {
            throw new IllegalStateException("missing channel for " + effect.type);
        }
        try {
            return RuneStatType.valueOf(effect.damageChannel.name() + suffix);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalStateException("unmapped channel/stat type " + effect.damageChannel + suffix);
        }
    }

    private String nativeRequired(String key) {
        String raw = balance.getActiveSnapshot().getConfig().getValue(key);
        if (raw == null || raw.trim().isEmpty()) throw new IllegalStateException("missing Balance Core key " + key);
        return raw.trim();
    }

    private double nativeNumber(String key) {
        String raw = nativeRequired(key);
        try {
            double value = Double.parseDouble(raw);
            if (!Double.isFinite(value)) throw new NumberFormatException(raw);
            return value;
        } catch (NumberFormatException invalid) {
            throw new IllegalStateException("invalid Balance Core number " + key);
        }
    }

    private int nativeInteger(String key) {
        String raw = nativeRequired(key);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException invalid) {
            throw new IllegalStateException("invalid Balance Core integer " + key);
        }
    }

    public List<ResolvedEffect> effects(
            RuneCollectionId collectionId, int slot, int rank, int enhancementLevel) {
        return effects(collectionNamespace(collectionId), slot, rank, enhancementLevel);
    }

    private List<ResolvedEffect> effects(
            String namespace, int slot, int rank, int enhancementLevel) {
        if (rank <= 0) return Collections.emptyList();
        String group = group(namespace, slot);
        int count = positiveInt(required(namespace, "effect." + group + ".count"), "effect count");
        List<ResolvedEffect> result = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            String prefix = "effect." + group + "." + index + ".";
            EffectType type = enumValue(EffectType.class, required(namespace, prefix + "type"), "effect type");
            String tags = required(namespace, prefix + "tags");
            String target = required(namespace, prefix + "target_selector");
            String trigger = optional(namespace, prefix + "trigger");
            String condition = optional(namespace, prefix + "condition");
            String statTypeRaw = optional(namespace, prefix + "stat_type");
            RuneStatType statType = statTypeRaw == null ? null
                    : enumValue(RuneStatType.class, statTypeRaw, "stat type");
            boolean acceptsTargetedPower = booleanValue(optional(namespace, prefix + "accepts_targeted_power"), false);
            double enhancementStep = nonNegative(optionalDouble(namespace, prefix + "enhancement_step", 0.0D), "enhancement step");
            String enhancementField = optional(namespace, prefix + "enhancement_field");
            double enhancementMultiplier = 1.0D + Math.max(0, enhancementLevel) * enhancementStep;

            double rawPrimary = rankDouble(namespace, prefix, rank, "primary", 0.0D);
            double rawSecondary = rankDouble(namespace, prefix, rank, "secondary", 0.0D);
            double primary = rawPrimary;
            double secondary = rawSecondary;
            if ("PRIMARY".equalsIgnoreCase(enhancementField)) primary *= enhancementMultiplier;
            else if ("SECONDARY".equalsIgnoreCase(enhancementField)) secondary *= enhancementMultiplier;
            else if (enhancementField != null && !"NONE".equalsIgnoreCase(enhancementField)) {
                throw new IllegalStateException("unsupported enhancement field: " + enhancementField);
            }

            // TARGETED_POWER already carries its own rank/enhancement value. It is summed by target group
            // and added once to the target flat value before shared channel multipliers.
            double targetedPowerScale = 1.0D;

            double baseDelay = nonNegative(optionalDouble(namespace, prefix + "delay_seconds", 0.0D), "delay");
            double delay = nonNegative(
                    optionalDouble(namespace, prefix + "rank." + rank + ".delay_seconds", baseDelay),
                    "delay");
            double baseDuration = nonNegative(optionalDouble(namespace, prefix + "duration_seconds", 0.0D), "duration");
            double duration = nonNegative(
                    optionalDouble(namespace, prefix + "rank." + rank + ".duration_seconds", baseDuration),
                    "duration");
            int maxStacks = nonNegativeInt(optional(namespace, prefix + "max_stacks"), 0, "max stacks");
            result.add(new ResolvedEffect(group, index, type, tags, null, target, trigger, condition, statType,
                    acceptsTargetedPower, targetedPowerScale, primary, secondary, delay, duration, maxStacks));
        }
        return Collections.unmodifiableList(result);
    }

    private double rankDouble(String namespace, String prefix, int rank, String field, double fallback) {
        return nonNegative(optionalDouble(namespace, prefix + "rank." + rank + "." + field, fallback), field);
    }

    private String required(String namespace, String suffix) {
        String value = optional(namespace, suffix);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("missing rune effect balance value: " + key(namespace, suffix));
        }
        return value.trim();
    }

    /**
     * Direct collection values always win. Fixed v2.3 collections may opt into a shared technical
     * effect template through runes.<collection>.effect_template. This keeps draft numbers in Balance
     * Core without copying the same 26-slot skeleton six times.
     */
    private String optional(String namespace, String suffix) {
        String value = rawOptional(key(namespace, suffix));
        if (value == null) {
            String template = rawOptional(key(namespace, "effect_template"));
            if (template != null && !template.trim().isEmpty()) {
                value = rawOptional("runes.templates." + template.trim() + "." + suffix);
            }
        }
        return value == null ? null : substitute(namespace, value.trim());
    }

    private String rawOptional(String key) {
        return balance.getActiveSnapshot().getConfig().getValue(key);
    }

    private String substitute(String namespace, String value) {
        if (value == null || value.indexOf('{') < 0) return value;
        String channel = rawOptional(key(namespace, "primary_channel"));
        if (channel == null || channel.trim().isEmpty()) return value;
        String normalized = channel.trim().toUpperCase(Locale.ROOT);
        return value.replace("{CHANNEL}", normalized)
                .replace("{channel}", normalized.toLowerCase(Locale.ROOT));
    }

    private String key(String namespace, String suffix) {
        return "runes." + namespace + "." + suffix;
    }

    private String legacyNamespace(int statusId) {
        if (!RuneStatusConfig.isRuneStatus(statusId)) throw new IllegalArgumentException("status id must be positive");
        return RuneStatusConfig.statusKey(statusId);
    }

    private String collectionNamespace(RuneCollectionId collectionId) {
        if (collectionId == null) throw new IllegalArgumentException("collection id is required");
        // Collection 1 keeps the existing production Balance Core namespace for backward compatibility.
        return collectionId == RuneCollectionId.COLLECTION_01 ? "poison" : collectionId.id();
    }

    private double optionalDouble(String namespace, String suffix, double fallback) {
        String raw = optional(namespace, suffix);
        if (raw == null) return fallback;
        try {
            double value = Double.parseDouble(raw);
            if (!Double.isFinite(value)) throw new NumberFormatException("non-finite");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("invalid numeric rune effect value " + key(namespace, suffix) + "=" + raw, e);
        }
    }

    private int positiveInt(String raw, String label) {
        int value = integer(raw, label);
        if (value <= 0) throw new IllegalStateException(label + " must be > 0");
        return value;
    }

    private int nonNegativeInt(String raw, int fallback, String label) {
        if (raw == null) return fallback;
        int value = integer(raw, label);
        if (value < 0) throw new IllegalStateException(label + " must be >= 0");
        return value;
    }

    private int integer(String raw, String label) {
        try { return Integer.parseInt(raw); }
        catch (NumberFormatException e) { throw new IllegalStateException("invalid " + label + ": " + raw, e); }
    }

    private double nonNegative(double value, String label) {
        if (value < 0.0D) throw new IllegalStateException(label + " must be >= 0");
        return value;
    }

    private boolean booleanValue(String raw, boolean fallback) {
        if (raw == null) return fallback;
        if ("true".equalsIgnoreCase(raw)) return true;
        if ("false".equalsIgnoreCase(raw)) return false;
        throw new IllegalStateException("invalid boolean rune effect value: " + raw);
    }

    private <T extends Enum<T>> T enumValue(Class<T> type, String raw, String label) {
        try { return Enum.valueOf(type, raw.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new IllegalStateException("unsupported " + label + ": " + raw, e); }
    }
}
