package com.example.hackguard;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HackGuardMod implements ModInitializer {
    public static final String MOD_ID = "hackguard";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final List<String> BLOCKED_BRANDS = List.of(
            "meteor-client",
            "meteor",
            "aristois",
            "wurst",
            "liquidbounce",
            "impact",
            "future",
            "rusherhack",
            "lambda",
            "kami",
            "bleachhack",
            "sigma"
    );

    private static final Map<UUID, String> PLAYER_BRANDS = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        LOGGER.info("HackGuard initialized for Minecraft 1.21.1");

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            UUID playerId = handler.player.getUuid();
            String brand = PLAYER_BRANDS.getOrDefault(playerId, "vanilla");
            String normalized = brand.toLowerCase(Locale.ROOT);

            for (String blocked : BLOCKED_BRANDS) {
                if (normalized.contains(blocked)) {
                    handler.disconnect(Text.literal("§c[HackGuard] Client brand '" + brand + "' is not allowed on this server."));
                    break;
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            PLAYER_BRANDS.remove(handler.player.getUuid());
        });
    }

    public static void recordBrand(UUID playerId, String brand) {
        if (playerId != null && brand != null && !brand.isBlank()) {
            PLAYER_BRANDS.put(playerId, brand.trim());
        }
    }
}
