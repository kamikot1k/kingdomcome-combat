package com.kingdomcomecombat.compat;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/** Potion-component equivalent backed by 1.20.1's item NBT. */
public final class LegacyPotionContents {
    public static final String DRAGON_BREATH_NAME = "kingdom_come_combat.dragon_breath_arrow";
    private static final String POTION_NAME_KEY = "kingdom_come_combat_potion_name";
    private final Potion potion;
    private final List<StatusEffectInstance> effects;
    private final Integer color;
    private final String customName;

    private LegacyPotionContents(Potion potion, List<StatusEffectInstance> effects, Integer color, String customName) {
        this.potion = potion;
        this.effects = List.copyOf(effects);
        this.color = color;
        this.customName = customName;
    }

    public static LegacyPotionContents from(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        NbtCompound nbt = stack.getNbt();
        if (nbt == null) return null;
        Potion potion = PotionUtil.getPotion(stack);
        List<StatusEffectInstance> effects = PotionUtil.getCustomPotionEffects(stack);
        Integer color = nbt.contains(PotionUtil.CUSTOM_POTION_COLOR_KEY, NbtElement.NUMBER_TYPE)
                ? nbt.getInt(PotionUtil.CUSTOM_POTION_COLOR_KEY) : null;
        String name = nbt.getString(POTION_NAME_KEY);
        if (potion == Potions.EMPTY && effects.isEmpty() && color == null && name.isEmpty()) return null;
        return new LegacyPotionContents(potion, effects, color, name);
    }

    public static LegacyPotionContents dragonBreath(int color) {
        return new LegacyPotionContents(Potions.EMPTY, List.of(), color, DRAGON_BREATH_NAME);
    }

    public boolean hasEffects() {
        return !potion.getEffects().isEmpty() || !effects.isEmpty();
    }

    public Optional<String> customName() {
        return customName.isEmpty() ? Optional.empty() : Optional.of(customName);
    }

    public Optional<Integer> customColor() {
        return Optional.ofNullable(color);
    }

    public void applyTo(ItemStack stack) {
        removeFrom(stack);
        PotionUtil.setPotion(stack, potion);
        PotionUtil.setCustomPotionEffects(stack, effects);
        if (color != null) stack.getOrCreateNbt().putInt(PotionUtil.CUSTOM_POTION_COLOR_KEY, color);
        if (!customName.isEmpty()) stack.getOrCreateNbt().putString(POTION_NAME_KEY, customName);
    }

    public static void removeFrom(ItemStack stack) {
        if (stack.getNbt() == null) return;
        LegacyItemNbt.edit(stack, nbt -> {
            nbt.remove(PotionUtil.POTION_KEY);
            nbt.remove(PotionUtil.CUSTOM_POTION_EFFECTS_KEY);
            nbt.remove(PotionUtil.CUSTOM_POTION_COLOR_KEY);
            nbt.remove(POTION_NAME_KEY);
        });
    }

    public void forEachEffect(Consumer<EffectView> consumer, float ignoredScale) {
        for (StatusEffectInstance effect : potion.getEffects()) consumer.accept(new EffectView(effect));
        for (StatusEffectInstance effect : effects) consumer.accept(new EffectView(effect));
    }

    public void forEachEffect(Consumer<EffectView> consumer) {
        forEachEffect(consumer, 1.0F);
    }

    public record EffectView(StatusEffectInstance effect) {
        public net.minecraft.entity.effect.StatusEffect getEffectType() { return effect.getEffectType(); }
        public int getDuration() { return effect.getDuration(); }
        public int getAmplifier() { return effect.getAmplifier(); }
        public boolean isAmbient() { return effect.isAmbient(); }
        public boolean shouldShowParticles() { return effect.shouldShowParticles(); }
        public boolean shouldShowIcon() { return effect.shouldShowIcon(); }

        public StatusEffectInstance withScaledDuration(float scale) {
            return new StatusEffectInstance(effect.getEffectType(), Math.max(1, Math.round(effect.getDuration() * scale)),
                    effect.getAmplifier(), effect.isAmbient(), effect.shouldShowParticles(), effect.shouldShowIcon());
        }
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof LegacyPotionContents other)) return false;
        return potion == other.potion && Objects.equals(color, other.color) && customName.equals(other.customName)
                && effects.equals(other.effects);
    }

    @Override
    public int hashCode() {
        return Objects.hash(potion, effects, color, customName);
    }
}
