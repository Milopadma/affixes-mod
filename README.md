# Hytale Plugin Template

A minimal, ready-to-use template for creating Hytale plugins with modern build tools and automated testing.

> **✨ Builds immediately without any changes!** Clone and run `./gradlew shadowJar` to get a working plugin JAR.

## Features

✅ **Modern Build System** - Gradle with Kotlin DSL  
✅ **Automated Testing** - Custom Gradle plugin for one-command server testing  
✅ **Java 25** - Latest Java features  
✅ **ShadowJar** - Automatic dependency bundling  
✅ **CI/CD Ready** - GitHub Actions workflow included  
✅ **Minimal Structure** - Only essential files, write your own code

---

## Quick Start

### Prerequisites

- **Java 25 JDK** - [Download here](https://www.oracle.com/java/technologies/downloads/)
  - **macOS**: Install via Homebrew: `brew install openjdk`
    - After installation, link Java: `sudo ln -sfn /opt/homebrew/opt/openjdk/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk.jdk`
  - **Note**: This template requires Java 25 as specified in `gradle.properties`
- **IntelliJ IDEA** - [Download here](https://www.jetbrains.com/idea/download/) (Community Edition is fine)
- **Git** - [Download here](https://git-scm.com/)
- **Hytale** - Must be installed via the official launcher for server dependencies

### 1. Clone or Download

```bash
git clone https://github.com/yourusername/hytale-plugin-template.git
cd hytale-plugin-template
```

**The template builds immediately without any changes!**  
You can customize it later when you're ready to develop your plugin.

### 2. Build Immediately (No Changes Needed!)

The template works out-of-the-box:

```bash
# Windows
gradlew.bat shadowJar

# macOS (using helper script that auto-detects Java)
./gradle-wrapper.sh shadowJar

# Linux/Mac (if Java is properly configured)
./gradlew shadowJar
```

Your plugin JAR will be in: `build/libs/ExamplePlugin.jar`

**Note for macOS users**: If you get "Unable to locate a Java Runtime" error:

1. Install Java: `brew install openjdk`
2. Link Java: `sudo ln -sfn /opt/homebrew/opt/openjdk/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk.jdk`
3. Use the helper script: `./gradle-wrapper.sh shadowJar` (automatically sets JAVA_HOME)

### 3. Customize Your Plugin (Optional)

When ready to customize, edit these files:

**`settings.gradle.kts`:**

```kotlin
rootProject.name = "your-plugin-name"
```

**`gradle.properties`:**

```properties
pluginGroup=com.yourname
pluginVersion=1.0.0
pluginDescription=Your plugin description
```

**`src/main/resources/manifest.json`:**

```json
{
  "Group": "YourName",
  "Name": "YourPluginName",
  "Main": "com.yourname.yourplugin.YourPlugin"
}
```

**Rename the main plugin class:**

- Rename `src/main/java/com/example/templateplugin/TemplatePlugin.java`
- Update package name to match your `pluginGroup`

### 4. Build Your Plugin

```bash
# Windows
gradlew.bat shadowJar

# Linux/Mac
./gradlew shadowJar
```

Your plugin JAR will be in: `build/libs/YourPluginName-1.0.0.jar`

### 5. Implement Your Plugin

Write your plugin code in `src/main/java/`:

- Commands
- Event listeners
- Services
- Storage
- Utilities

See our [documentation](../Documentation/) for examples and patterns.

### 6. Test Your Plugin

```bash
# Windows
gradlew.bat runServer

# macOS (using helper script)
./gradle-wrapper.sh runServer

# Linux/Mac (if Java is properly configured)
./gradlew runServer
```

This will:

1. Build your plugin with the latest changes
2. Start the Hytale server with your plugin loaded
3. Launch with the server assets and your plugin's resources
4. Run in the `run/` directory

**Note**: The server will use your local Hytale installation's server JAR and assets. Make sure Hytale is installed via the official launcher.

---

## Project Structure

```
TemplatePlugin/
├── .github/workflows/
│   └── build.yml                    # CI/CD workflow
├── buildSrc/
│   ├── build.gradle.kts             # Custom plugin configuration
│   └── src/main/kotlin/
│       └── RunHytalePlugin.kt       # Automated server testing
├── src/main/
│   ├── java/com/example/templateplugin/
│   │   └── TemplatePlugin.java      # Minimal main class (example)
│   └── resources/
│       └── manifest.json            # Plugin metadata
├── .gitignore                       # Git ignore rules
├── build.gradle.kts                 # Build configuration
├── gradle.properties                # Project properties
├── settings.gradle.kts              # Project settings
├── LICENSE                          # MIT License
└── README.md                        # This file
```

**Note:** This is a minimal template. Create your own folder structure:

- `commands/` - For command implementations
- `listeners/` - For event listeners
- `services/` - For business logic
- `storage/` - For data persistence
- `utils/` - For utility classes
- `config/` - For configuration management

---

## Development Workflow

### Building

```bash
# Compile only
./gradlew compileJava

# Build plugin JAR
./gradlew shadowJar

# Clean and rebuild
./gradlew clean shadowJar
```

### Testing

```bash
# Run server with your plugin
./gradlew runServer

# Run unit tests
./gradlew test

# Clean test server
rm -rf run/
```

### Debugging

```bash
# Run server in debug mode
./gradlew runServer -Pdebug

# Then connect your IDE debugger to localhost:5005
```

---

## Customization

### Adding Dependencies

Edit `build.gradle.kts`:

```kotlin
dependencies {
    // Hytale API (provided by server)
    compileOnly(files("./HytaleServer.jar"))

    // Your dependencies (will be bundled)
    implementation("com.google.code.gson:gson:2.10.1")

    // Test dependencies
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
}
```

### Configuring Server Testing

**Run Hytale Server** - A Gradle plugin to download and run a Hytale server for development and testing purposes. The server files will be located in the `run/` directory of the project. Before starting the server it will compile (shadowJar task) and copy the plugin jar to the server's `mods/` folder.

**Usage:**

Edit `build.gradle.kts`:

```kotlin
runHytale {
    jarUrl = "url to hytale server jar"
}
```

Run the server with:

```bash
# Windows
gradlew.bat runServer

# Linux/Mac
./gradlew runServer
```

**Features:**

- ✅ Automatic server JAR download and caching
- ✅ Compiles and deploys your plugin automatically
- ✅ Starts server with interactive console
- ✅ One-command workflow: `./gradlew runServer`
- ✅ Server files in `run/` directory (gitignored)

### Implementing Your Plugin

**Recommended folder structure:**

```
src/main/java/com/yourname/yourplugin/
├── YourPlugin.java          # Main class
├── commands/                # Commands
├── listeners/               # Event listeners
├── services/                # Business logic
├── storage/                 # Data persistence
├── config/                  # Configuration
└── utils/                   # Utilities
```

**See our documentation for examples:**

- [Getting Started with Plugins](https://britakee-studios.gitbook.io/hytale-modding-documentation/plugins-java-development/07-getting-started-with-plugins)
- [Advanced Plugin Patterns](https://britakee-studios.gitbook.io/hytale-modding-documentation/plugins-java-development/12-advanced-plugin-patterns)
- [Common Plugin Features](https://britakee-studios.gitbook.io/hytale-modding-documentation/plugins-java-development/14-common-plugin-features)

---

## CI/CD

This template includes a GitHub Actions workflow that:

1. ✅ Builds your plugin on every push
2. ✅ Runs tests
3. ✅ Uploads artifacts
4. ✅ Creates releases (when you tag)

### Creating a Release

```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions will automatically build and create a release with your plugin JAR.

### Preparing a CurseForge Upload

Use the dedicated staging task:

```bash
./gradlew prepareCurseForgeRelease
```

This creates `build/curseforge/` with:

- `ExamplePlugin-<version>-all.jar` (upload this file)
- `manifest.json`
- `README.md`
- `CURSEFORGE_NOTES.md` (starter changelog/checklist text)

---

## Best Practices

### ✅ DO:

- Use the Service-Storage pattern for data management
- Write unit tests for your business logic
- Use structured logging (not `System.out.println`)
- Handle errors gracefully
- Document your public API
- Version your releases semantically (1.0.0, 1.1.0, etc.)

### ❌ DON'T:

- Hardcode configuration values
- Block the main thread with heavy operations
- Ignore exceptions
- Use deprecated APIs
- Commit sensitive data (API keys, passwords)

---

## Troubleshooting

### Build Fails

```bash
# Clean and rebuild
./gradlew clean build --refresh-dependencies
```

### Server Won't Start

1. Check that `jarUrl` in `build.gradle.kts` is correct
2. Verify Java 25 is installed: `java -version`
3. Check logs in `run/logs/`

### Plugin Not Loading

1. Verify `manifest.json` has correct `Main` class
2. Check server logs for errors
3. Ensure all dependencies are bundled in JAR

---

## Troubleshooting

### "Unable to locate a Java Runtime" Error (macOS)

If you see this error when running Gradle:

```
The operation couldn't be completed. Unable to locate a Java Runtime.
```

**Solution:**

1. Install Java 25 via Homebrew:

   ```bash
   brew install openjdk
   ```

2. Link Java to the system path:

   ```bash
   sudo ln -sfn /opt/homebrew/opt/openjdk/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk.jdk
   ```

3. Use the helper script (automatically sets JAVA_HOME):
   ```bash
   ./gradle-wrapper.sh shadowJar
   ./gradle-wrapper.sh runServer
   ```

### "Task 'shadowJar' not found" Error

This means the Shadow plugin isn't configured in your `build.gradle` file.

**Solution:**

Make sure your `build.gradle` includes:

```groovy
plugins {
    id 'java'
    id 'com.gradleup.shadow' version '9.3.0'
}
```

### "Task 'runServer' not found" Error

This template includes a `runServer` Gradle task in `build.gradle` (Groovy format).

**Solution:**

Make sure you're using `build.gradle` (not `build.gradle.kts`). The `runServer` task is defined in the Groovy build file.

### "Failed to find Hytale at the expected location"

The build needs your local Hytale installation to access server dependencies.

**Solution:**

1. Install Hytale via the official launcher
2. Or set a custom Hytale path in `gradle.properties`:
   ```properties
   hytale_home=/path/to/your/hytale/installation
   ```

---

## Documentation

For detailed guides on plugin development, see:

- [Hytale Modding Documentation](https://github.com/yourusername/hytale-modding/tree/main/Documentation)
- [Getting Started with Plugins](../Documentation/07-getting-started-with-plugins.md)
- [Advanced Plugin Patterns](../Documentation/12-advanced-plugin-patterns.md)
- [Common Plugin Features](../Documentation/14-common-plugin-features.md)

---

## Contributing

Contributions are welcome! Please:

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

---

## License

This template is released under the MIT License. You are free to use it for any purpose.

---

## Support

- **Issues:** [GitHub Issues](https://github.com/yourusername/hytale-plugin-template/issues)
- **Documentation:** [Hytale Modding Docs](https://github.com/yourusername/hytale-modding)
- **Community:** Join the Hytale modding community

---

## Credits

Created by the Hytale modding community.

Based on best practices from production Hytale plugins.

---

**Happy Modding! 🎮**
