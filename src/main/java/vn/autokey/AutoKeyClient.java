package vn.autokey;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoKeyClient implements ClientModInitializer {
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        if (cooldown > 0) cooldown--;
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;

        BlockEntity be = mc.world.getBlockEntity(hit.getBlockPos());
        if (!(be instanceof VaultBlockEntity vault)) return;

        ItemStack next = vault.getSharedData().getDisplayItem();
        if (next.isEmpty()) return;

        mc.inGameHud.setOverlayMessage(Text.literal("Vault tiếp theo: ").append(next.getName()), false);

        if (!next.isOf(Items.HEAVY_CORE) || cooldown > 0) return;

        PlayerInventory inv = mc.player.getInventory();
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (inv.getStack(i).isOf(Items.OMINOUS_TRIAL_KEY)) { slot = i; break; }
        }
        if (slot == -1) return;

        inv.selectedSlot = slot;
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        cooldown = 20;
    }
}
