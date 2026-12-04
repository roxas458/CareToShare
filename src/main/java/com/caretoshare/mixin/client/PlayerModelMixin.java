package com.caretoshare.mixin.client;
import com.caretoshare.attachment.ModAttachments;
import com.caretoshare.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
 @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
 private void caretoshare$pose(LivingEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, CallbackInfo ci) {
  if (!(entity instanceof Player player) || player.getMainHandItem().isEmpty() || player.isSleeping() || player.swinging) return;
  boolean offering = player == Minecraft.getInstance().player ? ClientEvents.localOffering(player) : player.getData(ModAttachments.OFFERING);
  if (!offering) return;
  PlayerModel<?> model = (PlayerModel<?>)(Object)this;
  boolean right = player.getMainArm() == HumanoidArm.RIGHT;
  ModelPart arm = right ? model.rightArm : model.leftArm;
  arm.xRot = -1.50F; arm.yRot = 0.0F; arm.zRot = 0.0F;
  (right ? model.rightSleeve : model.leftSleeve).copyFrom(arm);
 }
}
