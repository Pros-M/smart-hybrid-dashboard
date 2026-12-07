# Hybrid Smart Dashboard

A Java/XML Android application for read-only vehicle telemetry monitoring, featuring a built-in synthetic data simulator and a Bluetooth Classic ELM327 generic OBD-II reader.

## Key Features & Architecture

- **Real-Time Telemetry Dashboard (`MainActivity.java`):** Displays live vehicle metrics with automatic fallback (`N/A`) for unsupported sensor PIDs.
- **Bluetooth Classic OBD-II Reader (`ObdProvider.java`):** Connects via Serial Port Profile (SPP) to ELM327-style adapters to poll standard OBD-II PIDs.
- **Offline Simulation Mode (`SimulationProvider.java`):** Generates synthetic vehicle readings on startup so the UI and analytics can be tested without physical hardware.
- **Provisional Efficiency Indicator (`EfficiencyEngine.java`):** Computes a real-time generic driving efficiency indicator from sampled engine and speed metrics.
- **Local Telemetry Persistence (`LocalStore.java`, `VehicleData.java`):** Stores sampled telemetry records locally on the Android device using SQLite.

## Tech Stack & Build Configuration

- **Language & UI:** Java 11, Android XML Layouts
- **Database:** SQLite (Local On-Device Storage)
- **Hardware Protocol:** Bluetooth Classic SPP (ELM327 Generic OBD-II)
- **SDK & Build Tools:** `minSdk 24`, `targetSdk 36`, `compileSdk 36`, Android Gradle Plugin `8.13.2` *(requires JDK 17 in Android Studio)*

## Getting Started (Simulation Mode)

1. Clone or extract the repository:
   ```bash
   git clone https://github.com/Pros-M/smart-hybrid-dashboard.git
   ```
2. Open the `HybridSmartDashboard` folder in **Android Studio**.
3. Let Gradle sync and install dependencies.
4. Create or select an Android emulator in **Device Manager** and press **Run**.
5. The app launches in **Simulation mode** by default using synthetic values (not live Prius readings).

## Live OBD-II Mode

- **Supported Hardware:** Bluetooth Classic SPP ELM327-style adapters only *(BLE-only and Wi-Fi adapters are not supported)*.
- **Connection Steps:** Pair the adapter in Android Bluetooth settings first, open the app, tap **Connect OBD**, and grant **Nearby Devices** permissions.
- **Queried Generic PIDs:**
  - `010C` ? Engine RPM
  - `010D` ? Vehicle Speed
  - `0105` ? Engine Coolant Temperature
  - `0104` ? Calculated Engine Load
  - `0111` ? Throttle Position
  - `0142` ? Control-Module Voltage
  - `012F` ? Fuel Tank Level Input
  - `015E` ? Engine Fuel Rate

## Scope & Critical Limitations

- **Generic OBD-II Only:** This is not yet a complete Toyota Prius enhanced diagnostic application. Generic OBD-II does not guarantee traction battery block voltages, hybrid battery ECU health, inverter temperature, motor-generator data, or all Toyota-specific DTCs.
- **Vehicle Variants:** A 2015 Prius may have different chassis and market variants; a verified Toyota-specific profile requires the exact model/chassis and a compatible adapter.
- **Provisional Efficiency Score:** Efficiency is a provisional generic indicator, not an official Toyota score or calibrated fuel economy figure.
- **No Fabricated Forecasts:** 1?5 hour range/efficiency forecasts are intentionally withheld rather than fabricated, as meaningful predictions require substantial live data and validation.
- **Voltage Reading:** PID `0142` reports control-module voltage, not a direct auxiliary 12 V battery health test.
- **Read-Only Scope:** No DTC clearing, ECU commands, vehicle actuation, BLE, Wi-Fi, cloud sync, or validated real-vehicle testing is included.

## Safety Notice

- **Do not operate your phone while driving.**
- This application is strictly **read-only**.
- Never open or probe a high-voltage hybrid battery; always have qualified technicians inspect safety-critical vehicle issues.
