package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.Comparator;
import java.util.TreeMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pickaxe perk: press the Prospecting key to learn which kinds of ores are nearby. It never tells where they are or how many.
 * The search happens on the server, and only the names are sent to the player, so a changed game can't read more out of it.
 * Which blocks count is in data/toolleveling/tags/block/prospector_ores.json. Ores placed by a player don't.
 */
public class Prospector {

    /** Whatever the config says, so one scan can't freeze the game. */
    static final int MAX_RADIUS = 32;

    /** The ores it can detect. */
    public static final TagKey<Block> DETECTABLE =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("toolleveling", "prospector_ores"));

    /** The player pressed the Prospecting key (see ProspectPayload). */
    public static void scan(ServerPlayer player) {
        ItemStack pickaxe = player.getMainHandItem();
        if (!ToolProgression.isPickaxe(pickaxe) || player.isSpectator()) return;
        if (!PickaxePerk.PROSPECTOR.allowed()) {
            tell(player, "Prospector is turned off on this server.", ChatFormatting.GRAY);
        } else if (!PickaxePerk.PROSPECTOR.isUnlocked(pickaxe)) {
            tell(player, "Prospector unlocks at pickaxe level " + PickaxePerk.PROSPECTOR.unlockLevel() + ".", ChatFormatting.GRAY);
        } else if (!PickaxePerk.PROSPECTOR.isOn(pickaxe)) {
            tell(player, "Prospector is switched off in Tool Settings.", ChatFormatting.GRAY);
        } else if (ToolProgression.isBroken(pickaxe)) {
            tell(player, "Your tool is broken. Repair it first.", ChatFormatting.RED);
        } else if (cooldownLeft(player) > 0) {
            tell(player, "Prospector is ready in " + (cooldownLeft(player) + 19) / 20 + " s.", ChatFormatting.GRAY);
        } else {
            player.setData(ModAttachments.PROSPECTOR_READY_AT, player.level().getGameTime() + cooldown());
            MutableComponent message = findOres(player.level(), BlockPos.containing(player.getEyePosition()),
                    PickaxePerk.PROSPECTOR.valueFor(pickaxe));
            pulse(player);
            // The durability warning uses the same line on the screen, so it goes behind the result.
            player.sendSystemMessage(message.append(chargeDurability(player, pickaxe)), true);
        }
    }

    private static void tell(ServerPlayer player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal(text).withStyle(color), true);
    }

    private static int cooldown() {
        return ToolConfig.PROSPECTOR_COOLDOWN.get() * 20;
    }

    /** In ticks. It's saved on the player, so another pickaxe or logging out and in again doesn't help. */
    private static long cooldownLeft(ServerPlayer player) {
        long left = player.getData(ModAttachments.PROSPECTOR_READY_AT) - player.level().getGameTime();
        return Math.min(left, cooldown()); // in case the cooldown was made shorter in the config
    }

    /** "Nearby deposits: Diamond, Gold, Iron". In alphabetical order, because any other order could give away what is closest. */
    private static MutableComponent findOres(ServerLevel level, BlockPos center, double radius) {
        TreeMap<String, Component> names = new TreeMap<>();
        int range = (int) Math.ceil(radius);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (pos.distSqr(center) > radius * radius || !level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!state.is(DETECTABLE) || PlacedOres.isPlaced(level, pos)) continue;
            Component name = oreName(state);
            names.putIfAbsent(name.getString(), name);
        }
        if (names.isEmpty()) return Component.literal("No deposits nearby.").withStyle(ChatFormatting.GRAY);

        MutableComponent message = Component.literal("Nearby deposits: ");
        String separator = "";
        for (Component name : names.values()) {
            message.append(separator).append(name);
            separator = ", ";
        }
        return message.withStyle(ChatFormatting.GOLD);
    }

    /**
     * What to call an ore. Iron ore and deepslate iron ore, also from other mods, both have the common tag c:ores/iron: "Iron".
     * Without such a tag, or for a block that isn't called an ore (ancient debris), it's the name of the block.
     */
    private static Component oreName(BlockState state) {
        if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().endsWith("_ore")) {
            String kind = state.tags().map(TagKey::location)
                    .filter(tag -> tag.getNamespace().equals("c") && tag.getPath().startsWith("ores/"))
                    .map(tag -> tag.getPath().substring("ores/".length()))
                    .min(Comparator.naturalOrder()).orElse("");
            if (!kind.isEmpty()) return Component.literal(titleCase(kind));
        }
        return state.getBlock().getName();
    }

    /** nether_iron -> Nether Iron */
    private static String titleCase(String id) {
        StringBuilder text = new StringBuilder();
        for (String word : id.split("[_/]")) {
            if (word.isEmpty()) continue;
            if (!text.isEmpty()) text.append(' ');
            text.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return text.toString();
    }

    /** A soft sound, and a ring of golden sparks that flies outward. The same whatever was found. */
    private static void pulse(ServerPlayer player) {
        ServerLevel level = player.level();
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.2f);
        for (int i = 0; i < 32; i++) {
            double angle = Math.PI * 2 * i / 32;
            // 0 particles means one, that flies in the direction that comes next.
            level.sendParticles(ParticleTypes.WAX_ON, player.getX() + Math.cos(angle) * 0.6, player.getY() + 0.9,
                    player.getZ() + Math.sin(angle) * 0.6, 0, Math.cos(angle), 0, Math.sin(angle), 30);
        }
    }

    /** Takes the durability (Unbreaking doesn't save it), never past the broken point. Returns a warning, or nothing. */
    private static Component chargeDurability(ServerPlayer player, ItemStack pickaxe) {
        int cost = ToolConfig.PROSPECTOR_DURABILITY_COST.get();
        if (cost <= 0 || player.hasInfiniteMaterials() || !pickaxe.isDamageableItem()) return Component.empty();
        int left = Math.max(ToolProgression.brokenAt(), ToolProgression.usesLeft(pickaxe) - cost);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - left);
        if (ToolProgression.isBroken(pickaxe)) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5f, 1.5f);
            return Component.literal(" Your tool broke!").withStyle(ChatFormatting.RED);
        }
        if (left > ToolProgression.lowDurabilityThreshold(pickaxe)) return Component.empty();
        return Component.literal(" Durability low: " + left + " uses left!").withStyle(ChatFormatting.YELLOW);
    }
}
