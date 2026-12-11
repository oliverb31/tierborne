# Tierborne kingdom design

This is the design and implementation plan for Tierborne's kingdom system on Minecraft 1.19.2, Forge 43.5.0, and Java 17. The player turns an existing village into a capital, appoints a Minister of Construction and Housing, and manages funded building projects.

Increment the patch version in `gradle.properties` for each subsequent kingdom release.

## Kingdom features in 1.2.6

| Area | Available in 1.2.6 |
| --- | --- |
| Founding | Earn Ruler from a first credited Orc Dungeon boss clear, then place a Town Hall in a generated vanilla village and confirm founding. |
| Ownership | Only a player can rule. A player can rule one kingdom at a time. Each kingdom has exactly one settlement, which is its capital. |
| Territory | Save the smallest north-aligned square that encloses the village's generated footprint. It limits kingdom construction projects and grants no block protection. Toggle a tall border outline at the Town Hall or show it by holding the ruler-bound staff. |
| Citizens and offices | Founding requires at least one villager with a claimed bed inside the square. The population includes registered NPC residents and player citizens, including the ruler. The Minister of Construction and Housing can be a player or NPC citizen. |
| Commissioning | The ruler or a player Minister of Construction and Housing chooses an approved schematic and its site. The ruler can perform every action available to a minister. |
| Construction | Pick a building and choose a plot with the temporary survey tool. Assign NPC residents, fund the project with actual Minecraft items, and explicitly start construction. |
| First playable objective | Complete a Storage House and use its communal storage. |
| Expedition and growth | A ruler can commission one Orc expedition, earn treasury coin, upgrade the Town Hall to Level 2, and extend the border once. |

NPC-run kingdoms, diplomacy, war, trade, extra settlements, repeatable expeditions, and Town Hall tiers above Level 2 are future work.

### Recent kingdom releases

- **1.2.5** added the Ruler unlock and operator grant command, the one-time Orc expedition, treasury coin, and the Level 2 Town Hall upgrade with a directional border extension.
- **1.2.6** fixed a server crash when a villager's nearby-entity sensor found no living entities. The Forge regression test passed with an isolated villager, and the original spectator-mode village teleport passed on retest.

## Founding a kingdom

1. Find an existing, inhabited vanilla village. Place a craftable Town Hall block in the village. It can sit inside an existing building or a hall the player builds.
2. Use the block to open the founding screen. Show the proposed border, the villagers eligible for the initial census, and any condition preventing founding. Ask for the kingdom and capital names.
3. Select **Found Kingdom**. The server rechecks that the hall and site are valid, at least one villager has a claimed bed inside the square, the player does not already rule a kingdom, and neither the source village nor its proposed territory is already registered or overlapping a registered settlement.
4. Create the kingdom and capital together, establish the ruler and initial residents, and link the hall to the settlement. The founding screen becomes the council screen. A second confirmation must leave the existing records intact.

Placing the block leaves the village in its original state until confirmation. The Town Hall is the player's access point and the settlement's physical anchor. The server save owns the kingdom. Breaking the block must preserve the capital, citizens, funds, and projects. A replacement should require an authorized ruler or a recovery path, with a clear message explaining what happened. The exact replacement workflow remains a design choice.

### What counts as the vanilla village

