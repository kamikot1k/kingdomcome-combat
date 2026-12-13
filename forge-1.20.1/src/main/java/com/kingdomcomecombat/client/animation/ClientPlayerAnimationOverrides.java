package com.kingdomcomecombat.client.animation;

import com.kingdomcomecombat.KingdomComeCombat;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.gson.AnimationSerializing;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class ClientPlayerAnimationOverrides {
    private static Map<Identifier, KeyframeAnimation> overrides = Map.of();

    private ClientPlayerAnimationOverrides() {
    }

    static KeyframeAnimation get(Identifier id) {
        KeyframeAnimation override = overrides.get(id);
        return override != null ? override : PlayerAnimationRegistry.getAnimation(id);
    }

    // playerAnimator reloads player_animation itself. Keep support for packs
    // overriding individual KCC files under the original plural path.
    public static void applyStandaloneFileOverrides(ResourceManager manager) {
        Map<Identifier, KeyframeAnimation> loaded = new HashMap<>();
        manager.findAllResources("player_animations", id -> id.getPath().endsWith(".json")
                && !id.getPath().equals("player_animations/none.json")
                && !id.getPath().equals("player_animations/neutral.json")).forEach((id, resources) -> {
            Identifier nativeFile = new Identifier(id.getNamespace(),
                    id.getPath().replaceFirst("^player_animations/", "player_animation/"));
            if (resources.size() == 1 && manager.getResource(nativeFile).isPresent()) {
                return;
            }
            try (var input = resources.get(resources.size() - 1).getInputStream()) {
                for (KeyframeAnimation clip : AnimationSerializing.deserializeAnimation(input)) {
                    String name = PlayerAnimationRegistry.serializeTextToString((String) clip.extraData.get("name"));
                    loaded.put(new Identifier(id.getNamespace(), name.toLowerCase(Locale.ROOT)), clip);
                }
            } catch (IOException | RuntimeException e) {
                KingdomComeCombat.LOGGER.warn("Could not load player animation override {}", id, e);
            }
        });
        overrides = Map.copyOf(loaded);
    }
}
