# BubblePreserve Configuration Examples

This document contains example configurations for different use cases.

## Example 1: Small Server (Default SQLite)

For small/private servers with 1-5 players:

```yaml
plugin:
  debug: false
  check-updates: true

database:
  type: "SQLite"
  sqlite:
    filename: "bubblepreserve.db"

vault:
  default-size: 27      # 3 rows
  max-size: 27          # No expansion
  min-size: 27
  expandable: false     # Disable expansion
  expansion-cost-per-slot: 0

validation:
  require-custom-model-data: true
  allowed-item-types: []
  blocked-item-types: []

display:
  vault-gui-title: "&6&lItem Skin Vault"
  show-custom-names: true
  show-item-count: true
  open-effect: "ENCHANT"

notifications:
  enabled: true
  broadcast-admin-actions: false
  prefix: "&6[&bPreserve&6] &r"
  messages:
    vault-opened: "&aVault opened!"
    item-stored: "&aStored &6{item_name}&a!"
    item-retrieved: "&aRetrieved &6{item_name}&a!"
    vault-full: "&cVault is full!"
    invalid-item: "&cItem needs custom model data!"

advanced:
  auto-save-enabled: false   # Manual save only
  auto-save-interval: 600
  max-stack-size: 64
  compress-nbt: true
  allow-offline-access: false
```

## Example 2: Medium Server (SQLite with Expansion)

For community servers with 20-100 players:

```yaml
plugin:
  debug: false
  check-updates: true

database:
  type: "SQLite"
  sqlite:
    filename: "bubblepreserve.db"

vault:
  default-size: 27      # Start with 3 rows
  max-size: 54          # Can expand to 6 rows
  min-size: 9
  expandable: true
  expansion-cost-per-slot: 50  # Cheaper than small server

validation:
  require-custom-model-data: true
  allowed-item-types: []
  blocked-item-types: []

display:
  vault-gui-title: "&6&lItem Skin Vault"
  show-custom-names: true
  show-item-count: true
  open-effect: "PORTAL"

notifications:
  enabled: true
  broadcast-admin-actions: true    # Admin actions visible
  prefix: "&6[&bBubblePreserve&6] &r"
  messages:
    vault-opened: "&aVault opened successfully!"
    item-stored: "&aItem &6{item_name}&a stored!"
    item-retrieved: "&aItem &6{item_name}&a retrieved!"
    vault-full: "&cVault is full! Upgrade to add more slots."
    invalid-item: "&cThis item doesn't have custom model data!"
    insufficient-funds: "&cNeed &6{cost}&c more emeralds!"
    vault-expanded: "&aVault expanded to &6{size}&a slots!"

permissions:
  require-permission: true
  size-permissions:
    27: "bubblepreserve.vault.size.27"
    54: "bubblepreserve.vault.size.54"

advanced:
  auto-save-enabled: true
  auto-save-interval: 300       # Save every 5 minutes
  max-stack-size: 64
  compress-nbt: true
  allow-offline-access: true
```

## Example 3: Large Network (MySQL Multi-Server)

For large networks or multiple servers sharing storage:

```yaml
plugin:
  debug: true              # Enable for monitoring
  check-updates: true

database:
  type: "MySQL"
  sqlite:
    filename: "bubblepreserve.db"
  
  mysql:
    host: "mysql.server.com"
    port: 3306
    database: "bubblepreserve"
    username: "game_user"
    password: "secure_password_here"
    max-pool-size: 20           # More connections
    min-idle: 10
    connection-timeout: 30000
    idle-timeout: 600000
    max-lifetime: 1800000

vault:
  default-size: 54          # Larger default
  max-size: 54              # No expansion needed
  min-size: 27
  expandable: false
  expansion-cost-per-slot: 100

validation:
  require-custom-model-data: true
  # Only allow cosmetic items
  allowed-item-types: []
  blocked-item-types:
    - 'AIR'
    - 'VOID_AIR'
    - 'CAVE_AIR'
    - 'WATER'
    - 'LAVA'

display:
  vault-gui-title: "&5&l✨ &dCosmetic Vault &5✨"
  show-custom-names: true
  show-item-count: true
  open-effect: "ENCHANT"

notifications:
  enabled: true
  broadcast-admin-actions: true    # Track across network
  prefix: "&5[&dCosmeticVault&5] &r"
  messages:
    vault-opened: "&dVault opened!"
    item-stored: "&dStored &f{item_name}&d!"
    item-retrieved: "&dRetrieved &f{item_name}&d!"
    vault-full: "&cVault is full!"
    invalid-item: "&cItem cannot be stored!"

permissions:
  require-permission: true
  size-permissions:
    27: "bubblepreserve.vault.size.27"
    54: "bubblepreserve.vault.size.54"

advanced:
  auto-save-enabled: true
  auto-save-interval: 600   # Save every 10 minutes (network scale)
  max-stack-size: 64
  compress-nbt: true        # Save database space
  allow-offline-access: true # Access across servers
```

