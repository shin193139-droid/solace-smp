
package dev.solace;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

public class SolaceMod implements ModInitializer {

    private final Properties data = new Properties();
    private Path dataFile;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(this::loadData);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();

            if (isRecordedDead(player)) {
                player.connection.disconnect(Component.literal(
                    "You died. Your story in Solace is over."
                ));
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player) {
                data.setProperty(
                    player.getUUID() + ".dead", "true"
                );

                saveData();

                player.connection.disconnect(Component.literal(
                    "You died. Your story in Solace is over."
                ));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {

                if (player.level().dimension() == Level.NETHER) {
                    awardTitle(player, "Nether Wanderer");

                } else if (player.level().dimension() == Level.END) {
                    awardTitle(player, "End Wanderer");
                }
            }
        });

        CommandRegistrationCallback.EVENT.register(
            (dispatcher, registryAccess, environment) ->
                dispatcher.register(
                    Commands.literal("journey")
                        .executes(context -> {
                            ServerPlayer player =
                                context.getSource().getPlayerOrException();

                            String titles = data.getProperty(
                                player.getUUID() + ".titles",
                                "None yet"
                            );

                            player.sendSystemMessage(Component.literal(
                                "Journey of " + player.getName().getString()
                            ));

                            player.sendSystemMessage(Component.literal(
                                "Titles: " + titles
                            ));

                            return 1;
                        })
                )
        );
    }

    private boolean isRecordedDead(ServerPlayer player) {
        return Boolean.parseBoolean(
            data.getProperty(player.getUUID() + ".dead", "false")
        );
    }

    private synchronized void loadData(MinecraftServer server) {
        data.clear();

        dataFile = server.getWorldPath(LevelResource.ROOT)
            .resolve("solace.properties");

        if (!Files.exists(dataFile)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(dataFile)) {
            data.load(reader);
        } catch (IOException exception) {
            throw new IllegalStateException(
                "Could not load Solace data: " + dataFile,
                exception
            );
        }
    }

    private synchronized void saveData() {
        if (dataFile == null) {
            return;
        }

        Path temporaryFile = dataFile.resolveSibling(
            dataFile.getFileName() + ".tmp"
        );

        try {
            try (Writer writer = Files.newBufferedWriter(temporaryFile)) {
                data.store(writer, "Solace SMP persistent player records");
            }

            try {
                Files.move(
                    temporaryFile,
                    dataFile,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (IOException exception) {
                Files.move(
                    temporaryFile,
                    dataFile,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException exception) {
            System.err.println(
                "[Solace] ERROR: Could not save persistent data: "
                + exception
            );
        }
    }

    private void awardTitle(ServerPlayer player, String title) {
        String key = player.getUUID() + ".titles";

        String current = data.getProperty(key, "");

        for (String existing : current.split(", ")) {
            if (existing.equals(title)) {
                return;
            }
        }

        data.setProperty(
            key,
            current.isEmpty() ? title : current + ", " + title
        );

        saveData();

        player.sendSystemMessage(Component.literal(
            "Title earned: " + title
        ));
    }
}
