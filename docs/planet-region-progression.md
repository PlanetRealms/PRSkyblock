# Planet region progression

A region unlock is now a **planet-wide, spendable point**, not a requirement check
on the locked target.

1. The starting region is already owned. Every owned region has its own
   permanent requirements and optional daily/weekly challenges.
2. Completing **all** objectives for an owned region awards **one** region
   unlock point, exactly once for that region.
3. Planet members can interact with an adjacent locked border or use
   `/planet regions` to spend one point on that region.
4. The newly owned region starts contributing its own progression.
   A disconnected region cannot be purchased even with available points.

Point balance, rewarded region IDs, calendar challenge completions and period
baselines are saved on `PlanetData` and synchronized through
`RemotePlanetData`. The owning planet server validates and spends points to
prevent two simultaneous unlocks using the same balance.

## Configuration

Region files inside `planet/worlds/<template>/regions/` support the existing
`requirements` list and two additional, optional lists:

```json
{
  "requirements": [
    {
      "requirement": {
        "type": "PLANET_BANK_BALANCE",
        "amount": 10000,
        "metDescription": "<green>Fund the planet bank",
        "notMetDescription": "<red>Reach 10,000 in the planet bank",
        "notMetActions": []
      },
      "thresholdMessage": ""
    }
  ],
  "dailyChallenges": [
    {
      "requirement": {
        "type": "PLANET_SKILL_POINTS",
        "source": "BLOCKS_BROKEN",
        "dataType": "COUNT",
        "amount": 100,
        "metDescription": "<green>Break 100 blocks today",
        "notMetDescription": "<red>Break 100 blocks today",
        "notMetActions": []
      }
    }
  ],
  "weeklyChallenges": [
    {
      "requirement": {
        "type": "PLANET_SKILL_POINTS",
        "source": "ENTITY_KILLS",
        "dataType": "COUNT",
        "amount": 200,
        "metDescription": "<green>Defeat 200 mobs this week",
        "notMetDescription": "<red>Defeat 200 mobs this week",
        "notMetActions": []
      }
    }
  ]
}
```

These are **example targets only**, not applied to the default region templates;
configure actual amounts for the desired progression balance. Existing
`requirements` continue to use their ordinary cumulative meaning.

Daily challenges run from 00:00 to 00:00 UTC; weekly challenges run from
Monday 00:00 UTC. Challenges already met remain checked until the current
window ends. Point-based requirements (`PLANET_POINTS`,
`PLANET_SKILL_POINTS`, `PLANET_SKILL_SUBTYPE_POINTS`) track **new
progress during that window** using a persisted baseline. Other existing
requirements, such as a bank balance, check their current value and retain
completion within that calendar window. Incomplete calendar challenges reset
with their window; already rewarded regions never issue a second point.

Both calendar groups contribute to the **same one-time region completion**.
They are not an additional recurring point source. If a region has no
objectives, it immediately awards its point on the next progress refresh
(including planet load), matching the existing empty-requirements templates.

## Notes for administrators

`/adminplanet region unlock <region> true` bypasses the point requirement
and does not consume points. The `false` argument requires and spends a point.
Admin locking does not refund historical spending or allow a previously
rewarded region to issue another point.

The region map and detail GUI display current points; the detail GUI lists
permanent, daily and weekly objectives **only for owned regions**. Locked
borders display the available points and allow a purchase when adjacent.
