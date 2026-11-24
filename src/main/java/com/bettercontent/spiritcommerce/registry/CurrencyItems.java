package com.bettercontent.spiritcommerce.registry;

import com.bettercontent.spiritcommerce.BetterSpiritCommerce;
import com.bettercontent.spiritcommerce.config.EconomyPolicy;
import com.bettercontent.spiritcommerce.spirit.CurrencyIdentity;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Five physical currencies that are themselves ordinary Malum SpiritShardItem reagents. */
public final class CurrencyItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BetterSpiritCommerce.MOD_ID);
    private static final Map<CurrencyIdentity, RegistryObject<Item>> ITEMS_BY_ID = new EnumMap<>(CurrencyIdentity.class);

    static {
        for (CurrencyIdentity identity : CurrencyIdentity.values()) {
            ITEMS_BY_ID.put(identity, ITEMS.register(identity.id() + "_spirit", () -> new CurrencyItem(identity)));
        }
    }

    private CurrencyItems() {}

    public static void register(final IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener(EventPriority.LOWEST, CurrencyItems::hideRetiredItems);
    }

    private static void hideRetiredItems(final BuildCreativeModeTabContentsEvent event) {
        var iterator = event.getEntries().iterator();
        while (iterator.hasNext()) {
            var item = ForgeRegistries.ITEMS.getKey(iterator.next().getKey().getItem());
            if (item != null && (EconomyPolicy.isRetired(item)
                    || CurrencyIdentity.fromLegacyNativeSpirit(item) != null)) iterator.remove();
        }
    }

    public static RegistryObject<Item> item(final CurrencyIdentity identity) {
        return ITEMS_BY_ID.get(identity);
    }
}
