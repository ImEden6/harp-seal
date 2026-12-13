# Harp Seal

A NeoForge mod for Minecraft 26.4 that adds harp seals to the frozen north: they haul out on ice floes, hunt fish, raise fluffy whitecoat pups, can be tamed, and dance whenever a jukebox plays.

Requires [NeoForge](https://neoforged.net/) 26.4.

Inspired by [Animal Garden: Harp Seal](https://www.curseforge.com/minecraft/mc-mods/animal-garden-harp-seal) by aquarius_playz. Everything here is my own work though, no assets or code from it.

## Where to find them

Harp seals spawn in groups of 3 to 6 in frozen oceans, deep frozen oceans, frozen rivers, snowy beaches and ice spikes, mostly on ice floes. Natural spawning stops once 12 seals live within 48 blocks.

## Looks

- **Four adult coats:** the classic black harp saddle, a faded female coat, the blotchy bedlamer and a speckled silver coat.
- **Pups grow up in stages:** fluffy whitecoat, then a molting coat shedding in patches, then the grey spotted young coat, and finally an adult coat.

## Behavior

- **Amphibious:** walks, belly slides fast across ice and snow, swims smoothly, porpoises out of the water when swimming fast, and trails bubbles underwater.
- **Hunting:** adults catch wild cod, salmon and tropical fish (never pufferfish or fish released from a bucket).
- **Resting:** sleeps at night, preferably hauled out on ice or shore, and sometimes sits up.
- **Herds:** seals stay near each other, and pups follow their mother.
- **Playful pups:** pups chase and tag each other and bat dropped items around the ice.
- **Wary:** runs from polar bears and sprinting strangers, diving into nearby water. Polar bears do hunt seals, but only one per bear per day and only from groups of three or more.
- **Idle life:** breathing, winks, sniffs, eyebrow wiggles, head turns, calls, flipper slaps and panting after a scare.

## Taming

Feed an adult cod, salmon or tropical fish. After a few fish it may trust you (hearts) or not yet (smoke). A tamed seal:

- follows you on land and in water, and hops into your boat when there is room
- sits and stays when you sneak and right click it with an empty hand
- curls up beside your bed when you sleep, and sometimes leaves a fish or a plush in the morning
- shares its catches with you now and then
- breeds tamed pups that belong to you

Right click any seal with an empty hand to pet it. Scoop up a pup with a water bucket to carry it around.

## Dancing

Play a record in a jukebox and every seal within 8 blocks dances in sync: bobbing, flipper waves, belly spins and the worm. Adult seals named **Disco** also breakdance with headspins.

## Snowball fights

Hit a seal with a snowball and it flicks one back. Seals wearing a Santa hat throw a volley, and on snowy ground they sometimes start a snowball fight on their own.

## Name tags

Words are matched anywhere in the name, in any case, so they can be combined (for example "Disco King" or "Rainbow Pirate").

| Word in the name | Effect |
|---|---|
| Disco | dances forever; adults breakdance |
| Snowball | keeps the whitecoat for life |
| Rainbow, jeb | cycles through colors like jeb_ sheep |
| Santa, Christmas | Santa hat, and a Santa style snowball fight |
| Party | party hat |
| Crown, King, Queen | gold crown |
| Shades, Cool | sunglasses |
| Scarf | scarf |
| Bow, Bowtie, Tie, Fancy | bow tie |
| Flower, Flowers, Spring, Blossom | flower crown |
| Pirate, Captain, Arr | pirate hat |

## Items and blocks

- **Harp Seal Spawn Egg**
- **Bucket of Harp Seal Pup**
- **Harp Seal Plush** in six coats (whitecoat, adult, faded, bedlamer, silver and molting). Tamed seals rarely gift the plush that matches their own coat.

## Advancements

Harp Seals, Seal of Approval (tame a seal), Catch of the Day (receive a fish gift), Pup in a Pail, and a hidden one for Disco fans.

## Config

`config/harpseal.json` is created on first launch. Restart the game after editing it.

| Option | Default | Meaning |
|---|---|---|
| `spawnWeight` | 8 | how common seals are |
| `spawnMinGroup`, `spawnMaxGroup` | 3, 6 | group size when spawning |
| `maxHealth` | 20 | health |
| `movementSpeed` | 0.2 | speed |
| `dancing` | true | dance to jukeboxes |
| `slapping` | true | random flipper slaps |
| `huntFish` | true | hunt wild fish |
| `polarBearsHuntSeals` | true | polar bears hunt seals |
| `tameFeedings`, `tameChance` | 3, 3 | fish before taming can succeed, then a 1 in N chance per fish |

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. Use `./gradlew runClient` to try it in a development client.

## License

Code is MIT. Textures, models, animations, sounds and the rest of `src/main/resources/assets/` are All Rights Reserved, and so is the entity model. See `LICENSE`.
