# Tierborne development roadmap

## Development priorities

The shipped kingdom loop ends at a first border extension. The next changes should make one capital enjoyable to operate for a longer playthrough. Larger political systems depend on durable resources, distinct settlements, and clear authority.

| Order | Deliverable | Acceptance criteria |
| --- | --- | --- |
| 1 | Complete the existing playtest loop. Align tool validation and use the captured local release baseline. | A fresh character earns Ruler from a genuine Orc Lush boss clear. The kingdom can commission a second run, receive one reward, finish a Storage House, and expand. Old saves load, denied actions explain why, and restarts preserve state. |
| 2 | Add a practical citizen and resource workflow. Land task inspection and a bounded stockpile with manual deposits. Add the first NPC production task before automated trade. | Citizens see their profession and assignment. Each villager has at most one task. Money, spendable items, and project materials have explicit ownership. Deposits and task output retain item identity and survive a restart. |
| 3 | Expand blueprints and expeditions. Add visual previews, material variants, and one useful new civic building with a repeatable or milestone expedition. | Preview agrees with the rotated footprint. The fund records actual material variants and refunds correctly. Expedition retries and payouts are durable. Newly unlocked abilities or buildings make the next town milestone legible. |
| 4 | Add player-to-player kingdom logistics. Implement the Trading Desk, route validation, transit, and status notifications. | Both endpoints sit within the respective settlements. Both sides reserve resources once. A broken road or rail pauses the shipment. Repair resumes the same remaining timer, including after a restart. |
| 5 | Grow into multiple settlements, diplomacy, and conflict. | Population and projects count against the right settlement. Capital and ruler changes retain kingdom identity. Conflict has objectives, recovery, offline rules, and readable authorization. |

These priorities are a proposed sequence for future development. Independent, low-risk work can include the `/tierborne` command migration, preview images, and cosmetic citizen outfits. Keep the present playtest viable while prototyping scarce villages or a stronger population gate.

> Authority for proposed features: the original `Context/kingdom-design.md` appears in the appendix. Technical audit findings explain dependencies and verification work.

## Settlements, buildings, and people

### Founding and ownership

- Consider configurable, substantially rarer vanilla village placement in new terrain. Trial one independent 5% Town Hall roll per naturally generated village loot chest, once per chest and once across a double chest. Five eligible chests give roughly 23% odds and ten give roughly 40%. Evaluate village scarcity and loot scarcity together on multiplayer seeds. Decide on a guaranteed fallback if the search is too long.
- Keep Ruler and an inhabited generated village as founding requirements. Placeable idle halls should record their placer. Only that player can remove the idle block or use it to found. After founding, only the current ruler can remove it and recover the item while keeping the settlement, funds, territory, and projects. Plan explicit administrator recovery and protection against indirect block destruction or movement.

### Town levels and resident life

- Make Town Hall level the main territorial gate. Extend the Level 2 pattern with higher population, relevant completed buildings and treasury costs, and possibly expedition or material requirements. Keep population scoped to one home settlement per person as multiple settlements arrive. A charter could create an outpost or admit an existing village. Capital identity stays on the kingdom record.
- Add persistent villager genders and controlled breeding eligibility, housing capacity, and birth rate. Define resident births, transfers, deaths, and onboarding of older villagers. Let players inspect a citizen's profession and task with a right-click. Preserve the common one-task rule for farming, fishing, and guard work.
- Derive a cosmetic citizen outfit from the founding player's class and save the theme on the kingdom. Start with existing villager texture recolors or trim while retaining profession readability.

### Buildings and work

- Replace the blank Storage House preview with a reference image. Accept cosmetic material families such as planks and record the actual variants in each project fund. Functional blocks retain exact requirements. Decide a deterministic mixed-variant placement rule and return unused variants on cancellation.
- Let an NPC Construction and Housing minister propose a project for player approval. A completed barracks unlocks Guard. The Minister of Defence can appoint guards, potentially from a dedicated work block. The ruler retains minister authority.
- Treat server-controlled construction as the long-term baseline. Workers make the project visible and at least one worker must reach the site. The server places and persists stages, so per-block routing stays outside the critical path.

> Original proposals: `Context/kingdom-design.md`, sections Kingdom progression and Future expansion.

