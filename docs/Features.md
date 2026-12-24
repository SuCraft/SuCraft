# Features

This is a list of all features that are currently included, and are supposed to be working,
in this repository.

## Custom content

The server contains plenty of custom content, including [custom blocks](#new-blocks) and [items](#new-items).
To use all of these blocks and items fully,
the [Spoutcraft client mod](https://modrinth.com/mod/spout-client) is needed.
However, vanilla clients can also join. They will be able to enjoy all vanilla content fully.
Custom content is available to a limited degree: currently most full-sized blocks and a few other blocks
work with the resource pack. Incompatible blocks and items are shown as their closest vanilla equivalent.

## Changes to blocks

### Barrier

Barrier blocks can be crafted from 1 diamond and 8 red wool.
They can be broken while holding another barrier block.

### Blockcutter

The stonecutter has been renamed to the blockcutter,
because it can now cut all blocks into their shapes, including wood.

### Block breaking

Unbreakable block exploits (to break bedrock or end portal frames) are patched.
That means bedrock and end portal frames cannot be broken in any way.

### Block duplication

Slime block and coral-based duplicators work, including TNT and rails.
End portal-based duplicators do not work.

### Bundle

Bundles can be un-dyed in a crafting table with ice or a water bucket.

### Campfires

Campfires always drop themselves.

### Candle

Candles can be re-dyed in a crafting table.
Candles can be un-dyed in a crafting table with ice or a water bucket.

### Chests

Chests can be crafted directly from 8 logs.
Trapped chests can be crafted from 8 planks with a tripwire hook in the middle.

### Clay

Clay blocks can be crafted into 4 clay balls.

### Clay bricks

Clay bricks can be crafted into 4 brick items.

### Concrete

Concrete and concrete powder can be re-dyed in a crafting table.

### Copper

Copper grates, cut copper and chiseled copper and be cut into each other using a [blockcutter](#blockcutter).
Crafting copper grates or cut copper using the crafting tables yields an amount of 16.

### Coral

Coral blocks can be crafted from 2x2 of their respective coral (fan).

### Correct tool

Some blocks need a specific type of tool (usually a pickaxe) or a minimum tier (like at least iron)
to drop any items or experience.
To prevent accidents, these requirements are relaxed for some blocks.

The type requirement has been removed from the following blocks:

* Ancient debris
* Anvil
* Blast furnace
* Block of coal
* Block of copper
* Block of diamond
* Block of emerald
* Block of gold
* Block of iron
* Block of lapis lazuli
* Block of netherite
* Block of raw copper
* Block of raw gold
* Block of raw iron
* Block of redstone
* [Blockcutter](#blockcutter)
* Bone block
* Cauldron
* Chiseled copper
* Copper bars
* Copper bulb
* Copper chain
* Copper chest
* Copper grate
* Copper trapdoor
* Coral
* Coral block
* Coral fan
* Cut copper
* Dispenser
* Dropper
* Enchanting table
* Furnace
* Grindstone
* Hopper
* Iron bars
* Iron chain
* Iron trapdoor
* Lightning rod
* Lodestone
* Observer
* Petrified oak slab
* Respawn anchor
* Smoker
* Spawner

The tier requirement has been removed from the following blocks:

* Block of netherite
* Anything made from copper, except ore
* Crafter
* Anything made from diamond, except ore
* Anything made from emerald, except ore
* Anything made from gold, except ore
* Anything made from iron, except ore
* Respawn anchor

### Crops

Crops are not trampled by players or mobs.

### Dispenser

Dispensers can be crafted from droppers, by adding a bow or surrounding them with the bow recipe.

Dispensers can light nether portals.

### Dragon egg

A dragon egg is spawned for every dragon death (not just the first).

### Ender chest

Ender chests always drop themselves.

### Glass

Glass (panes) always drop themselves.
They can be re-dyed in a crafting table.
Glass can be un-dyed in a crafting table with ice or a water bucket.

### Ice

Packed and blue ice always drop themselves.

### Ladders

Ladders do not beed a block behind them:
they can also be supported by a ladder or block above or below.

### Light

Light blocks can be crafted from 1 diamond and 8 glass.
They can be broken while holding another light.

### Nether bricks

Nether bricks can be crafted into 4 nether brick items.

### Repeater

Repeaters can be crafted directly by replacing each redstone torch
with the redstone torch crafting recipe.

### Sculk

Sculk growth is disabled.

### Shulker box

Shulker boxes can be un-dyed in a crafting table with ice or a water bucket.

### Sign

You can write on signs with [hex color codes](https://www.spigotmc.org/attachments/example2-png.188806/).

### Snow

Snow blocks can be crafted into 4 snowballs.

### Spawner

Mob spawners, when broken, can drop additional rewards:

* Bedrock
* Elytra
* Enchanted golden apple
* Mob head
* Music disc
* Name tag
* Nether star
* Spawner\
  (You can place the spawner, but you won't be able to pick it up again.\
  You can use a spawn egg on a spawner to change the type of the spawner.)
* Spawner egg\
  (You can use the spawn egg on a spawner to change the type of the spawner.)

### Stairs

Crafting stairs using the crafting table yields an amount of 6.

### Terracotta

Sugar cane can be placed on terracotta.
Stained terracotta can be re-dyed in a crafting table.
Stained terracotta can be un-dyed in a crafting table with ice or a water bucket.

### Uncrafting shapes

Stairs and walls can be re-cut using a [blockcutter](#blockcutter).
Slabs can be combined into their full block in a crafting table (unless a special recipe, like for chiseled bricks,
already exists).
Modified versions of a block, like bricks or a chiseled variant,
can be re-cut into other versions using the blockcutter.

### Vegetation

Vegetation can be placed on additional blocks, for decorative purposes:

* Andesite
* Blackstone
* Calcite
* Cobbled deepslate
* Cobblestone
* Concrete (powder)
* Deepslate
* Diorite
* Dripstone
* Granite
* Gravel
* Sand
* Stone
* Stone bricks
* (Stained) terracotta
* Tuff

### Water cover

Leaf litter, pink petals, wildflowers and moss carpets
can be placed on water.
However, the orientation of the placed block is not always correct,
so a [debug stick](#debug-stick) may be used to adjust them.

### Wood

Stripped wood, including [shapes](#additional-shapes), can be unstripped using bone meal.
This will consume a bone meal 1/8th of the time.

### Wool

Wool blocks can be re-dyed in a crafting table.

### X-ray obfuscation

Ores and other loot or vault blocks (obsidian, gold blocks, chests, monster spawners) are obfuscated
when not visible.

## Changes to items

### Banner

Banners can be worn in the head slot.

### Book

You can write in books with [hex color codes](https://www.spigotmc.org/attachments/example2-png.188806/).

You can unsign written books with `/unsign`.

### Bow

Bows can be enchanted with looting.

### Crossbow

Crossbows can be enchanted with looting.

### Debug stick

A debug stick can be crafted from a stick and lapis lazuli.

Debug sticks can be used in survival,
but for a limited subset of properties.

### Despawning

Despawning times are modified:

* Ender pearls: 3 minutes
* Regular items: 10 minutes
* Slightly valuable items (such as emeralds or saddles): 15 minutes
* Valuable items (such as filled maps or sniffer eggs): 1 hour
* Very valuable items (such as diamonds or netherite): over 3 years

### Elytra

An elytra can be enchanted with thorns and every type of protection.

You can use the `/10years` command while holding an elytra,
to create a special celebratory elytra that leaves a trail of fireworks.

### Eye of ender

Throwing an eye of ender gives you a warning about looking for strongholds in
terrain that was generated in a previous server version.

### Hoe

Hoes can be enchanted with bane of arthropods, fire aspect, knockback, sharpness and smite.

### Item frame

You can make a placed item frame invisible by shift-right-clicking it.
Shift-right-clicking it again will make it visible again.

### Minecart

Minecarts with a block can be crafted by combining the recipe of the minecart (5 iron ingot)
with the block in the middle.

### Pickaxe

Pickaxes can be enchanted with bane of arthropods, fire aspect, knockback, sharpness and smite.

### Shovel

Shovels can be enchanted with bane of arthropods, fire aspect, knockback, sharpness and smite.

### Sword

Swords can be enchanted with efficiency, fortune and silk touch.

### Trident

Tridents can be enchanted with looting.

## Changes to entities

<!--
### Armor stand

Armor stands can be edited with the [EasyArmorStands](https://modrinth.com/plugin/easyarmorstands) plugin.
This feature is subject to change if incompatibilities or issues arise
(but already placed and edited armor stands will not be affected if this plugin is removed).
-->

### Copper golem

Copper golems are disabled.
They will be enabled again when suitable anti-grief measures are in place.

### Ender dragon

The ender dragon sometimes drops an elytra when killed.

### Fall damage

Fall damage for some entities is reduced or completely disabled.

For the following farm animals, fall damage is reduced by 60%:

* Chicken
* Cow
* Mooshroom
* Pig
* Sheep

For the following mobs that can be ridden, fall damage is reduced by 75%:

* Horse (including donkey, mule, skeleton and zombie)
* Llama (including trader llama)
* Strider

For the following villager-like mobs, fall damage is reduced by 75%:

* Villager
* Wandering trader
* Zombie villager

For the following pet-like mobs, fall damage is reduced by 80%:

* Dolphin
* Wolf

For the following mobs that regularly jump or fly, fall damage is disabled (reduced by 100%):

* Axolotl
* Bee
* Cat
* Fox
* Frog
* Goat
* Magma cube
* Ocelot
* Panda
* Parrot
* Rabbit
* Slime
* Tadpole
* Turtle

### Followers

Following mobs, such as tamed wolves, will be teleported to you when you leave the server.
This is to avoid the mob getting lost when you next log in and start moving before their chunk is loaded.

They will also be teleported to you when they fall into the void.
However, due to the way the void works, if they fall too fast, this may not work.

Wolves and cats will automatically receive a randomized name when they are tamed.

### Giant

[Giants](https://minecraft.wiki/w/Giant) spawn rarely.

### Jockeys

Zombies, skeletons and creepers can spawn riding spiders, cows, pigs and sheep.

### Mob heads

Most mobs drop a head when killed by a charged creeper.
These are implemented as player heads with a texture that resembles the mob.

The following mobs have custom mob heads:

* Allay
* Axolotl (for each color)
* Bat
* Bee (for each state: angry, pollinated, angry + pollinated)
* Blaze
* Cat (for each color)
* Cave spider
* Chicken
* Cod
* Cow
* Charged creeper
* Dolphin
* Donkey
* Drowned
* Elder guardian
* Enderman
* Endermite
* Evoker
* Fox (for each color)
* Frog (for each color)
* Ghast
* Glow squid
* Goat (for each state: normal, screaming)
* Guardian
* Hoglin
* Horse (for each color)
* Husk
* Illusioner
* Iron golem
* Llama (for each color)
* Magma cube
* Mooshroom (for each color)
* Mule
* Ocelot
* Panda (for each type)
* Parrot (for each color)
* Phantom
* Pig
* Piglin brute
* Pillager
* Polar bear
* Pufferfish
* Rabbit (for each color, including The Killer Bunny and Toast)
* Ravager
* Salmon
* Sheep (for each color)
* Shulker
* Silverfish
* Skeleton horse
* Slime
* Snow golem
* Spider
* Squid
* Strray
* Strider (for each state: normal, shivering)
* Tadpole
* Trader llama (for each color)
* Tropical fish
* Turtle
* Vex
* Villager (for each profession, including none and nitwit)
* Vindicator
* Wandering trader
* Warden
* Witch
* Wither (for each state: normal, armored, invulnerable, armored + invulernable)
* Wolf (for each state: normal, angry)
* Zoglin
* Zombie horse
* Zombie villager (for each profession, including none and nitwit)
* Zombified piglin

### Villager

Villagers wait for 5 seconds before picking up dropped items.
This allows hoppers to pick up items like food before villagers do.

Butchers can buy charcoal.

Librarians can sell [bookshelves of every wood type](#bookshelves)
and candles of every color.

Masons can sell bricks and chiseled bricks of various stone types.
They only offer 1 per emerald.

### Wandering trader

The wandering trader has additional trades.
They will have 2 buy offers, 7 common offers and 3 uncommon offers.

They will commonly sell:

* [Astilbe](#flowers)
* [Banksia](#flowers)
* [Bluebell](#flowers)
* [Blushing lily patch](#blushing-lily-patch)
* [Cattail](#cattail)
* [Duckweed](#duckweed)
* [Blue hydrangea](#flowers)
* [Lavender](#flowers)
* [White lavender](#flowers)
* [Lotus pistils](#lotus-pistils)
* [Oats](#oats)
* [Pink and white rose bush](#flowers)
* [Frost sapling](#frost-wood)
* [Maple sapling](#maple-wood)
* [Swamp sapling](#swamp-wood)
* [Wisteria sapling](#wisteria-sapling)
* [Wisteria](#wisteria)

They will uncommonly sell:

* [Azalea log](#azalea-wood)
* [Frost log](#frost-wood)
* [Maple log](#maple-wood)
* [Swamp log](#swamp-wood)
* [Peat](#peat)
* Potion of healing II
* Potion of infestation
* Potion of weaving

They will buy:

* [Draconic end stone](#chiseled-end-stone-bricks)
* [Sculpted stone bricks](#stone-bricks)

### Wither

Withers do not despawn when players move far away.

### Wither skeletons

Wither skeletons do not only spawn in nether fortresses:
they can spawn on nether bricks anywhere in the Nether.
This makes building wither skeleton farms easier.

## Changes to world generation

### Azalea tree

Azalea trees are now made of [azalea wood](#azalea-wood).
It has its own type of logs and planks.

### Clay

Clay now spawns in irregular shapes rather than perfect circles.

### Dappled forest

Dappled forests are slightly lager.

### Flower forest

Flower forests contain small or large patches of [wisteria trees](#wisteria-tree).

### Flowers in forests

[Blue hydrangeas, pink roses and white roses](#flowers) can spawn as tall flowers in various forest biomes.

### Ice spikes

[Frost trees](#frost-tree) can be found in ice spikes biomes.

### More common features

Rooms with monster spawners (historically called "dungeons") and amethyst geodes spawn more frequently.

### More common structures

To make the world more full of challenges and adventure without having to traverse endless terrain,
most structures generate slightly more commonly.
The following structures generate significantly more commonly:

* Abandoned camp
* Igloo
* Jungle temple
* Ruined portal
* Swamp hut
* Trail ruins
* Trial chambers
* Woodland mansion

Structures can also spawn in additional biomes, such as villages being able to spawn in cherry groves.

### Mountain biomes

[Frost trees](#frost-tree) can rarely be found in snowy mountain biomes.

### Pale garden

Pale gardens are slightly lager.

### Seed

The world seed is modified to be resistant to any method of seed cracking.

### Snow and ice

Snow and ice generates not only on the top layer,
but also on layers below that are obscured by leaves.
This makes trees in frozen biomes much prettier.

### Stronghold

Strongholds generate infinitely, just like other structures.
So you will be able to find them at approximately the same distance, no matter how far away you are from spawn.

Half of strongholds are surface strongholds, which have a few special properties:

* They may reach all the way to the surface\
  (Sometimes they may not reach all the way in hilly or mountainous terrain)
* When reaching the surface, they may be covered in snow, moss or vegetation
* Water is spread from outside to inside (so rooms may be waterlogged)
* They are larger, especially vertically, with a potential for additional libraries
* They do not replace caves: instead, they leave open gaping holes toward caves,
  allowing them to be spontaneously discovered and walked straight into

Libraries can be made of various types of wood.
Water fountains are occasionally lava fountains.
Stronghold rooms sometimes contain cobwebs.
Floors and ceilings have gaps and irregularities.
Strongholds in snowy biomes have [snowy stone bricks](#stone-bricks).
Walls can be made of [dirty stone bricks](#stone-bricks).
Stronghold chests have a higher chance of containing ender pearls.

### Sunflower plains

Sunflowers are slightly more common.

### Swamp

The biome now includes [lily pads with lotus flowers](#lily-pad-lotus-flowers), [oat reeds](#swamp-oats)
[cattails](#cattail), [duckweed](#duckweed),
[blushing lily patches](#blushing-lily-patch), [banksias](#flowers) and fallen trees.
The oak trees have been replaced by [swamp trees](#swamp-tree).
Below the water, you will find the substrate is mostly [peat](#peat).

### Terrain height

The absolute maximum height of generated terrain is increased from y = 256 to y = 296 (this does not affect what the
terrain looks like, only what the maximum theoretical cutoff is).

### Woodland mansion

Wood-including rooms, such as a bookshelves room or a tree room, can be made of various wood types.

## Changes to mechanics

### Accounts

Each profile (username) is linked to either an online (Microsoft) account, or an offline account.
Whether your profile is linked to an online or offline account depends on how you first joined the server.

Online accounts must use their Microsoft account to join.
If the username for the Microsoft account is changed, the username on SuCraft will not change.
(This is planned to become possible in the future.)

Offline accounts must enter their SuCraft password when they join.

An offline account can be changed into an online account, if the Microsoft account has the same username,
by joining the server using the Microsoft account, entering the SuCraft password and ticking the "From now on, use my Microsoft account to log in (instead of my password)" box.

Encryption is always enabled, including for offline accounts.

### Anvil

The "Too Expensive!" message is removed:
you can do expensive repairs.

The repair cost is capped at 69 levels.
Any repair that is normally more expensive will cost 69 levels.

Renaming items is free, but you must have at least 1 level while doing so.
When you are only renaming an item, the anvil does not take damage.

### Crafting

Crafting book recipes are more grouped into groups where possible.

### Crop growth

The following crops grow/spread 20% faster:

* Mushroom
* Sapling

The following crops grow/spread 50% faster:

* Beetroot
* Cactus
* Carrot
* Cocoa beans
* Melon
* Nether wart
* Potato
* Pumpkin
* Sugar cane
* Sweet berries
* Wheat

### Death

Inventory and experience is kept on death.

### Difficulty

Various difficulty settings are combined to create an exciting and fair experience:

* _Like easy difficulty_
    * Zombies and illagers cannot break doors
* _Like normal difficulty_
    * Cave spider poison
    * Lightning strikes create fire
    * Mob damage
    * Zombified piglin spawn chance in nether portals
* _Like hard difficulty_
    * An empty hunger bar will cause health to drop, all the way to 0
    * Bee poison
    * Breeze aiming accuracy
    * Guardian magic attack
    * Mob willingness to take fall damage in order to reach their target
    * Mob chance to spawn with equipment
    * Skeleton aiming accuracy
    * Skeleton attack speed
    * Spiders can spawn with potion effects
    * Villagers always turn into zombie villagers when killed by a zombie
    * Wither ranged attack
    * Zombies can spawn reinforcements

### Enchanting

The enchanting seed is hidden from clients.
Preview hints still work.

### Entity cramming

Players do not take damage from entity cramming.

### Entity visibility

Players are visible from an extra long distance (166 blocks),
and even longer with the [SeeU mod](https://modrinth.com/plugin/seeu) (480 blocks).

### Fire spreading

Fire spreading is off.

### Fireworks

Fireworks do not deal damage.

### Hunger

When the hunger bar is not full, it drains 3 times slower.

When it is empty, you lose 1 heart every 30 seconds.

### Item and experience orb merging

Items and experience orbs merge from larger distances:
items from 2 blocks, experience orbs from 1.6 blocks.

### Keepalive

Keepalive packets are sent asynchronously so that players don't time out even when the server lags.

### Leads

The lead snapping distance is increased from 12 to 14 blocks.

### Mob griefing

Endermen, ravagers and the ender dragon cannot break blocks.
Creeper and wither explosions also do not break blocks.

Ghast explosions do not break blocks, but do cause fire.

Entities can not break item frames or paintings.

### Mob spawning

Mobs are spawned per player,
so mob spawning speed is not affected by how many other players are in the same world.

### Plugins

Utility and management plugins are hidden from the plugin list.
Only plugin information that is relevant to players is shown.

Plugin commands are also hidden to players that do not have permission to use them.

### Server information

The server identifies itself as "SuCraft",
which is also the name used to identify the server software.

The MOTD is randomly picked from a list and given a color.

### Skins

You can change your skin with [SkinsRestorer](https://skinsrestorer.net/docs/features/change-skin) commands.

### Stonecutting

Transitive stonecutting recipes (renamed to the [blockcutter](#blockcutter)) are automatically added.
For example, if stone can be cut into stone bricks, and stone bricks can be cut into stone brick stairs,
then stone can be cut into stone brick stairs directly.

### Time and weather

You can use `/time` and `/weather` to vote for your preferred time and weather.
A vote for "Cycle" means a vote for vanilla behavior (cycling the time and weather normally).

The effect works as follows:

* If the time vote is 3x "Day" and 1x "Night", days wil be 3 times longer than normal.
* If the time vote is 1x "Day" and 2x "Night", nights will be 2 times longer than normal.
* If the time vote is 2x "Day" and no "Night", it will always stay daytime.

When someone mentions a term relating to time or weather in chat, such as "stop rain please?",
they will get a message explaining `/time` or `/weather` to them.

The chance of a thunderstorm when it rains is 30%.
Snowing weather does not freeze ice or place snow.

### Trident

Tridents despawn after 40 minutes.

### Vehicles

When leaving the server, in some conditions,
the vehicle you are in will not despawn with you.
For example, if you leave the server while in a boat,
and another entity is also in that boat.

When leaving a minecart, it drops as an item.

### Worlds

These are the regular worlds:

* Overworld (`overworld`), the default overworld
* Nether (`filmworld_nether_2`), the default nether
* End (`the_end`), the default end

In addition, there are several legacy worlds:

* FuglyVille World (`nworld`), the world used when SkyDawn was the server spawn (this world can be accessed via several
  [warps](#warps), such as FuglyVille and SkyDawn)
* CapeTown World (`neb`), the world used when CapeTown was the server spawn (this world can be accessed via the CapeTown
  [warp](#warps))
* 2011 Rewind World (`repaulfilmworld`),
  a version of the default overworld using the Minecraft beta 1.7 generation and same seed,
  released during the 10-year anniversary celebration (this world can be accessed by using one of the
  Rewind [warps](#warps)
* Old Nether (`the_nether`), the old nether world,
  which was replaced (but not deleted) after new generation was added in Minecraft 1.16 (this world can only be accessed
  by some specific portals that still lead there)
* Beta 1.6 World (`paulworld2`), a world used in Minecraft beta 1.6 (this world cannot be accessed)
* Sky Dimension (`skydimension`),
  a world that uses the Minecraft beta 1.7 [sky dimension](https://minecraft.wiki/w/Sky_dimension) generation (this
  world cannot be accessed)

Nether portals always lead to the default nether (or default overworld from the nether),
and end portals always lead to the default end (or default overworld from the end).

## New blocks

Every block (unless mentioned otherwise) also has an item form.

### Additional shapes

For many blocks, new shapes have been added. These can include (different per block type):

* Slab
* Stairs
* Fence
* Wall
* Button
* Pressure plate

These shapes are craftable using the crafting table and [blockcutter](#blockcutter).
In some cases, buttons are crafted with a blockcutter instead of a crafting table,
because the block already has a vanilla crafting recipe (for example oak wood, or a diamond block).
For wool, pressure plates are crafted using carpets.

Shapes inherit the properties of their full blocks, including but not limited to:

* Breaking speed
* Explosion resistance
* Flammability
* Gravity
* Piston pushability
* Right tool to break
* Soul speed
* Sounds

For example, this means that you can now

* use soul speed on slabs and stairs made of ([soul sandstone](#soul-sandstone)
* create new redstone machines using slabs that cannot be pushed by pistons (obsidian)
* have falling stairs made of sand

The blocks that have some custom shapes include:

* Ancient debris
* Andesite
* Basalt
* Blackstone
* Block of amethyst
* Block of coal
* Block of diamond
* Block of emerald
* Block of gold
* Block of iron
* Block of lapis lazuli
* Block of netherite
* Block of quartz
* Block of raw copper
* Block of raw gold
* Block of raw iron
* Bone block
* Bookshelf
* Bricks
* Calcite
* Chiseled quart block
* Chiseled stone bricks
* Cinnabar
* Cinnabar bricks
* Clay
* Coarse dirt
* Cobbled deepslate
* Cobblestone
* Concrete
* Concrete powder
* Cracked deepslate bricks
* Cracked deepslate tiles
* Cracked polished blackstone bricks
* Cracked stone bricks
* Crying obsidian
* Cut red sandstone
* Cut sandstone
* Dark prismarine
* Deepslate
* Deepslate bricks
* Deepslate tiles
* Diorite
* Dirt
* Dripstone block
* End stone
* End stone bricks
* Gilded blackstone
* Granite
* Gravel
* Hay bale
* Hyphae
* Logs
* Moss block
* Mossy cobblestone
* Mossy stone bricks
* Netherrack
* Nether bricks
* Nether stems
* Nether wart block
* Obsidian
* Packed mud
* Pale moss block
* Planks
* Polished andesite
* Polished basalt
* Polished blackstone bricks
* Polished cinnabar
* Polished deepslate
* Polished diorite
* Polished granite
* Polished sulfur
* Polished tuff
* Prismarine
* Prismarine bricks
* Purpur block
* Purpur pillar
* Quartz bricks
* Quartz pillar
* Red nether bricks
* Red sand
* Sand
* Smooth basalt
* Smooth quartz
* Smooth red sandstone
* Smooth sandstone
* Stone
* Stone bricks
* Soul soil
* Stained terracotta
* Sulfur
* Sulfur bricks
* Terracotta
* Tuff
* Tuff bricks
* Warped wart block
* Wood
* Wool

### Azalea wood

A new wood type, obtained from [azalea trees](#azalea-tree).

The wood type has:

* (Stripped) logs, including slab and stairs
* (Stripped) wood, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Planks, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Door
* Trapdoor
* Bookshelf
* Ladder

### Barrels

Unique barrels are added for most wood types.
The vanilla barrel becomes the spruce barrel.

### Blushing lily patch

Small patches with flowers that grow on water.
They naturally generate in [swamps](#swamp).
They can be cloned using bone meal.
They can be crafted into dye.

### Bookshelves

Unique bookshelves are added for most wood types.
The vanilla bookshelf becomes the oak bookshelf.

Bookshelves also have slabs and stairs variants, which also provide power to enchanting tables (with a slab providing
half a blocks' worth).

### Cattail

A plant that grows naturally in [swamps](#swamp).
It can be placed on dry land or in still water.
If placed in water, it will grow so that its top is higher than the water surface.
Up to 3 cattails can be placed within the same block.

It can be cloned and grown taller with bone meal.
Cattails can be made be fluffy by cutting their top with a sword, shears, hoe or axe.
Cattail can be crafted into brown dye.

### Charcoal block

A storage block for charcoal.
It also serves decorative uses, especially as type of ground.

### Chiseled end stone bricks

Two decorative variants of end stone bricks: one with an enderman and one with a dragon.

### Chiseled mud bricks

A fitting decorative variant of mud bricks.

### Chiseled purpur

Two decorative variants of purpur: one with an enderman and one with a shulker.

### Chiseled quartz

Two new variants of chiseled quartz:

* Quartz spiral meander, which uses the top texture of chiseled quartz on all sides
* Ghastly quartz, which depicts a ghast

### Chiseled red nether bricks

A fitting decorative variant of red nether bricks.

### Colored soul fire

Soul fire can be colored into any color by using a dye onto it.
This block does not have an item form.

### Dirt bricks

A bricks variant of dirt.

### Duckweed

Duckweed is a layer covering water in [swamps](#swamp).
It can be picked up and placed on water.
It does not have a collision box.

### Flint block

A storage block for flint.
It is highly decorative, providing an industrial look.

It can also be [cut](#blockcutter) into tiles and pillar variants.
The pillar can be placed in 6 orientations.

### Flowers

There are various new flowers, both short (1 block high) and tall (2 blocks high).
All flowers can be crafted into a dye.
Tall flowers can be cloned with bone meal.
Bone meal used in [lavender plains](#lavender-plains) or [bluebell forests](#bluebell-forest)
sometimes grows their respective flowers.

The flowers are:

* Short astilbe, astilbe and tall astilbe: pink flowers found in [lavender plains](#lavender-plains)
* Banksia: brown, orange, sepia or yellow tall flowers found in dry areas of [swamps](#swamp)
* Bluebell: a blue flower found in [bluebell forests](#bluebell-forest)
* Blue hydrangea: a tall blue flower found in [forests](#flowers-in-forests)
* Fringed, twisted and tall lavender: purple flowers found in [lavender plains](#lavender-plains)
* White fringed, twisted and tall lavender: a white variant of the above
* Pink and white rose bush: colored variants of the regular rose bush, found in [forests](#flowers-in-forests)

### Frost wood

A new wood type, obtained from [frost trees](#frost-tree).
The leaves are a snowy white, and the wood is an icy teal.

The wood type has:

* (Stripped) logs, including slab and stairs
* (Stripped) wood, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Planks, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Door
* Trapdoor
* Leaves
* Sapling

Frost saplings can be placed on regular substrate,
and on snow blocks, ice, packed ice and blue ice.

### Gunpowder block

A storage block for gunpowder.
It is purely decorative.

### Igneous stone variants

Andesite, diorite and granite and tuff all have the following new variants:

* Bricks
* Chiseled bricks
* Pillar, which can be placed in 3 orientations
* Small bricks

The small bricks are well suited for when you prefer an alternative to clay bricks.

Calcite and tuff have the following new variants:

* Polished
* Bricks
* Chiseled bricks
* Pillar, which can be placed in 3 orientations

The existing vanilla variants of tuff and calcite are identified as "beveled"
whereas the custom variants are identified as "stone",
for example: "Tuff Beveled Bricks" versus "Tuff Stone Bricks".

Dripstone has the following new variants:

* Polished
* Bricks
* Chiseled bricks
* Pillar, which can be placed in 3 orientations

### Ladders

Unique ladders are added for most wood types.
The vanilla ladder becomes the oak ladder.

To craft a ladder of a particular type, replace the stick in the middle of the crafting recipe
by planks fo that type.
To compensate for the increased cost, this recipe gives 4 ladders (which is also possible for oak).

### Lily pad lotus flowers

Lily pads with lotus flowers in 4 possible colors: white, pink, blue and yellow.
They naturally spawn in [swamps](#swamp),
but can also be created by using bone meal on lily pads.
When broken, they drop [lotus pistils](#lotus-pistils) (in addition to their lily pad).
They do not have an item form.

### Maple wood

A new wood type, obtained from [maple trees](#maple-tree).

The wood type has:

* (Stripped) logs, including slab and stairs
* (Stripped) wood, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Planks, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Door
* Trapdoor
* Bookshelf
* 3 colors of leaves: yellow, orange and red
* 3 saplings: one for each color of leaves

### Oats

A reed that grows in [swamps](#swamp).
It can be cloned using bone meal.
It can be placed on dry land or in 1-block high still water.

### Obsidian pressure plate

(Crying) obsidian pressure plates are only activated by players.

### Painted planks

Planks can be painted (with 1 dye and 8 planks in the crafting table) into each color.
Each color has two variants: regular (with a more vibrant flat color)
and abraded (with a more dull contrasted color).

### Paper block

A storage block for paper. It can be placed in 3 orientations.
Paper blocks and slabs can be found in cartographer villagers' chests.

### Peat

A soil types found in [swamps](#swamp).
It can be crafted from leaves (or leaf litter) and dirt.
It is a good fuel source for furnaces.

Peat can be turned to smoldering peat by lighting it with flint and steel.

### Prismarine

There are various new prismarine variants that can cut using a [blockcutter](#blockcutter):

* Chiseled bricks
* Diagonal tiles
* Elder bricks
* Engraved bricks
* Scales
* Stone bricks

### Recessed bricks

A variant of clay bricks, that has dark gaps instead of mortar.
It can be cut using a [blockcutter](#blockcutter).

### Rough sandstone

A variant of (red/[soul](#soul-sandstone)) sandstone,
which uses the bottom texture of regular sandstone on all sides.
It can be cut using a [blockcutter](#blockcutter).

### Sandstone bricks

A bricks variant of (red/[soul](#soul-sandstone)) sandstone.

### Soul sandstone

A form of sandstone for soul sand.
It comes with cut, smooth, [rough](#rough-sandstone), [bricks](#sandstone-bricks) and chiseled variants.
They support soul speed and soul fire.

### Stone bricks

There are new variants of stone bricks:

* Mossy cracked stone bricks, crafted from cracked stone bricks and a vine or moss block
* Mossy chiseled stone bricks, crafted from chiseled stone bricks and a vine or moss block
* Sculpted stone bricks, a variant of chiseled stone bricks that depicts a villager
* Dirty stone bricks, crafted using stone bricks and dirt
* Snowy stone bricks, crafted using stone bricks and a snowball or snow block
* Infested variants of dirt and snowy stone bricks can spawn in [strongholds](#stronghold)

### Swamp wood

A new wood type, obtained from [swamp trees](#swamp-tree).

The wood type has:

* (Stripped) logs, including slab and stairs
* (Stripped) wood, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Planks, including slab, stairs, wall, fence, fence gate, button and pressure plate
* Door
* Trapdoor
* Bookshelf
* Ladder
* Leaves
* Sapling

### Thatch

A decorative variant of hay bales that doesn't include the red twine, crafted using 2x2 wheat.

### Warden chiseled deepslate

An extra decorative variant of chiseled deepslate.

### Wisteria

A hanging plant, that can be placed below almost any block.
It can be extended by placing additional wisteria below, or by using bone meal on it.
It is found naturally hanging below [wisteria trees](#wisteria-tree).
Wisteria can be crafted into dye.

### Wisteria litter

A colorful variant of leaf litter that is found below [wisteria trees](#wisteria-tree).
It can be [placed on water](#water-cover).
It can be crafted into dye.

### Wisteria leaves

A variant of oak leaves, adorned with violet flowers.
It is found naturally as part of [wisteria trees](#wisteria-tree).
When broken, it sometimes drops a [wisteria sapling](#wisteria-sapling).

### Wisteria sapling

A sapling that grows a [wisteria tree](#wisteria-tree).

### Wither bone block

A dark variant of the regular bone block.
It can be smelted from a regular block.

## New items

All items have a custom name in English.
Other languages (currently Chinese, Dutch, French, German, Japanese and Turkish) are still incomplete.

### Alcoholic drinks

You can craft 3 types of alcoholic drink:

* Beer: crated from 1 bottle of water and 1 wheat
* Kvass: crated from 1 bottle of water and 1 bread
* Vodka: crated from 1 bottle of water and 1 potato

Drinking alcohol may make you dizzy.

### Beta golden apple

You can craft a beta golden apple from an apple surrounded by 8 gold blocks.

<img src="https://staticg.sportskeeda.com/editor/2021/03/303b7-16165725513957-800.jpg">

A beta golden apple restores half of your hunger bar and gives the regeneration effect for 30 seconds.

### Lotus pistils

Lotus pistils are obtained from [lily pad lotus flowers](#lily-pad-lotus-flowers).
They currently have no use apart from composting.

## New biomes

### Bluebell forest

The bluebell forest is a variation of the regular forest
that is densely packed with [bluebell flowers](#flowers),
has winding paths and an increased chance of beehives.

### Frost forest

Full of [frost trees](#frost-tree) and the occasional ice spike.

### Lavender plains

A variation of regular plains
that are densely covered in a palette of [astilbe, lavender and white lavender](#flowers).

### Orange forest

The orange forest is a variation of the dappled forest
that includes [maple trees](#maple-tree), additional green trees and more grass.
The forest floor is slightly darker than the dappled forest.

## New world features and structures

## New world features

### Frost tree

A tree made out of [frost wood](#frost-wood).
Its wood is not flammable.
They can be found commonly in [frost forests](#frost-forest), but also rarely in some other snowy biomes.
They can also be grown using a frost sapling.

### Graveyard

The graveyard structure occasionally spawns in [swamps](#swamp).

### Logs

Piles of logs generate occasionally.
They are accompanied by a chest containing mostly logs and saplings.

### Maple tree

A large tree made out of [maple wood](#maple-wood), and with yellow, orange or red maple leaves.
Each color of leaves has its own sapling.
They can be found in [orange forests](#orange-forest).

### Oasis

The oasis structure occasionally spawns in deserts.

### Small camps

Various types of small camps with campfires generate,
some with and some without chests.

### Small ruins

Various shapes of small ruins generate,
typically made of stone bricks.

### Statues

Various ancient statues can generate.

### Stonehenge

Stonehenge is a structure consisting of some stone pillars, with basic loot
in a chest and suspicious gravel.
The suspicious gravel rarely contains the Relic music disc.

### Swamp tree

A variation on the vanilla oak tree found in swamps. It is made of [swamp wood](#swamp-wood).
They can be found in [swamps](#swamp).
They can also be grown using a swamp sapling.

### Well

Small wells generate in various biomes,
with a warm, regular and cold variant.
The well is lit up by a copper lantern.

### Wisteria tree

Wisteria trees are a variant of oak trees.
Their foliage is made up mostly oak leaves, with some [wisteria leaves](#wisteria-leaves).
Below their leaves and logs hang branches of [wisteria](#wisteria).
Below them, the ground is covered with [wisteria litter](#wisteria-litter).
When generated naturally, wisteria trees have a very high chance of holding a bee nest.
They can also be grown from [wisteria saplings](#wisteria-sapling).)

### Wood barn ruin

The wood barn ruin is an abandoned barn.
It contains a barrel and chest with some loot.

## New mechanics

### Achievements

If you want an extra challenge, you can try getting achievements! They go from easy to very tricky.
Achievements offer nice extra goals outside of normal vanilla.

`/ach` - See your list of achievement completions\
`/ach highscores` - View the highscores

### Anti-grief

CoreProtect logs all changes, and can be used to roll back.

### API

There is an HTTP API that provides live information about the server.
It runs on port 9001.
Note that it is only available via HTTP, not HTTPS.

Below are the different URLs that are supported.
The IP address used is `sucraft.org` as an example, but it depends on where the server is run
(for example, if you run it locally, it would be `localhost` instead).
* `sucraft.org:9001/api/server`\
  Provides basic information about the server:
    * Bukkit version
    * IP
    * Minecraft version
    * MOTD
    * Player count (current)
    * Player count (last 24 hours)
    * Port
    * Server name
    * Software name
    * TPS
* `sucraft.org:9001/api/achievements/top`\
  Responds with the top 250 players in the achievement highscores
  (their name, rank and achievement count)
* `sucraft.org:9001/api/achievements/player?name=<name>`\
  Responds with the achievements that player has\
  (for example: `sucraft.org:9001/api/achievements/player?name=Martijn`)

### Chat

Your health bar is shown next to each chat messages.

You can use the following commands:

* `/pm <player> <message>` - Send a private message\
  If you type `@<player> <message>` in chat it will also send a private message (for example `@John hi!`)
* `/reply <message>` - Reply to the last private message you received
* `/me <action>` - Shows you doing an action: `/me high-fives` shows in chat "* Martijn high-fives"
* `/list` - See who is online

Starting a message with "./" will hide the first dot, to make it easier to explain commands.
So if you someone asks "How do I teleport home?" and you say "./home" it will show to them as "/home".

Donators are indicated in chat with a "D" prefix.
Donators can enable/disable this with `/toggled`.

Donators can also set a custom join and leave message:\
`/join <message>` - Change your join message\
`/leave <message>` - Change your leave message\
Join and leave messages must at least contain the text `%p`, which will be replaced with your name.

Moderators are indicated in chat with an "M" prefix.
Moderators can enable/disable this with `/togglem`.

### Crafting table command

The `/craft` command opens a crafting table.

This command still exists, but players can no longer use it (it was not deemed suitable for survival gameplay).

### Death messages

When you die, you receive a message with a relevant quote.

### Discord command

The `/discord` command points people to the Discord server.

### Donate command

The `/donate` command shows information about donating.

### Donator perks

There are 4 tiers of donators: Stone, Iron, Gold and Diamond.

* Stone donators can equip any item in their head slot.
* Iron donators can create [mystery boxes](#mystery-boxes)
* Iron donators can create [player compasses](#player-compasses)
* Iron donators can sit on pandas by right-clicking them
* Gold donators can use the `/lightning` command to summon decorative lightning.
* Diamond donators can chat with color codes.

### Easter egg command

`/easteregg` reminds you of Easter.

### Ender chest command

The `/enderchest` command opens the ender chest.

This command still exists, but players can no longer use it (it was not deemed suitable for survival gameplay).

### Grave teleport

The `/grave` command teleports you to your last death location.
This is only available for 20 minutes after your death.

### Homes

Homes are private teleports: use them to teleport back to your house,
continue an exploration adventure or check on your farms.

`/home` - Teleport home\
`/sethome` - Set your home

You can buy new homes with [SuCraft Tokens](#tokens-and-rewards) (`/rewards 1`).\
You can then use `/home <num>` and `/home <num>`.

If you have more than one home, use `/homes` to see a list of your homes.
For convenience, you can use `/namehome <num> <name>` to name a home,
then you can use that name instead of the number (`/home <name>`).

When you teleport home, you receive a message with a relevant quote.
You only receive one such message every 10 minutes.

### Images in item frames

Images can be placed into item frames with the [ImageFrame](https://modrinth.com/plugin/imageframe) plugin.
This feature is subject to change if incompatibilities or issues arise.

### Inventory rollback

Inventories are logged in detail, and can be rolled back.

### Moderator abilities

Moderators have additional abilities to help them in their moderator tasks.
The usable moderator commands are different per player.
It is not allowed to use these abilities to cheat.
Use of moderator commands is logged.

Player management commands:

* `/kick <name>` - Kick a player
* `/ban <name>` - Ban a player
* `/ban-ip <ip>` - Ban an IP address
* `/pardon <name>` - Unban a player
* `/pardon-ip <ip>` - Unban an IP address

Teleporting commands:

* `/tp <name>` - Teleport to a player\
  Note: if you want to [request a teleport](#teleporting-to-players) (so they have to do `/bring`), do `/call <name>`
* `/tpblock` - Enable/disable other moderators being able to teleport to you

Inpsection commands:

* `/co inspect` (or `/in` for short)- Enable/disable block inspection mode
* `/vanish` - Vanish or unvanish

Commands only for emergency reasons:

* `/fly` - Enable/disable flying

### Money

The currency used in [shops](#shops) is called GC (Gold Credits).

The `/money` command allows you to see how many Gold Credits you have.\
The `/pay <name> <amount>` command lets you pay someone Gold Credits for something.

Apart from making a shop, you can also earn some Gold Credits by killing monsters or mining ores.

### Monster-free areas

Some areas do not spawn hostile mobs. An example is Gotha.
These areas can be defined by Martijn.
Hostile mobs will still spawn below y = 45, except for drowned.

### Mystery boxes

Iron donators can create a mystery box, by holding a shulker box and using the `/mysterybox` command.

Mystery boxes are shulker boxes of which the contents are hidden while in the inventory.
When a mystery box is placed, its contents can be viewed.

### Opme command

The `/opme` command trolls the player by sending them a message as if they have been op.
You can tell players who ask for op to use this command.

### Performance

Performance is automatically adapted based on live MSPT.

The following values are changed dynamically:

* Arrow despawn time
* Container update rate
* Entity activation range
* Entity activation rate
* Experience orb merge radius
* Grass spread rate
* Hanging entity check rate
* Item despawn time
* Item merge radius
* Spawner mob spawning rate
* Max entity collisions
* Max concurrent chunk loads
* Max player joins per tick
* Max TNT ignitions per tick
* Natural mob spawning range
* Natural mob spawning rate
* Player data auto-save rate
* Simulation distance
* Trident despawn time
* View distance
* Villager AI update rate
* Whether armor stands are ticked
* Whether armor stands have a collision box
* Whether inactive villagers are ticked
* Whether pillager patrols spawn
* Whether to update pathfinding of all nearby mobs whenever a block is changed
* Whether zombified piglins spawn in nether portals
* World data auto-save rate

### Ping command

The `/ping` command can be used to check the server TPS,
and the network ping between you and the server.

The `/pong` command is a corresponding joke command.

### Player compasses

Iron donators can create a player compass, by holding a compass and using the `/playercompass` command.

The compass will then always point to them (the player that created it).
It can be given to other players.

### Protections

#### Blocks

Many blocks can be protected from being broken or used (like chests) by other players.

You can use the following commands to create/modify protections:

* `/cremove` + right-click a protected block:\
  Remove the protection from a block
* `/cprivate` + right-click an unprotected block (so you have to do `/cremove` first if it is already protected):\
  Make a block private (only you can access)
* `/cpublic` + right-click an unprotected block (so you have to do `/cremove` first if it is already protected):\
  Make a block public (anyone can access, only you can remove)
* `/cmodify <name>` + right-click a protected block:\
  Give a specific person access to a block that you own

Some blocks, such as chests, are automatically protected as "private" when you place them.
Some blocks, such as crafting tables, are automatically protected as "public" when you place them.
Some blocks, such as torches, are not automatically protected when placed,
but can be manually protected with a command later.

Blocks placed near the ender dragon area cannot be protected.

#### Entities

Many entities are automatically protected when you take
an action that links them to you, such as placing, leashing, feeding or breeding.

The following table lists the entities that are automatically protected, and when:
| Type                                              | Naming | Breeding | Triggering love mode | Leashing | Placing (with item, bucket or blocks) | Riding | Taming | Being trusted when spawned | Leveling up |
|---------------------------------------------------|--------|----------|----------------------|----------|---------------------------------------|--------|--------|----------------------------|-------------|
| Allay                                             | ✓      |          |                      | ✓        |                                       |        |        |                            |             |
| Axolotl                                           | ✓      | ✓        | ✓                    |          | ✓                                     |        |        |                            |             |
| Bat                                               | ✓      |          |                      |          |                                       |        |        |                            |             |
| Bee                                               | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |
| Cat, parrot, wolf                                 |        | ✓        | ✓                    |          |                                       |        | ✓      |                            |             |
| Chest boat                                        |        |          |                      |          | ✓                                     | ✓      |        |                            |             |
| Chest minecart, furnace minecart, hopper minecart |        |          |                      |          | ✓                                     |        |        |                            |             |
| Cod, salmon, tropical fish                        | ✓      |          |                      |          | ✓                                     |        |        |                            |             |
| Chicken, cow, goat, pig, mooshroom, sheep         | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |
| Dolphin                                           | ✓      |          |                      | ✓        |                                       |        |        |                            |             |
| Donkey, horse, llama, mule, trader llama          |        |          |                      |          |                                       |        |        |                            |             |
| Ocelot                                            | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |
| Fox                                               | ✓      | ✓        | ✓                    |          |                                       |        |        | ✓                          |             |
| Frog                                              | ✓      |          | ✓                    | ✓        |                                       |        |        |                            |             |
| Glow squid, squid                                 | ✓      |          |                      |          |                                       |        |        |                            |             |
| Panda, rabbit                                     | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |
| Piglin                                            | ✓      |          |                      |          |                                       |        |        |                            |             |
| Polar bear                                        | ✓      | ✓        | ✓                    | ✓        |                                       |        |        |                            |             |
| Skeleton horse, zombie horse                      | ✓      | ✓        | ✓                    | ✓        |                                       | ✓      | ✓      |                            |             |
| Snow golem                                        | ✓      |          |                      |          | ✓                                     |        |        |                            |             |
| Strider                                           | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |
| Tadpole                                           | ✓      |          |                      |          |                                       |        |        |                            |             |
| Turtle                                            | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |
| Villager                                          | ✓      | ✓        | ✓                    |          |                                       |        |        |                            | ✓           |
| Wandering trader                                  | ✓      | ✓        | ✓                    |          |                                       |        |        |                            |             |

#### Trusting other players

With `/trust`, you can give other players permission to use all of your blocks/entities of a particular type.\
You can do `/trust <name>` to open a trust menu for that player directly.

The following per-player settings are available:

* General
    * Ignore grief warnings if the player breaks your blocks
    * The player can [teleport](#teleporting-to-players) to you with `/tp` without you having to do `/bring`
* Using blocks
    * Anvils
    * Blocks with information\
      (signs, banners, player heads, etc.)
    * Doors
    * Redstone circuits\
      (repeaters, comparators, etc.)
    * Redstone switches\
      (levers, buttons, etc.)
    * Storage\
      (chests, shulker boxes, etc.)
    * Tool blocks\
      (enchanting tables, crafting tables, etc.)
    * Tool blocks with inventory\
      (furnaces, brewing stands, etc.)
    * Use bone meal on plants
    * Other protected blocks\
      (diamond blocks, mob heads, etc.)
* Using entities
    * Allays
    * Armor stands
    * Axolotls
    * Bees
    * Carriers\
      (donkeys, mules, llamas)
    * Farm animals\
      (sheep, pigs, etc.)
    * Fish
    * Frogs
    * Horses
    * Item frames
    * Leash hitches
    * Merchants\
      (villagers, wandering traders, piglins)
    * Paintings
    * Pet-like animals\
      (pandas, foxes, etc.)
    * Regular pets\
      (wolves, cats, parrots)
    * Snow golems
    * Turtles
    * Vehicles with an inventory\
      (chest minecarts, chest boats, etc.)

### PVP

PVP arenas can be defined by Martijn.
Inside a PVP arena, players can attack each other.
Items with durability (such as swords and bows) do not lose any durability in a PVP arena.

On request, players can also be marked by Martijn to have PVP on everywhere.

When someone is defeated in PVP, a message is broadcasted.
In addition, the head of the killed player is dropped.

### Redeem command

The `/redeem <code>` command allows you to redeem a prize if you have a gift code.

### Rules command

The `/rules` command shows the rules.

### Shops

You can make your own shop and sell items.
You can buy from other players' shops.

To create a shop:
* Do `/shop`
* Right-click the block where you would like to create the shop\
  (not every block can be used)
* Click the type of shop you would like to create (usually "Sell")
* Click the item you would like to trade\
  (you can click in your own inventory)
* Choose an amount and price

You use someone else's shop, simply right-click it.
Right-clicking your own shop allows you to change it: changing the amount, price, or removing it.

You can also link one offer to multiple places, so that you can sell your items in multiple locations.
Simply do `/shop`, right-click the block where you would like to link an existing offer, and choose "Link".
You can see an easy overview of your offers with `/offers`.

The currency used in shops is called [Gold Credits](#money) (GC for short).

### Teleporting to players

`/tp <name>` - Request to teleport to a player\
`/bring <name>` - Accept someone's teleport request

The following advanced features are also available:

* `/allowallcalls` - Enable/disable allowing anyone to teleport to you without you doing `/bring`
* You can [trust](#trusting-other-players) players to teleport to you without you doing `/bring`

### Tokens and rewards

You automatically get 5 SuCraft Tokens every hour!
Save them up and use `/rewards` to buy cool extras,
including bedrock blocks, end portal frame blocks and new [homes](#homes).

You can also get some extra Tokens for [voting](#voting) for the server with `/vote`.

Thanks for reading this :) Use `/redeem monorepo` to get 5 Tokens for free!

### Voting

You can vote for the server on server lists with `/vote`.
For each vote, you received some [SuCraft Tokens](#tokens-and-rewards)!

### Warps

Warps are central server locations, such as town centers,
that you can directly teleport to:\
`/warp <name>` - Warp to a warp location
`/warps` - Shows the warps
`/spawn` - Warp to the server spawn

Not all warps are shown to all players:
some warps to older areas are hidden for newer players (to prevent grief).
However, if you manually do `/warp <name>` for an old warp, it will be shown in the warp list from then on.
