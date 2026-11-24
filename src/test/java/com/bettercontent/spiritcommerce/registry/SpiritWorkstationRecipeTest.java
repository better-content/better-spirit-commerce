package com.bettercontent.spiritcommerce.registry;

import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

final class SpiritWorkstationRecipeTest {
    @Test void retiredJobSitesDoNotShipRecipesOrBlockAssets() {
        for (String station : List.of("aerial_waypost", "aqueous_font", "arcane_scriptorium", "earthen_workbench",
                "infernal_kiln", "sacred_reliquary", "tempo_metronome", "wicked_effigy")) {
            for (String directory : List.of("/data/better_spirit_commerce/recipes/",
                    "/data/better_spirit_commerce/loot_tables/blocks/",
                    "/assets/better_spirit_commerce/blockstates/", "/assets/better_spirit_commerce/models/block/",
                    "/assets/better_spirit_commerce/models/item/")) {
                String path = directory + station + ".json";
                assertNull(getClass().getResource(path), "Retired job site still ships " + path);
            }
        }
    }
}
