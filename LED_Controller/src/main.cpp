#include <Arduino.h>
#include <FastLED.h>
#include <Wire.h>

// ESP32 DevKit V1 defaults; change these if your wiring differs.
constexpr uint8_t DATA_PIN = 13;
constexpr uint8_t SDA_PIN = 21;
constexpr uint8_t SCL_PIN = 22;
constexpr uint16_t NUM_LEDS = 120;
constexpr uint8_t I2C_ADDRESS = 0x10;
constexpr uint32_t RECEIVE_TIMEOUT_MS = 1000;

#define LED_TYPE WS2812B
#define COLOR_ORDER GRB

enum Mode : uint8_t {
  MODE_OFF = 0,
  MODE_SOLID = 1,
  MODE_RAINBOW = 2,
  MODE_CHASE = 3,
  MODE_BREATHE = 4,
};

enum Register : uint8_t {
  REG_MODE = 0x00,
  REG_RED = 0x01,
  REG_GREEN = 0x02,
  REG_BLUE = 0x03,
  REG_BRIGHTNESS = 0x04,
  REG_SPEED_MS = 0x05,
  REGISTER_COUNT = 0x06,
};

CRGB leds[NUM_LEDS];

volatile uint8_t registers[REGISTER_COUNT] = {
    MODE_OFF, 255, 0, 0, 128, 40};
volatile uint8_t registerPointer = 0;
volatile uint32_t lastReceiveMs = 0;
volatile bool hasReceivedData = false;

struct LedState {
  uint8_t mode;
  uint8_t red;
  uint8_t green;
  uint8_t blue;
  uint8_t brightness;
  uint8_t speedMs;
};

LedState previousState = {255, 0, 0, 0, 0, 0};
uint32_t lastFrameMs = 0;
uint16_t frameNumber = 0;

void receiveEvent(int bytesReceived) {
  if (bytesReceived < 1 || !Wire.available()) {
    return;
  }

  uint8_t pointer = static_cast<uint8_t>(Wire.read());
  if (pointer >= REGISTER_COUNT) {
    while (Wire.available()) {
      Wire.read();
    }
    return;
  }

  lastReceiveMs = millis();
  hasReceivedData = true;
  registerPointer = pointer;
  while (Wire.available()) {
    const uint8_t value = static_cast<uint8_t>(Wire.read());
    if (pointer < REGISTER_COUNT) {
      if (pointer != REG_MODE || value <= MODE_BREATHE) {
        registers[pointer] = value;
      }
      ++pointer;
    }
  }
  registerPointer = pointer;
}

void requestEvent() {
  uint8_t pointer = registerPointer;
  while (pointer < REGISTER_COUNT) {
    Wire.write(registers[pointer]);
    ++pointer;
  }
}

bool stateChanged(const LedState& state) {
  return state.mode != previousState.mode ||
         state.red != previousState.red ||
         state.green != previousState.green ||
         state.blue != previousState.blue ||
         state.brightness != previousState.brightness ||
         state.speedMs != previousState.speedMs;
}

void render(const LedState& state) {
  FastLED.setBrightness(state.brightness);
  const CRGB color(state.red, state.green, state.blue);

  switch (state.mode) {
    case MODE_SOLID:
      fill_solid(leds, NUM_LEDS, color);
      break;
    case MODE_RAINBOW:
      fill_rainbow(leds, NUM_LEDS, static_cast<uint8_t>(frameNumber), 7);
      break;
    case MODE_CHASE:
      fill_solid(leds, NUM_LEDS, CRGB::Black);
      leds[frameNumber % NUM_LEDS] = color;
      break;
    case MODE_BREATHE: {
      const uint8_t level = beatsin8(8, 24, 255);
      fill_solid(leds, NUM_LEDS, color);
      for (uint16_t i = 0; i < NUM_LEDS; ++i) {
        leds[i].nscale8_video(level);
      }
      break;
    }
    case MODE_OFF:
    default:
      fill_solid(leds, NUM_LEDS, CRGB::Black);
      break;
  }

  FastLED.show();
  ++frameNumber;
}

void setup() {
  Wire.begin(I2C_ADDRESS, SDA_PIN, SCL_PIN, 100000);
  Wire.onReceive(receiveEvent);
  Wire.onRequest(requestEvent);

  FastLED.addLeds<LED_TYPE, DATA_PIN, COLOR_ORDER>(leds, NUM_LEDS);
  FastLED.setBrightness(registers[REG_BRIGHTNESS]);
}

void loop() {
  LedState state;
  state.mode = registers[REG_MODE];
  state.red = registers[REG_RED];
  state.green = registers[REG_GREEN];
  state.blue = registers[REG_BLUE];
  state.brightness = registers[REG_BRIGHTNESS];
  state.speedMs = registers[REG_SPEED_MS];

  const uint32_t now = millis();
  if (!hasReceivedData ||
      static_cast<uint32_t>(now - lastReceiveMs) >= RECEIVE_TIMEOUT_MS) {
    state.mode = MODE_BREATHE;
    state.red = 0;
    state.green = 0;
    state.blue = 255;
  }

  const bool changed = stateChanged(state);
  const uint8_t interval = state.speedMs == 0 ? 1 : state.speedMs;
  if (!changed &&
      (state.mode == MODE_OFF || state.mode == MODE_SOLID ||
       static_cast<uint32_t>(now - lastFrameMs) < interval)) {
    return;
  }

  render(state);
  previousState = state;
  lastFrameMs = now;
}
