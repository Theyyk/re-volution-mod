package com.example.revolution.rune.rules;

/** Generic interpreter of canonical Balance Core stacking policies (no per-effect numerical rules). */
public final class RuneEffectStacking {
    private RuneEffectStacking() {}

    public static double apply(String policy, double aggregate, double value) {
        if (policy == null || !Double.isFinite(aggregate) || !Double.isFinite(value))
            throw new IllegalStateException("missing or invalid Balance stacking operands");
        switch (policy) {
            case "SUM": return aggregate + value;
            case "PRODUCT": return aggregate * value;
            case "MAX": return Math.max(aggregate, value);
            case "SUM_BONUS": return aggregate + (value - 1.0D);
            default: throw new IllegalStateException("unsupported Balance stacking policy " + policy);
        }
    }
}
