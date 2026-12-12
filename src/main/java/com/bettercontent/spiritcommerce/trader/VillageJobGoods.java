package com.bettercontent.spiritcommerce.trader;

import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.npc.VillagerProfession;

/** Output selectors, not new trades: the original row owns level, payment, quantity, uses and XP. */
final class VillageJobGoods {
    private VillageJobGoods() {}

    static final Map<VillagerProfession, Set<String>> BY_JOB = Map.of(
            VillagerProfession.FARMER, goods("apple", "bread", "potato", "sugar", "carrot", "bone_meal",
                    "farmersdelight:cabbage", "farmersdelight:onion", "farmersdelight:stuffed_pumpkin_block"),
            VillagerProfession.BUTCHER, goods("cod", "cooked_salmon", "potato", "cooked_beef", "cooked_porkchop",
                    "leather", "farmersdelight:smoked_ham", "farmersdelight:skillet", "farmersdelight:beef_stew"),
            VillagerProfession.FLETCHER, goods("crossbow", "bow", "arrow", "spectral_arrow", "feather", "stick", "target", "tripwire_hook"),
            VillagerProfession.LEATHERWORKER, goods("leather", "leather_boots", "cauldron", "bucket", "string", "tripwire_hook",
                    "lead", "rabbit_foot", "globe_banner_pattern", "cold_sweat:sewing_table"),
            VillagerProfession.LIBRARIAN, goods("book", "bookshelf", "enchanted_book", "writable_book", "paper", "lantern", "map", "name_tag"),
            VillagerProfession.MASON, goods("bricks", "cobblestone_wall", "stone_bricks", "mossy_stone_bricks", "stonecutter",
                    "quartz_block", "terracotta", "decorated_pot", "obsidian", "create:cut_limestone", "create:cut_scoria"),
            VillagerProfession.SHEPHERD, goods("globe_banner_pattern", "shears", "string", "lead", "white_wool", "white_bed",
                    "white_banner", "painting", "flower_banner_pattern"),
            VillagerProfession.TOOLSMITH, goods("compass", "redstone", "stonecutter", "shears", "bucket", "rail", "chain",
                    "flint_and_steel", "tconstruct:repair_kit", "additionalweaponry:wrench"));

    private static Set<String> goods(String... ids) {
        return java.util.Arrays.stream(ids).map(id -> id.contains(":") ? id : "minecraft:" + id)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
