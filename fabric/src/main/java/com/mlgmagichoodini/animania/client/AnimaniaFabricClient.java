package com.mlgmagichoodini.animania.client;

import com.mlgmagichoodini.animania.network.CloseManualPayload;
import com.mlgmagichoodini.animania.network.ModPackets;
import com.mlgmagichoodini.animania.network.TileEntitySyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class AnimaniaFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // EntityRendererRegistry.register(ModEntities.COW.get(), CowRenderer::new);

        // Network - client-side packet handlers
        ClientPlayNetworking.registerGlobalReceiver(TileEntitySyncPayload.TYPE,
                (payload, ctx) -> ctx.client().execute(() ->
                        ModPackets.handleTileEntitySync(payload, ctx.client().level)));

        ServerPlayNetworking.registerGlobalReceiver(CloseManualPayload.TYPE,
                (payload, ctx) -> ctx.server().execute(() ->
                        ModPackets.handleCloseManual(payload, ctx.player())));
    }
}