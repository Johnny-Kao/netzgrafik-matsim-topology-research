# Converter correctness follow-up — 2026-12-03

Research only. Base: upstream 5.0.0, `956bcecad896fcb13995115106aef712f860599a`, including the merged #242. Existing research main and staging fork are not changed.

## Regression evidence

| Candidate | RED evidence | Research fix |
| --- | --- | --- |
| Repeated GTFS export | Stale CSV rows, stale optional transfers file, invalid ZIP central directory | e6554b2 |
| Unnamed trainruns | Null/empty names fail sanitization; whitespace-only names become empty; missing JSON name also fails converter | 78d6df9, 1dc5996 |
| no_halt | JSON true decoded as false; terminal dwell 2 minutes instead of zero | 06b4239 |
| CLI service day | 04:00 default vs library 05:00 | 5de4893 |
| Planner lifecycle | Second plan returns two old allocations instead of zero | 3b85b6d |
| MATSim speed validation | Strict validation accepted impossible speed, including accumulation across passed nodes | 08ad0d7 |
| NGE time warnings | Two realistic input section warnings ignored; strict validation did not reject | 1dc5996 |

First regression commits: 58196a4, 7c7c259. Second regression commit: bbb85a2. First GREEN: 3b85b6d. Final verified code: 1dc5996.

## Design decisions

- Replace GTFS outputs instead of leaving old file tails; delete stale optional transfers file when the new export has none.
- Preserve unnamed trainruns in permissive sanitization and use converter fallback IDs. Keep the strict identifier policy.
- Map no_halt to the existing field; align CLI and library defaults.
- Drain fallback planner pending allocations and document lifecycle. Use separate planners for separate conversions; do not change JSON reader caching. The regression proves stale allocations on repeated plan calls, not a full two-converter end-to-end duplication count.
- Check actual allocated MATSim vehicle type maximum velocity, not category default. Use the actual network segment lengths accumulated across passed nodes. Deduplicate by route/type; skip non-geographic fallback infrastructure, nonpositive duration and invalid speed/distance. Preserve skip/warn/fail strategy; GTFS unaffected.
- Preserve NGE time warning title and description from all six Time fields, aggregate distinct warnings per section, and apply validation strategy without changing time calculations. Realistic fixture: section 579 (ZUE–BD), section 707 (BNWD–BN), both report target arrival cannot be reached.
- CLI regression uses a Picocli factory to instantiate the existing inner version provider without changing production code solely for testing.

## Verification

Java 25, Maven wrapper, `./mvnw --batch-mode verify`: BUILD SUCCESS, 319 tests, zero failures/errors/skips (4 test-module tests, 205 library unit tests, 80 library integration tests, 1 app unit test, 29 app integration tests).

- First RED: https://github.com/Johnny-Kao/netzgrafik-matsim-topology-research/actions/runs/47032827760
- First GREEN: https://github.com/Johnny-Kao/netzgrafik-matsim-topology-research/actions/runs/47033024934
- Second RED: https://github.com/Johnny-Kao/netzgrafik-matsim-topology-research/actions/runs/47033523699
- Final GREEN: https://github.com/Johnny-Kao/netzgrafik-matsim-topology-research/actions/runs/47033938566

Realistic fixture speed diagnostic: IC_ZUE_SH_FORWARD, ZUE–SH, 36287.3 m / 60 s, 2177.2 km/h vs FV-Dosto 200 km/h.

## Discussion only — no new production changes

- Weekday/calendar semantics.
- Inclusive/exclusive day-time interval upper bound.
- Duplicate IDs and composite keys, and consistency between validator and converter.
- Stability of generated IDs across conversions.

Compare existing research branches before further experiments, notably research/weekday-calendar, research/inclusive-daytime-interval, research/csv-segment-id-collision and research/sanitizer-id-collision. Existing GTFS and CLI research branches are also retained. These questions are not resolved by this follow-up.

No upstream issue, PR, staging push or submission is authorized by this research round.
