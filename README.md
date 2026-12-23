# MMS Gameplay

Survival and progression changes for MMSLive on Minecraft 26.3 (Fabric, Java
25). Install it on the server and every client. When MMS Tweaks is also
installed it must be 0.2.6 or newer, because older versions carry the same
features.

## Features

- Anvils: no "Too Expensive" limit, and a rename on its own costs one level.
  Anvils and enchanting tables take the same amount of experience no matter how
  many levels the player has saved above the requirement.
- Water: swimming is 15% faster. Currents speed up players and boats that move
  with them, and carry the ones that stay still.
- Happy ghasts: faster when ridden, and faster again while the rider sprints.
- Horses, donkeys and mules: ridden just above walking speed, and at their full
  speed while the rider holds sprint. They pass through wild leaves and bushes
  when ridden, but not through leaves a player placed. A second player can ride
  behind the first.
- Mounts stop at any solid block that would suffocate their rider, such as a low
  doorway or ceiling.
- Undead horses: a skeleton horse can be tamed with bone meal and a zombie horse
  with raw meat, once nothing is riding it. The same food heals a tamed one,
  and claims a tamed one that has no owner, such as a skeleton trap horse.
- Tame food: every tamed mount heals from the food that tames it, including
  elephants (cake) and the Alex's Caves mounts. Foods are listed per mob in
  `data/mms_gameplay/tags/item/tame_food/`.
- Copper golems: sort bundles and shulker boxes by their contents, keep taking
  the item they last carried, and work faster.
- Hang gliders: dyeable and special gliders that ride the air, with fire and
  lava updrafts, plus Wind in a Bottle for a burst of speed.
- Mount Whistle: calls every tamed mount its user owns and has named, from any
  distance in the same dimension, even when the mount is in an unloaded area. A
  mount in another dimension stays there. It has 300 uses and cannot be used
  inside dungeons.
- Bestiary: a tab on the edge of the survival and creative inventories opens a list
  of every mob with a 3D model. Looking at a mob or dying to it adds its name,
  and killing one fills in its stats, habitats and drops. Passive mobs are filled
  in on sight. Discovering 10, 50, 100, 200 and 300 mobs each earn an
  advancement in the Progression tab. Creative mode shows every entry in full, with its mob id.
  The vanilla recipe book is gone from every screen, and recipes no longer unlock
  or show a notice unless the `limited_crafting` game rule is on.
- Advancements: six tabs in place of one or more per mod. Goals the player
  cannot reach yet stay hidden until they open the way.
- Stonecutters: standing on one hurts, except for villagers. Many more blocks
  can be cut.
- Recipes: craftable chainmail armor, iron chains from nuggets, and a few
  workbench recipes that accept any crafting table.

`/mmswater` is a client command that shows the current acting on the player.

## Build

```bash
./gradlew build
```

Licenses of the mods these features are based on are in
`src/main/resources/licenses/`.
