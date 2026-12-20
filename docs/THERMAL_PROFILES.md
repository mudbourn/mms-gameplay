# Mob thermal profiles

Every modded mob in the pack, with the thermal profile it should have under
Frostiful and Scorchful. Both mods run on Thermoo.

## How Thermoo treats mobs now

- Biome temperature reaches players only. Frostiful's environment freezing and
  Scorchful's environment heating both skip mobs.
- Mobs still change temperature from active sources: fire, lava, hot floors,
  sun lichen, powder snow, icicles, glacial arrows, the frost wand, freezing
  wind and the Frostologer's blizzard.
- At a temperature scale of -0.99 or lower any mob takes freeze damage. At 0.99
  or higher it takes heat damage.
- The levers per mob:
  - Tags `thermoo:cold_immune`, `thermoo:heat_immune`,
    `thermoo:benefits_from_cold` and `thermoo:benefits_from_heat`.
  - Attributes `thermoo:frost_resistance`, `thermoo:heat_resistance`,
    `thermoo:environment_frost_resistance`,
    `thermoo:environment_heat_resistance`, `thermoo:min_temperature` and
    `thermoo:max_temperature`.
  - Temperature statuses, which are data driven and accept an entity tag.
    Scorchful's strider status (regeneration and +6 armor when hot) and
    Frostiful's Frostologer status (resistance and strength when cold) are the
    models for native buffs.
- Already tagged: blaze, magma cube, strider, snow golem, Frostologer,
  Chillager, Biter, husk, camel, wither skeleton, ghast, warden, wither, ender
  dragon and the `c:bosses` tag. Wolves pant in heat.

## Profiles

| Code | Name | Setup |
|---|---|---|
| FN | Frost native | `cold_immune`, `benefits_from_cold`, buffed while cold |
| CH | Cold hardy | environment frost resistance 1.0, frost resistance 0.25 |
| N | Neutral | defaults |
| WH | Warm hardy | environment heat resistance 1.0, heat resistance 0.25 |
| HN | Heat native | `heat_immune`, `benefits_from_heat`, buffed while hot |
| HI | Heat immune | `heat_immune` only |
| IN | Inert | `cold_immune` and `heat_immune` |
| -h | Heat fragile | heat resistance -0.5, added to another code |
| -c | Cold fragile | frost resistance -0.5, added to another code |

## Areas

Profiles only mean something in a place if mobs feel that place. mms-gameplay
adds a mob environment tick:

- Every 20 ticks, for mobs within 64 blocks of a player, ask Thermoo's
  environment lookup for the temperature at the mob, the same lookup players
  get.
- Scale the change by the mob's environment resistances, so CH ignores snowy
  biomes, WH ignores deserts, and IN, FN in the cold and HN in the heat ignore
  their own climate.
- Cap the environment at a scale of -0.75 and 0.75. A mob out of its climate
  slows and weakens through a status, but only active sources push it into
  damage.
- The places that matter most:
  - Snowy biomes, Frostiful's freezing climate and the Ice Caves: FN gets its
    buff, -c and WH mobs slow down.
  - Deserts, badlands and Scorchful's scorching climate: HN gets its buff, -h,
    CH and FN mobs slow down.
  - The Nether: everything not HN, HI or IN heats up.
  - The End and Aerial Hell heights: cold climate, so CH matters.
  - Water: soaking already cools mobs, which -h mobs feel twice.

## Index

### Alex's Caves

| Mob | Profile | Mob | Profile |
|---|---|---|---|
| Atlatitan | WH | Luxtructosaurus | HN |
| Boundroid | IN | Magnetron | IN |
| Brainiac | N | Mine Guardian | IN |
| Candicorn | N | Notor | IN |
| Caniac | N | Nucleeper | IN |
| Caramel Cube | N-h | Radgill | N |
| Corrodent | N | Raycat | N |
| Deep One | CH | Relicheirus | WH |
| Deep One Knight | CH | Sea Pig | CH |
| Deep One Mage | CH | Subterranodon | WH |
| Ferrouslime | IN | Sweetish Fish | N-h |
| Forsaken | N | Teletor | N |
| Gammaroach | N | Tremorsaurus | WH |
| Gingerbread Man | N-h | Tremorzilla | IN |
| Gloomoth | N | Trilocaris | CH |
| Gossamer Worm | CH | Tripodfish | CH |
| Grottoceratops | WH | Underzealot | N |
| Gum Worm | N | Vallumraptor | WH |
| Gumbeeper | N | Vesper | N |
| Gummy Bear | N-h | Watcher | IN |
| Hullbreaker | CH | Lanternfish | CH |
| Licowitch | N | | |

Abyssal Chasm mobs live in deep cold water (CH). Primordial Caves are a warm
jungle (WH). Candy melts (-h). Machines and Magnetic Caves mobs are IN.

### Aerial Hell

