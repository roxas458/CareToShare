package com.caretoshare.client;
import com.caretoshare.CareToShare;
import com.caretoshare.attachment.ModAttachments;
import com.caretoshare.network.AcceptOfferC2SPayload;
import com.caretoshare.network.OfferStateC2SPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid = CareToShare.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ClientEvents {
 private static LocalPlayer previousPlayer;
 private static boolean active, mustRelease, previousDown;
 private static int slot, heartbeat;
 private static ItemStack identity = ItemStack.EMPTY;
 private ClientEvents() {}
 public static boolean localOffering(Player player) { return player == previousPlayer && active; }
 @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
  Minecraft mc = Minecraft.getInstance();
  LocalPlayer player = mc.player;
  if (player != previousPlayer || mc.getConnection() == null) {
   active = false; mustRelease = true; previousDown = false; identity = ItemStack.EMPTY; previousPlayer = player;
  }
  if (player == null || mc.getConnection() == null) return;
  boolean down = ModKeyMappings.OFFER.isDown();
  boolean usable = mc.screen == null && mc.isWindowActive() && player.isAlive() && !player.isSpectator()
    && !player.isSleeping() && !player.isUsingItem() && !player.getMainHandItem().isEmpty();
  if (!down) mustRelease = false;
  if (active && (!down || !usable || slot != player.getInventory().selected || !ItemStack.isSameItemSameComponents(identity, player.getMainHandItem()))) {
   active = false; mustRelease = down;
   PacketDistributor.sendToServer(new OfferStateC2SPayload(OfferStateC2SPayload.STOP, slot));
  }
  if (!active && down && !previousDown && !mustRelease && usable) {
   active = true; slot = player.getInventory().selected; heartbeat = 0;
   identity = player.getMainHandItem().copyWithCount(1);
   PacketDistributor.sendToServer(new OfferStateC2SPayload(OfferStateC2SPayload.START, slot));
  } else if (active && ++heartbeat >= 10) {
   heartbeat = 0;
   PacketDistributor.sendToServer(new OfferStateC2SPayload(OfferStateC2SPayload.HEARTBEAT, slot));
  }
  previousDown = down;
 }
 @SubscribeEvent public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
  if (!event.isUseItem()) return;
  Minecraft mc = Minecraft.getInstance();
  if (mc.player == null || mc.getConnection() == null || !(mc.hitResult instanceof EntityHitResult hit)
     || !(hit.getEntity() instanceof Player target) || target == mc.player
     || !target.getData(ModAttachments.OFFERING) || target.getMainHandItem().isEmpty()) return;
  event.setCanceled(true);
  event.setSwingHand(false);
  if (event.getHand() == InteractionHand.MAIN_HAND) PacketDistributor.sendToServer(new AcceptOfferC2SPayload(target.getId()));
 }
}
