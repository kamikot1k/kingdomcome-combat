package com.kingdomcomecombat.forge;

import com.kingdomcomecombat.KingdomComeCombat;
import com.kingdomcomecombat.client.particle.BloodDropParticle;
import com.kingdomcomecombat.client.particle.BloodMistParticle;
import com.kingdomcomecombat.client.particle.BloodSparkParticle;
import com.kingdomcomecombat.client.particle.BloodTraceParticle;
import com.kingdomcomecombat.client.particle.CombatSparkParticle;
import com.kingdomcomecombat.particle.ModParticles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KingdomComeCombat.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgeParticleProviders {
    private ForgeParticleProviders() {
    }

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.COMBAT_SPARK, CombatSparkParticle.Factory::new);
        event.registerSpriteSet(ModParticles.BLOOD_SPARK, BloodSparkParticle.Factory::new);
        event.registerSpriteSet(ModParticles.BLOOD_DROP, BloodDropParticle.Factory::new);
        event.registerSpriteSet(ModParticles.BLOOD_MIST, BloodMistParticle.Factory::new);
        event.registerSpriteSet(ModParticles.BLOOD_TRACE, BloodTraceParticle.Factory::new);
    }
}
