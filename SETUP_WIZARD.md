# 🚀 BubblePreserve - Setup Wizard

Welcome! This guide will help you get BubblePreserve running in minutes.

---

## Step 1: Check Prerequisites ✓

Before starting, ensure you have:
- ✅ Java 21+ installed
- ✅ Purpur 1.21.8+ server
- ✅ Server write permissions

**Verify Java:**
```powershell
java -version
# Should show Java 21+
```

---

## Step 2: Choose Your Setup

### Option A: Single Server (Recommended for Most)
- Database: SQLite (built-in, no setup)
- Time: 2 minutes
- Complexity: Very Easy

### Option B: Multi-Server Network
- Database: MySQL (shared servers)
- Time: 10 minutes
- Complexity: Moderate

---

## Step 3: Deploy Plugin

### Built JAR Location:
```
target/BubblePreserve-1.0.0.jar
```

### Deployment:
```powershell
# Copy JAR to server
Copy-Item "target/BubblePreserve-1.0.0.jar" "C:\path\to\your\server\plugins\"

# Restart server
# Then run in-game: /vaultskin help
```

---

## Step 4: Configuration

### First Time Setup?
Your config will be auto-created at:
```
plugins/BubblePreserve/config.yml
```

### Default Config (SQLite)
```yaml
database:
  type: "SQLite"
```
**NO CHANGES NEEDED!** Just restart the server.

### Custom Config?
1. Open `plugins/BubblePreserve/config.yml`
2. Choose your settings
3. Save the file
4. Restart server

---

## Step 5: Verify Installation

### In-Game Testing:
```
/vaultskin help
```

You should see vault commands and help. If not, check:
1. Plugin is in plugins/ folder
2. Server restarted successfully
3. Check server console for errors

---

## Quick Config Examples

### Small Server (1-20 players)
```yaml
database:
  type: "SQLite"
vault:
  default-size: 27
```
See: `examples/config-small-server.yml`

### Large Network (100+ players)
```yaml
database:
  type: "MySQL"
```
See: `examples/config-large-network.yml`

---

## Testing Your Vault

1. **Create a test item** with custom model data (Nexo/HMCWraps)
2. **Hold the item** in your hand
3. **Run command**: `/vaultskin add`
4. **Open vault**: `/vaultskin open`
5. **See item**: Check if item appears in vault

---

## Troubleshooting

### Plugin won't load
- Check server console for error messages
- Verify Java 21+: `java -version`
- Ensure JAR is in plugins/ folder

### Vault won't open
- Check if player has permission: `/op <player>`
- Verify config.yml exists
- Restart server

### Items won't store
- Item must have custom model data
- Try: `/vaultskin help` first
- Check debug mode in config: `debug: true`

### Database errors
- For SQLite: Check write permissions on `plugins/BubblePreserve/`
- For MySQL: Verify credentials in config

---

## Next Steps

### Now that you're running:
- [ ] Read `README.md` for all features
- [ ] Customize `config.yml` if needed
- [ ] Set up permissions (see `README.md`)
- [ ] Test all commands

### Going to Production:
- [ ] Backup database regularly
- [ ] Set appropriate permissions
- [ ] Monitor server logs
- [ ] Update config for your server size

---

## Configuration Files

**Main Config:**
```
plugins/BubblePreserve/config.yml
```

**Example Configs:**
```
examples/config-small-server.yml
examples/config-large-network.yml
```

**Database File (SQLite):**
```
plugins/BubblePreserve/bubblepreserve.db
```

---

## Commands for Players

```
/vaultskin open              # Open vault GUI
/vaultskin add               # Store held item
/vaultskin remove <slot>     # Remove from slot
/vaultskin info              # View vault stats
/vaultskin help              # Show help
```

---

## Support & Documentation

- 📖 **README.md** - Complete documentation
- ⚙️ **EXAMPLES.md** - Configuration examples
- 🔨 **BUILD.md** - Build instructions
- 📚 **00_READ_ME_FIRST.md** - Project overview

---

## Build Information

```
Version:        1.0.0
Server:         Purpur 1.21.8+
Java:           21+
Build System:   Maven 3.8.9+
JAR Size:       ~13 MB (shaded)
Database:       SQLite or MySQL
```

---

## You're Ready! 🎉

Your BubblePreserve plugin is:
- ✅ Built and compiled
- ✅ Ready to deploy
- ✅ Easy to configure
- ✅ Fully documented

**Next:** Copy the JAR file and restart your server!

Questions? Check the documentation files in the project root.

Happy vaulting! 🚀
