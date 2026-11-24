package com.bettercontent.spiritcommerce.trader;

import com.bettercontent.spiritcommerce.spirit.SpiritKind;
import com.bettercontent.spiritcommerce.spirit.CurrencyIdentity;
import com.bettercontent.spiritcommerce.registry.CurrencyItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/** One matching-spirit purchase grants two eggs with the matching vanilla profession. */
public final class VillageStarterOffer {
    public static final int SPIRIT_COST = 2;
    public static final int VILLAGER_COUNT = 2;

    private VillageStarterOffer() {}

    public static void ensurePresent(final WanderingTrader trader, final MerchantOffers offers) {
        WanderingTraderTheme theme = WanderingTraderTheme.fromId(trader.getPersistentData().getString(WanderingTraderVisits.THEME_TAG));
        if (theme == null) return;
        SpiritKind kind = theme.spirit();
        String profession = VillagerCatalogue.professionId(kind);
        for (MerchantOffer offer : offers) {
            if (!offer.getResult().is(Items.VILLAGER_SPAWN_EGG)) continue;
            var data = offer.getResult().getOrCreateTagElement("EntityTag").getCompound("VillagerData");
            if (!profession.equals(data.getString("profession"))) {
                data.putString("profession", profession);
                offer.getResult().getOrCreateTagElement("EntityTag").put("VillagerData", data);
            }
            return;
        }
        Item spirit = CurrencyItems.item(kind.currencyIdentity()).get();
        ItemStack eggs = new ItemStack(Items.VILLAGER_SPAWN_EGG, VILLAGER_COUNT);
        CompoundTag entity = eggs.getOrCreateTagElement("EntityTag");
        CompoundTag data = new CompoundTag();
        data.putString("type", "minecraft:plains");
        data.putString("profession", profession);
        data.putInt("level", 1);
        entity.put("VillagerData", data);
        offers.add(new MerchantOffer(new ItemStack(spirit, SPIRIT_COST), eggs, 1, 0, 0.0F));
    }
}
