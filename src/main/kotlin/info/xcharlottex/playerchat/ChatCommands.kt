package info.xcharlottex.playerchat

import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabExecutor
import org.bukkit.entity.Player

internal class ChatCommands(private val plugin: PlayerChat) : TabExecutor {

    private val ping = Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 0.7f, 1.6f)

    private fun msg(key: String, vararg pairs: Pair<String, String>) =
        plugin.settings().message(key, *pairs.map { Placeholder.unparsed(it.first, it.second) }.toTypedArray())

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        when (command.name) {
            "msg" -> {
                if (args.size < 2) return usage(sender, "/$label <player> <message>")
                val target = Bukkit.getPlayerExact(args[0]) ?: return no(sender, msg("not-online", "player" to args[0]))
                whisper(sender, target, args.drop(1).joinToString(" "))
            }
            "reply" -> {
                val player = sender as? Player ?: return no(sender, msg("players-only"))
                if (args.isEmpty()) return usage(sender, "/$label <message>")
                val id = plugin.people().replyTarget(player.uniqueId) ?: return no(sender, msg("no-reply"))
                val target = Bukkit.getPlayer(id) ?: return no(sender, msg("no-reply"))
                whisper(sender, target, args.joinToString(" "))
            }
            "ignore" -> ignore(sender, args)
            "socialspy" -> {
                val player = sender as? Player ?: return no(sender, msg("players-only"))
                val on = plugin.people().toggleSpy(player)
                plugin.tell(player, msg(if (on) "spy-on" else "spy-off"))
            }
            "chat" -> admin(sender, args, label)
        }
        return true
    }

    private fun usage(sender: CommandSender, usage: String): Boolean {
        plugin.tell(sender, msg("usage", "usage" to usage))
        return true
    }

    private fun no(sender: CommandSender, message: Component): Boolean {
        plugin.tell(sender, message)
        return true
    }

    private fun whisper(sender: CommandSender, target: Player, raw: String) {
        val settings = plugin.settings()
        val people = plugin.people()
        if (sender == target) return run { plugin.tell(sender, msg("not-yourself")) }
        if (sender is Player && people.ignores(target.uniqueId, sender.uniqueId) && !sender.hasPermission("playerchat.bypass")) {
            plugin.tell(sender, msg("ignoring-you", "player" to target.name))
            return
        }
        if (sender is Player && people.ignores(sender.uniqueId, target.uniqueId)) {
            plugin.tell(sender, msg("you-ignore", "player" to target.name))
            return
        }
        val text = if (settings.filterPrivate() && !sender.hasPermission("playerchat.bypass")) settings.filter().censor(raw) else raw
        sender.sendMessage(msg("msg-to", "player" to target.name, "message" to text))
        target.sendMessage(msg("msg-from", "player" to sender.name, "message" to text))
        target.playSound(ping)
        if (sender is Player) people.setReply(sender.uniqueId, target.uniqueId)
        val spy = msg("spy", "from" to sender.name, "to" to target.name, "message" to text)
        for (id in people.spies()) {
            val staff = Bukkit.getPlayer(id) ?: continue
            if (staff != sender && staff != target && staff.hasPermission("playerchat.socialspy")) staff.sendMessage(spy)
        }
    }

    private fun ignore(sender: CommandSender, args: Array<out String>) {
        val player = sender as? Player ?: return run { plugin.tell(sender, msg("players-only")) }
        val people = plugin.people()
        if (args.isEmpty() || args[0].equals("list", true)) {
            val names = people.ignoredBy(player).mapNotNull { Bukkit.getOfflinePlayer(it).name }.sorted()
            plugin.tell(player, if (names.isEmpty()) msg("ignore-none") else msg("ignore-list", "players" to names.joinToString(", ")))
            return
        }
        val target = Bukkit.getPlayerExact(args[0])
            ?: Bukkit.getOfflinePlayerIfCached(args[0])
            ?: return run { plugin.tell(player, msg("not-online", "player" to args[0])) }
        val name = target.name ?: args[0]
        if (target.uniqueId == player.uniqueId) return run { plugin.tell(player, msg("not-yourself")) }
        if (target is Player && target.hasPermission("playerchat.ignore.exempt")) {
            plugin.tell(player, msg("cant-ignore", "player" to name))
            return
        }
        val now = people.toggleIgnore(player, target.uniqueId)
        plugin.tell(player, msg(if (now) "ignored" else "unignored", "player" to name))
    }

    private fun admin(sender: CommandSender, args: Array<out String>, label: String) {
        if (!sender.hasPermission("playerchat.admin")) return run { plugin.tell(sender, msg("no-permission")) }
        when (args.getOrNull(0)?.lowercase()) {
            "clear" -> {
                val blank = Component.text().apply { repeat(100) { append(Component.newline()) } }.build()
                for (player in Bukkit.getOnlinePlayers()) {
                    if (!player.hasPermission("playerchat.bypass")) player.sendMessage(blank)
                }
                Bukkit.broadcast(Component.textOfChildren(plugin.settings().prefix(), Component.space(),
                    msg("chat-cleared", "player" to sender.name)))
            }
            "lock" -> {
                plugin.setLocked(!plugin.locked())
                Bukkit.broadcast(Component.textOfChildren(plugin.settings().prefix(), Component.space(),
                    msg(if (plugin.locked()) "locked-by" else "unlocked-by", "player" to sender.name)))
            }
            "reload" -> {
                plugin.load()
                plugin.tell(sender, msg("reloaded"))
            }
            else -> usage(sender, "/$label <clear|lock|reload>")
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String> {
        val players = Bukkit.getOnlinePlayers().filter { it != sender }.map { it.name }
        val options = when (command.name) {
            "msg" -> if (args.size == 1) players else emptyList()
            "ignore" -> if (args.size == 1) listOf("list") + players else emptyList()
            "chat" -> if (args.size == 1 && sender.hasPermission("playerchat.admin")) listOf("clear", "lock", "reload") else emptyList()
            else -> emptyList()
        }
        return options.filter { it.startsWith(args.lastOrNull().orEmpty(), true) }
    }
}
