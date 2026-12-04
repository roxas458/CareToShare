package com.caretoshare.client;
import com.caretoshare.CareToShare;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid = CareToShare.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ModKeyMappings {
 public static final KeyMapping OFFER = new KeyMapping("key.caretoshare.offer", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.caretoshare");
 @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(OFFER); }
 private ModKeyMappings() {}
}
