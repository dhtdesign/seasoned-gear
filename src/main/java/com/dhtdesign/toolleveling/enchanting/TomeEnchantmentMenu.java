package com.dhtdesign.toolleveling.enchanting;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.EnchantingTableBlock;

/**
 * Minecraft's own enchanting window (server side; players see the normal screen) that can also enchant a Blank Mastery Tome.
 * For a blank tome only the bottom button works. It needs enough bookshelves and 3 lapis, and takes ALL the levels it
 * shows (30), not just 3. Everything else in the table works as in normal Minecraft.
 * The tooltip of that button is corrected in client/tome/MasteryTomeClient.
 */
class TomeEnchantmentMenu extends EnchantmentMenu {

    private static final int ITEM_SLOT = 0;
    private static final int LAPIS_SLOT = 1;
    /** The bottom button. Minecraft's screen always asks 3 lapis for it, so we do too. */
    private static final int BUTTON = 2;
    private static final int LAPIS_COST = 3;
    /** Where Minecraft's window keeps the enchantment seed: the 4th synced number, after the three button costs. */
    private static final int SEED_DATA = 3;

    private final ServerLevel level;
    private final BlockPos pos;

    TomeEnchantmentMenu(int id, Inventory inventory, ServerLevel level, BlockPos pos) {
        super(id, inventory, ContainerLevelAccess.create(level, pos));
        this.level = level;
        this.pos = pos;
    }

    private boolean hasBlankTome() {
        return slots.get(ITEM_SLOT).getItem().is(ModItems.BLANK_MASTERY_TOME.get());
    }

    /** The bookshelves around the table, counted like Minecraft does (other mods' shelves can count for more or less). */
    private float bookshelves() {
        float power = 0;
        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (EnchantingTableBlock.isValidBookShelf(level, pos, offset)) {
                power += level.getBlockState(pos.offset(offset)).getEnchantPowerBonus(level, pos.offset(offset));
            }
        }
        return power;
    }

    /** Minecraft calls this when the item or lapis changes: work out the three buttons. */
    @Override
    public void slotsChanged(Container container) {
        if (!hasBlankTome()) {
            super.slotsChanged(container);
            return;
        }
        for (int i = 0; i < 3; i++) {
            costs[i] = 0; // 0 = empty button
            enchantClue[i] = -1;
            levelClue[i] = -1;
        }
        if (ToolConfig.MASTERY_TOME_ENABLED.get() && bookshelves() >= ToolConfig.MASTERY_TOME_BOOKSHELVES.get()) {
            costs[BUTTON] = ToolConfig.MASTERY_TOME_XP_LEVELS.get();
            // The screen only switches a button on if it hints at an enchantment. Any one will do: players see our own text.
            enchantClue[BUTTON] = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().findFirst()
                    .map(any -> level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap().getId(any)).orElse(-1);
            levelClue[BUTTON] = 1;
        }
        broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!hasBlankTome()) return super.clickMenuButton(player, button);

        ItemStack lapis = slots.get(LAPIS_SLOT).getItem();
        int xpLevels = costs[BUTTON];
        if (button != BUTTON || xpLevels <= 0 || !ToolConfig.MASTERY_TOME_ENABLED.get()) return false;
        if (!player.hasInfiniteMaterials() && (lapis.getCount() < LAPIS_COST || player.experienceLevel < xpLevels)) return false;

        ItemStack tome = new ItemStack(ModItems.MASTERY_TOME.get());
        // Takes the levels. Creative players keep theirs, but get new random enchantments like everyone else.
        player.onEnchantmentPerformed(tome, player.hasInfiniteMaterials() ? 0 : xpLevels);
        setData(SEED_DATA, player.getEnchantmentSeed());
        lapis.consume(LAPIS_COST, player);
        slots.get(LAPIS_SLOT).set(lapis.isEmpty() ? ItemStack.EMPTY : lapis);
        slots.get(ITEM_SLOT).set(tome); // also clears the buttons, through slotsChanged

        player.awardStat(Stats.ENCHANT_ITEM);
        if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, tome, xpLevels);
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        return true;
    }
}
