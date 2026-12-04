# RE | RCI-BAL-02 — PROVISIONAL RE-native Numerical Balance

**Governance:** BAL-DEV-01 temporary DEVELOPMENT values only. Not Final Balance Approval.
**Authority:** Balance Core (bundled `v2.13.0-rune-native-provisional.json` overlay).
**Source:** 156 C02-C07 slots, 289 components from `RuneEffectContractCatalog`. C01 remains wholly unchanged.

## Architecture

- Java structural catalog: stable `collection_XX/slot_YY`, ordered effect type and channel. No native coefficients in Java.
- Balance Core overlay: `runes.collection_XX.native.slot.<0..25>.effect.<1..n>.{type,channel,template}` explicit 289 bindings; references `runes.native.provisional.<lowercase_effect_type>.*` shared typed templates.
- Every numerical template has `status=PROVISIONAL`, rank 1..4 primary values, units, enhancement mode/step, cap, stacking policy, max_stacks, trigger, condition, delay/duration. Changing Balance Core values changes runtime, without Java changes.
- New native resolver compares each binding against immutable RE-native type/channel before evaluating; **never** calls `technical_status` for C02-C07. C01 preserves existing `runes.poison` namespace and old resolver.
- Runtime returns an **empty effect list for the entire native slot** if any binding is missing, mistyped, invalid or outside bounds; one diagnostic per slot is printed; `nativeDiagnostics()` performs complete four-rank coverage checks.
- Shared typed numbers are deliberately not individual tuning. Large aggregate effects require later Balance/QA acceptance.

## Temporary type templates (Rank 1 / 2 / 3 / 4)

| Type | Rank values | Cap per effect | Runtime |
|---|---|---|---|
| DAMAGE_FLAT | 0.2 / 0.4 / 0.8 / 1.2 | 3 flat damage | ACTIVE |
| DAMAGE_MULTIPLIER | 1.001 / 1.002 / 1.003 / 1.004 | x1.02 | ACTIVE |
| VULNERABILITY | 0.05 / 0.10 / 0.15 / 0.20 | 1 percent | ACTIVE |
| MONSTER_GOLD_MULTIPLIER | 0.1 / 0.2 / 0.3 / 0.4 | 2 percent | ACTIVE |
| MONSTER_RESOURCE_MULTIPLIER | 0.1 / 0.2 / 0.3 / 0.4 | 2 percent | ACTIVE |
| CLICK_CRIT_CHANCE / PROC_CHANCE | 0.5 / 1 / 1.5 / 2 | 10 percent | PENDING |
| CLICK_CRIT_DAMAGE_MULTIPLIER / PROC_DAMAGE_MULTIPLIER | 1.01 / 1.02 / 1.04 / 1.06 | x1.20 | PENDING |
| PET_XP_MULTIPLIER / GOD_BUFF_DURATION_MULTIPLIER | 1.01 / 1.02 / 1.03 / 1.04 | x1.20 | PENDING |
| DELAYED_DAMAGE_BONUS | 1.01 / 1.02 / 1.03 / 1.04 | x1.20 | PENDING |
| ENHANCEMENT_EFFECTIVENESS | 1.01 / 1.02 / 1.03 / 1.04 | x1.20 | PENDING |

**Count:** 289/289 typed bindings: 255 ACTIVE components served by existing STAT/Rewards consumers; 34 PENDING for separately gated runtime mechanisms. All are PROVISIONAL.

## Scaling and technical bounds

`enhancement_step=0.01` per slot level in Balance Core. For additive effects: `value = min(cap, baseRank * (1 + enhancementLevel * step))`. For multipliers: `value = min(cap, 1 + (baseRank - 1) * (1 + enhancementLevel * step))`. These are temporary formula forms configured with `enhancement_mode`; no individual tuning. All supported numeric values must be finite, nonnegative and within configured caps. An active type/stacking policy unsupported by its existing Gameplay consumer causes an explicit fail-closed result; Balance Core policy is never silently overridden by Java. Chance/duration multipliers are **PENDING**, not active. Existing mechanics continue to determine aggregate damage stacking: flats SUM, same-channel multipliers PRODUCT, vulnerability SUM, reward percentages SUM; per-component caps apply before aggregation.

**Known limitation:** global cross-collection caps and final stacking equations need a separate Owner Balance Decision and RCI-MAP-03-B; this PR deliberately does not change C01 arithmetic. No Final Balance or TTK claim. No DEV/PROD.

## Validation and regression

`RuneNativeProvisionalBalanceTest` verifies all 289 components, all four ranks, C01 unchanged, mutation of a Balance Core value affecting native runtime without Java changes, enhancement-step/cap changes, wrong-channel failure, missing-key failure and preservation of the historical template solely as reference. Earlier foundation tests are updated to verify correct RE-native channels, active-selection independence and pending family isolation.

## Deferred (RCI-MAP-03-B)

34 PENDING components include crit/proc, Pet XP, god-buff duration, delayed damage and enhancement effectiveness; their numeric templates are present but **do not execute**. Dedicated consumers, stacking/caps tests and separate Owner authorization are required before enabling them. Historical `technical_status` templates remain inaccessible from C02-C07 runtime, irrespective of provisional overlay state.
