package com.caretoshare.server;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
public final class TransferHandler {
 private static final Map<ServerPlayer, Integer> LAST_ATTEMPT = new WeakHashMap<>();
 private record Change(int slot, ItemStack replacement) {}
 private TransferHandler() {}
 public static boolean tryTransfer(ServerPlayer giver, ServerPlayer receiver) {
  if (giver == receiver || giver.level() != receiver.level() || !receiver.isAlive()
    || receiver.isSpectator() || receiver.isSleeping() || receiver.containerMenu != receiver.inventoryMenu) return false;
  Integer last = LAST_ATTEMPT.get(receiver);
  if (last != null && receiver.tickCount - last < 4) return false;
  LAST_ATTEMPT.put(receiver, receiver.tickCount);
  if (!receiver.canInteractWithEntity(giver, 0.0) || !receiver.hasLineOfSight(giver) || !OfferManager.active(giver)) return false;
  ItemStack source = giver.getMainHandItem();
  int amount = receiver.isShiftKeyDown() ? source.getCount() : 1;
  Inventory inv = receiver.getInventory();
  List<Change> plan = new ArrayList<>();
  int remaining = amount, selected = inv.selected;
  if (inv.getItem(selected).isEmpty()) {
   int take = Math.min(remaining, Math.min(source.getMaxStackSize(), inv.getMaxStackSize()));
   plan.add(new Change(selected, source.copyWithCount(take))); remaining -= take;
  }
  for (int i = 0; i < inv.items.size() && remaining > 0; i++) {
   ItemStack existing = inv.getItem(i);
   if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, source)) continue;
   int space = Math.min(existing.getMaxStackSize(), inv.getMaxStackSize()) - existing.getCount();
   if (space <= 0) continue;
   int take = Math.min(remaining, space);
   plan.add(new Change(i, existing.copyWithCount(existing.getCount() + take))); remaining -= take;
  }
  for (int i = 0; i < inv.items.size() && remaining > 0; i++) {
   if (i == selected || !inv.getItem(i).isEmpty()) continue;
   int take = Math.min(remaining, Math.min(source.getMaxStackSize(), inv.getMaxStackSize()));
   plan.add(new Change(i, source.copyWithCount(take))); remaining -= take;
  }
  if (remaining != 0) return false;
  source.shrink(amount);
  if (source.isEmpty()) giver.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
  for (Change change : plan) inv.setItem(change.slot(), change.replacement());
  giver.getInventory().setChanged(); inv.setChanged();
  giver.containerMenu.broadcastChanges(); receiver.containerMenu.broadcastChanges();
  giver.swing(InteractionHand.MAIN_HAND, true); receiver.swing(InteractionHand.MAIN_HAND, true);
  receiver.level().playSound(null, receiver.getX(), receiver.getY(), receiver.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.0F);
  OfferManager.tick(giver);
  return true;
 }
 public static void forget(ServerPlayer player) { LAST_ATTEMPT.remove(player); }
}
