# BubblePreserve Build & Setup Guide

## Prerequisites

- Java 21 JDK (or later)
- Maven 3.8.9+ 
- Git (optional)

## Building the Plugin

### Step 1: Navigate to Project Directory

```powershell
cd "c:\Users\eirvi\Documents\BubbleCraft\1-Plugins\BubblePreserve"
```

### Step 2: Clean and Build

```powershell
mvn clean package
```

This will:
- Download all dependencies
- Compile the Java source code
- Run tests (if any)
- Package into a JAR file

### Step 3: Locate the JAR

The compiled JAR will be located at:
```
target/BubblePreserve-1.0.0.jar
```

## Installation on Server

### Step 1: Copy JAR to Server

Copy the compiled JAR to your Purpur server's plugins folder:

```powershell
Copy-Item "target/BubblePreserve-1.0.0.jar" "path-to-server/plugins/"
```

### Step 2: Start/Restart Server

```powershell
# If server is running, use:
stop

# Wait for server to stop, then start it again
```

Or simply restart the server from your host panel.

### Step 3: Verify Installation

Check the server console for:
```
[BubblePreserve] BubblePreserve has been enabled!
[BubblePreserve] Database type: SQLite
[BubblePreserve] Default vault size: 27 slots
```

## Initial Configuration

After first run, a config file will be created at:
```
plugins/BubblePreserve/config.yml
```

### Default Settings (SQLite)

By default, the plugin uses SQLite which requires no additional setup. A database file will be created automatically at:
```
plugins/BubblePreserve/bubblepreserve.db
```

### Switching to MySQL (Optional)

If you want to use MySQL for multi-server support:

1. Create a MySQL database:
```sql
CREATE DATABASE bubblepreserve;
```

2. Update `config.yml`:
```yaml
database:
  type: "MySQL"
  mysql:
    host: "your-mysql-host"
    port: 3306
    database: "bubblepreserve"
    username: "your-username"
    password: "your-password"
```

3. Restart server

## Troubleshooting Build Issues

### Maven Not Found

**Error**: `'mvn' is not recognized`

**Solution**: Ensure Maven is installed and in your PATH:

```powershell
# Check Maven version
mvn --version

# If not found, install Maven or add to PATH
```

### Java Version Mismatch

**Error**: `[ERROR] COMPILATION ERROR`

**Solution**: Ensure Java 21+ is installed:

```powershell
# Check Java version
java -version

# Should show Java 21 or later
```

### Dependency Download Issues

**Error**: `[ERROR] Failed to download dependency`

**Solution**: 

1. Check internet connection
2. Clear Maven cache:
```powershell
Remove-Item -Recurse $env:USERPROFILE\.m2\repository
```

3. Try building again:
```powershell
mvn clean package -U
```

### Plugin Won't Load

**Error**: `[ERROR] Could not load plugin from file`

**Solution**:

1. Verify JAR is in correct folder: `plugins/BubblePreserve-1.0.0.jar`
2. Check server logs for errors
3. Ensure Purpur server supports Java 21
4. Verify plugin.yml is valid

## Development Tips

### Running Tests

```powershell
mvn test
```

### Building Without Running Tests

```powershell
mvn clean package -DskipTests
```

### Viewing Dependency Tree

```powershell
mvn dependency:tree
```

### Updating Dependencies

```powershell
mvn versions:display-dependency-updates
```

## Docker Build (Optional)

For automated builds in containers:

```dockerfile
FROM maven:3.8.9-eclipse-temurin-21
WORKDIR /build
COPY . .
RUN mvn clean package
```

## Gradle Alternative

If you prefer Gradle instead of Maven, create a `build.gradle`:

```gradle
plugins {
    id 'java'
}

group = 'com.bubblecraft'
version = '1.0.0'

sourceCompatibility = '21'

repositories {
    mavenCentral()
    maven { url = 'https://repo.purpurmc.org/snapshots' }
}

dependencies {
    compileOnly 'org.purpurmc.purpur:purpur-api:1.21.8-R0.1-SNAPSHOT'
    implementation 'mysql:mysql-connector-java:8.0.33'
    implementation 'org.xerial:sqlite-jdbc:3.43.0.0'
    implementation 'com.zaxxer:HikariCP:5.0.1'
    implementation 'com.google.code.gson:gson:2.10.1'
}

tasks.named('jar') {
    manifest {
        attributes['Main-Class'] = 'com.bubblecraft.bubblepreserve.BubblePreserve'
    }
}
```

Build with:
```powershell
gradle build
```

## Version Info

- **Plugin Version**: 1.0.0
- **Target Server**: Purpur 1.21.8
- **Java Version**: 21+
- **Build System**: Maven 3.8.9+

## Support

For build issues, check:
1. Maven official documentation: https://maven.apache.org/
2. Java version compatibility: https://www.java.com/
3. Purpur repository: https://repo.purpurmc.org/
