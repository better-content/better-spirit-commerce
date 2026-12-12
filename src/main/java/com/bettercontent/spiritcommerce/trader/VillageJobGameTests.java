package com.bettercontent.spiritcommerce.trader;

import com.bettercontent.spiritcommerce.BetterSpiritCommerce;
import com.bettercontent.spiritcommerce.config.EconomyPolicy;
import com.bettercontent.spiritcommerce.registry.CurrencyItems;
import com.bettercontent.spiritcommerce.spirit.SpiritKind;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

@PrefixGameTestTemplate(false)
public final class VillageJobGameTests {
    private VillageJobGameTests() {}

    @GameTest(templateNamespace = BetterSpiritCommerce.MOD_ID, template = "empty")
    public static void everyJobCanSellItsLastUseOnlyOnce(GameTestHelper helper) {
        var level = helper.getLevel();
        var buyer = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "village_buyer"));
        var next = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "next_buyer"));
        for (var job : List.of(VillagerProfession.ARMORER, VillagerProfession.BUTCHER, VillagerProfession.CARTOGRAPHER,
                VillagerProfession.CLERIC, VillagerProfession.FARMER, VillagerProfession.FISHERMAN, VillagerProfession.FLETCHER,
                VillagerProfession.LEATHERWORKER, VillagerProfession.LIBRARIAN, VillagerProfession.MASON, VillagerProfession.SHEPHERD,
                VillagerProfession.TOOLSMITH, VillagerProfession.WEAPONSMITH)) {
            var villager = EntityType.VILLAGER.create(level);
            villager.setVillagerData(villager.getVillagerData().setProfession(job));
            var offers = villager.getOffers();
            helper.assertTrue(!offers.isEmpty(), "Empty novice: " + job);
            if (VillageJobGoods.BY_JOB.containsKey(job)) {
                for (int tier = 1; tier <= 5; tier++) {
                    var rows = VillagerTrades.TRADES.get(job).get(tier);
                    helper.assertTrue(rows != null && rows.length > 0, "No listings for " + job + " level " + tier);
                    for (var listing : rows) {
                        var offer = listing.getOffer(villager, level.random);
                        helper.assertTrue(offer != null && matchesOriginalRow(offer, tier, job),
                                "Invalid job selection, currency, price, stock or XP: " + job + " level " + tier);
                    }
                }
            }
            var sale = offers.get(0);
            while (sale.getUses() < sale.getMaxUses() - 1) sale.increaseUses();
            villager.setTradingPlayer(buyer);
            var menu = new MerchantMenu(1, buyer.getInventory(), villager);
            var secondMenu = new MerchantMenu(2, next.getInventory(), villager);
            helper.assertTrue(menu.stillValid(buyer) && !secondMenu.stillValid(next), "Simultaneous buyers: " + job);
            menu.getSlot(0).set(sale.getCostA().copy());
            menu.clicked(2, 0, ClickType.PICKUP, buyer);
            helper.assertTrue(ItemStack.matches(menu.getCarried(), sale.getResult()) && menu.getSlot(0).getItem().isEmpty()
                    && sale.isOutOfStock(), "Last purchase didn't exchange goods and shards: " + job);
            villager.setTradingPlayer(next);
            secondMenu.getSlot(0).set(sale.getCostA().copy());
            secondMenu.clicked(2, 0, ClickType.PICKUP, next);
            helper.assertTrue(!menu.stillValid(buyer) && secondMenu.getCarried().isEmpty()
                    && ItemStack.matches(sale.getCostA(), secondMenu.getSlot(0).getItem())
                    && sale.getUses() == sale.getMaxUses(), "Second buyer spent the same stock: " + job);
            var saved = villager.saveWithoutId(new CompoundTag());
            var restored = EntityType.VILLAGER.create(level);
            restored.load(saved);
            helper.assertTrue(restored.getOffers().createTag().equals(offers.createTag()), "Reload changed stock: " + job);
        }
        helper.assertTrue(!VillagerCatalogue.suppliesStock(VillagerProfession.NONE)
                && !VillagerCatalogue.suppliesStock(VillagerProfession.NITWIT), "Jobless villagers must not sell");
        helper.succeed();
    }

    private static boolean matchesOriginalRow(MerchantOffer offer, int level, VillagerProfession job) {
        String id = ForgeRegistries.ITEMS.getKey(offer.getResult().getItem()).toString();
        if (!VillageJobGoods.BY_JOB.get(job).contains(id) || !offer.getCostB().isEmpty()) return false;
        for (SpiritKind market : SpiritKind.values()) {
            if (!offer.getBaseCostA().is(CurrencyItems.item(market.currencyIdentity()).get())) continue;
            if (EconomyPolicy.villagerRows(market).stream().anyMatch(r -> r.level() == level && r.result().id().equals(id)
                    && r.result().count() == offer.getResult().getCount() && r.cost() == offer.getBaseCostA().getCount()
                    && r.xp() == offer.getXp() && r.maxUses() == offer.getMaxUses())) return true;
        }
        return false;
    }

    @GameTest(templateNamespace = BetterSpiritCommerce.MOD_ID, template = "empty")
    public static void existingFarmerStockIsRecoveredOnlyIfNecessary(GameTestHelper helper) {
        var level = helper.getLevel();
        var farmer = EntityType.VILLAGER.create(level);
        farmer.setVillagerData(farmer.getVillagerData().setProfession(VillagerProfession.FARMER).setLevel(5));
        var saved = farmer.saveWithoutId(new CompoundTag());
        for (String mode : List.of("absent", "empty", "retired", "mixed")) {
            var input = saved.copy();
            var old = new net.minecraft.world.item.trading.MerchantOffers();
            if (mode.equals("retired") || mode.equals("mixed")) old.add(new MerchantOffer(new ItemStack(Items.EMERALD),
                    new ItemStack(Items.APPLE), 4, 2, 0));
            var keep = new MerchantOffer(new ItemStack(Items.WHEAT), new ItemStack(Items.BREAD), 5, 3, 0);
            keep.setToOutOfStock();
            if (mode.equals("mixed")) old.add(keep);
            if (mode.equals("absent")) input.remove("Offers"); else input.put("Offers", old.createTag());
            var restored = EntityType.VILLAGER.create(level);
            restored.load(input);
            var offers = restored.getOffers();
            if (mode.equals("mixed")) {
                helper.assertTrue(offers.size() == 1 && offers.get(0).createTag().equals(keep.createTag()),
                        "Valid exhausted third-party stock was reset");
            } else {
                helper.assertTrue(offers.size() >= 5 && offers.stream().noneMatch(o -> o.getBaseCostA().is(Items.EMERALD)),
                        "Failed to recover a master farmer from " + mode);
            }
        }
        helper.succeed();
    }
}
