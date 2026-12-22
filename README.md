<img src="images/banner.png" alt="Player Chat: ranks, mentions and messages">

# Player Chat

A Minecraft Java plugin for Paper servers that makes chat look good and keeps it under control. Ranks in chat, @mentions that ping, private messages, ignoring people, showing off items, a word filter and anti-spam, all in one plugin.

It works on its own. With [Vault](https://www.spigotmc.org/resources/vault.34315/) and a ranks plugin like [LuckPerms](https://luckperms.net), rank prefixes and suffixes show up in chat too. Players don't need to install anything.

## What it does

- **Chat formats:** set how chat looks, with different formats for admins, staff and everyone else
- **Ranks:** shows rank prefixes and suffixes from Vault, like `[Admin]` or `[VIP]`
- **Mentions:** say a player's name, or `@name`, and it lights up in yellow and plays a sound for them, with a note above their hotbar
- **Private messages:** `/msg` and `/reply`, with a sound when you get one
- **Ignore:** `/ignore <player>` hides their chat and blocks their messages. It's saved, so it lasts after leaving
- **Show items:** type `[item]` and it turns into the item you're holding. Hover over it to see the enchantments and everything
- **Colours:** players with permission can use colours like `<red>` and `<bold>` in chat. Nothing that can click or run commands
- **Word filter:** blocked words turn into `****`, and messages in ALL CAPS get calmed down
- **Anti-spam:** a short wait between messages, and the same message can't be sent twice in a row
- **Join and leave messages:** your own, plus a welcome for new players saying what number player they are
- **Staff tools:** `/chat clear` wipes chat, `/chat lock` stops everyone but staff talking, and `/socialspy` shows private messages

<img src="images/chat.png" alt="Chat with ranks, a mention, an item in chat, a private message, ignoring a player and chat being locked">

This is a drawn preview with made-up players, so it may look slightly different in the game.

## Installing

You need a [Paper](https://papermc.io) 26.3 server with Java 25.

1. Download the `.jar` from [Releases](https://github.com/xCh4rL0ttEx/Player-Chat/releases)
2. Put it in your server's `plugins` folder
3. Restart the server
4. Edit `plugins/PlayerChat/config.yml`, then run `/chat reload`

For ranks in chat, also install [Vault](https://www.spigotmc.org/resources/vault.34315/) and a ranks plugin like [LuckPerms](https://luckperms.net).

## Commands

| Command | What it does | Who can use it |
|---|---|---|
| `/msg <player> <message>` | Sends a private message. Also `/tell`, `/w`, `/whisper`, `/m`, `/pm` and `/dm` | Everyone |
| `/reply <message>` | Replies to your last private message. Also `/r` | Everyone |
| `/ignore <player>` | Ignores a player, or stops ignoring them | Everyone |
| `/ignore list` | Shows who you're ignoring | Everyone |
| `/socialspy` | Shows other players' private messages, or stops showing them | Staff |
| `/chat clear` | Clears chat for everyone but staff | Staff |
| `/chat lock` | Locks or unlocks chat | Staff |
| `/chat reload` | Reloads the config | Staff |

## Permissions

| Permission | What it lets you do | Default |
|---|---|---|
| `playerchat.msg` | Send private messages and reply | Everyone |
| `playerchat.ignore` | Ignore other players | Everyone |
| `playerchat.color` | Use colours and styles in chat | Operators |
| `playerchat.format.<name>` | Use a chat format from the config, like `playerchat.format.staff` | Nobody |
| `playerchat.socialspy` | Use `/socialspy` | Operators |
| `playerchat.admin` | Use `/chat clear`, `/chat lock` and `/chat reload` | Operators |
| `playerchat.bypass` | Skip the filter, the wait between messages, chat lock and chat clear | Operators |
| `playerchat.ignore.exempt` | Can't be ignored, for staff | Operators |

## Config

Everything is in `config.yml`, with notes next to each setting. Colours use [MiniMessage](https://docs.advntr.dev/minimessage/format.html), so `<gray>`, `<bold>` or `<#9ca3af>`.

**Chat formats** go from the top down, and players use the first one they have `playerchat.format.<name>` for. Everyone else uses `default`. You can use `<prefix>`, `<suffix>`, `<player>`, `<world>` and `<message>`:

```yaml
formats:
  admin: "<prefix><red><player></red><suffix> <dark_gray>»</dark_gray> <white><message></white>"
  staff: "<prefix><aqua><player></aqua><suffix> <dark_gray>»</dark_gray> <white><message></white>"
  default: "<prefix><white><player></white><suffix> <dark_gray>»</dark_gray> <gray><message></gray>"
```

You can add as many formats as you like, like `vip` with `playerchat.format.vip`.

| Setting | What it does | Default |
|---|---|---|
| `mentions.enabled` | Highlight names and ping players | `true` |
| `mentions.format` | How a mention looks | `<yellow>@<name></yellow>` |
| `mentions.sound` | The sound a mention plays | `entity.experience_orb.pickup` |
| `item-in-chat` | Turn `[item]` into the held item | `true` |
| `anti-spam.seconds-between-messages` | Wait between messages, `0` for none | `1.0` |
| `anti-spam.block-repeats-for-seconds` | Stop the same message again for this long, `0` for off | `30` |
| `filter.words` | Words to hide | none |
| `filter.caps-percent` | Calm messages with more capitals than this, `0` for off | `70` |
| `filter.private-messages` | Filter private messages too | `true` |
| `join-message`, `first-join-message`, `quit-message` | Leave empty (`""`) to turn off | |

Every message the plugin sends is under `messages` and can be changed.

## Good to know

- Only one plugin should change the chat format. If you already use another chat plugin, turn its formatting off or the two will fight.
- Ignoring someone also hides their mentions of you. Staff with `playerchat.ignore.exempt` can't be ignored, so they can always reach players.
- Mentions work for players who are online, by their exact name.

## Building it

You need Java 25.

```
./gradlew build
```

The `.jar` will be in `build/libs`. GitHub also builds it after every change, and you can download it from the Actions tab.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

See [LICENSE](LICENSE) for what you can do with the code.
