# ⚙️ BubblePreserve Configuration Examples

This folder contains example configurations for different server types.

## Available Examples

1. **config-small-server.yml** - Single server (1-20 players)
   - SQLite database (no setup)
   - 27-slot vaults
   - 5-minute auto-save
   - Expansion enabled

2. **config-medium-server.yml** - Growing server (20-100 players)
   - SQLite or MySQL
   - 27-54 slot vaults
   - Expansion with cost
   - 10-minute auto-save

3. **config-large-network.yml** - Multi-server network (100+ players)
   - MySQL database (shared)
   - 54-slot vaults
   - Premium expansion
   - 15-minute auto-save
   - Connection pooling

4. **config-premium.yml** - Premium/Custom server
   - All features enabled
   - High vault limits
   - Custom messages
   - Debug mode for testing

5. **config-minimal.yml** - Minimal setup
   - Just the essentials
   - SQLite database
   - 9-slot vaults
   - No expansion

---

## How to Use

1. Choose the config that matches your server type
2. Copy the content
3. Paste into `plugins/BubblePreserve/config.yml`
4. Customize values as needed
5. Restart your server

**Need help?** Check `README.md` or `EXAMPLES.md` in the root directory.
