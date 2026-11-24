package com.bettercontent.spiritcommerce.mixin;

import com.bettercontent.spiritcommerce.api.RenewableAcquisitionPolicy;
import com.bettercontent.spiritcommerce.trader.MerchantCurrencyPolicy;
import com.bettercontent.spiritcommerce.trader.PlagueDoctorCatalogue;
import com.bettercontent.spiritcommerce.trader.VillageStarterOffer;
import com.bettercontent.spiritcommerce.trader.WanderingTraderVisits;
import com.bettercontent.spiritcommerce.trader.WanderingTraderCatalogue;
import com.bettercontent.spiritcommerce.trader.VillagerCatalogue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractVillager.class)
abstract class AbstractVillagerMixin {
    @Shadow protected MerchantOffers offers;
    @Shadow protected abstract void addOffersFromItemListings(
            MerchantOffers offers, VillagerTrades.ItemListing[] listings, int count);

    @Inject(method = "getOffers", at = @At("HEAD"))
    private void betterContentEconomy$restoreMissingStock(final CallbackInfoReturnable<MerchantOffers> callback) {
        if (offers == null && (Object) this instanceof Villager villager && villager.level() instanceof ServerLevel
                && villager.getVillagerData().getLevel() > 1
                && VillagerCatalogue.kindOf(villager.getVillagerData().getProfession()) != null) {
            // With no saved Offers, vanilla would only generate the current level's listings.
            offers = new MerchantOffers();
            betterContentEconomy$addUnlockedOffers(villager, offers);
        }
    }

    @Inject(method = "getOffers", at = @At("RETURN"))
    private void betterContentEconomy$applyTradePolicy(final CallbackInfoReturnable<MerchantOffers> callback) {
        AbstractVillager merchant = (AbstractVillager) (Object) this;
        MerchantOffers offers = callback.getReturnValue();
        boolean hadOffers = !offers.isEmpty();
        MerchantCurrencyPolicy.normalize(offers);
        if (PlagueDoctorCatalogue.isPlagueDoctor(merchant)) {
            PlagueDoctorCatalogue.ensureOffers(merchant, offers);
        }
        if (merchant instanceof WanderingTrader trader
                && trader.getPersistentData().contains(WanderingTraderVisits.THEME_TAG)) {
            WanderingTraderCatalogue.ensureThemedOffers(trader, offers);
            VillageStarterOffer.ensurePresent(trader, offers);
        }
        if (merchant instanceof Villager villager && villager.level() instanceof ServerLevel) {
            if (hadOffers && offers.isEmpty() && VillagerCatalogue.kindOf(villager.getVillagerData().getProfession()) != null) {
                // Loaded villagers may have only retired emerald offers. Do not seed the empty
                // list that vanilla's updateTrades reads before filling a freshly hired novice.
                betterContentEconomy$addUnlockedOffers(villager, offers);
            }
            VillagerCatalogue.ensureFontOfferIfAvailable(villager, offers);
        }
        // Final server-side NPC filter AFTER custom daily/themed/font/third-party appends.
        offers.removeIf(offer -> !RenewableAcquisitionPolicy.allowsMerchant(merchant, offer.getResult()));
    }

    @Unique
    private void betterContentEconomy$addUnlockedOffers(final Villager villager, final MerchantOffers target) {
        var data = villager.getVillagerData();
        var trades = VillagerTrades.TRADES.get(data.getProfession());
        if (trades == null) return;
        for (int level = 1; level <= data.getLevel(); level++) {
            var listings = trades.get(level);
            if (listings != null) addOffersFromItemListings(target, listings, 2);
        }
    }
}
