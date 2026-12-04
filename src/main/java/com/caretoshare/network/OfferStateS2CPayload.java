package com.caretoshare.network;
import com.caretoshare.CareToShare;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record OfferStateS2CPayload(int entityId, boolean offering) implements CustomPacketPayload {
 
 public static final Type<OfferStateS2CPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CareToShare.MOD_ID, "offer_state"));
 public static final StreamCodec<ByteBuf, OfferStateS2CPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, OfferStateS2CPayload::entityId, ByteBufCodecs.BOOL, OfferStateS2CPayload::offering, OfferStateS2CPayload::new);
 @Override public Type<OfferStateS2CPayload> type() { return TYPE; }
}
