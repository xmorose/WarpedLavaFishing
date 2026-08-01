package dev.morose.warpedlavafishing;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.plugin.java.JavaPlugin;

public class WarpedLavaFishing extends JavaPlugin {

    private CatchTable catchTable;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        catchTable = CatchTable.load(this);
        getServer().getPluginManager().registerEvents(new LavaFishingListener(this), this);
        registerCommands();
        getLogger().info("WarpedLavaFishing v" + getPluginMeta().getVersion() + " enabled.");
    }

    public CatchTable getCatchTable() {
        return catchTable;
    }

    public void reload() {
        reloadConfig();
        catchTable = CatchTable.load(this);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(
                Commands.literal("lavafishing")
                        .requires(source -> source.getSender().hasPermission("warpedlavafishing.admin"))
                        .then(Commands.literal("reload").executes(ctx -> {
                            reload();
                            ctx.getSource().getSender().sendMessage(
                                    Component.text("WarpedLavaFishing reloaded.", NamedTextColor.GREEN));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .build(),
                "Reload the WarpedLavaFishing config"
        ));
    }
}
