package com.caretoshare.network;
import com.caretoshare.CareToShare;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record OfferStateC2SPayload(int action, int slot) implements CustomPacketPayload {
 public static final int STOP = 0, START = 1, HEARTBEAT = 2;
 public static final Type<OfferStateC2SPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CareToShare.MOD_ID, "offer_input"));
 public static final StreamCodec<ByteBuf, OfferStateC2SPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, OfferStateC2SPayload::action, ByteBufCodecs.VAR_INT, OfferStateC2SPayload::slot, OfferStateC2SPayload::new);
 @Override public Type<OfferStateC2SPayload> type() { return TYPE; }
}
