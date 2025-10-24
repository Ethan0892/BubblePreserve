# BubblePreserve - Item Skin Vault Plugin

A highly configurable Minecraft 1.21.8 plugin for Purpur servers that allows players to store item skins (Nexo + HMCWraps skins) in a persistent database vault system. Only items with custom model data can be stored, making this a perfect vault system specifically designed for cosmetic/skinned items.

## Features

- ✅ **Database Support**: MySQL and SQLite support for cross-server storage
- ✅ **Item Validation**: Only allows items with custom model data (CMU)
- ✅ **Expandable Vaults**: Players can expand their vault size
- ✅ **Highly Configurable**: Extensive configuration options for all aspects
- ✅ **Async Operations**: All database operations are asynchronous
- ✅ **Auto-Save**: Configurable auto-save intervals
- ✅ **Audit Logging**: Track all item storage/retrieval actions
- ✅ **Permissions System**: Granular permission control
- ✅ **GUI Inventory**: Easy-to-use inventory interface for managing skins

## Installation

1. Download the latest BubblePreserve JAR file
2. Place it in your server's `plugins` folder
3. Restart your server or run `/reload confirm`
4. Configure `plugins/BubblePreserve/config.yml` to your needs
5. Restart the server for changes to take effect

## Configuration

### Database Setup

By default, BubblePreserve uses SQLite (local file-based database). This is suitable for single-server setups.

#### Using SQLite (Default - No Setup Required)
```yaml
database:
  type: "SQLite"
  sqlite:
    filename: "bubblepreserve.db"
```

#### Using MySQL (For Multi-Server Setup)
```yaml
database:
  type: "MySQL"
  mysql:
    host: "localhost"
    port: 3306
    database: "bubblepreserve"
    username: "root"
    password: "password"
    max-pool-size: 10
    min-idle: 5
    connection-timeout: 30000
    idle-timeout: 600000
    max-lifetime: 1800000
```

### Vault Configuration

```yaml
vault:
  # Vault size (number of slots)
  default-size: 27        # Default is 1 inventory row
  max-size: 54            # Maximum 2 inventory rows
  min-size: 9             # Minimum 1 slot
  
  # Expandable vaults
  expandable: true        # Allow players to expand vaults
  expansion-cost-per-slot: 100
```

### Item Validation

```yaml
validation:
  # Strict: Only items with custom model data can be stored
  require-custom-model-data: true
  
  # Whitelist specific item types (empty = all allowed)
  allowed-item-types: []
  
  # Blacklist specific item types
  blocked-item-types:
    - 'AIR'
    - 'VOID_AIR'
    - 'CAVE_AIR'
```

### Display & Notifications

```yaml
display:
  vault-gui-title: "&6&lItem Skin Vault"
  show-custom-names: true
  show-item-count: true
  open-effect: "ENCHANT"  # NONE, PORTAL, ENCHANT, SMOKE

notifications:
  enabled: true
  broadcast-admin-actions: false
  prefix: "&6[&bBubblePreserve&6] &r"
  messages:
    vault-opened: "&aVault opened successfully!"
    item-stored: "&aItem &6{item_name}&a stored!"
    item-retrieved: "&aItem &6{item_name}&a retrieved!"
    vault-full: "&cVault is full!"
    invalid-item: "&cThis item cannot be stored (missing custom model data)!"
```

### Advanced Settings

```yaml
advanced:
  auto-save-enabled: true
  auto-save-interval: 300         # In seconds
  max-stack-size: 64
  compress-nbt: true              # Compress item NBT data
  allow-offline-access: true      # Access vaults of offline players
```

## Commands

### Player Commands

```
/vaultskin open                    # Open your vault GUI
/vaultskin add                     # Store item in hand to vault
/vaultskin remove <slot>           # Remove item from vault
/vaultskin list                    # List vault contents
/vaultskin info                    # View vault information
/vaultskin help                    # Show help message

Aliases: /vskin, /skin-vault, /skinstash
```

## Permissions