## Economy, trade, and wider politics

### Resource and expedition foundations

Build the shared stockpile immediately before or alongside automated trade. Accept manual deposits and NPC outputs and eventually reserve goods from the stockpile for construction. Keep project reservations, treasury coin, and goods in transit distinct. One-time expedition commissions can unlock buildings such as a Watchpost. Repeatable missions can pay coin without repeating the blueprint unlock. Use actual server-recorded dungeon completions as the award source.

### Trading Desk and shipment rules

- Authorized players initiate, accept, and manage trades at a Trading Desk. It shows offers, connection status, reserved goods, delivery times, paused shipments, and history.
- A route requires a continuous built road or traversable minecart rail joining endpoints inside both settlements. Suitable built surfaces could include gravel, cobble, or planks. Dirt and grass are excluded from the proposal. Measure travel distance along the actual route, including bends. Use validated route caching or explicit endpoints to bound world scans.
- Acceptance moves both sides' goods into an in-transit reservation. Delivery must release both sides and settle once. A broken connection changes status to Pending, pauses the timer, and keeps both offers reserved until the route is restored. A timer represents delivery in the first version. Physical NPC couriers and carts can be considered later.
- Notify the initiating player and accepting player on departure, interruption, resumption, completion, and other status changes. Persist offline notifications. Define cancellation, permanently broken routes, and recipient stockpile capacity before exposing settlement of real goods.

### Player kingdoms and NPC kingdoms

Diplomacy should use stable kingdom IDs and recorded agreements. Player conflict should start with explicit objectives and resolution, such as a banner or an outpost. Define combat windows, offline protection, recovery, and what outcomes actually change before attaching capital loss or ruler transfer. NPC kingdoms are a later expansion and require an explicit decision to change the player-only ruler rule. Start with strategic planning and reuse cities, projects, guards, and trade before adding autonomous conquest.

> Original proposals: `Context/kingdom-design.md`, sections Population, ministers, and logistics, Trade between kingdoms, and Diplomacy, wars, and NPC kingdoms.

## Development and release handoff

### Keep the work reproducible

- Start from a named revision and identify any unpublished changes. The audited workspace is 1.2.7. The 1.2.6 GitHub branch is a different snapshot. Review mixed working-tree files carefully before publishing a scoped update.
- Install Java 17 and keep Minecraft 1.19.2 and Forge 43.5.0. Build with `./gradlew.bat build`. Use `./gradlew.bat runClient` for UI, animations, and input. Use a disposable Forge server or GameTest for gameplay state and a backed-up fixture for migration. Avoid copying a local server world or logs into a release commit.
- Read `AGENTS.md` and the Forge skill before code changes. Keep detailed graphics, sounds, and map attribution with their sources. A focused runtime test should cover a gameplay transition involving authority, persistent state, or an irreversible exchange.

### Near-term engineering checks

| Surface | Test and design decision |
| --- | --- |
| Commands | Move `/rpgxp`, `/rpgprogress`, and `/rpgreset` under `/tierborne` as `xp`, `progress`, and `respec`. Keep permissions and semantics. Decide compatibility aliases as part of the release. |
| Save migrations | Load an older square territory, legacy building, existing class skill IDs, and an already-cleared player. Validate mismatch recovery between dungeon and kingdom saves. |
| Gear | Test both Wood and Stone tier labels and shared first-craft credit, Copper and Iron input rules, Shift details, armor level gates, and staff wear before any ranged rebalance. |
| Network | Run two clients against the test server. Check progression resets, rewards, role changes, invitation cancellation, and packet compatibility with the release JAR. |
| Mob work | Review actual movement/attack facing and timing from the target perspective. Keep rendering and server hit geometry aligned while replacing assets. |
| Releases | Update source notes and remove outdated claims in tests and setup docs. Verify source, JAR, and bundled resource provenance together. |

The appendix reproduces the original plans source for context. It includes older notes and open decisions. Use the earlier audit for the current implementation, then the roadmap and appendix for future intent.

> Working references: `AGENTS.md`, `Context/kingdom-design.md`, `docs/dungeon-runtime.md`, `docs/code-audit-2026-09-09.md`, `docs/blockbench-mob-animation-guidelines.md`.
