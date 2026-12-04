package com.caretoshare;
import com.caretoshare.attachment.ModAttachments;
import com.caretoshare.network.ModNetworking;
import com.caretoshare.server.ServerEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
@Mod(CareToShare.MOD_ID)
public final class CareToShare {
 public static final String MOD_ID = "caretoshare";
 public CareToShare(IEventBus modBus) {
  ModAttachments.TYPES.register(modBus);
  modBus.addListener(ModNetworking::register);
  NeoForge.EVENT_BUS.register(ServerEvents.class);
 }
}
