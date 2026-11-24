package com.bettercontent.spiritcommerce.registry;

import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProfessionTextureResourceTest {
    private static final List<String> PROFESSION_NAMES = List.of(
            "sacred_caretaker",
            "wicked_hexbinder",
            "arcane_runescribe",
            "aerial_courier",
            "aqueous_tidekeeper",
            "earthen_stonewarden",
            "infernal_stoker",
            "tempo_clocksmith"
    );

    @Test
    void retiredSpiritProfessionsDoNotShipCustomTextures() {
        for (String professionName : PROFESSION_NAMES) {
            assertTextureAbsent("villager", professionName);
            assertTextureAbsent("zombie_villager", professionName);
        }
    }

    private static void assertTextureAbsent(final String entityType, final String professionName) {
        final String path = "/assets/better_spirit_commerce/textures/entity/"
                + entityType + "/profession/" + professionName + ".png";
        assertNull(ProfessionTextureResourceTest.class.getResource(path), "Retired texture " + path);
    }
}
