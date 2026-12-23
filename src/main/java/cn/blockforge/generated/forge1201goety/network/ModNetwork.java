package cn.blockforge.generated.goetysupreme.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import cn.blockforge.generated.goetysupreme.network.FellSpearStabPacket;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.network.ModNetwork;
import cn.blockforge.generated.goetysupreme.network.WitherFlightPacket;
import cn.blockforge.generated.goetysupreme.network.WitherRoarPacket;

public final class ModNetwork {
    private static final String PROTOCOL = "1.10";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void init() {
        CHANNEL.messageBuilder(ServantPanel.class,10,net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ServantPanel::write).decoder(ServantPanel::read).consumerMainThread(ServantPanel::handle).add();
        CHANNEL.messageBuilder(RamFx.class,9,net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RamFx::write).decoder(RamFx::read).consumerMainThread(RamFx::handle).add();
        CHANNEL.messageBuilder(BlinkTrace.class,8,net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BlinkTrace::write).decoder(BlinkTrace::read).consumerMainThread(BlinkTrace::handle).add();
        CHANNEL.messageBuilder(ShotStyle.class,7,net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ShotStyle::write).decoder(ShotStyle::read).consumerMainThread(ShotStyle::handle).add();
        CHANNEL.messageBuilder(SkullExplosionPacket.class, 6, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SkullExplosionPacket::encode).decoder(SkullExplosionPacket::decode)
                .consumerMainThread(SkullExplosionPacket::handle).add();
        CHANNEL.messageBuilder(WitherFlightPacket.class, 0)
                .encoder(WitherFlightPacket::encode)
                .decoder(WitherFlightPacket::decode)
                .consumerMainThread(WitherFlightPacket::handle)
                .add();
        CHANNEL.messageBuilder(WitherRoarPacket.class, 1)
                .encoder(WitherRoarPacket::encode)
                .decoder(WitherRoarPacket::decode)
                .consumerMainThread(WitherRoarPacket::handle)
                .add();
        CHANNEL.messageBuilder(FellSpearStabPacket.class, 2)
                .encoder(FellSpearStabPacket::encode)
                .decoder(FellSpearStabPacket::decode)
                .consumerMainThread(FellSpearStabPacket::handle)
                .add();
        CHANNEL.messageBuilder(GraveSoulBoundVisualPacket.class, 4,
                        net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
                .encoder(GraveSoulBoundVisualPacket::encode)
                .decoder(GraveSoulBoundVisualPacket::decode)
                .consumerMainThread(GraveSoulBoundVisualPacket::handle)
                .add();
        CHANNEL.messageBuilder(HellfireSaberCounterPacket.class, 3,
                        net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER)
                .encoder(HellfireSaberCounterPacket::encode)
                .decoder(HellfireSaberCounterPacket::decode)
                .consumerMainThread(HellfireSaberCounterPacket::handle)
                .add();
        CHANNEL.messageBuilder(PrismarineGolemRoarPacket.class, 5,
                        net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER)
                .encoder(PrismarineGolemRoarPacket::encode)
                .decoder(PrismarineGolemRoarPacket::decode)
                .consumerMainThread(PrismarineGolemRoarPacket::handle)
                .add();
    }
}
