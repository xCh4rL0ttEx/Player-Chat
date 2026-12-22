package info.xcharlottex.playerchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.LinkedHashMap;
import java.util.Map;

/** Everything read from config.yml. */
record Settings(
        Map<String, String> formats,
        boolean mentions,
        String mentionFormat,
        String mentionSound,
        boolean itemTag,
        long cooldownMs,
        int repeatSeconds,
        ChatFilter filter,
        boolean filterPrivate,
        String joinFormat,
        String firstJoinFormat,
        String quitFormat,
        Component prefix,
        FileConfiguration config) {

    static final MiniMessage MINI = MiniMessage.miniMessage();

    static Settings from(FileConfiguration config) {
        // first match wins, so the order in config.yml matters
        Map<String, String> formats = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("formats");
        if (section != null) {
            for (String key : section.getKeys(false)) formats.put(key, section.getString(key, ""));
        }
        formats.putIfAbsent("default", "<prefix><white><player></white><suffix> <dark_gray>»</dark_gray> <message>");
        return new Settings(
                formats,
                config.getBoolean("mentions.enabled", true),
                config.getString("mentions.format", "<yellow>@<name></yellow>"),
                config.getString("mentions.sound", "entity.experience_orb.pickup"),
                config.getBoolean("item-in-chat", true),
                Math.max(0, (long) (config.getDouble("anti-spam.seconds-between-messages", 1.0) * 1000)),
                Math.max(0, config.getInt("anti-spam.block-repeats-for-seconds", 30)),
                new ChatFilter(config.getStringList("filter.words"),
                        config.getString("filter.replace-with", "*"),
                        config.getInt("filter.caps-percent", 70),
                        config.getInt("filter.caps-min-letters", 8)),
                config.getBoolean("filter.private-messages", true),
                config.getString("join-message", "<dark_gray>[</dark_gray><green>+</green><dark_gray>]</dark_gray> <gray><player></gray>"),
                config.getString("first-join-message", "<light_purple>Welcome <white><player></white> to the server! They're player number <white>#<count></white>.</light_purple>"),
                config.getString("quit-message", "<dark_gray>[</dark_gray><red>-</red><dark_gray>]</dark_gray> <gray><player></gray>"),
                MINI.deserialize(config.getString("prefix", "<dark_gray>[</dark_gray><white>Chat</white><dark_gray>]</dark_gray>")),
                config);
    }

    Component message(String key, TagResolver... tags) {
        return MINI.deserialize(config.getString("messages." + key, key), tags);
    }

    String raw(String key) {
        return config.getString("messages." + key, key);
    }
}
