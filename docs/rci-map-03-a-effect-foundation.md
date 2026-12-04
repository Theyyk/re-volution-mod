# RCI-MAP-03-A — Gameplay Effect Foundation

Baseline: Gameplay develop `3b7ff41d6489e3971efd37276f7bba3b40a6cdcd`; Lore PR #2 `52beb1a639c9be874eb7904e829383aac5b3def4`.

## Identity and structural contract

- 7 logical collections `collection_01` … `collection_07`, each with 26 stable `slot_XX` identities.
- C01 remains defined by `PrimaryRuneCatalog`.
- C02–C07 use a single `RuneEffectContractCatalog`, containing 156 positions and 289 qualitative effect components based on Lore drafts.
- `RuneCollectionCatalog` consumes those identities. `RuneTechnicalCatalog` is deprecated and delegates to the canonical structural catalog, no longer generating generic slot effects.
- Missing runtime families are explicitly marked pending by `RuneEffectContractCatalog.pendingRuntime`.
- Structural values are neutral and **not** approved numerical Balance.

## Existing runtime numerical behavior

`RuneEffectBalanceService` continues resolving the already bundled numerical Balance values. Its legacy `technical_status` schema is retained temporarily and **must not be interpreted as approved RE-native effects**. The structural contract and the old numerical runtime still differ; end-to-end per-slot correspondence is a separately gated integration task. Never synthesize numeric values for a new C02–C07 effect.

## MAP-ACT-01(B)

On the fixed unlocked-collection repository contract, Rune reward bonuses now sum contributions from every unlocked collection, regardless of selected collection. Legacy non-fixed repositories keep their original fallback.

Combat already aggregates unlocked collections. Switch-only and locked-collection tests must cover both consumers.

## Pending implementation (RCI-MAP-03-B and Balance Gate)

- Rune contributions to Pet XP in the shared `EffectResolver`.
- Critical chance and critical damage consumption.
- Rune-driven god-buff duration for manual and automatic activation.
- Delayed-damage target semantics and full runtime QA.
- Precise resource reward eligibility.
- Approved numeric Balance keys, formulas and per-rank values for new composite effects.
- UI names, images, textures and Resource Pack are untouched.

## Required checks

`RuneCollectionCatalogTest`, `RuneTechnicalCatalogTest`, `RuneRewardBonusAggregationTest`, existing C01 tests and Gameplay CI.

No MongoDB writes, reset, DEV or PROD publication are part of this change.

## R1 — Pre-merge numeric runtime boundary
- Fixed defect: historical C02-C07 `technical_status` numerical effects must not execute under new slot semantics.
- The `runtimeEffects()` read path is gated to C01 until new per-slot Balance data is approved; `effects()` remains for historical Balance inspection.
- Combat, hit-triggered temporary bonuses, delayed damage and rewards use the gated path.
- C01 behavior is unchanged. Legacy collection presence, not active tab, selects eligible collections.
- All C02-C07 tooltip effects explicitly identify pending runtime execution. No new coefficients or formulas.
- MAP-ACT-01(B) remains the target when future numerical contracts are approved; this R1 prevents false bonuses during the intermediate foundation.
