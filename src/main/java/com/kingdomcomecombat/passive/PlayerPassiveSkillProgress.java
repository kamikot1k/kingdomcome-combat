package com.kingdomcomecombat.passive;

import com.kingdomcomecombat.network.PassiveSkillUnlocksSyncPayload;
import com.kingdomcomecombat.network.PassiveSkillConfigsSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerPassiveSkillProgress {
    private static final String NBT_KEY = "kingdom_come_combat_unlocked_passive_skills";
    private static final String COMBAT_EXPERIENCE_NBT_KEY = "kingdom_come_combat_combat_experience";
    private static final String COMBAT_EXPERIENCE_REMAINDER_NBT_KEY =
            "kingdom_come_combat_combat_experience_remainder";
    private static final ConcurrentHashMap<UUID, Set<String>> UNLOCKED = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> COMBAT_EXPERIENCE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Double> COMBAT_EXPERIENCE_REMAINDER =
            new ConcurrentHashMap<>();

    private PlayerPassiveSkillProgress() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            sync(handler.player);
            ServerPlayNetworking.send(handler.player, PassiveSkillConfigsSyncPayload.current());
        });
    }

    public static boolean isUnlocked(ServerPlayerEntity player, String skillId) {
        return false;
    }

    public static boolean learnWithExperience(ServerPlayerEntity player, String skillId) {
        return false;
    }

    public static Set<String> unlocked(UUID uuid) {
        return Set.of();
    }

    // Existing saves keep their passive progress, but the retired system grants no new experience.
    public static void addCombatExperience(ServerPlayerEntity player, int amount) {
    }

    public static void addCombatExperienceFromVanilla(ServerPlayerEntity player, int vanillaExperience) {
    }

    public static void clearCache() {
        UNLOCKED.clear();
        COMBAT_EXPERIENCE.clear();
        COMBAT_EXPERIENCE_REMAINDER.clear();
    }

    public static void load(ServerPlayerEntity player, ReadView view) {
        Set<String> skills = new HashSet<>();
        String encoded = view.getString(NBT_KEY, "");
        if (!encoded.isBlank()) {
            for (String id : encoded.split(",")) {
                if (!id.isBlank()) {
                    skills.add(id);
                }
            }
        }
        UNLOCKED.put(player.getUuid(), skills);
        COMBAT_EXPERIENCE.put(player.getUuid(), Math.max(0, view.getInt(COMBAT_EXPERIENCE_NBT_KEY, 0)));
        COMBAT_EXPERIENCE_REMAINDER.put(
                player.getUuid(),
                Math.max(0.0, Math.min(0.999999,
                        view.getDouble(COMBAT_EXPERIENCE_REMAINDER_NBT_KEY, 0.0)))
        );
    }

    public static void save(ServerPlayerEntity player, WriteView view) {
        view.putString(NBT_KEY, String.join(",", UNLOCKED.getOrDefault(player.getUuid(), Set.of())));
        view.putInt(COMBAT_EXPERIENCE_NBT_KEY, COMBAT_EXPERIENCE.getOrDefault(player.getUuid(), 0));
        view.putDouble(
                COMBAT_EXPERIENCE_REMAINDER_NBT_KEY,
                COMBAT_EXPERIENCE_REMAINDER.getOrDefault(player.getUuid(), 0.0)
        );
    }

    public static void copy(ServerPlayerEntity oldPlayer, ServerPlayerEntity newPlayer) {
        UNLOCKED.put(newPlayer.getUuid(), new HashSet<>(UNLOCKED.getOrDefault(oldPlayer.getUuid(), Set.of())));
        COMBAT_EXPERIENCE.put(newPlayer.getUuid(), COMBAT_EXPERIENCE.getOrDefault(oldPlayer.getUuid(), 0));
        COMBAT_EXPERIENCE_REMAINDER.put(
                newPlayer.getUuid(),
                COMBAT_EXPERIENCE_REMAINDER.getOrDefault(oldPlayer.getUuid(), 0.0)
        );
    }

    public static void sync(ServerPlayerEntity player) {
        ServerPlayNetworking.send(
                player,
                new PassiveSkillUnlocksSyncPayload(List.of(), 0, 0, 0, 0, 0, 0, 0, 0.0)
        );
    }
}
