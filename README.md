**PRSkyblock** is a Skyblock plugin designed for the **PlanetRealms** Minecraft server

Built on top of **AdvancedSlimePaper** and backed by **MongoDB** with **Morphia** for database integration, PRSkyblock ensures efficient and robust world management.

---

## Technologies

- **AdvancedSlimePaper (4.0.0)**: The server jar and plugin which allows us to manage worlds efficiently, including loading and saving player-specific worlds to the database.

- **MongoDB & Morphia (Database)**: Reliable database backend for storing and retrieving world data efficiently, used in combination with object mapping.

- **RabbitMQ**: For distributed event handling, allowing the plugin to communicate across different components and services.

---

## Cross-server event naming

- **`Forward*Event`** sends a request to another server to perform an action. It may be fire-and-forget or use RPC when the caller needs a response (for example, `ForwardPlanetVisitorBanEvent` and `ForwardPlanetCreateEvent`).
- **`Remote*Event`** announces something that has happened so other servers can update their local state or react (for example, `RemotePlanetCreateEvent` and `RemotePlanetPurgeEvent`). These notifications do not use RPC.
- Use the same prefix for the corresponding `*Listener`. Examples of forwarded actions include `ForwardBoosterAddEvent`, `ForwardAiChatFilterActionEvent`, and `ForwardPlayerTradeRequestSendEvent`. State synchronization announcements, such as `RemotePlanetPlayerChangedPlanetSettingEvent`, remain `Remote` even though the listeners update local caches or UIs.
- The protocol layer uses a separate direction-based convention: `Upstream*Event` means backend-to-proxy, while `Downstream*Event` means proxy-to-backend. This is independent of `Forward` / `Remote` and is unchanged in PRProtocol and PRProxy.
- In PRSkyblock, one-way actions inherit `ForwardEvent` (or `ForwardPlanetEvent` / `ForwardPlanetPlayerEvent` / `ForwardPlayerEvent`). Actions requiring acknowledgements inherit `ForwardRPCEvent<T>` (or a specialized RPC base) and must declare a non-null `getResponseType()` matching the response payload. The toolkit's `RemoteEvent` / `RemoteRPCEvent` names describe the underlying transport.
- Planet-tag changes use `ForwardPlanetSetPlanetTagEvent` (RPC request to the planet host) and `RemotePlanetSetPlanetTagEvent` (notification broadcast after the host applies the change). The notification only synchronizes caches and is never used to apply the authoritative database mutation.
- The command-side call sites currently keep their existing notification/confirmation flow; consuming and handling RPC failures remains separate work.
- Planet creation RPC returns `RemotePlanetData` directly, rather than reusing a `RemotePlanetLoadEvent` notification as a response DTO.
- Trade cancellation and expired-auction item return are forwarded actions; other trade-state and auction-listing cache events remain notifications.
- Private messages are split into `RemotePlayerPrivateMessageEvent` (broadcast for logging/spy visibility) and `ForwardPlayerPrivateMessageSendEvent` (targeted delivery); `RemotePlayerPrivateMessageAcknowledgeEvent` remains a delivery-acknowledgement notification.
- Global booster additions/removals use `RemoteGlobalBoosterAddEvent` / `RemoteGlobalBoosterRemoveEvent` to synchronize caches; targeted player/planet booster operations use `ForwardBoosterAddEvent` / `ForwardBoosterRemoveEvent` with the separate `ForwardBoosterTarget` enum (PLAYER, PLANET only).
- A stolen planet tag uses only `ForwardPlanetStealPlanetTagEvent` for the requested mutation on its host. `RemotePlanetSetPlanetTagEvent` separately announces the tag release.
- Planet settings and member settings use `ForwardPlanetPlayerChangePlanetSettingEvent` / `ForwardPlanetPlayerChangeMemberSettingEvent` for authoritative host-side changes, while the existing `RemotePlanetPlayerChangedPlanetSettingEvent` / `RemotePlanetPlayerChangedMemberSettingEvent` provide the original cross-server notification and GUI/sound updates.
- `ForwardRPCRequestSubscriber` constrains **Skyblock forwarding** RPC handlers to `ForwardRPCEvent<?>`, while `SkyblockRPCRequestSubscriber` continues to support both these and PRProtocol `Downstream*` RPC requests (e.g. AI usage statistics).

---

## How Worlds Are Handled

Worlds in this system operate based on the concept of **start world templates**. These serve as the foundation for creating individualized player worlds and must be prepared in advance. You can now define and use **multiple start worlds**, enabling diverse world templates within the same system.

The Skyblock plugin automates:
 
1. **World Creation**: New player worlds are created by cloning the selected start world template.

2. **World Loading**: Pre-existing player worlds are directly loaded from the database.

---

# FIXME this should be updated!!
## Setting Up Your Environment

Follow these steps to prepare your environment and configure your start worlds templates:

### Prerequisites

Before starting, ensure you have the following infrastructure ready:

1. **MongoDB Database**:
   - A working MongoDB database is required to store and retrieve world data.
   - Ensure you have the database credentials and connection URI properly configured.

2. **AdvancedSlimePaper Server**:
   - Ensure your server is running the **[AdvancedSlimePaper 4.0.0](https://github.com/InfernalSuite/AdvancedSlimePaper)** JAR as the server jar.

3. **Slime World Plugin Setup**:
   - Download and install the **[Slime World Plugin 4.0.0](https://github.com/InfernalSuite/AdvancedSlimePaper)**.

4. **RabbitMQ Server**:
   - A RabbitMQ server is required for distributed event handling. Ensure it is running and accessible.

5. **Proper User Access**:
   - Ensure MongoDB users have the required permissions to read/write for the relevant database and collections.

6. **WorldEdit Plugin** (Optional but recommended):
   - To prepare and modify the start world template schematics.

---

### 1. SlimeWorldPlugin Configuration

- Configure the plugin to use **MongoDB** as the storage source by modifying the configuration files appropriately.

---

### 2. Create Template (Start) Worlds

- For each start world template, use the `/swp create` command to create an **empty world** with a unique name.

- Using plugins like **WorldEdit**, add and configure the desired schematics to these worlds.

---

### 3. Configure Start World Template Properties

- Update the `worlds.yml` file in the SlimeWorldManager plugin. Define the properties for each start world template, such as spawn points, environment, and other settings. These properties will automatically propagate to all subsequent player worlds generated from these templates.

---

### 4. Save the Start Worlds Templates to Database

- Clone each prepared start world template into the database under its unique name defined in `world_manager.yml` by running:

  ```
  /swp clone-world <created-world-name> <start-world-name> mongodb
---

### 5. Set up Paper settings

- Some settings must be changed in the paper-world.yml configuration file for the best experience.

  ```
  max-growth-height:
    bamboo:
      max: 0
      min: 0
    cactus: 0
    reeds: 0
  
  tick-rates:
    mob-spawner: -1
  ```
  

## Region quest configuration

See the [authoring and rollout guide](docs/region-quests.md) and [all 138 proposal entries with implementation status](docs/region-quest-coverage.md). The coordinated quest changes remain a draft pending the listed content/integration blockers and staging checks.
