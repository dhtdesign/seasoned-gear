package com.dhtdesign.toolleveling.upgrade.sniper;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;

/** Bolts are intentionally not in the vanilla arrows tag: only the active Sniper system supplies them. */
public class SpecialBoltItem extends ArrowItem {
    public enum Kind {
        SNIPER("sniper_bolt"), ARMOR_PIERCING("armor_piercing_bolt"),
        INCENDIARY("incendiary_bolt"), EXPLOSIVE("explosive_bolt"),
        HIGH_EXPLOSIVE("high_explosive_bolt"), FRAGMENTATION("fragmentation_bolt"),
        HOLLOW_POINT("hollow_point_bolt"), CRYOGENIC("cryogenic_bolt"), SHOCK("shock_bolt");

        private final String id;
        Kind(String id) { this.id = id; }
        public Component effect() { return Component.translatable("item.toolleveling." + id + ".effect"); }
    }

    private final Kind kind;

    public SpecialBoltItem(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    public static boolean isBolt(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof SpecialBoltItem;
    }

    public static Kind kind(ItemStack stack) {
        return stack.getItem() instanceof SpecialBoltItem bolt ? bolt.kind : null;
    }
}
