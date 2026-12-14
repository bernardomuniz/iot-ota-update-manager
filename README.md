# IoT OTA Update Manager

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![UDP Multicast](https://img.shields.io/badge/UDP-Multicast-blue)
![TCP](https://img.shields.io/badge/TCP-Sockets-blue)


A simplified **over-the-air (OTA) firmware update system** for IoT devices, built with plain Java sockets and run as Docker containers.

Each device **announces itself on a UDP multicast group**. The update manager listens to that group to keep a live inventory of devices and their firmware versions, then **pushes new versions over TCP** to any device that is behind. The same pattern (multicast discovery plus unicast delivery) is used by real device-management protocols.

*Assignment 1 of the Distributed Systems course (STD29006), Telecommunications Engineering, IFSC São José.*

## Architecture

```mermaid
sequenceDiagram
    autonumber
    participant D as IoT device (container)
    participant M as Update manager (CLI)
    loop every 10 s
        D-)M: UDP multicast 231.0.0.1:1290: "1.2" (current version)
        Note right of M: inventory: IP → version
    end
    M->>D: TCP connect to port 1234 (option [3] in the CLI)
    D->>M: current version
    alt device is outdated
        M->>D: new version
        Note left of D: device now announces the new version
    else device is up to date or newer
        M--xD: connection closed, nothing sent
    end
```

| Component | Role | Networking |
|---|---|---|
| **IoT device** (`dispositivo-iot`) | Announces its firmware version every 10 s and accepts updates | UDP multicast sender (`231.0.0.1:1290`) and TCP server (`:1234`) |
| **Update manager** (`gerenciador-atualizacoes`) | Keeps the device inventory, holds the newest version, triggers updates from a CLI | Joins the multicast group on every IPv4 interface and acts as TCP client |

### Design details

- **Java 25 virtual threads**: the multicast announcer, the TCP server and the multicast listener each run on a virtual thread.
- **Thread-safe inventory**: discovered devices are stored in a `ConcurrentHashMap` keyed by IP, updated by the listener while the CLI reads it.
- **Fault handling**: if a device is unreachable during an update, the manager logs the error, **removes it from the inventory** and continues with the next device.
- **Containerized test bed**: Docker Compose starts the manager and any number of devices, each with its own initial firmware version (`VERSAO` variable).

## Running

Requirements: Docker with Compose and JDK 25 (the Gradle wrapper is included).

```bash
# 1. Build both applications
cd gerenciador-atualizacoes && ./gradlew installDist && cd ..
cd dispositivo-iot && ./gradlew installDist && cd ..

# 2. Start the update manager (interactive CLI)
docker compose run gestor

# 3. In other terminals, start devices with different firmware versions
VERSAO=1.1 docker compose run iot
VERSAO=1.2 docker compose run iot
VERSAO=2.2 docker compose run iot
```

To give every device the same version, copy `.env.example` to `.env` and set `VERSAO`.

CLI options: `[1]` list devices, `[2]` bump the version held by the manager, `[3]` update outdated devices, `[4]` exit.

## Test scenario

Three devices running versions 1.1, 1.2 and 2.2. The manager is bumped to **v1.5** and an update is triggered.

| Manager menu and multicast announcements | Device inventory |
|---|---|
| ![Menu](images/imagem1.png) | ![Listing devices](images/imagem2.png) |

**Update:** only the two outdated devices are updated. The one on v2.2 keeps its version.

![Update result](images/imagem4.png)

**Failure handling:** one container is stopped with `docker stop`. On the next update (v1.6) the manager cannot reach it, logs the error and removes it from the inventory.

| Unreachable device removed | Inventory after removal |
|---|---|
| ![Device removed](images/imagem6.png) | ![Inventory](images/imagem7.png) |

## Requirements checklist

| Requirement | Status |
|---|---|
| Device sends its software version to `231.0.0.1:1290` via UDP multicast every 10 s | Done |
| Manager listens to the multicast group and keeps the list of active devices and versions | Done |
| Manager provides an interactive CLI | Done |
| Manager connects to port `1234/TCP` of each active device and updates outdated ones | Done |
| Unreachable devices are logged, removed from the list, and the update continues | Done |
| Initial device version passed on container start | Done |
| Manager starts at v1.0 and the version can be bumped from the CLI | Done |
| Test scenario with at least three devices and one manager | Done |

---

Bernardo Muniz · Telecommunications Engineering student · IFSC São José, Brazil
