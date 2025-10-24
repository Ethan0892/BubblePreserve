# BubblePreserve - Quick Start Guide

Get BubblePreserve running in 5 minutes!

## ⚡ Quick Setup

### 1. Build the Plugin (2 minutes)

```powershell
cd "c:\Users\eirvi\Documents\BubbleCraft\1-Plugins\BubblePreserve"
mvn clean package
```

Wait for it to finish. You should see: `BUILD SUCCESS`

### 2. Install on Server (1 minute)

```powershell
Copy-Item "target/BubblePreserve-1.0.0.jar" "C:\path\to\purpur\server\plugins\"
```

### 3. Start Server

Restart your Purpur server. Check console for:
```
[BubblePreserve] BubblePreserve has been enabled!
```

### 4. Test It! (2 minutes)

1. **Create a test item with custom model data**:
   - Use Nexo or HMCWraps to create a custom item
   - Hold it in your hand

2. **Open vault**:
   ```
   /vaultskin open
   ```
   You should see an inventory GUI titled "Item Skin Vault"

3. **Store item**:
   ```
   /vaultskin add
   ```
   The item should appear in the vault

4. **View info**:
   ```
   /vaultskin info
   ```

## ✅ Done!

Your vault system is ready to use!

---

## 📁 What Gets Created

After first run:
```
plugins/BubblePreserve/
├── config.yml              (Configuration file)
├── bubblepreserve.db       (SQLite database - auto-created)
└── cache/                  (Temporary data)
```

## 🔧 First Configuration

The default `config.yml` works out of the box!

To customize:
1. Open `plugins/BubblePreserve/config.yml`
2. Change any settings you want
3. Restart server
4. Changes take effect

## 📝 Common Commands

| Command | What it does |
|---------|-------------|
| `/vaultskin open` | Open your vault |
| `/vaultskin add` | Store held item |
| `/vaultskin remove 1` | Remove from slot 1 |
| `/vaultskin info` | Show vault stats |
| `/vaultskin help` | Show help |

## 🎯 Next Steps

### For Testing
- Create custom items with Nexo/HMCWraps
- Test storing and retrieving items
- Check database file created in plugins folder

### For Production
- Read the full [README.md](README.md) for all options
- See [EXAMPLES.md](EXAMPLES.md) for different server setups
- Follow [BUILD.md](BUILD.md) for advanced configuration

### For Large Servers
- Switch to MySQL for multi-server support
- See config example in [EXAMPLES.md](EXAMPLES.md) for MySQL setup

## ❓ Troubleshooting

### Build fails: "Maven not found"
- Install Maven from https://maven.apache.org/
- Or use your IDE's built-in Maven

### Vault won't open
- Check server console for errors
- Ensure item has custom model data
- Try `/vaultskin help` to verify plugin loaded

### Items won't store
- Item must have custom model data (CMU)
- By default, only items with CMU can be stored
- To allow any item: Edit config, set `require-custom-model-data: false`

### Database errors
- Ensure `plugins/BubblePreserve/` folder exists and is writable
- Check file permissions
- Try using a fresh database file

## 🚀 Performance Tips

- **Small server?** Default settings work great!
- **Many players?** Switch to MySQL (see EXAMPLES.md)
- **Slow storage?** Disable compression: `compress-nbt: false`
- **Frequent saves?** Increase interval: `auto-save-interval: 600`

## 📚 Full Documentation

- 📖 [README.md](README.md) - Complete feature list and settings
- 🔨 [BUILD.md](BUILD.md) - Building from source
- ⚙️ [EXAMPLES.md](EXAMPLES.md) - Configuration examples
- 🎯 This file - Quick start

## 🎉 You're Ready!

Your players can now:
1. Store their Nexo/HMCWraps skins in a vault
2. Access them anytime with `/vaultskin open`
3. Have items persist across server restarts
4. Expand their vault if enabled

---

**Questions?** Check the [README.md](README.md) for detailed documentation.

**Issues?** Check the Troubleshooting section above.

**Ready?** Your vault system is live! 🎊
