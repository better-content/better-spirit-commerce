package com.bettercontent.spiritcommerce.registry;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class CurrencyModelResourceTest {
    @Test
    void eachOfFiveRealReagentsHasAnItemModel() throws Exception {
        Map<String, String> parents = Map.of(
                "power_spirit", "malum:item/infernal_spirit",
                "motion_spirit", "malum:item/aerial_spirit",
                "endurance_spirit", "malum:item/aqueous_spirit",
                "renewal_spirit", "malum:item/sacred_spirit",
                "control_spirit", "malum:item/wicked_spirit");
        Path models = Path.of("src/main/resources/assets/better_spirit_commerce/models/item");
        parents.forEach((item, parent) -> {
            try {
                var model = JsonParser.parseString(Files.readString(models.resolve(item + ".json"))).getAsJsonObject();
                assertEquals(parent, model.get("parent").getAsString(), item);
            } catch (Exception error) {
                throw new AssertionError("Missing or unreadable model for " + item, error);
            }
        });
    }
}