| Mob | Profile | Mob | Profile |
|---|---|---|---|
| Chained God | IN | Mud Soldier | N |
| Chest mimics (all four) | IN | Mummy | HI |
| Cortinarius Cow | N | Sandy Sheep | WH |
| Crystal Caterpillar | CH | Shadow Automaton | IN |
| Crystal Golem | IN | Shadow Flying Skull | IN |
| Crystal Slime | CH | Shadow Spider | N |
| Crystal Spider | CH | Shadow Troll | N |
| Electro Spirit | IN | Shroomboom | N |
| Evil Cow | N | Slime Pirate, Ninja Pirate | N |
| Fat Phantom | N | Ghost Slime Pirates | IN |
| Fire Spirit | HN | Stellar Boar | CH |
| Flying Jellyfish | N | Stellar Chicken | CH |
| Forest Caterpillar | N-c | Stellar Ent | IN |
| Gliding Turtle | N | Stellar Stone Automaton | IN |
| Hell Spider | WH | Torn Spirit | IN |
| Ice Spirit | FN | Venomous Snake | WH-c |
| Kodama | IN | Verdigris Zombie | N |
| Lilith | IN | Worm | N |
| Lunar Priest | IN | Mud Golem | IN |
| Mud Cycle Mage | IN | | |

### Friends and Foes, Nekoma's Fixed

The F&F Moobloom, Wildfire and Iceologer are disabled.

| Mob | Profile | Mob | Profile |
|---|---|---|---|
| Barnacle | CH | Rascal | N |
| Copper Golem | IN | Tuff Golem | IN |
| Crab | WH | Derelict | N |
| Glare | N | Drenched | CH-h |
| Illusioner | N | Moobloom | N |
| Mauler | WH | Rime | FN-h |
| Penguin | CH-h | Suspicious Spider | N |
| Termite | WH | Wildfire | HN-c |

### Frostiful

Chillager and Biter are already cold immune, and the Frostologer benefits from
cold. All three gain -h.

### mms-dungeons

Fangs n Claws:

| Mob | Profile | Mob | Profile |
|---|---|---|---|
| Cave Ogre | N | Imp | HN |
| Dart Goblin | N | Mimic | IN |
| Desert Scorpion | WH | Nether Scorpion | HN |
| Evil Bat | N | Nightmare Horse | HI |
| Fire Ghost | HN | Ogre | N |
| Frost Scorpion | FN-h | Owlbear | CH |
| Ghost | IN | Purple Worm | N |
| Goblin | N | Scorpion | N |
| Golem | IN | Shrike | N |
| Hell Ogre | HN | Silver Skeleton | N |
| Horse Bat | N | Skeleton Horse | N |
| Hyena | WH | Werewolf | CH |
| Ice Golem | FN-h | Wild Wolf | CH |
| | | Zombie Horse | N |

Babies share their adult's profile.

Knight Quest: Ghosty and Samhain are IN. Lizzy and Momma Lizzy are WH-c.
Netherman is HN. Bad Patch, Eld Bomb, Eld Knight, Fallen Knight, Gremlin,
Ratman and Swampman are N.

Kobolds: all N, except the Witherbold, which is HI.

Luminous Monsters: Icy Skeleton and Icy Zombie are FN-h. Savanna Skeleton and
Savanna Zombie are WH. Crimson Walker is HI. Cherry, Dark Oak, Hollow, Miner,
Revenant, Sunken and Swamp variants are N.

Orpiment: Wisp and Wraith are IN. Tar Cube is WH. Craw and Sap are N.

mms_dungeons: Bandit, Dark Guildsman, Mercenary and Human are N.

Dungeons and Taverns: both Sealing Ghasts are HI. The Chicken Jockey Zombie is N.

### Mutant Monsters

Mutant Snow Golem is FN-h. Endersoul Clone is IN. Mutant Creeper, Creeper
Minion, Mutant Enderman, Mutant Skeleton, Mutant Zombie and Spider Pig are N.

### Nether Descent

Pendorite Blaze and Soul Blaze are HN-c. Soul Ghast is HI. Hornet is WH.

### Underground Worlds

| Mob | Profile | Mob | Profile |
|---|---|---|---|
| Abyssal Guardian | CH | Icy Creeper | FN-h |
| Black Recluse | N | Jungle Bee | N-c |
| Frozen Zombie | FN-h | Jungle Zombie | WH |
| Glow Bogged | N | Spider Hatchling | N |
| | | Wrapped | HI |

### Useless Reptile

Magmamuncher is HN. Swamp Wyvern is WH. Lightning Chaser, Moleclaw and River
Pikehorn are N.

### Variants and Ventures

Gelid is FN-h. Murk, Thicket and Verdant are N.

### Smaller mods

- Enderscape: Rubblemite is IN. Drifter and Rustle are CH.
- Fish of Thieves: Devilfish is WH. The other nine fish are N.
- Oh The Biomes We've Gone: Pumpkin Warden is IN. Man O' War and Oddion are N.
- Take's a Pillage: Clay Golem is IN. Archer, Legioner and Skirmisher are N.
- Direbats, Guard Villagers: N.
- mms-origins: the Grovekeeper is N-c.

### Naturalist

Checked against naturalist-2.0.7-fabric-26.3.

- CH: bear, black_bear, deer, boar, turkey.
- CH-h: mammoth.
- WH-c: lion, tiger, zebra, giraffe, elephant, rhino, hippo, vulture, ostrich,
  alligator, komodo_dragon, lizard, snake, tortoise, desert_scorpion,
  jungle_scorpion, capybara.
- N-c: butterfly, caterpillar, firefly, dragonfly, ant.
- N: duck, snail, bird, hedgehog, mole, rat, crab, clam, the fish, sharks,
  rays, whales and jellyfish.

### Vanilla gaps

Polar bear, stray, goat and llama are CH. Parrot, ocelot and armadillo are N-c.
Iron golem and shulker are IN. Wolves keep their panting.
