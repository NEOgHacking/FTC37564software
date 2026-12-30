#include <Arduino.h>
#include <FastLED.h>

constexpr uint8_t DATA_PIN = 13;
constexpr uint16_t NUM_LEDS = 120;
constexpr uint8_t TEST_BRIGHTNESS = 96;
constexpr uint32_t EFFECT_REFRESH_MS = 20;
constexpr uint32_t CHASE_INTERVAL_MS = 100;

#define LED_TYPE WS2812B
#define COLOR_ORDER GRB

enum TestStep : uint8_t {
  TEST_RED,
  TEST_GREEN,
  TEST_BLUE,
  TEST_WHITE,
  TEST_CHASE,
  TEST_BREATHE,
  TEST_OFF,
  TEST_STEP_COUNT,
};

CRGB leds[NUM_LEDS];
TestStep currentStep = TEST_RED;
uint32_t stepStartedMs = 0;
uint32_t lastEffectUpdateMs = 0;
uint16_t chaseIndex = 0;

uint32_t stepDurationMs(TestStep step) {
  switch (step) {
    case TEST_CHASE:
      return 3000;
    case TEST_BREATHE:
      return 6000;
    case TEST_OFF:
      return 1000;
    default:
      return 2000;
  }
}

void startStep(TestStep step, uint32_t now) {
  currentStep = step;
  stepStartedMs = now;
  lastEffectUpdateMs = now;
  chaseIndex = 0;

  switch (currentStep) {
    case TEST_RED:
      Serial.println("Test: red");
      fill_solid(leds, NUM_LEDS, CRGB::Red);
      FastLED.show();
      break;
    case TEST_GREEN:
      Serial.println("Test: green");
      fill_solid(leds, NUM_LEDS, CRGB::Green);
      FastLED.show();
      break;
    case TEST_BLUE:
      Serial.println("Test: blue");
      fill_solid(leds, NUM_LEDS, CRGB::Blue);
      FastLED.show();
      break;
    case TEST_WHITE:
      Serial.println("Test: white");
      fill_solid(leds, NUM_LEDS, CRGB::White);
      FastLED.show();
      break;
    case TEST_CHASE:
      Serial.println("Test: red LED-by-LED chase");
      fill_solid(leds, NUM_LEDS, CRGB::Black);
      leds[chaseIndex] = CRGB::Red;
      FastLED.show();
      break;
    case TEST_BREATHE:
      Serial.println("Test: blue breathe");
      break;
    case TEST_OFF:
      Serial.println("Test: off");
      fill_solid(leds, NUM_LEDS, CRGB::Black);
      FastLED.show();
      break;
    case TEST_STEP_COUNT:
      break;
  }
}

void setup() {
  Serial.begin(115200);
  FastLED.addLeds<LED_TYPE, DATA_PIN, COLOR_ORDER>(leds, NUM_LEDS);
  FastLED.setBrightness(TEST_BRIGHTNESS);
  startStep(TEST_RED, millis());
}

void loop() {
  const uint32_t now = millis();
  if (static_cast<uint32_t>(now - stepStartedMs) >=
      stepDurationMs(currentStep)) {
    const TestStep nextStep =
        static_cast<TestStep>((currentStep + 1) % TEST_STEP_COUNT);
    startStep(nextStep, now);
    return;
  }

  if (static_cast<uint32_t>(now - lastEffectUpdateMs) <
      (currentStep == TEST_CHASE ? CHASE_INTERVAL_MS : EFFECT_REFRESH_MS)) {
    return;
  }
  lastEffectUpdateMs = now;

  if (currentStep == TEST_CHASE) {
    fill_solid(leds, NUM_LEDS, CRGB::Black);
    leds[chaseIndex] = CRGB::Red;
    FastLED.show();
    chaseIndex = (chaseIndex + 1) % NUM_LEDS;
  } else if (currentStep == TEST_BREATHE) {
    const uint8_t level = beatsin8(8, 24, 255);
    fill_solid(leds, NUM_LEDS, CRGB::Blue);
    for (uint16_t i = 0; i < NUM_LEDS; ++i) {
      leds[i].nscale8_video(level);
    }
    FastLED.show();
  }
}
