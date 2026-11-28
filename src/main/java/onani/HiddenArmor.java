package onani;

import carpet.CarpetServer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class HiddenArmor {
    public static final List<EquipmentSlot> ARMOR_SLOTS = List.of(
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    );

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, EnumSet<EquipmentSlot>> HIDDEN = new HashMap<>();
    private static Path storageFile;

    private HiddenArmor() {
    }

    public static String slotName(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> "helmet";
            case CHEST -> "chestplate";
            case LEGS -> "leggings";
            case FEET -> "boots";
            default -> slot.getName();
        };
    }

    public static boolean isHidden(UUID playerId, EquipmentSlot slot) {
        EnumSet<EquipmentSlot> slots = HIDDEN.get(playerId);
        return slots != null && slots.contains(slot);
    }

    public static boolean anyHidden(UUID playerId) {
        EnumSet<EquipmentSlot> slots = HIDDEN.get(playerId);
        return slots != null && !slots.isEmpty();
    }

    public static List<EquipmentSlot> hiddenSlots(UUID playerId) {
        EnumSet<EquipmentSlot> slots = HIDDEN.get(playerId);
        if (slots == null || slots.isEmpty()) {
            return List.of();
        }
        return ARMOR_SLOTS.stream().filter(slots::contains).toList();
    }

    public static void set(UUID playerId, EquipmentSlot slot, boolean hidden) {
        EnumSet<EquipmentSlot> slots = HIDDEN.computeIfAbsent(playerId, id -> EnumSet.noneOf(EquipmentSlot.class));
        if (hidden) {
            slots.add(slot);
        } else {
            slots.remove(slot);
        }
        if (slots.isEmpty()) {
            HIDDEN.remove(playerId);
        }
        save();
    }

    public static void clear(UUID playerId) {
        if (HIDDEN.remove(playerId) != null) {
            save();
        }
    }

    public static Packet<?> filter(ServerPlayer receiver, Packet<?> packet) {
        if (!OnaniSettings.hideArmor) {
            return packet;
        }
        if (!(packet instanceof ClientboundSetEquipmentPacket equipment)) {
            return packet;
        }
        ServerLevel level = receiver.level();
        Entity entity = level.getEntity(equipment.getEntity());
        if (!(entity instanceof ServerPlayer target) || target == receiver) {
            return packet;
        }
        EnumSet<EquipmentSlot> hidden = HIDDEN.get(target.getUUID());
        if (hidden == null || hidden.isEmpty()) {
            return packet;
        }
        List<Pair<EquipmentSlot, ItemStack>> slots = equipment.getSlots();
        List<Pair<EquipmentSlot, ItemStack>> filtered = null;
        for (int i = 0; i < slots.size(); i++) {
            Pair<EquipmentSlot, ItemStack> entry = slots.get(i);
            if (hidden.contains(entry.getFirst()) && !entry.getSecond().isEmpty()) {
                if (filtered == null) {
                    filtered = new ArrayList<>(slots);
                }
                filtered.set(i, Pair.of(entry.getFirst(), ItemStack.EMPTY));
            }
        }
        if (filtered == null) {
            return packet;
        }
        return new ClientboundSetEquipmentPacket(equipment.getEntity(), filtered);
    }

    public static void refresh(ServerPlayer target) {
        MinecraftServer server = CarpetServer.minecraft_server;
        if (server == null) {
            return;
        }
        List<Pair<EquipmentSlot, ItemStack>> slots = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            slots.add(Pair.of(slot, target.getItemBySlot(slot)));
        }
        ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(target.getId(), slots);
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (viewer == target || viewer.level() != target.level()) {
                continue;
            }
            viewer.connection.send(packet);
        }
    }

    public static void refreshAll() {
        MinecraftServer server = CarpetServer.minecraft_server;
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            refresh(player);
        }
    }

    public static void load(MinecraftServer server) {
        HIDDEN.clear();
        storageFile = server.getWorldPath(LevelResource.ROOT).resolve("onani_hidden_armor.json");
        if (!Files.exists(storageFile)) {
            return;
        }
        try {
            String content = Files.readString(storageFile, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(content).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                UUID id;
                try {
                    id = UUID.fromString(entry.getKey());
                } catch (IllegalArgumentException e) {
                    continue;
                }
                EnumSet<EquipmentSlot> slots = EnumSet.noneOf(EquipmentSlot.class);
                JsonArray array = entry.getValue().getAsJsonArray();
                for (JsonElement element : array) {
                    EquipmentSlot slot = parseSlot(element.getAsString());
                    if (slot != null) {
                        slots.add(slot);
                    }
                }
                if (!slots.isEmpty()) {
                    HIDDEN.put(id, slots);
                }
            }
        } catch (IOException | RuntimeException e) {
            HIDDEN.clear();
        }
    }

    public static void save() {
        if (storageFile == null) {
            return;
        }
        JsonObject root = new JsonObject();
        for (Map.Entry<UUID, EnumSet<EquipmentSlot>> entry : HIDDEN.entrySet()) {
            JsonArray array = new JsonArray();
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                if (entry.getValue().contains(slot)) {
                    array.add(slot.name());
                }
            }
            if (!array.isEmpty()) {
                root.add(entry.getKey().toString(), array);
            }
        }
        try {
            Path parent = storageFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(storageFile, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            HIDDEN.clear();
        }
    }

    private static EquipmentSlot parseSlot(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return switch (lower) {
            case "head", "helmet" -> EquipmentSlot.HEAD;
            case "chest", "chestplate" -> EquipmentSlot.CHEST;
            case "legs", "leggings" -> EquipmentSlot.LEGS;
            case "feet", "boots" -> EquipmentSlot.FEET;
            default -> null;
        };
    }
}
