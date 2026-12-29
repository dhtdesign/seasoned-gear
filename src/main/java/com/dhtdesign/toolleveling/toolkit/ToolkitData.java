package com.dhtdesign.toolleveling.toolkit;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * What a Utility Toolkit remembers, saved on the item as toolleveling:utility_toolkit.
 * It never changes by itself: every with... method returns a changed copy that must be put back on the item.
 *
 * @param installed   the installed workstations, without the Crafting Table (that one is always there).
 *                    Ones that are turned off in the config stay in this list.
 * @param selected    the workstation that right-click opens
 * @param anvilDamage how worn the Anvil is: 0 = new, 1 = chipped, 2 = damaged
 * @param id          tells Toolkits apart while a window is open. Made the first time it is used.
 * @param protectGear true = the Trash Can refuses gear. The button in its window changes it.
 * @param templates   the smithing templates stored in its Smithing Table, in the order of the slots
 */
public record ToolkitData(List<Workstation> installed, Workstation selected, int anvilDamage, Optional<UUID> id,
                          boolean protectGear, List<ItemStackTemplate> templates) {

    /** One step after "damaged" the Anvil is gone. */
    public static final int ANVIL_BROKEN = 3;

    public static final ToolkitData EMPTY = new ToolkitData(List.of(), Workstation.CRAFTING_TABLE, 0, Optional.empty(), true, List.of());

    /** A template of a mod that was removed is skipped. Without this the whole Toolkit could not be loaded any more. */
    private static final Codec<List<ItemStackTemplate>> TEMPLATES_CODEC = Codec.either(ItemStackTemplate.CODEC, Codec.PASSTHROUGH).listOf().xmap(
            saved -> saved.stream().flatMap(entry -> entry.left().stream()).toList(),
            templates -> templates.stream().map(Either::<ItemStackTemplate, Dynamic<?>>left).toList());

    public static final Codec<ToolkitData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Workstation.CODEC.listOf().optionalFieldOf("installed", List.of()).forGetter(ToolkitData::installed),
            Workstation.CODEC.optionalFieldOf("selected", Workstation.CRAFTING_TABLE).forGetter(ToolkitData::selected),
            Codec.INT.optionalFieldOf("anvil_damage", 0).forGetter(ToolkitData::anvilDamage),
            UUIDUtil.CODEC.optionalFieldOf("id").forGetter(ToolkitData::id),
            Codec.BOOL.optionalFieldOf("protect_gear", true).forGetter(ToolkitData::protectGear),
            TEMPLATES_CODEC.optionalFieldOf("templates", List.of()).forGetter(ToolkitData::templates)
    ).apply(instance, ToolkitData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToolkitData> STREAM_CODEC = StreamCodec.composite(
            Workstation.STREAM_CODEC.apply(ByteBufCodecs.list()), ToolkitData::installed,
            Workstation.STREAM_CODEC, ToolkitData::selected,
            ByteBufCodecs.VAR_INT, ToolkitData::anvilDamage,
            ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), ToolkitData::id,
            ByteBufCodecs.BOOL, ToolkitData::protectGear,
            ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list()), ToolkitData::templates,
            ToolkitData::new);

    public boolean has(Workstation station) {
        return station == Workstation.CRAFTING_TABLE || installed.contains(station);
    }

    /** How many workstations are unlocked, the Crafting Table included. */
    public int count() {
        return 1 + installed.size();
    }

    /** Adds a workstation. A new Anvil starts undamaged. */
    public ToolkitData withInstalled(Workstation station) {
        if (has(station)) return this;
        List<Workstation> stations = Stream.concat(installed.stream(), Stream.of(station)).sorted().toList();
        return new ToolkitData(stations, selected, station == Workstation.ANVIL ? 0 : anvilDamage, id, protectGear, templates);
    }

    public ToolkitData withSelected(Workstation station) {
        return new ToolkitData(installed, station, anvilDamage, id, protectGear, templates);
    }

    public ToolkitData withId(UUID newId) {
        return new ToolkitData(installed, selected, anvilDamage, Optional.of(newId), protectGear, templates);
    }

    public ToolkitData withProtectGear(boolean on) {
        return new ToolkitData(installed, selected, anvilDamage, id, on, templates);
    }

    public ToolkitData withTemplates(List<ItemStackTemplate> newTemplates) {
        return new ToolkitData(installed, selected, anvilDamage, id, protectGear, List.copyOf(newTemplates));
    }

    /** One step closer to breaking. A broken Anvil is removed, and the Crafting Table is selected instead. */
    public ToolkitData withWornAnvil() {
        if (anvilDamage + 1 < ANVIL_BROKEN) return new ToolkitData(installed, selected, anvilDamage + 1, id, protectGear, templates);
        List<Workstation> left = installed.stream().filter(station -> station != Workstation.ANVIL).toList();
        return new ToolkitData(left, selected == Workstation.ANVIL ? Workstation.CRAFTING_TABLE : selected, 0, id, protectGear, templates);
    }
}
