package com.bettercontent.spiritcommerce.mixin;

import com.bettercontent.spiritcommerce.trader.VillagerCatalogue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
abstract class VillagerSavedOffersMixin extends AbstractVillager {
    protected VillagerSavedOffersMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void betterContentEconomy$recoverEmptySavedStock(CompoundTag saved, CallbackInfo ci) {
        // Vanilla has now loaded both the profession and Offers. Reset only an explicitly
        // empty list to its uninitialized state; exhausted offers still have rows and uses.
        if (level() instanceof ServerLevel && saved.contains("Offers", CompoundTag.TAG_COMPOUND)
                && offers != null && offers.isEmpty()
                && VillagerCatalogue.suppliesStock(((Villager) (Object) this).getVillagerData().getProfession())) {
            offers = null;
        }
    }
}
