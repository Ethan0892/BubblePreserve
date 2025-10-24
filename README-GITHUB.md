# 🎁 BubblePreserve - Item Skin Vault System

> A professional Minecraft plugin for storing and managing item skins using a database vault system.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.8-brightgreen.svg)](https://www.minecraft.net/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## ✨ Features

- 🎮 **Item Vault System** - Store unlimited item skins in a database-backed vault
- 📦 **Dual Database Support** - SQLite (local, no setup) or MySQL (network-based)
- ✅ **Custom Model Data Validation** - Only accept items with custom model data
- 🛡️ **Automatic Item Cleaning** - Remove lore and enchantments on storage
- ⌨️ **Tab Completion** - Smart command suggestions and slot completion
- 🎨 **Customizable GUI** - Configure vault size, messages, and effects
- 📝 **Async Operations** - Non-blocking database calls for smooth gameplay
- 🔌 **Vault Integration** - Built-in support for Vault API (optional)

## 🚀 Quick Start

### Requirements
- Java 21+
- Minecraft Server 1.21.8+ (Purpur/Spigot/Paper)
- Maven 3.8.9+ (for building)

### Installation

1. **Download JAR** from [Releases](https://github.com/Ethan0892/BubblePreserve/releases)
2. **Copy JAR** to `server/plugins/` folder
3. **Restart Server** - Plugin auto-generates config
4. **Test** - Run `/vaultskin help`

### Building from Source

```bash
git clone https://github.com/Ethan0892/BubblePreserve.git
cd BubblePreserve
mvn clean package -DskipTests
# JAR file: target/BubblePreserve-1.0.0.jar
```

## 📋 Commands

### Player Commands
```
/vaultskin open           - Open your item vault
/vaultskin add            - Store held item in vault
/vaultskin remove <slot>  - Remove item from vault
/vaultskin list           - List vault contents
/vaultskin info           - View vault information
/vaultskin help           - Show help message
```

**Aliases:** `/vskin`, `/skin-vault`, `/skinstash`

### Admin Commands
```
/vaultskin admin          - View admin options
/vaultskin other <player> - Manage other player's vaults
```

## ⚙️ Configuration

Located at: `plugins/BubblePreserve/config.yml`

### Basic Setup (SQLite - Default)
```yaml
database:
  type: "SQLite"
  sqlite:
    filename: "bubblepreserve.db"
```

### Multi-Server Setup (MySQL)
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
```

See [EXAMPLES.md](EXAMPLES.md) for complete configuration examples!

## 📚 Documentation

- **[README.md](README.md)** - Full documentation (600+ lines)
- **[QUICKSTART.md](QUICKSTART.md)** - 5-minute setup guide
- **[SETUP_WIZARD.md](SETUP_WIZARD.md)** - Step-by-step setup
- **[BUILD.md](BUILD.md)** - Build and compilation help
- **[EXAMPLES.md](EXAMPLES.md)** - Configuration examples
- **[examples/](examples/)** - Production-ready config templates

## 🏗️ Project Structure

```
BubblePreserve/
├── src/main/
│   ├── java/
│   │   └── com/bubblecraft/bubblepreserve/
│   │       ├── BubblePreserve.java           (Main plugin class)
│   │       ├── command/                      (Commands & tab completion)
│   │       ├── database/                     (Database layer)
│   │       ├── listener/                     (Event handlers)
│   │       ├── vault/                        (Vault management)
│   │       └── util/                         (Utilities & validation)
│   └── resources/
│       ├── config.yml                        (User configuration)
│       └── plugin.yml                        (Plugin metadata)
├── docs/                                     (Documentation index)
├── examples/                                 (Config examples)
└── pom.xml                                   (Maven build config)
```

## 🔧 Technology Stack

- **Language:** Java 21
- **Build:** Maven 3.8.9+
- **Server:** Bukkit/Spigot/Paper 1.21.8+
- **Database:** SQLite or MySQL (HikariCP connection pooling)
- **Serialization:** GSON, Bukkit ObjectStream
- **Concurrency:** CompletableFuture, ExecutorService

## 📦 Dependencies

- `org.purpur:purpur-api:1.21.8` - Minecraft server API
- `com.zaxxer:HikariCP:5.0.1` - Connection pooling
- `com.google.code.gson:gson:2.10.1` - JSON serialization
- `org.sqlite:sqlite-jdbc:3.44.0.0` - SQLite support
- `mysql:mysql-connector-java:8.0.33` - MySQL support

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is licensed under the MIT License - see [LICENSE](LICENSE) file for details.

## 👤 Author

**BubbleCraft** - [bubblecraft.com](https://bubblecraft.com)

## 🐛 Reporting Issues

Found a bug? Please create an [Issue](https://github.com/Ethan0892/BubblePreserve/issues) with:
- Description of the problem
- Steps to reproduce
- Server logs (if applicable)
- Plugin version

## 📝 Changelog

### v1.0.0 (2024-10-24)
- ✨ Initial release
- ✅ Item vault system with SQLite/MySQL support
- ✅ Custom model data validation
- ✅ Automatic item cleaning (lore/enchantments removal)
- ✅ Tab completion support
- ✅ Comprehensive documentation

## ❓ FAQ

**Q: Does this work with custom items?**  
A: Yes! Items must have custom model data (used by Nexo, HMCWraps, etc.)

**Q: Can I use this on a multi-server network?**  
A: Yes! Configure MySQL and all servers can share vaults.

**Q: What Minecraft versions are supported?**  
A: Tested on 1.21.8, should work on recent versions (1.20+)

**Q: How do I reset a player's vault?**  
A: Delete their records from the database or use admin commands (coming soon).

---

**⭐ If you find this useful, please consider giving it a star!**
