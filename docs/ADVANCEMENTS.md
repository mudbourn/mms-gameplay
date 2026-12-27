# Advancement restructure

Status: built. The filter, the vanilla fold, the rewrites and the new
advancements are in. The rows still missing are under
[Left out](#left-out), and the open questions are at the end.

The pack showed 31 advancement tabs before this: 5 vanilla and 26 from mods. Many
modded advancements fire almost by themselves (a root that names the mod, a
basic item on day one). This replaces all of that with six tabs.

## The six tabs

| Tab | What it holds |
|---|---|
| Progression | Vanilla, folded in, plus dimensions, biomes, structures and bosses from mods |
| Jobs | Picking a job, levelling it and using its perks |
| Origin | How to use the player's origin |
| Cooking | Farmer's Delight and its add-ons, brewing and fishing |
| Combat | Weapons, armour, spells, focus, killstreaks, dying, downed and revive |
| Tools and Technology | Metro, railways, glider, gadgets, machines, furniture, survival gear |

There is no tab for the pack's own features. Each one sits in the tab its
theme belongs to, next to the modded ones.

## How it is built

All of it lives in mms-gameplay.

1. **Filter.** A mixin on the server advancement loader drops every advancement
   from a mod namespace unless it is on the allow list. Vanilla stays. This
   handles about 660 files without overriding each one, and survives mod
   updates.
2. **Layout file.** `data/mms_gameplay/advancement_layout.json` lists each kept
   advancement with its new parent. The loader rewrites parents from it. This
   matters because a dropped parent would otherwise turn its children into new
   roots, which makes new tabs. An empty value keeps the current parent, `-`
   makes a hidden helper a root, and `x` drops an id in a passthrough
   namespace (Bountiful Fish puts its advancements under `minecraft`).
   Advancements with no display always pass, so recipe unlocks and hidden
   helpers keep working.
3. **Rewrites.** A kept advancement that needs new text or criteria gets an
   override JSON in mms-gameplay, plus lang keys in the caption-style
   resource pack.
4. **New advancements.** Written in mms-gameplay. Custom triggers live in the
   mod that owns the feature, registered the way `GlideStats` registers
   `fly_with_glider`.
5. **Tab roots.** Six new roots under `mms_gameplay:<tab>/root`, each with its
   own icon and background.

### Vanilla rows that take modded content

Vanilla lists mobs, fish, crops and gear by name, so modded ones do not count.
These rows are rewritten:

| Row | What counts now |
|---|---|
| Monster Hunter | Any mob the bestiary calls hostile |
| Monsters Hunted | 40 kinds of hostile mob, read from the kill stats |
| Two by Two | 25 kinds of animal, kept in the `bred_animals` attachment |
| Crafting a New Look | Any smithing trim recipe |
| Fishy Business | `#c:foods/raw_fish` |
| Tactical Fishing | `#mms_gameplay:creature_buckets` |
| A Seedy Place | `#mms_gameplay:planted_crops` |
| Take Aim | `#mms_gameplay:ranged_shots`, or damage in `#mms_gameplay:dark_arrows` for the Dreadbow |
| Ol' Betsy, Arbalistic, Two Birds, One Arrow | `#mms_gameplay:crossbows` |
| Over-Overkill | `#mms_gameplay:smash_weapons` |

`KindCounts` grants the first four. The goals are the number of `kind_`
criteria in each JSON. Counts are read again on join, so earlier kills and
vanilla animals already bred still count. `#mms_gameplay:bestiary/monsters`
adds the neutral mobs that vanilla counts as monsters.

Who's the Pillager Now? is cut, because the crossbow had more rows than every
other ranged weapon together.

A Balanced Diet and Adventuring Time stay vanilla, and their text says so.

### Folding vanilla into Progression

Done in the layout file, no JSON overrides. The story root keeps its JSON and
is retitled "Progression" through its lang key.

- `minecraft:story/root` becomes the Progression root.
- `minecraft:nether/root` gets parent `story/enter_the_nether`.
- `minecraft:end/root` gets parent `story/enter_the_end`.
- `minecraft:adventure/root` and `minecraft:husbandry/root` get parent
  `story/root`.

Modded exploration hangs off the matching vanilla node: Nether Descent under
`nether/root`, Enderscape under `end/root`, BWG under `adventure/root`.
Alex's Caves and Aerial Hell can only be reached through the dungeons, so both
hang off `mms_gameplay:enter_dungeon` ("Off the Map"), which is earned by
entering the dungeon dimension.

The dungeon rows under `mms_gameplay:dungeons/` start at Notice Board, beside
that entry. They are earned through the `mms_dungeons:milestone` trigger, and
First Clear gives a Locator.

### Bite-sized branches

No row opens more than six others. Roots open five or fewer, because every
root is earned on the first tick. Two rows are exceptions on paper. The Origin
root has a branch per origin, but a player only sees their own. "Now Hiring"
has a row per job, but a player only sees rows for the jobs they hold.

Finishing a row reveals only the rows directly under it. Vanilla reveals two
levels, which opened whole branches at once. `AdvancementReveal` cuts it to
one. A row earned early still shows, along with the rows that lead to it.

This also hides places the player has not reached. Alex's Caves gear sits
under the biome it comes from, and Aerial Hell gear under the dungeon or boss
that opens it, so neither appears in Combat or Tools and Technology.

A new row goes under the closest row that teaches the step before it. If that
row already has six children, nest further down.

## Sorting the 667 modded advancements

Every one has a verdict in `advancement_verdicts.tsv` (id, title, verdict, tab,
note).

| Verdict | Count | Meaning |
|---|---|---|
| keep | 234 | Moves to a tab unchanged |
| rewrite | 71 | Worth teaching, needs new text, criteria or target |
| cut | 318 | Filler, duplicate, joke grind or restricted item |
| technical | 44 | Hidden helpers, left for their mod to use |

The TSV still uses the old tab names, and `advancement_layout.json` has the
final say on where a row sits. Its `discovery` rows split between
Combat (weapons, armour, spells) and Tools and Technology (gadgets, machines,
furniture). Creature taming moves to Progression, next to the biomes those
creatures live in. Its `mms` row (Into the Skies) goes to Tools and
Technology.

Largest cuts:

- Skniro Furniture: 44 single "obtain this furniture" rows.
- Alex's Caves: about 70 food, joke and trivial kill rows. The ones that teach
  a mechanic (cave maps and tablets, Deep One reputation, the abyssal altar,
  submarine repair, magnets, the nuclear furnace) were checked by hand and
  kept.
- Dungeons and Taverns: 13 near-identical librarian trades, replaced by one
  rewritten `bookworm`, and minor structure finds covered by aggregate ones.
- All mod-name roots and the 8 "You chose X" origin roots.

Restricted items:

- Expanded Weaponry's 3 vanilla overrides (`netherite_armor`, `obtain_armor`,
  `shiny_gear`) are dropped so vanilla's own versions return.
