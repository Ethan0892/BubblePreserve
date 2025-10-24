# 📂 BubblePreserve - File Structure & Navigation Guide

## Project Directory Tree

```
BubblePreserve/
│
├── 📄 pom.xml                          [Maven Build Configuration]
│
├── 📚 DOCUMENTATION FILES
│   ├── START_HERE.md                   ⭐ Read this first!
│   ├── QUICKSTART.md                   ⚡ 5-minute setup
│   ├── README.md                       📖 Full documentation
│   ├── BUILD.md                        🔨 Build instructions
│   ├── EXAMPLES.md                     ⚙️ Config examples
│   ├── FEATURES.md                     ✨ Feature list
│   ├── PROJECT_SUMMARY.md              🏗️ Project overview
│   └── COMPLETION_CHECKLIST.md         ✅ Verification
│
└── 📁 src/main/
    ├── 📁 java/com/bubblecraft/bubblepreserve/
    │   ├── 🎮 BubblePreserve.java                [Main Plugin]
    │   ├── 📁 command/
    │   │   └── 📝 VaultCommandExecutor.java      [Commands]
    │   ├── 📁 database/
    │   │   └── 💾 DatabaseManager.java           [Database]
    │   ├── 📁 listener/
    │   │   └── 👂 VaultListener.java             [Events]
    │   ├── 📁 util/
    │   │   ├── ⚙️ ConfigManager.java             [Config]
    │   │   └── ✅ ItemValidator.java             [Validation]
    │   └── 📁 vault/
    │       └── 🗂️ VaultManager.java              [Vault Logic]
    │
    └── 📁 resources/
        ├── ✨ plugin.yml                 [Plugin Metadata]
        └── 🎛️ config.yml                 [Default Config]
```

---

## 📖 Documentation Guide

### Where to Start?

```
YOU ARE HERE
    ↓
START_HERE.md (⭐ 5 min read)
    ↓
Choose your path:

QUICK SETUP PATH:              FULL DOCUMENTATION PATH:
    ↓                                  ↓
QUICKSTART.md (⚡ 5 min)       README.md (📖 20 min)
    ↓                                  ↓
Deploy JAR                     EXAMPLES.md (⚙️ 10 min)
    ↓                                  ↓
Test with /vaultskin          BUILD.md (🔨 if issues)
    ↓                                  ↓
Done! ✅                       Production Ready ✅
```

### Document Purpose & Content

| File | Purpose | Read Time | When? |
|------|---------|-----------|-------|
| **START_HERE.md** | Quick reference | 5 min | First |
| **QUICKSTART.md** | Fast setup | 5 min | Impatient? |
| **README.md** | Complete guide | 20 min | Want details |
| **BUILD.md** | Build help | 10 min | Got errors |
| **EXAMPLES.md** | Config examples | 10 min | Customizing |
| **FEATURES.md** | Feature list | 10 min | Exploring |
| **PROJECT_SUMMARY.md** | Architecture | 10 min | Developer |
| **COMPLETION_CHECKLIST.md** | Verification | 5 min | QA |

---

## 🎯 Quick Navigation by Use Case

### "I want to deploy this RIGHT NOW"
1. START_HERE.md (skim)
2. QUICKSTART.md (follow exactly)
3. `mvn clean package`
4. Copy JAR to plugins/
5. Restart server
**Done!** ✅

### "I want to understand what this does"
1. START_HERE.md (read)
2. README.md (read sections 1-3)
3. FEATURES.md (skim)
**Now you know!** 📚

### "I want to customize the configuration"
1. README.md (Configuration section)
2. EXAMPLES.md (find your server type)
3. Edit config.yml
4. Restart server
**Customized!** ⚙️

### "Something is broken, help!"
1. START_HERE.md (Troubleshooting)
2. BUILD.md (Troubleshooting)
3. README.md (Troubleshooting)
4. Check logs
**Fixed!** 🔧

### "I want to build from source"
1. BUILD.md (read all)
2. Verify Java 21 and Maven
3. Run build command
4. Find JAR in target/
**Built!** 🔨

### "I need to understand the code"
1. PROJECT_SUMMARY.md (architecture)
2. Read Java files (in src/main/java/)
3. FEATURES.md (feature list)
**Understood!** 💡

---

## 📁 File Organization by Purpose

### Configuration & Build
```
pom.xml                    ← Maven build configuration
src/main/resources/
├── plugin.yml            ← Plugin metadata
└── config.yml            ← User configuration
```

### Source Code
```
src/main/java/com/bubblecraft/bubblepreserve/
├── BubblePreserve.java         ← Main plugin class
├── command/
│   └── VaultCommandExecutor.java
├── database/
│   └── DatabaseManager.java
├── listener/
│   └── VaultListener.java
├── util/
│   ├── ConfigManager.java
│   └── ItemValidator.java
└── vault/
    └── VaultManager.java
```

### Documentation
```
START_HERE.md              ← Read this first
README.md                  ← Full documentation
QUICKSTART.md              ← 5-minute setup
BUILD.md                   ← Build instructions
EXAMPLES.md                ← Configuration examples
FEATURES.md                ← Feature checklist
PROJECT_SUMMARY.md         ← Project overview
COMPLETION_CHECKLIST.md    ← Verification
```

---

## 🔍 Finding What You Need

### I need to...

