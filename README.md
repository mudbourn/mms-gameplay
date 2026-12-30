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
- Happy ghasts: faster when ridden, and faster again over 2 seconds of sprinting.
- Mounts: ridden just above walking speed. While the rider holds sprint they
  build up to a gallop over 5 seconds, with about half of it in the first second
  and the rest more and more gradually, and lose it within a second of letting go.
  Every mount steps up full blocks. They pass through wild leaves and
  bushes when ridden, but not through leaves a player placed. A second player can
  ride behind the first on a horse, donkey or mule.
- Gallop speeds in blocks per second: elephant 16.5, camel 17.5, horse 18 to
  20.5, llama 20, donkey 21, mule 22, strider on lava 23.5, zombie horse 24,
  skeleton horse 26.
- Four-legged mounts take slopes and stairs with care. They slow by up to a
  quarter going up and a third going down, turn to face straight up or down the
  slope unless the rider steers well away from it, and set their feet on each
  step on the way down. A single block barely matters. The Atlatitan climbs up to
  4 blocks at once and is neither slowed nor turned by slopes.
- The Atlatitan is too heavy to gallop. Holding sprint gives it a brisk walk
  instead, with steps up to half again as quick.
- A ridden Atlatitan's neck turns with its rider and no longer folds into its
  body.
- Mount storage: a chest adds 9 slots to a mule, 14 to a donkey, 18 to a llama,
  20 to a horse, 23 to a camel and 27 to an elephant.
- Llamas are steered by their rider. A donkey takes half fall damage. An elephant
  knocks mobs aside while it gallops. A strider can be tamed with warped fungus,
  is steered without a fungus on a stick once tamed, and keeps its rider from
  burning. Feeding a camel cactus makes the player its owner.
- Mounts stop at any solid block that would suffocate their rider, such as a low
  doorway or ceiling.
- Horses, donkeys, mules, undead horses, llamas and camels tilt with the ground
  under them. Each leg reaches for its own footing, the head stays closer to
  level, and the rider moves with the saddle. With its front over a deep drop, a
  mount rears up and paws at the air. Foals and other young stay flat.
- Undead horses: a skeleton horse can be tamed with bone meal and a zombie horse
  with raw meat, once nothing is riding it. The same food heals a tamed one,
  and claims a tamed one that has no owner, such as a skeleton trap horse.
  A skeleton horse floats about a block deep in water, but cannot run in it.
- Tame food: every tamed mount heals from the food that tames it, including
  elephants (cake) and the Alex's Caves mounts. Foods are listed per mob in
  `data/mms_gameplay/tags/item/tame_food/`.
- Copper golems: sort bundles and shulker boxes by their contents, keep taking
  the item they last carried, and work faster.
- Hang gliders: dyeable and special gliders that ride the air, with fire and
  lava updrafts, plus Wind in a Bottle for a burst of speed.
- Leads: with Horseman, a hitched mount keeps its lead in its slot when the lead
  breaks, and never drops a second one.
- Mount Whistle: calls every tamed mount its user owns and has named, from any
  distance in the same dimension, even when the mount is in an unloaded area. A
  mount in another dimension stays there. Mounts arrive in front of the player,
  or beside them if there is no room ahead, and a call that brings no mount
  costs no durability. With more than one mount it opens a list
  to call one or all of them, and using it while sneaking skips the list. It has
  300 uses and cannot be used inside dungeons.
- Bestiary: a tab on the edge of the survival and creative inventories opens a list
  of every mob with a 3D model. Looking at a mob or dying to it adds its name,
  and killing one fills in its stats, habitats and drops. Passive mobs are filled
  in on sight. Discovering 10, 50, 100, 200 and 300 mobs each earn an
  advancement in the Progression tab. Creative mode shows every entry in full, with its mob id.
  The vanilla recipe book is gone from every screen, and recipes no longer unlock
  or show a notice unless the `limited_crafting` game rule is on.
- Advancements: six tabs in place of one or more per mod. Goals the player
  cannot reach yet stay hidden until they open the way.
- Combat classes: a new player picks offensive warrior, defensive warrior, bard,
  priest, paladin or wizard, then a weapon or school. Priests and
  wizards also choose a wand or a staff. The pick gives a starter
  kit once and a small buff while fighting the way the class fights. It is
  separate from the Origins profession. `/combatclass` shows the pick and the
  gear to work towards, and operators clear it with `/combatclass reset`.
- Class labels: weapons, armor, shields, runes, pouches, spell books and scrolls
  name the classes that use them in their tooltip.
- Stonecutters: standing on one hurts, except for villagers. Many more blocks
  can be cut.
- Recipes: craftable chainmail armor, iron chains from nuggets, and a few
  workbench recipes that accept any crafting table.

`/mmswater` is a client command that shows the current acting on the player.

## Build

```bash
./gradlew build
```

## Credits

- The hang gliders and Wind in a Bottle are ported from
  [Glideaway](https://github.com/Patbox/GlideAway) by Patbox, with changes, and
  are licensed under the LGPL 3.0.
- Hang glider sounds: [Cloth Flaps](https://freesound.org/people/Sauron974/sounds/188733/)
  by Sauron974.
- Wind sounds: [Wind_Howling_NIghttime.aif](https://freesound.org/people/Dynamicell/sounds/17553/)
  by Dynamicell.

Licenses of the mods these features are based on are in
`src/main/resources/licenses/`.