```
bubblepreserve.vault.use           # Allow player to use vault commands (default: true)
bubblepreserve.vault.admin         # Allow admin operations (default: op)
bubblepreserve.vault.other         # Manage other players' vaults (default: op)
bubblepreserve.vault.size.27       # Allow 27-slot vault (default: true)
bubblepreserve.vault.size.54       # Allow 54-slot vault (default: op)
```

## Usage Guide

### Basic Usage

1. **Open Vault**: `/vaultskin open` - Opens your vault GUI in inventory
2. **Store Item**: Hold a skinned item with custom model data, then `/vaultskin add`
3. **Retrieve Item**: Click and drag items out of your vault inventory
4. **Close Vault**: Close the inventory normally - changes are auto-saved

### Item Requirements

Items must have:
- ✅ Custom Model Data (CMU) - Required by default
- ✅ Support for Nexo or HMCWraps frameworks
- ✅ Should NOT be an air block variant

### Vault Features

- **27 Slots Default**: 3 rows of inventory
- **Expandable**: Can expand up to 54 slots (if enabled)
- **Persistent**: All items are saved to database
- **Cross-Server**: Items persist across server restarts
- **Player-Specific**: Each player has their own vault

## Database Schema

### Tables Created

1. **players** - Player information and vault settings
   - uuid (PK)
   - username
   - vault_size
   - created_at
   - last_access

2. **vault_items** - Stored items
   - id (PK)
   - player_uuid (FK)
   - slot
   - item_data (serialized item)
   - item_name
   - custom_model_data
   - stored_at

3. **item_history** - Audit log
   - id (PK)
   - player_uuid (FK)
   - action (STORE, REMOVE, VAULT_EXPANDED, etc)
   - item_name
   - timestamp

## Troubleshooting

### Items Won't Store
**Problem**: "This item cannot be stored (missing custom model data)"
- **Solution**: Ensure items have custom model data. Check your config setting:
  ```yaml
  validation:
    require-custom-model-data: true
  ```

### Database Connection Error
**Problem**: "Failed to initialize database"
- **Solution**: 
  - For SQLite: Ensure write permissions in plugins/BubblePreserve/
  - For MySQL: Verify host, port, username, password in config

### Vault Not Saving
**Problem**: Items disappear after logout
- **Solution**: Check if auto-save is enabled and interval is set correctly
  ```yaml
  advanced:
    auto-save-enabled: true
    auto-save-interval: 300
  ```

### Performance Issues
**Problem**: Server lags when opening vault
- **Solution**:
  - Reduce auto-save interval: `auto-save-interval: 600` (10 minutes)
  - Decrease default vault size: `default-size: 9`
  - Use MySQL for multi-server setups instead of SQLite

## Compatibility

- **Server Type**: Purpur 1.21.8+
- **Java Version**: Java 21+
- **Frameworks**: Works with Nexo and HMCWraps
- **API Requirements**: Bukkit/Spigot compatible

## Development

### Building from Source

```bash
git clone [repository-url]
cd BubblePreserve
mvn clean package
```

The compiled JAR will be in `target/BubblePreserve-1.0.0.jar`

### Project Structure

```
src/main/
├── java/com/bubblecraft/bubblepreserve/
│   ├── BubblePreserve.java          # Main plugin class
│   ├── command/
│   │   └── VaultCommandExecutor.java # Command handler
│   ├── database/
│   │   └── DatabaseManager.java      # Database operations
│   ├── listener/
│   │   └── VaultListener.java        # Event handlers
│   ├── util/
│   │   ├── ConfigManager.java        # Config handling
│   │   └── ItemValidator.java        # Item validation
│   └── vault/
│       └── VaultManager.java         # Vault operations
└── resources/
    ├── plugin.yml                    # Plugin metadata
    └── config.yml                    # Default configuration
```

## Support & Contributing

For issues, feature requests, or contributions, please open an issue on the repository.

## License

This plugin is provided as-is for use on Purpur servers.

## Credits

- Developed for BubbleCraft
- Compatible with Nexo and HMCWraps skin frameworks
- Built with Purpur API 1.21.8

---

**Version**: 1.0.0  
**Last Updated**: October 2025
