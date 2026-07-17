// Copy to: kubejs/server_scripts/weapon_leveling_tags.js
// Pure KubeJS tag sync — no Java registry classes (Fabric-safe).

ServerEvents.tags('item', event => {
  const TAG_SYNC = [
    ['minecraft:swords', 'weaponleveling:swords'],
    ['minecraft:axes', 'weaponleveling:axes'],
    ['minecraft:helmets', 'weaponleveling:helmets'],
    ['minecraft:chestplates', 'weaponleveling:chestplates'],
    ['minecraft:leggings', 'weaponleveling:leggings'],
    ['minecraft:boots', 'weaponleveling:boots'],
    ['c:swords', 'weaponleveling:swords'],
    ['c:axes', 'weaponleveling:axes'],
    ['c:helmets', 'weaponleveling:helmets'],
    ['c:chestplates', 'weaponleveling:chestplates'],
    ['c:leggings', 'weaponleveling:leggings'],
    ['c:boots', 'weaponleveling:boots'],
    ['c:tools/swords', 'weaponleveling:swords'],
    ['c:tools/axes', 'weaponleveling:axes'],
    ['fabric:swords', 'weaponleveling:swords'],
    ['fabric:axes', 'weaponleveling:axes'],
    ['fabric:helmets', 'weaponleveling:helmets'],
    ['fabric:chestplates', 'weaponleveling:chestplates'],
    ['fabric:leggings', 'weaponleveling:leggings'],
    ['fabric:boots', 'weaponleveling:boots'],
    ['tconstruct:modifiable/melee/primary', 'weaponleveling:swords'],
    ['arsenal:big_weapons', 'weaponleveling:swords'],
    ['too_many_bows:bows', 'weaponleveling:bows'],
    ['tconstruct:modifiable/ranged/bows', 'weaponleveling:bows'],
    ['tconstruct:modifiable/ranged/crossbows', 'weaponleveling:crossbows'],
    ['arsenal:ranged_weapons', 'weaponleveling:bows']
  ]

  // Full mod:item ids — used when the path alone would be too ambiguous.
  const EXACT_IDS = [
    ['weaponleveling:swords', 'bossesunleashed:celestial_jellyfish_umbrella'],
    ['weaponleveling:swords', 'minecells:tentacle'],
    ['weaponleveling:swords', 'minecells:crowbar'],
    ['weaponleveling:swords', 'minecells:nutcracker'],
    ['weaponleveling:swords', 'minecells:flint']
  ]

  // Exact item path (any namespace) — unique weapon names with no safe partial.
  const EXACT_PATHS = [
    ['weaponleveling:swords', 'life_stealer'],
    ['weaponleveling:swords', 'sharpened_candy_cane'],
    ['weaponleveling:swords', 'divider'],
    ['weaponleveling:swords', 'whisper_of_the_abyss'],
    ['weaponleveling:swords', 'dagger_of_greed'],
    ['weaponleveling:swords', 'stormlander'],
    ['weaponleveling:swords', 'creeper_shard'],
    ['weaponleveling:swords', 'endersoul_hand'],
    ['weaponleveling:bows', 'bow_bubble_burster']
  ]

  // Items to fully skip before any pattern matching.
  const EXCLUDED_PATHS = new Set([
    'warming_coat',
    'cooling_coat'
  ])

  // Weapon type at the start of the id path.
  const PREFIX_WEAPON_PATTERNS = [
    [/^whip_/, 'weaponleveling:swords'],
    [/^spear_/, 'weaponleveling:swords'],
    [/^staff_/, 'weaponleveling:swords'],
    [/^soul_dagger_/, 'weaponleveling:swords'],
    [/^glaive_/, 'weaponleveling:swords'],
    [/^double_axe_/, 'weaponleveling:axes']
  ]

  // Optional trailing digits cover names like helmet2, helmet3, sword2, etc.
  const ARMOR_PATTERNS = [
    [/(?:helmet|heaume|helm|tiara|hood|crown|hat|mask|cap|armor_head)(?:\d+)?$/, 'weaponleveling:helmets'],
    [/(?:chestplate|brigantine|cuirass|tunic|robe|jacket|coat|armor_chest)(?:\d+)?$/, 'weaponleveling:chestplates'],
    [/(?:leggings|greaves|pants|legs|armor_legs)(?:\d+)?$/, 'weaponleveling:leggings'],
    [/(?:boots|shoes|footgear|sandals|armor_feet)(?:\d+)?$/, 'weaponleveling:boots']
  ]

  const WEAPON_PATTERNS = [
    [/cinder_sword_\d+$/, 'weaponleveling:swords'],
    [/hatchet$/, 'weaponleveling:axes'],
    [/sickle$/, 'weaponleveling:swords'],
    [/machete$/, 'weaponleveling:swords'],
    [/_sythe$/, 'weaponleveling:swords'],
    [/_club$/, 'weaponleveling:swords'],
    [/_claw$/, 'weaponleveling:swords'],
    [/_cutter$/, 'weaponleveling:swords'],
    [/^trident(?:\d+)?$/, 'weaponleveling:tridents'],
    [/(?:sword|blade|dagger|cleaver|mace|hammer|scythe|spear|staff|wand|saber|katana|rapier|claymore|halberd|glaive|lance)(?:\d+)?$/, 'weaponleveling:swords'],
    [/pickaxe(?:\d+)?$/, null],
    [/axe(?:\d+)?$/, 'weaponleveling:axes'],
    [/bow(?:\d+)?$/, 'weaponleveling:bows'],
    [/crossbow(?:\d+)?$/, 'weaponleveling:crossbows']
  ]

  function safeSync(fromTag, toTag) {
    try {
      event.get(fromTag).getObjectIds().forEach(itemId => event.add(toTag, itemId))
    } catch (ignored) {
    }
  }

  TAG_SYNC.forEach(([fromTag, toTag]) => safeSync(fromTag, toTag))

  // Name-based fallback for mod items that never joined common tags.
  Ingredient.all.getItemIds().forEach(itemId => {
    const id = String(itemId)
    const path = id.split(':')[1] || ''
    if (!path || path === 'air') return

    // Skip explicitly excluded items before any pattern matching.
    if (EXCLUDED_PATHS.has(path)) return

    for (const [tag, exactId] of EXACT_IDS) {
      if (id === exactId) {
        event.add(tag, id)
        return
      }
    }

    for (const [tag, exactPath] of EXACT_PATHS) {
      if (path === exactPath) {
        event.add(tag, id)
        return
      }
    }

    for (const [pattern, tag] of ARMOR_PATTERNS) {
      if (pattern.test(path)) {
        event.add(tag, id)
        return
      }
    }

    for (const [pattern, tag] of PREFIX_WEAPON_PATTERNS) {
      if (pattern.test(path)) {
        event.add(tag, id)
        return
      }
    }

    for (const [pattern, tag] of WEAPON_PATTERNS) {
      if (pattern.test(path)) {
        // A null tag (e.g. pickaxe) means "skip"; matching here stops the
        // broader axe rule below from grabbing it.
        if (tag) event.add(tag, id)
        return
      }
    }
  })

  console.info('[Easycraft] Weapon Leveling tags applied.')
})
