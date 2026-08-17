package com.mlgmagichoodini.animania.api.addons;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface IAddonGuiHandler {

    @Nullable
    MenuProvider getServerGuiElement(int id, ServerPlayer player, Level level, int x, int y, int z);

    @Nullable
    Object getClientGuiElement(int id, ServerPlayer player, Level level, int x, int y, int z);

    void setGuiIdOffset(int offset);

    int getGuiIdOffset();
}