- `weaponsexpanded:weapons_expanded` is cut. It needs glaives, greatswords,
  hammers and hatchets, which mms-weapons replaces.
- `diamond_weapon` and `netherite_weapon` are retargeted to mms-weapons tiers.
- `aerialhell:classic/obtain_arsonist_stuff` is renamed to Phoenix.
- Useless Reptile's vortex horn rows need a check against
  unstable-recipe-embargo.

## New advancements to write

### Jobs (all new)

- Pick a job. Granted from the class origin with `origins:grant_advancement`,
  the way mms-origins already does its tutorials.
- Reach level 5, 15 and 30 in any job. Fired from mms-jobs
  `JobLevelUpMessageMixin`, which already sees the job and level.
- One perk lesson per job: vein breaking (miner), timber yield (lumberjack),
  harvest (farmer), wrench (smith), backstab (rogue), bartering (merchant),
  travel then haggling (explorer), grindstone extraction (alchemist).
  `JobAdvancements` in mms-jobs names the job of each row, and
  `PlayerAdvancementsJobsMixin` hides the rows of jobs the player does not
  hold. Finished rows come back without a toast when the job does.
- Respec once.

### Combat

Focus, from mms-weapons. `Focus.spend` wraps all three skills:

- Use a focus skill 1, 50 and 500 times.
- Use each skill once: Barrage, Whirlwind and the stun shockwave.
- Saved by focus: use a focus skill below 20% health and survive 5 seconds.
  New logic, nothing like it exists.

Killstreaks, from mms-combat `StreakManager`, which counts player kills per
life and gives a crate at each tier:

- Reach a 3, 5 and 10 kill streak.
- Open your first killstreak crate.
- End someone else's streak of 5 or more.

Dying. A small trigger on player death reads the vanilla deaths stat:

