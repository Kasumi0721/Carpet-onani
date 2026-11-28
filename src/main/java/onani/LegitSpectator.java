package onani;

import carpet.CarpetServer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class LegitSpectator {
    private record Saved(ResourceKey<Level> dimension, double x, double y, double z, float yaw, float pitch, GameType gameMode) {
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, Saved> SAVED = new HashMap<>();
    private static Path storageFile;

    private LegitSpectator() {
    }

    public static boolean isReturning(UUID playerId) {
        return SAVED.containsKey(playerId);
    }

    public static void store(ServerPlayer player) {
        SAVED.put(player.getUUID(), new Saved(
            player.level().dimension(),
            player.getX(), player.getY(), player.getZ(),
            player.getYRot(), player.getXRot(),
            player.gameMode()
        ));
        save();
    }

    public static boolean restore(ServerPlayer player) {
        Saved saved = SAVED.remove(player.getUUID());
        if (saved == null) {
            return false;
        }
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            saved = null;
            return false;
        }
        ServerLevel level = server.getLevel(saved.dimension());
        if (level == null) {
            save();
            return false;
        }
        if (saved.gameMode() != GameType.SPECTATOR) {
            player.setGameMode(saved.gameMode());
        }
        player.teleport(new TeleportTransition(
            level,
            new Vec3(saved.x(), saved.y(), saved.z()),
            Vec3.ZERO,
            saved.yaw(),
            saved.pitch(),
            TeleportTransition.DO_NOTHING
        ));
        save();
        return true;
    }

    public static void restoreAll() {
        MinecraftServer server = CarpetServer.minecraft_server;
        if (server == null) {
            return;
        }
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            if (player.gameMode() == GameType.SPECTATOR) {
                restore(player);
            }
        }
    }

    public static void load(MinecraftServer server) {
        SAVED.clear();
        storageFile = server.getWorldPath(LevelResource.ROOT).resolve("onani_spectator.json");
        if (!Files.exists(storageFile)) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(storageFile, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                UUID id;
                try {
                    id = UUID.fromString(entry.getKey());
                } catch (IllegalArgumentException e) {
                    continue;
                }
                JsonObject value = entry.getValue().getAsJsonObject();
                Identifier dimension = Identifier.tryParse(value.get("dimension").getAsString());
                if (dimension == null) {
                    continue;
                }
                GameType mode;
                try {
                    mode = GameType.valueOf(value.get("gameMode").getAsString());
                } catch (IllegalArgumentException e) {
                    mode = GameType.SURVIVAL;
                }
                SAVED.put(id, new Saved(
                    ResourceKey.create(Registries.DIMENSION, dimension),
                    value.get("x").getAsDouble(),
                    value.get("y").getAsDouble(),
                    value.get("z").getAsDouble(),
                    value.get("yaw").getAsFloat(),
                    value.get("pitch").getAsFloat(),
                    mode
                ));
            }
        } catch (IOException | RuntimeException e) {
            SAVED.clear();
        }
    }

    public static void save() {
        if (storageFile == null) {
            return;
        }
        JsonObject root = new JsonObject();
        for (Map.Entry<UUID, Saved> entry : SAVED.entrySet()) {
            Saved saved = entry.getValue();
            JsonObject value = new JsonObject();
            value.addProperty("dimension", saved.dimension().identifier().toString());
            value.addProperty("x", saved.x());
            value.addProperty("y", saved.y());
            value.addProperty("z", saved.z());
            value.addProperty("yaw", saved.yaw());
            value.addProperty("pitch", saved.pitch());
            value.addProperty("gameMode", saved.gameMode().name());
            root.add(entry.getKey().toString(), value);
        }
        try {
            Path parent = storageFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(storageFile, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            SAVED.clear();
        }
    }
}
