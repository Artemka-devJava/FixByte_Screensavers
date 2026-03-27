# FixByte Screensaver

Simple Java Swing screensaver application with a bouncing logo animation.

## Requirements

- JDK 17
- Maven 3.8+

## Project Structure

- `src/main/java/FixByteScreensaver.java` - app entry point and fullscreen window lifecycle
- `src/main/java/DrawingPanel.java` - drawing and movement logic
- `src/main/resources/` - image/icon assets used by the app

## Build

```bash
mvn clean package
```

## Run

```bash
mvn -q -DskipTests package
java -cp target/classes FixByteScreensaver
```

## Behavior

- Opens in fullscreen mode.
- Continuously animates the logo.
- Exits on keyboard input, mouse click, or significant mouse movement after startup delay.

