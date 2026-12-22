package info.xcharlottex.playerchat

import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.persistence.PersistentDataType
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Who ignores who, social spy, and who to reply to. Kept in memory so chat can read it off the main thread. */
internal class People(plugin: PlayerChat) : Listener {

    private val ignoreKey = NamespacedKey(plugin, "ignored")
    private val spyKey = NamespacedKey(plugin, "social_spy")
    private val ignored = ConcurrentHashMap<UUID, MutableSet<UUID>>()
    private val spies = ConcurrentHashMap.newKeySet<UUID>()
    private val replyTo = ConcurrentHashMap<UUID, UUID>()
    val lastMessage = ConcurrentHashMap<UUID, String>()
    val lastTime = ConcurrentHashMap<UUID, Long>()
    val lastSameTime = ConcurrentHashMap<UUID, Long>()

    init {
        // players already online after a reload
        plugin.server.onlinePlayers.forEach { read(it) }
    }

    private fun read(player: Player) {
        val data = player.persistentDataContainer
        val list = data.get(ignoreKey, PersistentDataType.STRING).orEmpty()
            .split(",").filter { it.isNotBlank() }.mapNotNull { runCatching { UUID.fromString(it) }.getOrNull() }
        ignored[player.uniqueId] = ConcurrentHashMap.newKeySet<UUID>().apply { addAll(list) }
        if (data.getOrDefault(spyKey, PersistentDataType.BOOLEAN, false)) spies.add(player.uniqueId) else spies.remove(player.uniqueId)
    }

    fun ignores(who: UUID, other: UUID) = ignored[who]?.contains(other) == true

    fun ignoredBy(player: Player): Set<UUID> = ignored[player.uniqueId].orEmpty()

    /** Returns true if they're now ignoring them. */
    fun toggleIgnore(player: Player, other: UUID): Boolean {
        val set = ignored.getOrPut(player.uniqueId) { ConcurrentHashMap.newKeySet() }
        val now = if (set.remove(other)) false else set.add(other)
        player.persistentDataContainer.set(ignoreKey, PersistentDataType.STRING, set.joinToString(","))
        return now
    }

    fun spying(id: UUID) = spies.contains(id)

    fun toggleSpy(player: Player): Boolean {
        val on = !spies.remove(player.uniqueId)
        if (on) spies.add(player.uniqueId)
        player.persistentDataContainer.set(spyKey, PersistentDataType.BOOLEAN, on)
        return on
    }

    fun spies(): Set<UUID> = spies

    fun setReply(a: UUID, b: UUID) {
        replyTo[a] = b
        replyTo[b] = a
    }

    fun replyTarget(id: UUID): UUID? = replyTo[id]

    @EventHandler(priority = EventPriority.LOWEST)
    fun onJoin(event: PlayerJoinEvent) = read(event.player)

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        val id = event.player.uniqueId
        ignored.remove(id)
        spies.remove(id)
        lastMessage.remove(id)
        lastTime.remove(id)
        lastSameTime.remove(id)
    }
}
