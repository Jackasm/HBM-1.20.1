package com.hbm.network.client;

import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.network.PacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.io.StringReader;
import java.util.function.Supplier;

/** Серверный каталог для GUI и чертежей; клиент не выбирает собственные параметры производства. */
public class AssemblyMachineCatalogPacket extends PacketBase implements PacketBase.DecodablePacket {
    private static final int MAX_LENGTH = 1_048_576;
    private String catalog;

    public AssemblyMachineCatalogPacket() { }
    public AssemblyMachineCatalogPacket(String catalog) { this.catalog = catalog; }
    @Override public void encode(FriendlyByteBuf buf) { buf.writeUtf(catalog, MAX_LENGTH); }
    @Override public PacketBase decode(FriendlyByteBuf buf) {
        catalog = buf.readUtf(MAX_LENGTH);
        return this;
    }
    @Override public void process(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> this::applyClient));
        context.get().setPacketHandled(true);
    }
    @OnlyIn(Dist.CLIENT) private void applyClient() {
        // В интегрированном сервере реестр общий: не изменяем его из клиентского потока.
        if (net.minecraft.client.Minecraft.getInstance().getSingleplayerServer() == null)
            AssemblyMachineRecipes.INSTANCE.readRecipeStream(new StringReader(catalog));
        if (net.minecraftforge.fml.ModList.get().isLoaded("jei"))
            com.hbm.integration.jei.HBMJeiPlugin.refreshAssemblyRecipes(catalog);
    }
}
