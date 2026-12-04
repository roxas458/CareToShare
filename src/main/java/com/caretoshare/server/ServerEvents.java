package com.caretoshare.server;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
public final class ServerEvents {
 @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
  if (event.getEntity() instanceof ServerPlayer p) OfferManager.tick(p);
 }
 @SubscribeEvent public static void track(PlayerEvent.StartTracking event) {
  if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer target) OfferManager.syncTo(target, observer);
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
  if (event.getEntity() instanceof ServerPlayer p) { OfferManager.forget(p); TransferHandler.forget(p); }
 }
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
  if (event.getEntity() instanceof ServerPlayer p) OfferManager.forget(p);
 }
 @SubscribeEvent public static void death(LivingDeathEvent event) {
  if (event.getEntity() instanceof ServerPlayer p) OfferManager.forget(p);
 }
 private ServerEvents() {}
}