**Deploy the plugin**
- → QUICKSTART.md → "Deploy to Server"

**Configure vault sizes**
- → README.md → "Configuration" → "Vault Settings"
- → OR EXAMPLES.md → Find your server type

**Add custom messages**
- → README.md → "Configuration" → "Notifications"

**Set up MySQL**
- → EXAMPLES.md → "Large Network" example
- → README.md → "Configuration" → "Database Setup"

**Understand commands**
- → README.md → "Commands"
- → OR START_HERE.md → "Commands"

**Set up permissions**
- → README.md → "Permissions"

**Fix a build error**
- → BUILD.md → "Troubleshooting"

**Understand the architecture**
- → PROJECT_SUMMARY.md
- → FEATURES.md

**Check if a feature exists**
- → FEATURES.md → Feature list

**See example configs**
- → EXAMPLES.md → 5 example setups

---

## 📊 File Size Reference

```
Source Code:
- BubblePreserve.java              ~135 lines
- DatabaseManager.java             ~420 lines
- VaultManager.java                ~190 lines
- VaultCommandExecutor.java        ~130 lines
- VaultListener.java               ~90 lines
- ConfigManager.java               ~220 lines
- ItemValidator.java               ~85 lines
TOTAL: ~1,250 lines of production code

Configuration:
- pom.xml                          ~90 lines
- plugin.yml                       ~30 lines
- config.yml                       ~160 lines

Documentation:
- START_HERE.md                    ~350 lines
- README.md                        ~600 lines
- QUICKSTART.md                    ~200 lines
- BUILD.md                         ~300 lines
- EXAMPLES.md                      ~400 lines
- FEATURES.md                      ~400 lines
- PROJECT_SUMMARY.md               ~400 lines
- COMPLETION_CHECKLIST.md          ~400 lines
TOTAL: ~3,650 lines of documentation
```

---

## 🎯 Reading Difficulty Levels

### Easy (5 min each)
- START_HERE.md - Quick overview
- QUICKSTART.md - Step-by-step guide
- COMPLETION_CHECKLIST.md - Simple checklist

### Medium (10 min each)
- BUILD.md - Build instructions
- EXAMPLES.md - Configuration examples
- FEATURES.md - Feature reference

### Advanced (20 min each)
- README.md - Complete documentation
- PROJECT_SUMMARY.md - Architecture
- Source code - Java implementation

---

## 🚀 Typical User Journeys

### Journey 1: Impatient User
```
START_HERE.md
    ↓
QUICKSTART.md
    ↓
mvn clean package
    ↓
Deploy JAR
    ↓
DONE! 🎉
(Total: 10 minutes)
```

### Journey 2: Careful User
```
START_HERE.md
    ↓
README.md (full read)
    ↓
EXAMPLES.md (find server type)
    ↓
Edit config.yml
    ↓
BUILD & DEPLOY
    ↓
Test features
    ↓
DONE! 🎉
(Total: 30 minutes)
```

### Journey 3: Developer
```
START_HERE.md
    ↓
PROJECT_SUMMARY.md
    ↓
Read Java source
    ↓
Understand architecture
    ↓
FEATURES.md
    ↓
Ready for dev
    ↓
DONE! 🎉
(Total: 60 minutes)
```

### Journey 4: Problem Solver
```
START_HERE.md (Troubleshooting)
    ↓
Error in logs?
    ↓
    ├─ Build error? → BUILD.md
    ├─ Config error? → README.md
    ├─ Feature issue? → README.md
    └─ Other? → Check logs
    ↓
FIXED! ✅
(Total: 5-30 minutes)
```

---

## 💾 Backup & Archive

### Essential Files to Keep
```
Always backup:
- config.yml              (your configuration)
- plugins/BubblePreserve.db (SQLite database)
- plugins/BubblePreserve/ (entire folder)

For MySQL:
- MySQL database backups
```

### Source Code Backup
```
Keep in version control:
- src/                    (all Java files)
- pom.xml                 (build config)
- config.yml              (default config)
- All documentation       (*.md files)
```

---

## 📋 Quick Reference Card

```
BUILD: mvn clean package
OUTPUT: target/BubblePreserve-1.0.0.jar
DEPLOY: Copy to plugins/
RESTART: Server restart
TEST: /vaultskin help

CONFIG FILE: plugins/BubblePreserve/config.yml
DATABASE: plugins/BubblePreserve/bubblepreserve.db (SQLite)

DOCS:
- Quick: START_HERE.md
- Setup: QUICKSTART.md
- Full: README.md
- Help: BUILD.md
- Config: EXAMPLES.md
```

---

## ✅ Verification Checklist

After building, verify:
- [ ] JAR exists: `target/BubblePreserve-1.0.0.jar`
- [ ] JAR size: ~2-3 MB
- [ ] Copied to plugins folder
- [ ] Server restarts without errors
- [ ] `/vaultskin help` works
- [ ] Database file created

---

## 🎊 You Now Know the Layout!

Everything you need is here. Choose your path:

**Fast?** → QUICKSTART.md  
**Details?** → README.md  
**Config?** → EXAMPLES.md  
**Stuck?** → BUILD.md  
**Exploring?** → PROJECT_SUMMARY.md  
**Checking?** → FEATURES.md  

---

**Next Step:** Read START_HERE.md or QUICKSTART.md

**Time:** 5 minutes  

**Let's go!** 🚀

