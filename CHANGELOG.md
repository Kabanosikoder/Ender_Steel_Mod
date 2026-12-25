## [1.4.0] - Unreleased

### Changed
- The mod now runs on NeoForge 1.21.1 instead of Fabric. Item, block and enchantment names are unchanged
- Settings are now in `config/endersteel-common.toml`. The old `endersteel.properties` is no longer read, so custom values have to be set again
- Removed the ore generation settings, which never had any effect
- The maximum evasion charges and the Phantom Harvest heal amount now follow the config
- Evasion charges are no longer spent in creative mode or on hits that could not do damage anyway
- Evasion and Repulsive Shriek now need the full armor set, not just the chestplate
- The enchantments can now be found in the enchanting table, except Repulsive Shriek, which is on enchanted books in Ancient City chests
- Ender Streak now goes up to level 3
- Repulsive Shriek now reflects damage after difficulty scaling
- The evasion charge icons move up when you have more than one row of hearts
- The creative tab now has an enchanted book for every enchantment level

### Fixed
- Fixed a crash when hitting with an Ender Steel Sword that has Ender Streak and stored pearls
- Fixed the Void Mace dashing when adding another Eye of Ender, or with a pearl or eye in the off hand
- Fixed Eyes of Ender in the off hand being thrown while holding the Void Mace
- Fixed the Gazing Void overlay disappearing early, and its shake only pushing in one direction
- Fixed random teleports reaching far above the intended height
- Fixed the sword, scythe and Void Mace tooltips
- Fixed missing slot icons in the smithing table

## [1.3.0] - 2025-06-19

### Added
- New weapon: Void Mace
  - Can be charged with up to 4 Ender Pearls or Eyes of Ender (mutually exclusive)
  - Ender Pearl (Sneak + Right Click):
    - Pulls entities in a 30-degree cone in front of you
    - Inflicts Gazing Void and Slowness
    - Effect scales with number of pearls
  - Eye of Ender (Right Click):
    - Dashes in the direction you're facing
    - Burns and inflicts Gazing Void on nearby entities
    - Effect scales with number of eyes

- New enchantment: Gravitide
  - Exclusive to Ender Steel Scythe
  - Each level increases the radius and pull strength of the hit
  - Pulls entities toward you on hit and on kill pulls all surrounding entities

### Fixed
- Fixed Scythe not being enchantable
- Added missing eye texture for Gazing Void overlay effect
- Resolved various tag-related issues with tools

## [1.2.2] - 2025-05-28

### Fixed
- Fixed Repulsive Shriek enchantment not being applicable to Ender Steel Chestplate
- Fixed Ender Steel Sword not being enchantable in anvil
- Made Void Strike and Ender Streak enchantments exclusive to Ender Steel Sword
- Fixed various enchantment tag issues affecting weapon and armor enchantability
