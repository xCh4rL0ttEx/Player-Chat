package info.xcharlottex.playerchat

import io.papermc.paper.event.player.AsyncChatEvent
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextReplacementConfig
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.regex.Pattern

internal class ChatListener(private val plugin: PlayerChat) : Listener {

    // what players with playerchat.color can use, nothing that clicks or runs commands
    private val colours = MiniMessage.builder().tags(TagResolver.resolver(
        StandardTags.color(), StandardTags.decorations(), StandardTags.gradient(),
        StandardTags.rainbow(), StandardTags.reset())).build()

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onChat(event: AsyncChatEvent) {
        val player = event.player
        val id = player.uniqueId
        val settings = plugin.settings()
        val people = plugin.people()
        val bypass = player.hasPermission("playerchat.bypass")

        if (plugin.locked() && !bypass) {
            event.isCancelled = true
            plugin.tell(player, settings.message("chat-locked"))
            return
        }

        var text = PlainTextComponentSerializer.plainText().serialize(event.message())
        val now = System.currentTimeMillis()
        if (!bypass) {
            val last = people.lastTime[id]
            if (last != null && now - last < settings.cooldownMs()) {
                event.isCancelled = true
                plugin.tell(player, settings.message("slow-down"))
                return
            }
            if (last != null && now - last < settings.repeatSeconds() * 1000L && ChatFilter.same(text, people.lastMessage[id])) {
                event.isCancelled = true
                plugin.tell(player, settings.message("no-repeats"))
                return
            }
            text = settings.filter().calm(settings.filter().censor(text))
        }
        people.lastMessage[id] = text
        people.lastTime[id] = now

        var body: Component = if (player.hasPermission("playerchat.color")) colours.deserialize(text) else Component.text(text)

        // [item] shows what they're holding, hover to see it
        if (settings.itemTag() && text.contains("[item]", ignoreCase = true)) {
            val item = player.inventory.itemInMainHand
            if (!item.type.isAir) {
                var shown = item.displayName()
                if (item.amount > 1) shown = shown.append(Component.text(" x${item.amount}"))
                body = body.replaceText(TextReplacementConfig.builder()
                    .match(Pattern.compile("\\[item]", Pattern.CASE_INSENSITIVE)).replacement(shown).build())
            }
        }

        if (settings.mentions()) {
            val mentioned = mutableListOf<Player>()
            for (other in Bukkit.getOnlinePlayers()) {
                if (other == player) continue
                val pattern = Pattern.compile("(?i)(?<![A-Za-z0-9_])@?" + Pattern.quote(other.name) + "(?![A-Za-z0-9_])")
                if (!pattern.matcher(text).find()) continue
                body = body.replaceText(TextReplacementConfig.builder().match(pattern)
                    .replacement(Settings.MINI.deserialize(settings.mentionFormat(), Placeholder.unparsed("name", other.name))).build())
                if (!people.ignores(other.uniqueId, id)) mentioned.add(other)
            }
            if (mentioned.isNotEmpty()) {
                val sound = Sound.sound(Key.key(settings.mentionSound()), Sound.Source.PLAYER, 1f, 1.2f)
                Bukkit.getScheduler().runTask(plugin, Runnable {
                    for (other in mentioned) {
                        if (!other.isOnline) continue
                        other.playSound(sound)
                        other.sendActionBar(settings.message("mentioned-you", Placeholder.unparsed("player", player.name)))
                    }
                })
            }
        }

        // people who ignore them don't see it
        event.viewers().removeIf { it is Player && people.ignores(it.uniqueId, id) }

        val format = formatFor(player)
        val prefix = if (plugin.hasVault()) Ranks.prefix(player) else Component.empty()
        val suffix = if (plugin.hasVault()) Ranks.suffix(player) else Component.empty()
        val world = player.world.name
        event.message(body)
        event.renderer { _, name, message, _ ->
            Settings.MINI.deserialize(format,
                Placeholder.component("player", name),
                Placeholder.component("prefix", prefix),
                Placeholder.component("suffix", suffix),
                Placeholder.unparsed("world", world),
                Placeholder.component("message", message))
        }
    }

    /** The first format in config.yml they have playerchat.format.<name> for, or default. */
    private fun formatFor(player: Player): String {
        val formats = plugin.settings().formats()
        for ((name, format) in formats) {
            if (name != "default" && player.hasPermission("playerchat.format.$name")) return format
        }
        return formats["default"]!!
    }

    @EventHandler(priority = EventPriority.HIGH)
    fun onJoin(event: PlayerJoinEvent) {
        val settings = plugin.settings()
        val player = event.player
        val first = !player.hasPlayedBefore()
        val format = if (first) settings.firstJoinFormat() else settings.joinFormat()
        event.joinMessage(if (format.isBlank()) null else Settings.MINI.deserialize(format,
            Placeholder.unparsed("player", player.name),
            Placeholder.unparsed("count", Bukkit.getOfflinePlayers().size.toString())))
    }

    @EventHandler(priority = EventPriority.HIGH)
    fun onQuit(event: PlayerQuitEvent) {
        val format = plugin.settings().quitFormat()
        event.quitMessage(if (format.isBlank()) null else Settings.MINI.deserialize(format, Placeholder.unparsed("player", event.player.name)))
    }
}
