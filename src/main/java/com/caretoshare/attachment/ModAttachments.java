package com.caretoshare.attachment;
import com.caretoshare.CareToShare;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
public final class ModAttachments {
 public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CareToShare.MOD_ID);
 public static final Supplier<AttachmentType<Boolean>> OFFERING = TYPES.register("offering", () -> AttachmentType.builder(() -> false).build());
 private ModAttachments() {}
}
