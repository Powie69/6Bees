<div align="center">

<img src="src/main/resources/assets/sixbees/icon.webp">

<h1>6Bees</h1>

[![Download Latest Release](https://img.shields.io/github/v/release/Powie69/6bees?sort=semver&style=for-the-badge&label=DOWNLOAD%20now&labelColor=ffce2b&color=321e19)](https://github.com/Powie69/6Bees/releases)<br>
[![Total Downloads](https://img.shields.io/github/downloads/powie69/6bees/total?style=for-the-badge&label=Total%20Downloads:&labelColor=ffce2b&color=321e19)](https://github.com/Powie69/6Bees/releases)

</div>

Meteor Addon specifically made for [6B6T.org](https://www.6b6t.org/)

Please give suggestions on [issues tab](https://github.com/Powie69/6Bees/issues)

## Features

### Modules
- **Ad block**: Blocks ads in various mediums. (chat, bossbar, etc.)
- **Anti base leak**: Prevents accidental base leaks by blocking actions like teleport requests and hotspot creation while inside a base.
- **Anti bed trap**: Prevents you from interacting with any respawn blocks.
- **Anti tinnitus**: Prevents ear strain and tinnitus during intense Crystal PvP.
- **Anti Web**: Prevents you from walking into webs. (but not falling into them)
- **Auto Login**: Runs /login command when you join 6b6t.
- **Auto Whisper**: Automatically whispers a message to someone whenever they say a specified keyword.
- **Base Macro**: Runs a macro when you enter and leave a base.
- **Double Echest**: Automatically creates a double Ender chest when you place one.
- **Efly**: Elytra fly optimized for 6b6t
- **Free Home**: Gives you 2 extra free homes.
- **MapId Nametags**: Shows the id of maps as nametags
- **No Block Entities**: Disables rendering for specified block entities (e.g. chest, shulkers, etc). supports radius
- **NSFW maparts blocker**: Blocks rendering of naughty maparts. This will reference a database.
- **Show Map Id**: Will always show the map ID of maps in its tooltips.
- **Skip Lobby**: Skips Lobby server and goes straight to main server
- **Stats**: Shows statistics of the player nearest to your crosshair
- **Tree Waypoints**: Shows waypoints for all known Christmas tree locations.
- **Verification link**: Shows a button to open anti-bot verification link

### HUD
- **Base Name**: Shows the name of your current base.
- **Protected Position**: Shows your xyz coordinates unless if you're inside a base.
- **Teleport countdown**: Shows a countdown timer for your next teleportation (e.g. when someone accepts your /tpa).
- **Teleport Destination**: Shows where you're heading or who is currently teleporting to you. (e.g. /home /hotspot /tpy /tpa)

### Commands
- **add-base**: Adds a new base to the base system.
- **get-map-id**: Gets the map ID of the current map that you're looking at or holding
- **seedmap**: Opens a seedmap in your browser with your current location
- **stats**: Shows statistics of a specified player

### Base system

This addon includes a base system that lets you save and manage bases. Bases can be added, edited, or removed from the "Bases" tab in the Meteor ClickGUI. Modules and HUD elements use this shared system to automatically detect when you are inside a configured base and react accordingly.

⭐ Please consider starring ty!
