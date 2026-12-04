package com.caretoshare.server;
import com.caretoshare.attachment.ModAttachments;
import com.caretoshare.network.OfferStateC2SPayload;
import com.caretoshare.network.OfferStateS2CPayload;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
public final class OfferManager {
 private static final int TIMEOUT = 40;
 private record Offer(int slot, ItemStack identity, int lastHeartbeat) {}
 private static final Map<ServerPlayer, Offer> OFFERS = new WeakHashMap<>();
 private static final Map<ServerPlayer, Integer> LAST_START = new WeakHashMap<>();
 private OfferManager() {}
 public static void input(ServerPlayer player, OfferStateC2SPayload input) {
  if (input.action() == OfferStateC2SPayload.STOP) { stop(player); return; }
  int now = player.tickCount;
  if (input.action() == OfferStateC2SPayload.START) {
   Integer last = LAST_START.get(player);
   if (last != null && now - last < 2) return;
   LAST_START.put(player, now);
   if (OFFERS.containsKey(player)) return;
   if (!eligible(player) || input.slot() != player.getInventory().selected) return;
   OFFERS.put(player, new Offer(input.slot(), player.getMainHandItem().copyWithCount(1), now));
   player.setData(ModAttachments.OFFERING, true);
   broadcast(player);
  } else if (input.action() == OfferStateC2SPayload.HEARTBEAT) {
   Offer offer = OFFERS.get(player);
   if (offer == null) return;
   if (!valid(player) || input.slot() != offer.slot()) { stop(player); return; }
   if (now - offer.lastHeartbeat() < 5) return;
   OFFERS.put(player, new Offer(offer.slot(), offer.identity(), now));
   broadcast(player);
  }
 }
 private static boolean eligible(ServerPlayer p) {
  return p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isUsingItem()
    && p.containerMenu == p.inventoryMenu && !p.getMainHandItem().isEmpty();
 }
 public static boolean valid(ServerPlayer player) {
  Offer offer = OFFERS.get(player);
  return offer != null && eligible(player) && player.getInventory().selected == offer.slot()
    && ItemStack.isSameItemSameComponents(player.getMainHandItem(), offer.identity())
    && player.tickCount - offer.lastHeartbeat() <= TIMEOUT;
 }
 public static boolean active(ServerPlayer player) {
  if (valid(player)) return true;
  stop(player); return false;
 }
 public static void tick(ServerPlayer player) { if (OFFERS.containsKey(player) && !valid(player)) stop(player); }
 public static void stop(ServerPlayer player) {
  OFFERS.remove(player);
  if (player.getData(ModAttachments.OFFERING)) {
   player.setData(ModAttachments.OFFERING, false); broadcast(player);
  }
 }
 public static void forget(ServerPlayer player) { stop(player); LAST_START.remove(player); }
 public static void broadcast(ServerPlayer player) {
  PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new OfferStateS2CPayload(player.getId(), player.getData(ModAttachments.OFFERING)));
 }
 public static void syncTo(ServerPlayer target, ServerPlayer observer) {
  PacketDistributor.sendToPlayer(observer, new OfferStateS2CPayload(target.getId(), active(target)));
 }
}
