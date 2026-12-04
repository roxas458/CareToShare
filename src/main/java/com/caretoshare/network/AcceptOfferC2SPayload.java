package com.caretoshare.network;
import com.caretoshare.CareToShare;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record AcceptOfferC2SPayload(int entityId) implements CustomPacketPayload {
 
 public static final Type<AcceptOfferC2SPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CareToShare.MOD_ID, "accept_offer"));
 public static final StreamCodec<ByteBuf, AcceptOfferC2SPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, AcceptOfferC2SPayload::entityId, AcceptOfferC2SPayload::new);
 @Override public Type<AcceptOfferC2SPayload> type() { return TYPE; }
}
