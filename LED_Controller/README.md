# ESP32 DevKit V1 LED Controller

PlatformIO firmware for an ESP32 DevKit V1 controlling a WS2812B-compatible
addressable LED strip. The ESP32 acts as an I2C slave; the REV Control Hub
writes a small register map to select a color, brightness, and animation.

## Hardware

- ESP32 DevKit V1
- WS2812B strip (change `LED_TYPE`, `COLOR_ORDER`, and `NUM_LEDS` in
  `src/main.cpp` if needed)
- Strip data connected to ESP32 GPIO 18
- I2C SDA on GPIO 21 and SCL on GPIO 22
- 7-bit I2C address `0x10`

Power the LED strip from a suitable external 5 V supply, not the ESP32. Connect
the supply ground, ESP32 ground, and Control Hub I2C ground together. ESP32
GPIO and the Control Hub I2C bus are both 3.3 V, so I2C can be connected
directly; ensure the bus pull-ups are to 3.3 V. Use a 5 V logic-level shifter
such as a 74AHCT125 on the LED data line for reliable WS2812B signaling.

## Build and upload

Install PlatformIO Core or the PlatformIO IDE extension, connect the ESP32 over
USB, then run:

```sh
pio run
pio run --target upload
pio device monitor
```

The project targets the PlatformIO `esp32dev` board and obtains FastLED from
`platformio.ini`.

## I2C register protocol

Each write starts with a register address followed by one or more data bytes.
Sequential data bytes write sequential registers. A read starts by writing the
register address, then reads consecutive register bytes.

| Register | Meaning | Values |
| --- | --- | --- |
| `0x00` | Mode | `0` off, `1` solid, `2` rainbow, `3` chase, `4` breathe |
| `0x01` | Red | `0`-`255` |
| `0x02` | Green | `0`-`255` |
| `0x03` | Blue | `0`-`255` |
| `0x04` | Brightness | `0`-`255` |
| `0x05` | Animation speed | Frame interval in milliseconds, `1`-`255` |

The initial values are off, red (`255, 0, 0`), brightness `128`, and animation
interval `40 ms`. The speed setting controls the rainbow/chase update interval.
The firmware ignores invalid mode values and writes past the end of the
register map.

## FTC SDK example

Configure an I2C device in the FTC Robot Configuration, then use an
`I2cDeviceSynch` client for it:

```java
deviceClient.setI2cAddress(I2cAddr.create7bit(0x10));
deviceClient.engage();

// Set blue, full brightness, solid mode.
deviceClient.write8(0x00, (byte) 1);
deviceClient.write(0x01, new byte[] {
    (byte) 0, (byte) 0, (byte) 255, (byte) 255
});

// Switch to rainbow mode.
deviceClient.write8(0x00, (byte) 2);
```

Use the FTC SDK's I2C transaction/cache APIs appropriate to your SDK version
when integrating this with an OpMode. Match the I2C bus speed and ensure the
Control Hub and ESP32 share a ground reference.
