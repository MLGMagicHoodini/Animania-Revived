package com.mlgmagichoodini.animania.client;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.network.CloseManualPayload;
import com.mlgmagichoodini.animania.network.ModPackets;
import com.mlgmagichoodini.animania.network.TileEntitySyncPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = AnimaniaCommon.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AnimaniaNeoForgeClient {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // event.registerEntityRenderer(ModEntities.COW.get(), CowRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("animania_revived");

        registrar.playToClient(
                TileEntitySyncPayload.TYPE,
                TileEntitySyncPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() ->
                        ModPackets.handleTileEntitySync(payload, ctx.player().level()))
        );
        registrar.playToServer(
                CloseManualPayload.TYPE,
                CloseManualPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() ->
                        ModPackets.handleCloseManual(payload, (ServerPlayer) ctx.player()))
        );
    }
}