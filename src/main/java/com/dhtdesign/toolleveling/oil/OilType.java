package com.dhtdesign.toolleveling.oil;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum OilType implements StringRepresentable {
    VENOM(0x56A94D), FROSTBITE(0x86D3E6), PARALYTIC(0xC5B64A), HEMORRHAGE(0xB33B43),
    DISRUPTION(0xA76DC1), WEAKENING(0x91765B), NULLIFICATION(0x28786D), WITHERING(0x5A526D), BRITTLENESS(0xC68CE2);

    private final int color;
    OilType(int color) { this.color = color; }
    public int color() { return color; }

    public static final Codec<OilType> CODEC = StringRepresentable.fromEnum(OilType::values);

    @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    public String itemId() { return getSerializedName() + "_oil"; }
    public Component title() { return Component.translatable("item.toolleveling." + itemId()); }
    public Component effect() { return Component.translatable("item.toolleveling." + itemId() + ".effect"); }

    public Component title(boolean concentrated) {
        return concentrated ? Component.translatable("toolleveling.oil.concentrated", title()) : title();
    }
}
