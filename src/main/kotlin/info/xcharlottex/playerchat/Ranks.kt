package info.xcharlottex.playerchat

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.milkbowl.vault.chat.Chat
import org.bukkit.Bukkit
import org.bukkit.entity.Player

/** Rank prefixes and suffixes from Vault. Only loaded when Vault is installed. */
internal object Ranks {

    private val legacy = LegacyComponentSerializer.legacyAmpersand()

    private fun chat(): Chat? = Bukkit.getServicesManager().getRegistration(Chat::class.java)?.provider

    // ranks plugins usually give & colours, some give MiniMessage
    private fun read(text: String?): Component {
        if (text.isNullOrEmpty()) return Component.empty()
        return if (text.contains('<') && text.contains('>')) Settings.MINI.deserialize(text)
        else legacy.deserialize(text.replace('§', '&'))
    }

    fun prefix(player: Player): Component = read(runCatching { chat()?.getPlayerPrefix(player) }.getOrNull())

    fun suffix(player: Player): Component = read(runCatching { chat()?.getPlayerSuffix(player) }.getOrNull())
}
