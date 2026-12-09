Halo! This mod adds dual wielding combat, with control over what weapons can be dual wielded.
It also aims to provide complete cross-mod compatibility, so bug reports and feedback is welcome!
For PRs and forks, see LICENSE.

One important caveat/design choice is that offhand "swings" are given priority over any other RMB actions, *see examples for one implication of this.

The mod allows any item with the tag "#lmdw:off_hand_weapon" to be used as an offhand weapon.
You may also define this per item by adding the nbt tag "lmdw:off_hand_weapon" with value of 1b to the item.
Similarly, any item that does exist in the tag, but you do not want to be used an as offhand weapon can be given the nbt tag "lmdw:off_hand_weapon" with value of 0b, to disallow it being used as an offhand weapon.

Examples:

1. Tag:
(off_hand_weapon.json)
{
  "values": [
    "#minecraft:swords",
    "#minecraft:pickaxes",
    "#minecraft:axes",
    "#minecraft:shovels",
    "#minecraft:hoes",
    "minecraft:trident"
  ]
}

This would make all these items work in offhand as a weapon.
*The trident in the offhand will be prioritized as a melee weapon rather than for throwing/riptide.
*However, if you click really quickly again you would be able to begin charging the trident to throw it/riptide.
*This kind of behavior is true for all RMB interactions when holding an offhand weapon, whether the RMB interaction originates from the main or offhand.

2. NBT Tag Blacklisting:
/give @s minecraft:iron_sword{"lmdw:off_hand_weapon":0b}
This would make it so that even if iron sword is in the offhand weapons tag, this specific iron sword wouldn't be usable as an offhand weapon.

3. NBT Tag Whitelisting:
/give @s minecraft:bamboo{"lmdw:off_hand_weapon":1b}
This would allow you to "swing" to attack with bamboo from your offhand.
