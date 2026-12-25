# Bitmap Font Generator

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)

This tool can generate bitmap fonts from TrueType fonts installed on your system. Style and size
can be adjusted, and you can preview your generated font before exporting it. In addition to the
image exported as ```.png```, you will have a ```.xml``` file containing all metadata. Either start it without
arguments to run with a **GUI** or use command line arguments to run the generation instantly as **CLI**.

### GUI
![Screenshot](/img/screenshot.jpg?raw=true "Screenshot")

### CLI
>java -jar \<path-to-jar\> -out \<file-path\>

**All options:**
- ```-font (-f) <name>``` The font name
- ```-size (-s) <size>``` The font size
- ```-out -o <file-path>``` The output file
- ```-out-xml (-x) <file-path>``` Explicit path for the metadata export
- ```-style (-t) <plain/italic/bold>``` The font style
- ```-begin (-b) <code>``` First char to render
- ```-end (-e) <code>``` Last char to render
- ```-antialias (-a) <true/false>``` Enable anti-aliasing
- ```-invert-y (-y)<true/false>``` Invert Y axis of coordinates
- ```-uv <true/false>``` Export UV coordinates
- ```-force <true/false>``` If files should be overwritten without asking
- ```-help (-usage)``` Show usage information

### XML Metadata

```xml
<font leading="0" ascent="10" descent="3" invertedYAxis="false">
    <glyph id="0" x="0" y="0" width="3" height="13"/>
    <glyph id="1" x="10" y="0" width="3" height="13"/>
    <glyph id="2" x="20" y="0" width="3" height="13"/>
    <glyph id="3" x="30" y="0" width="3" height="13"/>
    <glyph id="4" x="40" y="0" width="3" height="13"/>
    <glyph id="5" x="50" y="0" width="3" height="13"/>
    <glyph id="6" x="60" y="0" width="3" height="13"/>
    <glyph id="7" x="70" y="0" width="3" height="13"/>
    <glyph id="8" x="80" y="0" width="3" height="13"/>
    <glyph id="9" x="90" y="0" width="3" height="13"/>
    <!-- ... -->
</font>
```

### Build
This project uses **Maven** and requires **Java 21** to build all modules from the repository root.
The Core targets **Java 17**.

```sh
mvn clean package
```

- `core/target/bitmap-font-generator-core-0.3.0-SNAPSHOT.jar` contains bitmap font data structures, XML import and export,
  and text rendering utilities independent of an underlying graphics-backend.
- `backend-awt/target/bitmap-font-generator-backend-awt-0.3.0-SNAPSHOT.jar` contains AWT font generation and PNG/XML
  import and export.
- `studio/target/bitmap-font-generator-studio-0.3.0-SNAPSHOT.jar` contains the GUI, CLI, AWT backend, and Core.
  Launch it with `java -jar studio/target/bitmap-font-generator-studio-0.3.0-SNAPSHOT.jar`.
  Pass CLI arguments to the same JAR for command-line use.

### Maven dependencies

Run `mvn install` from the repository root to make the libraries available in your local Maven repository.
Add the appropriate dependency to your project's `pom.xml`.

**Core (Java 17):** For using bitmap fonts with your own graphics backend.

```xml
<dependency>
    <groupId>org.bfg</groupId>
    <artifactId>bitmap-font-generator-core</artifactId>
    <version>0.3.0-SNAPSHOT</version>
</dependency>
```

**AWT backend (Java 21):** For font generation and image import/export using AWT. Includes the Core transitively.

```xml
<dependency>
    <groupId>org.bfg</groupId>
    <artifactId>bitmap-font-generator-backend-awt</artifactId>
    <version>0.3.0-SNAPSHOT</version>
</dependency>
```

### Gradle dependencies

After running `mvn install`, add `mavenLocal()` to your project's dependency repositories in `settings.gradle.kts`.

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenLocal()
        mavenCentral()
    }
}
```

Choose the appropriate dependency in your module's `build.gradle.kts`.

**Core:**

```kotlin
dependencies {
    implementation("org.bfg:bitmap-font-generator-core:0.3.0-SNAPSHOT")
}
```

**AWT backend (includes the Core):**

```kotlin
dependencies {
    implementation("org.bfg:bitmap-font-generator-backend-awt:0.3.0-SNAPSHOT")
}
```

### Text rendering

The core provides the `BitmapTextRenderUtil` class to measure and draw text. The graphics-backend needs to be provided
by implementing an `IBitmapGlyphRenderer`.
The following example uses the AWT backend to import the bitmap font.

```java
final BitmapFont<?> font = AwtImport.reimport(new File("font.png"), new File("font.xml"));
final IBitmapGlyphRenderer renderer = (glyphInfo, x, y, width, height) -> {
    // Render the glyph using your graphics backend (e.g. OpenGL, ...)
};

final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil('?', renderer);
final String text = "Hello World!\nSecond line";

final float width = renderUtil.getTextWidth(font, text, 1.0f);
final float height = renderUtil.getTextHeight(font, text, 1.0f);
renderUtil.render(font, text, 100, 100, 1.0f);
```

Multiline text is supported. Rendering coordinates have a downward-facing Y-axis.
