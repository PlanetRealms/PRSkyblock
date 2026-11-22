# Region quest coverage

64 of 138 proposal entries have complete configurations; 74 have named blockers. A configured entry may contain several AND checks. No blocked partial quest is installed as a complete quest.

Current main includes all 20 regions and their geometry in both repositories. Open quests have no approved destination. Warm Ocean retains its existing placeholder requirements because every proposed quest there is blocked. Other regions replace only their main requirements; daily/weekly challenges, geometry, unlock costs, and links remain as on main.

These PRs are drafts: enabling only the available quests lowers the final proposed completion burden. Resolve blockers and review content assumptions before production rollout. No false or always-true substitute gates are installed.

| ID | Proposal | State | Checks / blocker |
| --- | --- | --- | --- |
| spawn.q01 | Chop 20 wooden logs [Humble beginnings] | CONFIGURED | q01 |
| spawn.q02 | Craft a full set of stone tools [Slow and steady] | CONFIGURED | q02. Stone set explicitly means sword, pickaxe, axe, shovel, hoe; spear excluded pending designer decision. |
| spawn.q03 | Check out at least 5 of the spawn merchants [New guy in town] | BLOCKED | Spawn merchant IDs and a successful merchant-interaction adapter are not present; vanilla villagers are not a substitute. |
| spawn.q04 | Hold exactly 42 of a single item in your inventory - [The Answer] | CONFIGURED | q04. Exactly 42 of one material summed across the 36 storage/hotbar slots; metadata variants share the material total. Latches once observed. |
| spawn.q05 | Get to half a heart by fall damage [Leap of Faith] | CONFIGURED | q05 |
| savanna.q01 | Get two stacks of acacia logs [Timber!] | CONFIGURED | q01. Get/collect means simultaneous possession, latched once observed, rather than lifetime chopping. |
| savanna.q02 | Kill 20 hostile mobs [Are You Not Entertained?] | CONFIGURED | q02. Explicit hostile set is stored in JSON, including day-neutral spiders but excluding neutral piglins/endermen; review this content choice. |
| savanna.q03 | Obtain a full set of iron armor [Cold Iron] | CONFIGURED | q03 |
| savanna.q04 | Obtain a horse, ride it for 1000 blocks [Yip Yip!] | CONFIGURED | q04. Obtain means a horse tamed by the rider; cumulative travel on their owned horses, credited to the planet. |
| savanna.q05 | Trade with someone using the trading middleman (x times) - [What a deal!] | BLOCKED | Trading middleman amount x is unspecified. Existing remote trade success handler needs a planet-credit adapter after quantity and qualifying trades are defined. |
| desert.q01 | Dig 500 sand and kill 50 husks - [Sand in Your Shoes] | CONFIGURED | q01.part1, q01.part2 |
| desert.q02 | Kill 10 rabbits [Rabbaroo Season] | CONFIGURED | q02 |
| desert.q03 | Explode 20 TNT [Short Fuse] | CONFIGURED | q03. Successful detonation of TNT whose Bukkit source is the acting member; unattributed redstone/TNT chains are not credited. |
| desert.q04 | Ride a horse 500 blocks without dismounting - [Wild Goose Chase] | CONFIGURED | q04 |
| desert.q05 | Be online on the server for 42 minutes straight [Enlightenment] | BLOCKED | Server-wide online time needs credit routing from lobby/other backends. DURATION currently tracks members on their own hosted planet; it must not substitute for 42 minutes anywhere on the server. |
| desert.q06 | Beat the desert temple boss [Curse of the Pharaoh] - maybe can drop something for crafting the notch apple in the red desert? | BLOCKED | Desert-temple boss ID and authoritative completion event are missing; optional apple drop is an unapproved design suggestion. |
| red_desert.q01 | Collect 4 stacks of cacti [Beware of the cactus juice] | CONFIGURED | q01 |
| red_desert.q02 | Place 500 red sand and 500 regular sand of the ground and break it back [True beauty is in balance] | BLOCKED | Needs durable placement/break provenance through gravity, pistons, explosions and reloads. Existing playerOwnedBlocks is cleared before generic break observers and is insufficient for this sequence. |
| red_desert.q03 | Have all the base colors of terracotta in your inventory [Versatile selection] | CONFIGURED | q03. All 16 dyed terracotta colors simultaneously; uncolored terracotta excluded. |
| red_desert.q04 | Smelt 256 sand into glass - [Hourglass] | CONFIGURED | q04. Uses existing skill semantics: glass extracted from a furnace; both vanilla sand inputs qualify. |
| red_desert.q05 | Obtain (craft) an enchanted golden apple - [aN Ode To our anCient Heroes] | BLOCKED | Requires the custom enchanted-golden-apple recipe and its unlock/drop design. A configurable ITEM_CRAFT source is ready once the recipe exists. |
| ocean.q01 | Have 100 successful water fishing catches [Smells fishy] | BLOCKED | Existing FISH_CAUGHT updater is disabled pending custom fishing loot semantics. Restore authoritative successful-catch statistics before enabling; no duplicate event counter is introduced. |
| ocean.q02 | Obtain a trident [Is that you Tritan?] | CONFIGURED | q02 |
| ocean.q03 | Find the buried treasure - [No stone unturned / Hidden Artifact Hunt] | BLOCKED | Buried-treasure identity/location and loot completion boundary are missing for the custom planet map. |
| ocean.q04 | Eat dried kelp 64 times [Eat your vegetables… sort of] | CONFIGURED | q04 |
| ocean.q05 | Swim for 1000 blocks [Just Keep Swimming] | CONFIGURED | q05 |
| ocean.q06 | Kill 42 drowned using a trident - [Taste of your own medicine] | CONFIGURED | q06. Final melee trident hit or a trident projectile attributed to that player; holding a trident after another damage source does not count. |
| deep_ocean.q01 | Reach the monument and kill 100 guardians | BLOCKED | Guardian skill quota is available; monument visit needs a configured structure identity or coordinates. |
| deep_ocean.q02 | Buy something from another player for more than it is on store - [It’s a scam!] | BLOCKED | Needs authoritative completed player-trade values and matching store-price comparison; no shared pricing/completion integration is defined. |
| deep_ocean.q03 | Obtain a full set of diamond armor [Diamonds Are Forever] | CONFIGURED | q03 |
| deep_ocean.q04 | Mine the 8 gold blocks in a monument’s treasure room - [Treasure Island] | BLOCKED | Needs original treasure-room block coordinates/provenance; arbitrary placed gold blocks must not qualify. |
| deep_ocean.q05 | Collect 5 wet sponges and dry them in a furnace - [Soak It Up] | BLOCKED | Needs linked acquisition-to-furnace sequence and sponge smelting stats (SPONGE is not a configured smelting subtype). Independent counters do not prove the collected sponges were dried. |
| deep_ocean.q06 | Mine a stone block while under Mining Fatigue - [Pain is a state of mind] | CONFIGURED | q06 |
| deep_ocean.q07 | Spend 42 minutes in a looped afk water stream [Deep thought] | BLOCKED | Looped AFK stream topology/allowed movement is undefined. Being in water alone does not prove a looped AFK stream. |
| deep_ocean.q08 | Kill the deep ocean boss [The Emperor of the Infinite Ocean] | BLOCKED | Deep-ocean boss ID and authoritative completion integration are missing. |
| meadow.q01 | Obtain 64 of every obtainable flower (will exclude the swamp flowers + wither rose) [Flowering heights] | BLOCKED | Specify obtainable flower set and exact swamp exclusions. INVENTORY supports separate per-material minima once the set is approved. |
| meadow.q02 | Breed 20 bees, craft 4 beehives, collect 32 honey bottles [Ya Like Jazz?] | CONFIGURED | q02.part1, q02.part2, q02.part3 |
| meadow.q03 | Use the spawn merchants 100 times [All roads lead to spawn] | BLOCKED | Needs spawn merchant IDs and successful-use adapter; generic vanilla-villager purchases do not prove use of spawn merchants. |
| meadow.q04 | Craft 42 cakes - [Piece of Cake] | CONFIGURED | q04 |
| meadow.q05 | Create dyed leather armor sets of each of the basic 16 colors [At the end of the Rainbow / The Fairy Queen’s Wardrobe] | CONFIGURED | q05. Distinct material/base-dye pairs: all four armor pieces in each of the 16 base colors, made through crafting. Mixed RGB colors do not satisfy base-color quotas. |
| mushroom_island.q01 | Break 1,000 mushroom blocks [Shroom Raider] | CONFIGURED | q01. Mushroom cap blocks; stems excluded. |
| mushroom_island.q02 | Breed 20 mooshrooms, collect 32 mushroom stews [Got Soup?] | CONFIGURED | q02.part1, q02.part2 |
| mushroom_island.q03 | Place a diamond block to exactly coordinates 0 0 0 - [Journey to the center of the Earth] | CONFIGURED | q03. Absolute coordinates in the member planet world; target must be accessible under the existing border. |
| mushroom_island.q04 | Shear a mooshroom 10 times - [Shear Madness] | CONFIGURED | q04 |
| mushroom_island.q05 | Obtain a brown mooshroom - [Plot Twist] | BLOCKED | Define obtain for an untameable mooshroom (spawn, breed, transform, transport, or presence in an enclosure); requires a variant/ownership adapter. |
| mushroom_island.q06 | Eat 42 mushroom stews - [Fungus Among Us] | CONFIGURED | q06 |
| mushroom_island.q07 | Complete a [specific] dungeon without killing a single mob - [Air Nomads] | BLOCKED | Specific dungeon is unnamed; requires run start/end IDs and an entire-run no-kills invariant. |
| ice_spikes.q01 | Mine 2 stacks of ice blocks with silk touch [Icebreakers] | CONFIGURED | q01. Literal block breaking with Silk Touch; unlike mining skill this also counts placed ice, matching the stated action. |
| ice_spikes.q02 | Kill 200 strays [Siege of the North] | CONFIGURED | q02 |
| ice_spikes.q03 | Build 25 snow golem - [Snowball Fight] | BLOCKED | Creature build spawn reason lacks authoritative player attribution; needs a verified build adapter, not nearest-player guessing. |
| ice_spikes.q04 | Eat 20 different food items - [Feast or Famine] | CONFIGURED | q04. Food-only filter is applied below; drinks are excluded. |
| ice_spikes.q05 | Stand in powder snow for 20 seconds without freezing - [Cold Turkey] | CONFIGURED | q05. 400 qualifying server ticks, one living player, zero freeze ticks throughout sampled ticks. Leather protection may be used. |
| ice_spikes.q06 | Collect 16 powder snow buckets - [Frozen in Time] | CONFIGURED | q06 |
| ice_spikes.q07 | Kill a blaze using snowballs [Humiliating defeat] (needs to figure out how the nether will be accessible) | BLOCKED | Final snowball-hit predicate is available, but current tracking only credits the owned planet world. Nether-dimension routing/access needs an integration before enabling this quest. |
| birch_forrest.q01 | Chop 2,000 birch logs, place 500 birch planks [Deforestation] | CONFIGURED | q01.part1, q01.part2 |
| birch_forrest.q02 | Kill 150 wildlife animals (MythicMobs) [Enemy of the Fair Folk] | BLOCKED | Wildlife MythicMobs internal IDs/group and stack-safe Mythic death adapter are missing. |
| birch_forrest.q03 | Enchant 42 items, earn 5,000 XP [The Sorcerer’s Apprentice] | BLOCKED | Enchant action is supported. XP_GAIN observes Bukkit experience changes; custom giveExp paths need verified earned-XP coverage before claiming all 5000 XP sources. |
| birch_forrest.q04 | Use up the entire durability of all types of diamond or netherite tools (sword, pickaxe, axe, shovel, hoe, spear) - [Serious Dedication] | CONFIGURED | q04.part1, q04.part2, q04.part3, q04.part4, q04.part5, q04.part6. One fully broken diamond OR netherite tool of EACH of the six listed kinds, including Paper 1.21.11 spears. |
| birch_forrest.q05 | Break 200 birch logs with a sword instead of an axe - [Barking Up the Wrong Tree] | CONFIGURED | q05 |
| birch_forrest.q06 | Plant 500 birch saplings - [Turn Over a New Leaf] | CONFIGURED | q06 |
| nether_island.q01 | Mine 64 of all types of nether resources [Hell’s Kitchen] | BLOCKED | All types of nether resources needs an explicit material set; quotas must be 64 each. Cross-dimension credit routing is also required for nether mining. |
| nether_island.q02 | Obtain a wither skeleton skull [Spooky scary skeleton] | CONFIGURED | q02 |
| nether_island.q03 | Finish your first nether dungeon - [Dante’s Inferno] | BLOCKED | Nether dungeon IDs, completion events and cross-dimension credit routing are missing. |
| nether_island.q04 | Build a nether portal both on the bottom and top of the world - [Highway to Hell, stairway to Heaven] | BLOCKED | Define top/bottom Y thresholds and portal dimensions; requires successful portal-creation attribution and cross-dimension routing. |
| nether_island.q05 | Die in the nether (or pop a totem) while wearing full gold armor - [Dysfunctional shine] | BLOCKED | Requires death/totem event with contemporaneous gold equipment plus nether-dimension planet credit routing. |
| nether_island.q06 | Participate in a nether public event, a duel and a ffa pvp [Fully grown up / agni kai] | BLOCKED | Public-event, duel and FFA participation definitions and completion integrations are missing. |
| nether_island.q07 | Stand in lava for 42 seconds straight without fire resistance effect (need to check if that is even possible) - [Floor is lava] | BLOCKED | The proposal explicitly leaves survival feasibility open. DURATION supports lava/no-fire-resistance predicates, but the intended survival/health rules and nether routing need approval. |
| nether_island.q08 | Lava fishing quest (no idea what here, feature not implemented) | BLOCKED | Lava fishing feature and quest amount/action are explicitly undefined. |
| taiga.q01 | Chop 1000 spruce logs [I Speak for the Trees] | CONFIGURED | q01 |
| taiga.q02 | Spend 500 emeralds while trading [Fueling the economy] | CONFIGURED | q02. Adjusted first ingredient cost plus second ingredient on successful vanilla villager purchases; excludes custom middleman trades. |
| taiga.q03 | Breed x villagers - [Re-population] | BLOCKED | Villager breeding quantity x is unspecified; vanilla villager breeding also has no player breeder for attribution. |
| taiga.q04 | Kill x Iron golems (in x minutes) - [Iron Fist] | BLOCKED | Kill amount x and time window x are unspecified; needs player-scoped timed-window aggregation. |
| taiga.q05 | Tame x cats (cat variants) - [Complete Catalogue] | BLOCKED | Cat quantity x and required variant set are unspecified; existing taming skill has entity type, not variant. |
| taiga.q06 | Trade with a villager in every region you have unlocked already - [Same day delivery] | BLOCKED | Define when the unlocked-region target set is captured and whether same-day title is a deadline; needs dynamic target-set snapshots. |
| taiga.q07 | Build 100 iron golems - [Hugo the Golem] | BLOCKED | Requires verified player attribution for successful iron-golem construction; spawn reason alone is not enough. |
| taiga.q08 | Fill a double chest with iron ingots - [Aquire hardware… a lot of it] | CONFIGURED | q08. Close a real double chest containing 3456 iron ingots (54 full normal stacks); checked from its inventory, not player storage. |
| taiga.q09 | Kill x hostile mobs in the last minecraft day before village elections - [Manipulator] | BLOCKED | Election time/integration, hostile set, kill amount x and exact previous-Minecraft-day boundary are missing. |
| cherry_forrest.q01 | Chop 1000 cherry logs, place 500 cherry planks [The Last Samurai] | CONFIGURED | q01.part1, q01.part2 |
| cherry_forrest.q02 | Kill 100 Rootlings (MythicMobs), collect 256 pink petals [Attack of the Killer Rootlings] | BLOCKED | Rootling MythicMobs ID and stack-safe death integration missing; do not substitute vanilla entities. |
| cherry_forrest.q03 | Collect 64 honeycomb, breed 20 bees [] | CONFIGURED | q03.part1, q03.part2. Title is blank in proposal; descriptive task text used without inventing a quest title. |
| cherry_forrest.q04 | Have a stack of emerald, diamond and gold blocks in your inventory - [All that glitters] | CONFIGURED | q04 |
| cherry_forrest.q05 | Craft 42 cherry-wood decor items (signs, hanging signs, doors) - [Cherry on Top] | CONFIGURED | q05. 42 output items total across the three explicitly listed decor materials. |
| cherry_forrest.q06 | QUESTION: are we going fantasy (fairy-unicorn-etc. style like we discussed in very early ideas? quests would need to be redone for that) | BLOCKED | Open fantasy-theme question, not an executable quest; requires designer decision. |
| beach.q01 | Breed 10 turtles, craft a turtle helmet, catch 100 fish [Turtle Power] | BLOCKED | Breeding and crafting checks are supported; existing fishing count updater is disabled pending authoritative loot semantics. |
| beach.q02 | Mine 1000 sand and kill 100 drowned  [Dead Men Tell No Tales] | CONFIGURED | q02.part1, q02.part2 |
| beach.q03 | Loot 5 shipwrecks - [Lost and Found] | BLOCKED | Needs shipwreck identities and distinct original-loot tracking in the custom map. |
| beach.q04 | Ride a boat 1000 blocks along the coastline - [Surf’s Up] | BLOCKED | Define coastline boundary/biomes or region band. RIDING supports boats but arbitrary boat travel must not substitute for coastal travel. |
| beach.q05 | Build an underwater base with a conduit - [Twenty Thousand Blocks Under the Sea] | BLOCKED | Underwater-base definition/structure bounds and conduit activation evidence are unspecified. |
| beach.q06 | Complete a dungeon without any melee weapons on you [Sharpshooter] | BLOCKED | Needs dungeon run integration with full-run equipment invariant; duplicate of open-03 is preserved. |
| beach.q07 | Defeat the Drowned Captain ×3 [Davy Jones’ Locker] | BLOCKED | Drowned Captain custom boss ID and authoritative completion adapter are missing. |
| jungle.q01 | Chop 2000 jungle logs, harvest 1000 cocoa beans, 1000 melons, 1000 bamboo [Jumanji] | BLOCKED | Woodcutting quota exists, but current crop stats count broken crop blocks, not harvested cocoa beans/melons/bamboo quantities. Clarify item versus block quotas and stacked-crop semantics. |
| jungle.q02 | Breed 4 pandas, tame 2 parrots, kill 200 spiders and 200 creepers [Kung Fu Panda] | CONFIGURED | q02.part1, q02.part2, q02.part3, q02.part4 |
| jungle.q03 | Break 1,000 leaves with shears - [Clear the Path] | CONFIGURED | q03 |
| jungle.q04 | Trust 10 ocelots with fish - [Cat’s Out of the Bag] | BLOCKED | Trust is distinct from taming. Needs successful ocelot-trust transition attribution and distinct-entity semantics. |
| jungle.q05 | Kill 42 passive mobs with your bare hands - [Mostly Harmless] | CONFIGURED | q05. Explicit passive entity set in JSON; direct final melee hit with an empty main hand. Review chosen passive set. |
| jungle.q06 | Spend 42 seconds while being on “Poison” effect - [No more cactus juice] | CONFIGURED | q06. One continuous 840-server-tick session with Poison; planet owns the latched result. |
| swamp.q01 | Kill 300 slimes [The Blob] | CONFIGURED | q01 |
| swamp.q02 | Break 500 mangrove logs and plant 100 propagules - [Root of the Problem] | CONFIGURED | q02.part1, q02.part2 |
| swamp.q03 | Craft 200 mud bricks - [Mud, Sweat and Gears] | CONFIGURED | q03 |
| swamp.q04 | Reach the witch house, kill 100 witches, brew 64 potions [Double, Double, Toil and Trouble] | BLOCKED | Witch-house location/structure ID and player-attributed successful brewing adapter are missing; witch kills alone are insufficient. |
| swamp.q05 | Defeat the Witch boss ×4 (let’s make the witch boss have to take the last hit from fire :D) [Burn the Witch] | BLOCKED | Witch boss ID and authoritative final fire-damage attribution are missing; last-hit-fire remains a designer suggestion. |
| swamp.q06 | Kill x frogs in x minutes - [Slimy] | BLOCKED | Frog amount x and time limit x are unspecified; requires timed-window aggregation. |
| swamp.q07 | Kill a witch using a potion [Fire with Fire] | BLOCKED | Witches resist magic and indirect potion damage needs verified shooter/final-hit attribution; no valid damage mechanism has been established for this task. |
| swamp.q08 | Brew and drink 10 different potions in a row - [We’re All Mad Here] | BLOCKED | Needs linked brewing/drinking provenance, distinct potion definition and exact sequence/reset rules; independent event totals cannot prove the sequence. |
| dark_forrest.q01 | Chop 3000 dark oak logs, break 500 giant mushroom blocks [The Darkest Part of the Forest] | CONFIGURED | q01.part1, q01.part2 |
| dark_forrest.q02 | Reach the woodland mansion, kill 100 vindicators, obtain 3 Totems of Undying (won’t be possible with vanila mob gen) [Welcome, Foolish Mortals] | BLOCKED | Mansion identity/location and the explicitly missing vindicator/evoker spawn supply are unresolved. |
| dark_forrest.q03 | Defeat the Pillager and Illusioner bosses ×5 [Are You Watching Closely?] | BLOCKED | Pillager/Illusioner boss IDs, completion adapter and whether five each or five combined are unspecified. |
| dark_forrest.q04 | Kill 20 vexes - [Shadow Plague] | CONFIGURED | q04 |
| dark_forrest.q05 | Place 200 torches in the forest - [Knights of the Dawn] | CONFIGURED | q05 |
| dark_forrest.q06 | Kill a mob while your entire inventory is filled with wooden swords (sharpness one) - [Quantity over quality / Mass Production] | CONFIGURED | q06. Every one of the 36 storage/hotbar slots must hold a wooden sword with exactly Sharpness I at the killing event; other enchantments are allowed. Armor/offhand are not inventory storage. |
| dark_forrest.q07 | Write a 42-word book and quill and read it to a villager - [Is that Shakespeare?] | BLOCKED | Define word counting and read-to-villager action. Vanilla has no read-aloud completion event; requires explicit interaction adapter. |
| warm_ocean.q01 | Catch 300 fish, collect 64 sea pickles, kill 100 drowned [The Old Man and the Sea] | BLOCKED | Existing fishing updater is disabled pending authoritative custom loot semantics; do not substitute possession or duplicate fishing counters. Non-fishing parts are supported by existing skill/INVENTORY/ITEM_CRAFT checks. |
| warm_ocean.q02 | Fish up 8 nautilus shells, obtain a Heart of the Sea [Heart of the Ocean] | BLOCKED | Existing fishing updater is disabled pending authoritative custom loot semantics; do not substitute possession or duplicate fishing counters. Non-fishing parts are supported by existing skill/INVENTORY/ITEM_CRAFT checks. |
| warm_ocean.q03 | Catch 200 tropical fish, 100 pufferfish, craft a conduit [] | BLOCKED | Existing fishing updater is disabled pending authoritative custom loot semantics; do not substitute possession or duplicate fishing counters. Non-fishing parts are supported by existing skill/INVENTORY/ITEM_CRAFT checks. |
| warm_ocean.q04 | Catch 10 different tropical fish variants - [Finding Nemo] | BLOCKED | Define bucket-catching versus rod fishing. Vanilla tropical-fish items do not retain live entity pattern/color variants; requires fish-variant capture source. |
| warm_ocean.q05 | Grow coral with bone meal and place 200 coral blocks - [Green Thumb] | BLOCKED | Vanilla bone meal does not grow coral in arbitrary locations. Needs intended coral-growth feature and successful-growth attribution, plus block placement. |
| warm_ocean.q06 | Activate a conduit with the full 16-block frame - [Spirit Oasis] | BLOCKED | A full conduit frame is 42 blocks; 16 is the minimum active frame. Resolve the contradictory target and provide activation/structure adapter. |
| warm_ocean.q07 | Hand 42 fish to a villager - [So Long, and Thanks for All the Fish] | BLOCKED | Hand fish must be defined as trade, item drop, or custom interaction. Vanilla villagers do not accept arbitrary fish handoffs. |
| icy_peaks.q01 | Mine 32 emerald ore, obtain 2 goat horns [] | CONFIGURED | q01.part1, q01.part2. Both emerald ore variants count; two horns may have the same instrument. Title left descriptive. |
| icy_peaks.q02 | Apply 5 different armor trims at a smithing table - [Dressed to Kill] | BLOCKED | Requires verified successful smithing extraction with trim metadata and five distinct trim patterns; click attempts/possession are not enough. |
| icy_peaks.q03 | Reach the highest block in the region - [Top of the World] | BLOCKED | Define highest block of original terrain versus player builds, and eligible dimensions/height; needs a bounded map-height target. |
| icy_peaks.q04 | Craft an anvil and a smithing table, earn 8,000 XP [Forged in Fire] | BLOCKED | Craft checks supported; custom earned-XP paths need verification before claiming all 8000 XP sources. |
| icy_peaks.q05 | Walk/run 2000 blocks on ice [Walking on thin ice] | CONFIGURED | q05 |
| icy_peaks.q06 | Ride the boat on blue ice - [Supersonic] | BLOCKED | Travel amount/duration is unspecified. DISTANCE supports boat vehicle and BLUE_ICE surface once a threshold is chosen. |
| mountain.q01 | Mine 200 diamond ore, 2,000 deepslate | CONFIGURED | q01.part1, q01.part2 |
| mountain.q02 | kill 300 zombies and 300 skeletons [The Forsaken] | CONFIGURED | q02.part1, q02.part2 |
| mountain.q03 | Ride a pig (other mountable mob) from a cliff so it dies - [When pigs fly] | BLOCKED | Needs previous-rider/death cause linkage and definition of cliff/fatal fall; proximity or unrelated pig deaths must not count. |
| mountain.q04 | Get down to half a heart after fall damage (twice) - [Livin’on d’edge] | CONFIGURED | q04 |
| mountain.q05 | Place a diamond block to exactly coordinates 42 42 42 - [Deja vu?] | CONFIGURED | q05. Absolute member-planet coordinates; target must be accessible under current border. |
| mountain.q06 | Defeat then befriend the dragon [Dragon of the West] | BLOCKED | Dragon boss/friendship integration and ordered defeat-then-befriend conditions are missing. |
| open.q01 | Visit all regions in one minecraft day - [Around the World in 80 Chunks] | BLOCKED | Open-quest destination and rolling versus calendar Minecraft-day window are unspecified; requires timed distinct-region session. |
| open.q02 | Complete all the “42” labeled quests - [The Answer to the Ultimate Question of Life, the Universe and Everything] | BLOCKED | Open-quest destination and complete canonical 42-tagged set are unspecified; several prerequisite quests remain blocked. PROGRESSION can reference completed stable quest-part IDs once the set is defined. |
| open.q03 | Complete a dungeon without any melee weapons on you [Sharpshooter] | BLOCKED | Open-quest destination, dungeon IDs and full-run lifecycle/equipment/effect invariants are missing; cannot infer entire-run compliance from completion-time state. |
| open.q04 | Complete a dungeon without any weapons on you (sword, axe, mace, spear, bow, crossbow, trident) [Fear is the mind-killer] | BLOCKED | Open-quest destination, dungeon IDs and full-run lifecycle/equipment/effect invariants are missing; cannot infer entire-run compliance from completion-time state. |
| open.q05 | Complete all dungeons without any melee weapons on you (sword, axe, mace, spear) [In the bow we trust] | BLOCKED | Open-quest destination, dungeon IDs and full-run lifecycle/equipment/effect invariants are missing; cannot infer entire-run compliance from completion-time state. |
| open.q06 | Complete a dungeon without wearing armor (Light on your feet) | BLOCKED | Open-quest destination, dungeon IDs and full-run lifecycle/equipment/effect invariants are missing; cannot infer entire-run compliance from completion-time state. |
| open.q07 | Complete all dungeons without wearing armor - [The glass canon] | BLOCKED | Open-quest destination, dungeon IDs and full-run lifecycle/equipment/effect invariants are missing; cannot infer entire-run compliance from completion-time state. |
| open.q08 | Complete a dungeon while being on “Poison” effect the entire time - [No more cactus juice] | BLOCKED | Open-quest destination, dungeon IDs and full-run lifecycle/equipment/effect invariants are missing; cannot infer entire-run compliance from completion-time state. |