- First death.
- 10, 50 and 100 deaths.
- Bleed out while downed.

Downed and revive, from mms-tweaks and mms-combat:

- Survive being downed, revive a teammate, self revive, and carry a downed
  player to safety (`DownedCarry`).
- Be revived by a healing spell (`SpellRevive`).

Moves and gear:

- Dodge a hit with a combat roll, shield ram a mob, throw a sickle, use a
  chainlink weapon, do a mace smash, break a guard with a shield breaker,
  throw a spear.
- Craft a full heavy armour set. Plain `inventory_changed`, no code.
- Get a shield upgrade. Block a full hit with a kite shield.
- Shoot a mob from over 30 blocks while crawling, with a longbow. Tag the
  arrow in `LongbowVelocityMixin`, check on hit.
- Land a headshot (`HeadshotBoxes.hurtAsHeadshot`). Get a crossbow kill past
  50 blocks.
- Kill a mob with a bow or longbow past 50 blocks. Kill a mob with a slingshot.
  Hit a mob with a blowgun dart. All three sit under Take Aim, which is now at
  the six-row limit.
- Cast a spell from each school once. Choose a Paladins or Wizards path. Cast
  from a tome-caster melee weapon.
- Deal 100 damage to the training dummy in one combo.

### Funny numbers (hidden)

The cod jingle's quip "You survived %s rounds." shows `NightsSurvived`. The
jingle and quip are picked on the client, so when the card shows `cod.0` the
client sends the night count to the server. The server checks it against its
own count, read at the moment of death before the reset, and awards:

- **Funny Number** (challenge) at 67 or 69 nights.
- **Unfunny Number** at 68 nights. Description along the lines of "68. Wedged
  between two jokes, and somehow nobody ever made it one."

A modified client could fake which quip it saw but not the number.

### Tools and Technology

- Board a metro service. Hook: `MetroCarEntity.interact`.
- Ride 1 km, 10 km and 100 km in total. New stat, counted per passenger in
  `Consist.tickRunning`.
- Visit 10 different stations. Hook: `Consist.arriveAt`.
- Build a personal railway with 3 stops. Needs a placer UUID on stations,
  which nothing records yet, then a check through `StationIndex.stationsOnLine`.
- Into the Skies (kept), glide 1 km, and boost the glider with a firework.
- Useless Reptile's dragon flute.
- Last a night in a cold biome with Frostiful gear. Cool off in a desert with
  Scorchful.
- Fill a 9-slot bundle. Craft at the Superior Stonecutter.
- Furniture: one or two rewritten collector rows replace the 44 single-item
  ones.

### Origin

The 51 mms-origins tutorials are already the right idea. Re-parent the 26
kept rows under one Origin root, one branch per origin. Origins with no
tutorials yet (piglin, floran, fairy, human) need new ones.

A player sees only their own origin's branch. With no origin chosen, only the
root shows. mms-origins hides the other branches on the server and updates the
tab when the origin changes. Finished rows are kept and come back, without
toasts, if the player returns to that origin.

Origin powers can still name a row the filter removed. mms-origins skips those
grants, so ship it with or before mms-gameplay.

### Cooking

The tab branches by how the food is made:

- **Packed Lunch** (craft a food): sandwiches, rolls, feasts and "cook or craft
  10 different foods".
- **Something Warm** (take food from a furnace or smoker): smoker, campfire,
  cooking pot, skillet, and the keg for drinks and cheese.
- **Hunt and Gather** (craft a knife): crops, straw, compost, ham and the
  cutting board.
- **Fishy Business** (catch a fish): crates and relics, special fish and the
  Fish of Thieves collections.

`DishBook` grants Packed Lunch, Something Warm and the smoker row from the menu
the food was taken from.

### Left out

- **Personal railway with 3 stops.** Stations do not record who placed them.
- **Paladins or Wizards path.** No row was written for choosing one.
- **Dragon bond (beastmaster).** The one job without a perk row.
- **Superior Stonecutter.** No row was written for crafting at it.
- **Scorchful cooling and furniture.** Rows kept from the mods already cover
  these, so they got no new ones.

## Open questions

- Tab order is load order. The six roots may need a forced order.
- Calls the sorter was unsure of: the Fish of Thieves collector set (which duplicates to keep), and Dungeons and
  Taverns `find_illager_mansion` (duplicates vanilla's mansion).
