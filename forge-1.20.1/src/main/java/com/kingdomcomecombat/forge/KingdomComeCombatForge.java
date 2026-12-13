package com.kingdomcomecombat.forge;

import com.kingdomcomecombat.KingdomComeCombat;
import com.kingdomcomecombat.client.KingdomComeCombatClient;
import com.kingdomcomecombat.entity.ModEntities;
import com.kingdomcomecombat.injury.ModStatusEffects;
import com.kingdomcomecombat.item.ModItems;
import com.kingdomcomecombat.particle.ModParticles;
import com.kingdomcomecombat.recipe.ModRecipes;
import com.kingdomcomecombat.sound.ModSounds;
import net.minecraft.registry.RegistryKeys;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

/** Forge loader boundary; gameplay and data stay in the shared 1.20.1 code. */
@Mod(KingdomComeCombat.MOD_ID)
public final class KingdomComeCombatForge {
    public KingdomComeCombatForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::register);
        modBus.addListener(this::setup);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(this::setupClient));
    }

    private void register(RegisterEvent event) {
        var key = event.getRegistryKey();
        if (key.equals(RegistryKeys.STATUS_EFFECT)) {
            ModStatusEffects.registerAll();
        } else if (key.equals(RegistryKeys.SOUND_EVENT)) {
            ModSounds.registerAll();
        } else if (key.equals(RegistryKeys.PARTICLE_TYPE)) {
            ModParticles.registerAll();
        } else if (key.equals(RegistryKeys.ENTITY_TYPE)) {
            ModEntities.register();
        } else if (key.equals(RegistryKeys.ITEM)) {
            ModItems.registerModItems();
        } else if (key.equals(RegistryKeys.RECIPE_SERIALIZER)) {
            ModRecipes.register();
        }
    }

    private void setup(FMLCommonSetupEvent event) {
        if (net.minecraftforge.fml.ModList.get().isLoaded("tprofessions")) ModStatusEffects.useExternalInjuries();
        event.enqueueWork(() -> new KingdomComeCombat().onInitialize());
    }

    private void setupClient(FMLClientSetupEvent event) {
        event.enqueueWork(() -> new KingdomComeCombatClient().initializeClient());
    }
}