Java has two relevant notions of village. A naturally generated village has structure pieces that describe what world generation laid out. The living village uses occupied points of interest such as beds, job sites, and bells. The 1.19.2 server exposes `isVillage` and point-of-interest queries, which help establish that a location is around a living village. They do not provide a durable political boundary or resident roster. [Minecraft 1.19.2 server mappings](https://mappings.dev/1.19.2/net/minecraft/server/level/ServerLevel.html) · [Generated structures](https://minecraft.wiki/w/Generated_structures) · [Points of interest](https://minecraft.wiki/w/Point_of_Interest)

Use the matching generated village's pieces to obtain minimum and maximum X and Z. For inclusive block coordinates, calculate each span as maximum minus minimum plus one. Use the larger span as the square's side and distribute padding across the shorter axis, putting any odd block consistently on the positive side. An 80-by-50 footprint becomes an 80-by-80 claim. Ignore elevation when drawing the claim and check elevation separately when validating construction. The Town Hall does not move the square.

Save the dimension, resulting square, and source village identity when founding succeeds. A later bed move, villager death, or added building must not recalculate territory. The entire footprint of a kingdom construction project must fit inside the square. Ordinary players can still place and break blocks as usual on either side of the border. Test the structure lookup on existing worlds, including pieces far from the village start and halls in gaps between pieces. The first release needs a clear message for locations where a generated village cannot be resolved. Player-made settlements and abandoned village restoration could use separate founding rules later.

### Citizens and the council

Record citizenship separately from a villager's current position. At founding, enroll villagers whose claimed home beds are inside the square and require at least one eligible resident. A passing villager or an unclaimed bed cannot meet that requirement. The founding preview should state the rule and distinguish an incomplete census from an empty village if some areas are unloaded. Decide before implementation whether founding requires complete local coverage or allows a later confirmed census. Walking across the boundary or unloading a chunk should never revoke someone's membership. Villagers retain ordinary vanilla jobs and behavior.

| Action | Who can do it initially |
| --- | --- |
| Found or rule a kingdom | Player, subject to the one-kingdom limit |
| Invite player citizens and appoint or remove the construction minister | Ruler |
| Choose a schematic and approve its plot | Ruler or player Minister of Construction and Housing |
| Contribute materials | Player citizens, including the ruler and player minister |
| Hold the office of Minister of Construction and Housing | Player or NPC citizen |

Store the office assignment separately from the permission to act. If an NPC is appointed, the ruler still chooses and approves construction. The ruler retains all minister powers even when a position is vacant. A dead NPC minister frees the office. An unloaded NPC retains it. Player citizenship uses invitations and acceptance.

The Town Hall's Government tab lists Construction and Housing, Foreign Affairs, Defence, and Agriculture. The ruler fills a vacancy from a separate list of player citizens or resident NPCs. A citizen can hold multiple offices at once. Only Construction and Housing has gameplay permissions at present.

Villager citizens get generated names when they join if they do not already have a custom name. The Dashboard has **Show Border** and **Hide Border**, plus **Reclaim Ruler's Staff** for the ruler. The staff uses a glowing blaze rod icon and shows the kingdom border while held.

## Construction and building funds

1. **Pick a building and plot.** Choose its type and rotation, or clear the selection to return to the catalog. The temporary Plot Survey Tool shows a live footprint while held. Press R to rotate 90 degrees and right-click to confirm the plot. If the server rejects it for terrain, an obstruction, a border crossing, or overlap with another plot, the tool stays active so the player can try again.
2. **Assign and fund.** The confirmed plot goes into **Ongoing Projects**. Open the specific project to assign resident villagers and deposit materials against its exact bill. Each resident can have only one task at a time. Deposits accept up to the remaining quantity and keep other items in the player's inventory.
3. **Start construction.** The ruler or player minister explicitly dispatches the crew once the project has at least one builder and is fully funded. Block placement waits until an assigned villager reaches a staging spot. By default, each builder adds one block per second. The crew cap is one slot per 24 blueprint blocks, rounded up, to a maximum of six. The council shows remaining build time. Construction pauses if the last builder is removed or dies, and a replacement crew must reach the site to resume.
4. **Build and complete.** The server places blocks in stages while assigned villagers gather at reachable staging spots. Successful pathfinding to an individual block is never a prerequisite for placing it. A new Storage House has four communal barrels. Existing projects from the original one-barrel blueprint keep their layout and material bill.

A project should remember its schematic version, rotation, origin, owning settlement, placement progress, and deposited items. Keep project funds separate even if the council presents a combined supply view. Use a server-approved material bill with each blueprint. Doors, beds, slabs, and blocks with placement side effects make a raw count of block states unreliable. Begin with simple templates or explicitly support and test those cases.

Pause work when required chunks are unloaded, the hall is unavailable, or a new obstruction occupies the build site. Resume from saved progress once the issue is resolved. Recheck world state when placing each batch so a block placed by a player after the preview does not get overwritten. Ordinary construction should avoid forcing chunks to stay loaded. Each active project reserves its own plot and materials. The dashboard Resources screen shows how many items are reserved across projects separately from the future shared stockpile.

Define cancellation and restart behavior before taking survival materials. A workable rule is to consume reserved items as the associated placement succeeds and return unspent reservations on cancellation. Leave already built blocks in place and tell the player what was refunded. Unexpected restarts can leave chunk saves and project saves at different points. Reconcile the recorded placement with the actual block state and prevent replay from charging twice or placing a second copy. Keep the first templates small enough to exercise these cases directly.

## Code and save boundaries

| Record | Owns |
| --- | --- |
| Kingdom | Stable ID, display name, player ruler ID, citizenship, offices, capital settlement ID, treasury, and Orc expedition status |
| Settlement | Stable ID, owning kingdom ID, name, dimension, source village identity, territory, Town Hall position and level, residents, and used border expansion |
| Blueprint | Stable resource ID and version, footprint, ordered placement plan, and material bill |
| Project | Stable ID, settlement ID, blueprint reference, site, deposits, phase, and progress |
| Completed building | Settlement ID, building type, plot, and the state needed to expose its gameplay benefit |
| Villager task | One assignment per villager UUID, with a task type and target ID. Construction releases assignments on completion or cancellation. |

Use Tierborne's existing server-side `SavedData` pattern, networking channel, and block-to-screen flow. The party system is a useful example for membership and invitations, and the Orcish Altar shows how a block opens a client screen. Keep kingdom membership separate from parties and store player and villager UUIDs instead of names as identities. Use a versioned save and stable identifiers for later migration. Enforce the first-release limits in server operations, so a later update can allow multiple settlements without changing what a settlement means.

The client presents previews and requests actions. The server derives the actor from the connection and verifies current authority, context, and item availability before changing records or inventories. Keep updates to the fund and inventory consistent on retry. If several players use the same hall or deposit into the same project, stale requests should fail cleanly or apply only what is still needed.

## What to build and verify first

1. **Founding and persistence.** Place and initialize a Town Hall in an existing village, preview the square, and verify that the ruler, hall, and boundary survive restart. Check a rectangular village, negative coordinates, duplicate founding, a second attempt by the same ruler, and replacement of a broken hall.
2. **Dashboard and authority.** Verify player and NPC appointments to Minister of Construction and Housing. On a dedicated server, make sure an ordinary citizen can contribute but cannot commission and a removed minister loses permissions even with an old screen open.
3. **Ongoing projects.** Confirm two separate plots and reject an overlapping or unsuitable one without taking away the survey tool. Verify project selection, funding, persistence, cancellation, and completion. Attempt to assign the same villager to both projects. Block all staging spots and confirm that a fully funded project leaves the plot untouched until a builder arrives.

Check that founding fails with no eligible resident and succeeds with one villager whose claimed bed is inside the square. Verify that a plot crossing the border cannot be commissioned and that ordinary players can still place and break blocks inside the border.

Run `./gradlew.bat build` after implementation. Use `./gradlew.bat runClient` for the border preview, council, and worker presentation, and test multiplayer permissions on a dedicated server. If a Blockbench mob is added or changed, follow the repository's [animation guidelines](../docs/blockbench-mob-animation-guidelines.md).

## Kingdom progression

### Earning the right to rule

**Ruler** is a hidden General skill. A player's first credited Orc Dungeon boss clear unlocks it automatically, reveals it in the tree, and costs no skill points. Every class can earn it. The existing first-clear record also unlocks it for players who have already beaten the dungeon. Existing kingdoms retain their current rulers. Operators can use `/tierborne ruler grant` on themselves or `/tierborne ruler grant <player>` on an online player. That command grants the skill without recording a dungeon clear or rewarding a kingdom.

Check for Ruler when the player confirms **Found Kingdom**. Before earning it, players can still place a Town Hall and preview the proposed border. If they try to found the kingdom, show this message.

> The villagers aren’t ready to follow your lead yet. Defeat the Orc Dungeon boss to earn their trust.

### Town Hall expeditions and treasury coin

At **Town Hall → Town Progression**, the ruler can commission an Orc expedition. The ruler then launches the Orc Dungeon normally from an Orcish Altar, solo or with a party. Players earn their usual XP and loot. A successful sponsored run with at least one participating citizen pays the sponsoring kingdom's treasury. Each kingdom can earn this first expedition reward once. If the run ends without a qualifying clear, the expedition becomes available to launch again. Independent dungeons remain available to players without a kingdom.

First-time commissions can unlock settlement blueprints. Repeatable commissions can earn coin without issuing the unlock again. For example, an expedition report could unlock a Watchpost that reveals a nearby threat or offers a follow-up defense mission. Credit a commission and pay its treasury reward once per completion. Keep personal rewards separate from the kingdom's payout.

Use treasury coin for settlement upgrades and border expansion. Later, let kingdoms use coin to buy from and sell to NPC kingdoms through the Trading Desk. Player kingdoms can still barter directly.

### More territory and settlements

Town Hall level is the main progression gate for border expansion. The level belongs to the settlement and survives relocation or replacement of the Town Hall block. Character level remains personal progression. The Ruler skill qualifies a player to found a kingdom, and the Town Hall level determines how much territory the settlement can claim.

| Town Hall level | Proposed milestone | Expansion available |
| --- | --- | --- |
| 1. Village | Found a kingdom and start basic projects | The initial square covering the vanilla village |
| 2. Town | Meet a population threshold, finish a Storage House, and pay a treasury cost | A first extension in a chosen direction |
| 3. City | Grow the population, complete civic buildings, and finish a major expedition milestone | A larger territory allowance and eventually an outpost charter |

Border expansion is a deliberate Town Hall action. The ruler or an authorized minister previews the proposed extension and sees which requirements are met. The server checks adjacency and overlap before confirming the new boundary or charging any cost. Keep a settlement's territory separate from its Town Hall so moving the hall does not shift the border. A later map should show settlement borders, construction plots, and kingdom affiliation as different information.

- **Population.** Require a minimum number of registered residents, including players. Use saved membership so offline players and unloaded villagers still count, while visitors do not. Once kingdoms can have multiple settlements, give each player citizen a home settlement so they count only once toward local expansion.
- **Buildings.** Require completed buildings, with specific types where they fit the expansion tier. A finished Storage House could qualify for the first expansion, while a blueprint or an unfinished shell does not.
- **Cost.** Use a treasury payment once the coin economy exists. Decide whether materials are also required. Show each cost at the point it applies, and keep payment and the associated change together so a failed upgrade or expansion does not consume supplies.

Upgrading the Town Hall unlocks more land. The ruler chooses the direction, previews the territory, and confirms the extension. The default Level 2 requirements are three residents, a completed Storage House, and 100 treasury coin. The expedition pays 100 coin and the one-time extension adds a 16-block strip along a chosen side. These defaults are configurable. Test the full loop by founding a village, commissioning an expedition, earning treasury coin, finishing a Storage House, upgrading the Town Hall, and extending toward a planned build.

An outpost charter can reuse the construction system. The player selects a site, funds a starter camp, and upgrades it to a second settlement when it can support residents. Incorporating another existing village can reuse the founding checks but attach a settlement to an existing kingdom. Each settlement should manage its own projects, local stock, and resident list. The capital remains a kingdom-level designation, so moving it can be a council action.

## Future expansion

### Command naming

Use `/tierborne` as the root for every Tierborne command in a future release. Move the three standalone progression commands under it while preserving their arguments, permissions, and behavior.

| Current command | Proposed command |
| --- | --- |
| `/rpgxp <amount>` | `/tierborne xp <amount>` |
| `/rpgprogress` | `/tierborne progress` |
| `/rpgreset` | `/tierborne respec` |

Use `respec` for the skill-point refund so it reads distinctly from a full progression reset. Update command references and document the migration in the release notes.

### Village rarity and Town Hall ownership

This is a proposal for a later release. Make generated vanilla villages substantially rarer across all village types, with configurable spacing. Apply the spacing changes to new terrain and keep existing villages and kingdoms usable. Playtest village spacing and Town Hall loot odds together on fresh worlds, including whether multiple players can find viable founding sites.

In the proposed survival rules, replace the Town Hall recipe with an independent 5% chance to find one Town Hall block in each naturally generated village loot chest. Roll once per chest, including once across both halves of a double chest. Player-placed chests and reopening or refilling chests never grant additional rolls. A village with five eligible chests has about a 23% chance to contain at least one Town Hall. With ten chests the chance is about 40%. Let players take the block to any eligible village. Finding it still leaves the Ruler skill and inhabited-village requirements in place. If playtests show too many players getting stuck after nearby villages are looted, consider a guaranteed discovery after clearing a milestone or exploring several villages.

- **Idle Town Hall.** Persist the placer’s player ID when the block is placed. Only that player can break it or use it to confirm founding. The block claims no territory and gives the placer no priority over other founding attempts in the village. A permitted break drops one reusable Town Hall item. Its next placement records the new placer.
- **Founded Town Hall.** Once the block is bound to a settlement, only the settlement’s current ruler can break it. Ministers and previous rulers have no removal permission. Return one reusable Town Hall item and preserve the settlement, territory, citizens, treasury, and projects. The ruler can rebind a replacement inside the existing border without another loot roll. If a ruler is unavailable or a legacy hall has no placer recorded, use explicit administrator recovery.
- **Block protection.** Enforce these permissions on the server and explain a denied break to the player. Protect the hall from indirect removal or movement by explosions and pistons. Apply this protection only to the Town Hall block.

### Population, ministers, and logistics

Set rules for villagers born in the settlement, recruited settlers, deaths, and transfers before adding population bonuses. Tie residency to explicit membership and a home settlement so visitors and unloaded entities are handled predictably. An NPC Minister of Construction and Housing could propose a project for player approval.

Replace vanilla villager breeding for kingdom residents with a controlled population system and persistent villager genders. Set eligibility, household or housing capacity, and a settlement-wide birth rate so stockpiling food and beds cannot be used to rapidly inflate population or skip expansion requirements. Define how existing villagers receive genders when an old save loads and when children become registered residents. This is planned work. The current release keeps vanilla breeding behavior.

Let players right-click an NPC citizen to see their vanilla profession and current kingdom task, including the assigned project or workplace. Farming and fishing can use the same one-task-per-villager rule as construction.

Give villager citizens a simple cosmetic outfit based on the founder’s player class at the time of founding. Save the theme with the kingdom so it applies to future citizens and survives a class change. Start with a recolor or trim on existing villager textures, keeping profession details recognizable.

Dispatched villagers are on duty. While on duty they skip vanilla social routines, and other villagers do not select them for gossip or breeding. They can still respond to danger and resume normal social behavior when released. Apply this policy to future task types when their work starts. Kingdom residents keep existing professions and no longer learn jobs by claiming vanilla workstations. Their beds and meeting points still work outside duty.

Add the shared kingdom stockpile shortly before or alongside trade. Support both manual deposits and NPCs contributing the output of their assigned work. Later, the stockpile can reserve materials for projects or transfer them between settlements. Keep each transfer independent of visible couriers so unloading a chunk or losing a path does not duplicate or delete its contents.

### Building images and material variants

Replace the blank Storage House Preview panel with a reference image of the selected building. Continue using the live survey footprint for placement.

Let a blueprint request a compatible material group where the exact block is cosmetic. A planks requirement should accept any supported plank variant, with the deposited variant reflected in the completed building. Preserve the actual variants in the project fund and cancellation refunds. Keep exact requirements for functional blocks and define how mixed variants are placed so players can choose a consistent theme.

### Trade between kingdoms

Players in different kingdoms can always arrange informal trades themselves. Automatic trade requires a continuous route with one endpoint inside each kingdom's territory. A route can be a built road or connected minecart rail. Start with a configurable list of road surfaces such as gravel, cobblestone, and planks. Dirt and grass do not count. Validate that road segments are walkably connected and that rails actually join in a traversable direction. Measure the route along the road or track, including bends, and use that distance and the transport type to determine delivery time.

The **Trading Desk** is the block where authorized players initiate, accept, and manage trades. It shows offers, the connected route, goods in transit, remaining travel time, paused shipments, and delivery history.

Once both parties agree to a trade, move both sides' goods out of their spendable stockpiles into a saved **In Transit** record, and show the estimated delivery time. For example, for a trade of 5 iron ingots for 5 diamonds, the seller immediately loses access to the iron and the buyer immediately loses access to the diamonds. At delivery, each kingdom receives the other side's goods. The exchange must settle once, with both deliveries recorded together, even after a server restart.

If the route breaks after departure, change the shipment to **Pending — Route Broken** and pause the countdown. Both sides' goods stay locked in transit. When the route is restored and validated again, resume with the remaining time. The first version uses a server-side timer without physically sending villagers or minecarts. Use explicit endpoints and consider caching validated paths so long routes do not require a world scan on every tick or keep chunks loaded. How to handle a full destination stockpile remains open.

Save the player IDs of the initiator and accepter. Notify both on every trade status change, including departure, route interruption, resumption, and completion. Queue notifications for offline players and deliver them on their next login. Countdown ticks alone are not status changes.

### Diplomacy, wars, and NPC kingdoms

Unlock the **Guard** role by completing a barracks. The **Minister of Defence** can appoint and manage guards, potentially through a dedicated block such as a barracks desk. The ruler retains those powers. Guard duty should use the same villager task system, so a guard on duty cannot also be assigned to a construction, farming, or fishing task. Decide later how guard patrols and combat behavior work.

Add diplomacy once settlements have enough value to defend or bargain over. Relations and agreements should reference stable kingdom IDs and have their own history and state. A later player war can focus on objectives such as a banner or outpost. Define when defenders can participate, what an attacker can change, what victory transfers, and how recovery works before allowing a loss to affect a capital. Plan for griefing and players being offline.

NPC kingdoms would use the same settlement and project rules, but require an explicit change to today's player-only ruler policy. Their decisions can run at a strategic level, with actual workers and battle entities appearing where players are present. Test simple decisions such as choosing a project, funding it, and defending a known objective before considering autonomous territorial expansion. The first-release save needs stable kingdom and settlement IDs. It does not need speculative AI, war, or diplomacy fields.

## Open decisions for implementation

- **Founding setup.** Pick the Town Hall recipe. Decide how much of the village must be loaded to preview and confirm the census.
- **First blueprint.** Playtest the Storage House materials, storage capacity, and build pace.
- **Repair and recovery.** Decide exactly how a ruler rebinds a lost hall, and whether crown transfer belongs in the first release or follows it. Keep the ruler ID separate from the kingdom's identity in either case.
