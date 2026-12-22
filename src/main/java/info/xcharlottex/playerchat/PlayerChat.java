package info.xcharlottex.playerchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlayerChat extends JavaPlugin {

    private Settings settings;
    private People people;
    private volatile boolean locked;

    @Override
    public void onEnable() {
        load();
        people = new People(this);
        getServer().getPluginManager().registerEvents(people, this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        ChatCommands commands = new ChatCommands(this);
        for (String name : new String[] {"msg", "reply", "ignore", "socialspy", "chat"}) {
            PluginCommand command = getCommand(name);
            if (command != null) {
                command.setExecutor(commands);
                command.setTabCompleter(commands);
            }
        }
    }

    void load() {
        saveDefaultConfig();
        reloadConfig();
        settings = Settings.from(getConfig());
    }

    Settings settings() {
        return settings;
    }

    People people() {
        return people;
    }

    boolean locked() {
        return locked;
    }

    void setLocked(boolean locked) {
        this.locked = locked;
    }

    /** Ranks only work if Vault is installed, so check before touching it. */
    boolean hasVault() {
        return getServer().getPluginManager().getPlugin("Vault") != null;
    }

    void tell(CommandSender to, Component message) {
        to.sendMessage(Component.textOfChildren(settings.prefix(), Component.space(), message).colorIfAbsent(NamedTextColor.GRAY));
    }
}