## Example 4: Premium Server (Limited Items)

For pay-to-play servers with cosmetics only:

```yaml
plugin:
  debug: false
  check-updates: true

database:
  type: "MySQL"
  mysql:
    host: "localhost"
    port: 3306
    database: "bubblepreserve"
    username: "root"
    password: "password"
    max-pool-size: 15
    min-idle: 5
    connection-timeout: 30000
    idle-timeout: 600000
    max-lifetime: 1800000

vault:
  default-size: 18          # Limited: 2 rows
  max-size: 36              # Max 4 rows
  min-size: 18
  expandable: true
  expansion-cost-per-slot: 1000  # Expensive - premium feature

validation:
  require-custom-model-data: true
  # Only specific cosmetic items
  allowed-item-types:
    - 'DIAMOND_SWORD'
    - 'DIAMOND_PICKAXE'
    - 'NETHERITE_SWORD'
    - 'NETHERITE_PICKAXE'
    - 'WOODEN_HELMET'
    - 'LEATHER_CHESTPLATE'
    - 'DIAMOND_BOOTS'
  blocked-item-types: []

display:
  vault-gui-title: "&6&l⭐ Premium Cosmetics ⭐"
  show-custom-names: true
  show-item-count: true
  open-effect: "SMOKE"

notifications:
  enabled: true
  broadcast-admin-actions: true
  prefix: "&6[&ePremium&6] &r"
  messages:
    vault-opened: "&eVault opened!"
    item-stored: "&eCosmetic &6{item_name}&e stored!"
    item-retrieved: "&eCosmetic &6{item_name}&e retrieved!"
    vault-full: "&cVault is full! Upgrade to premium."
    invalid-item: "&cOnly cosmetic items are allowed!"
    insufficient-funds: "&cUpgrade requires premium membership!"
    vault-expanded: "&eVault expanded to &6{size}&e slots!"

permissions:
  require-permission: true
  size-permissions:
    18: "premium.cosmetics.basic"
    36: "premium.cosmetics.expanded"

advanced:
  auto-save-enabled: true
  auto-save-interval: 300
  max-stack-size: 1           # One item per slot (cosmetics)
  compress-nbt: false         # Keep full quality
  allow-offline-access: false # Only owner can access
```

## Example 5: Debug/Testing Configuration

For development and testing:

```yaml
plugin:
  debug: true               # Verbose logging
  check-updates: false      # Don't check for updates

database:
  type: "SQLite"
  sqlite:
    filename: "test.db"     # Separate database

vault:
  default-size: 9           # Minimal
  max-size: 27
  min-size: 9
  expandable: true
  expansion-cost-per-slot: 1

validation:
  require-custom-model-data: false  # Allow any item for testing
  allowed-item-types: []
  blocked-item-types: []

display:
  vault-gui-title: "&c&l[TEST] Item Vault"
  show-custom-names: true
  show-item-count: true
  open-effect: "NONE"

notifications:
  enabled: true
  broadcast-admin-actions: true
  prefix: "&c[TEST] &r"
  messages:
    vault-opened: "&cTest: Vault opened"
    item-stored: "&cTest: {item_name} stored"
    item-retrieved: "&cTest: {item_name} retrieved"
    vault-full: "&cTest: Vault full"
    invalid-item: "&cTest: Invalid item"

permissions:
  require-permission: false  # No permission checks

advanced:
  auto-save-enabled: true
  auto-save-interval: 10    # Save every 10 seconds
  max-stack-size: 64
  compress-nbt: false
  allow-offline-access: true
```

## Configuration Migration Guide

### From Small to Large Server

```yaml
# Changes needed when expanding:

# 1. Increase vault sizes
vault:
  default-size: 27 -> 54
  max-size: 27 -> 54

# 2. Enable expansion
  expandable: false -> true

# 3. Switch to MySQL
database:
  type: "SQLite" -> "MySQL"
  # Add MySQL credentials

# 4. Increase save frequency
advanced:
  auto-save-interval: 600 -> 300

# 5. Increase database connections
database:
  mysql:
    max-pool-size: 10 -> 20
    min-idle: 5 -> 10
```

## Tips

- **Performance**: Reduce `auto-save-interval` on small servers, increase on large networks
- **Capacity**: Use `max-stack-size: 1` for cosmetics-only servers
- **Security**: Use strong passwords for MySQL in production
- **Backup**: Regularly backup your database file (SQLite) or MySQL database
- **Testing**: Use the debug configuration first to verify everything works

