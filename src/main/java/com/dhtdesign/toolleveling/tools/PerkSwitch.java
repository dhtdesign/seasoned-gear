package com.dhtdesign.toolleveling.tools;

import net.minecraft.server.level.ServerPlayer;

/**
 * A perk that players can switch on and off in Tool Settings. All perk lists with switches (SwordPerk, BootsPerk ...) use this.
 * A new list also needs its own line in network/ToolSettingPayload. Without it, ToolSettingPayloadTest fails.
 */
public interface PerkSwitch {

    /** Called on the server when a player clicks the button. Checks the item again before it changes anything. */
    void toggle(ServerPlayer player);
}
