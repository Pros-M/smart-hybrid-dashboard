# Hybrid Smart Dashboard

Java/XML Android Studio project for read-only vehicle monitoring, with a simulator and a basic Bluetooth Classic ELM327 generic OBD-II reader.

## Run
1. Extract the ZIP.
2. Open the `HybridSmartDashboard` folder in Android Studio.
3. Let Gradle sync and install dependencies.
4. Create/select an Android emulator in Device Manager and press Run.
5. The app starts in Simulation mode. These are synthetic values, not live Prius readings.

Configuration: Java 11 source compatibility, minSdk 24, targetSdk 36, compileSdk 36, Android Gradle Plugin 8.13.2. AGP requires JDK 17 in Android Studio.

## Live OBD
This version supports Bluetooth Classic SPP ELM327-style adapters only. Pair the adapter in Android Bluetooth settings first, then tap Connect OBD and grant Nearby Devices permissions. BLE-only and Wi-Fi adapters are not supported. It queries generic PIDs: RPM 010C, speed 010D, coolant 0105, load 0104, throttle 0111, control-module voltage 0142, fuel level 012F and fuel rate 015E. Unsupported values show N/A.

## Critical limitations
- This is not yet a complete Toyota Prius enhanced diagnostic application.
- Generic OBD-II does not guarantee traction battery block voltages, hybrid battery ECU health, inverter temperature, motor-generator data, or all Toyota DTCs.
- A 2015 Prius may have different chassis/market variants. A verified Toyota-specific profile requires the exact model/chassis and a compatible adapter.
- Efficiency is a provisional generic indicator, not an official Toyota score or calibrated fuel economy.
- Forecasts are withheld rather than fabricated. A meaningful 1–5 hour prediction requires substantial live data and validation.
- PID 0142 is control-module voltage, not a direct auxiliary 12 V battery test.
- No DTC clearing, ECU commands, vehicle actuation, BLE, Wi-Fi, cloud sync, or validated real-vehicle test is included.
- SQLite stores sampled telemetry locally on the device.

Safety: do not operate the phone while driving. This app is read-only. Do not open or probe the high-voltage hybrid battery; have qualified technicians inspect safety-critical issues.
