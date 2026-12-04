package com.caretoshare.network;
import com.caretoshare.attachment.ModAttachments;
import com.caretoshare.server.OfferManager;
import com.caretoshare.server.TransferHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class ModNetworking {
 public static void register(RegisterPayloadHandlersEvent event) {
  var registrar = event.registrar("1");
  registrar.playToServer(OfferStateC2SPayload.TYPE, OfferStateC2SPayload.STREAM_CODEC, (payload, context) -> {
   if (context.player() instanceof ServerPlayer player) OfferManager.input(player, payload);
  });
  registrar.playToServer(AcceptOfferC2SPayload.TYPE, AcceptOfferC2SPayload.STREAM_CODEC, (payload, context) -> {
   if (context.player() instanceof ServerPlayer player && player.level().getEntity(payload.entityId()) instanceof ServerPlayer giver) TransferHandler.tryTransfer(giver, player);
  });
  registrar.playToClient(OfferStateS2CPayload.TYPE, OfferStateS2CPayload.STREAM_CODEC, (payload, context) -> {
   if (context.player().level().isClientSide() && context.player().level().getEntity(payload.entityId()) instanceof Player player) player.setData(ModAttachments.OFFERING, payload.offering());
  });
 }
 private ModNetworking() {}
}
