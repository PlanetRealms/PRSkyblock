## Introduction

**MLPSkyblock** is a Skyblock plugin designed for the **MyLittlePlanet** Minecraft server. It enables the creation and management of player-specific Skyblock worlds using a seamless, scalable, and high-performance system.

Built on top of **AdvancedSlimePaper** and backed by **MongoDB** with **Morphia** for database integration

## Technologies:

- **AdvancedSlimePaper (3.0.0)**: The server jar and plugin which allows us to manage worlds efficiently, including loading and saving player-specific worlds to the database.

- **MongoDB & Morphia (Database)**: Reliable database backend for storing and retrieving world data efficiently used in combination with object mapping.

---

## How Worlds Are Handled

Worlds in this system operate based on the concept of a **start world** template. This world serves as the foundation for creating individualized player worlds and must be prepared in advance. The steps to set up this environment involve creating, configuring, and saving a world template to the database.

The Skyblock plugin automates:

1. **World Creation**: New player worlds are created by cloning the pre-configured start world.

2. **World Loading**: Pre-existing player worlds are directly loaded from the database.

---

## Setting Up Your Environment

Follow these steps to prepare your environment and configure your start world:

## Prerequisites

Before starting, ensure you have the following infrastructure ready:

1. **MongoDB Database**:
    - A working MongoDB database is required to store and retrieve world data.
    - Ensure you have the database credentials and connection URI properly configured.

2. **AdvancedSlimePaper Server**:
    - Ensure your server is running the **[AdvancedSlimePaper 3.0.0](https://github.com/InfernalSuite/AdvancedSlimePaper)** JAR as the server jar.

3. **Slime World Plugin Setup**:
    - Download and install the **[Slime World Plugin 3.0.0](https://github.com/InfernalSuite/AdvancedSlimePaper)**
   
4. **Proper User Access**:
    - Ensure MongoDB users have the required permissions to read/write for the relevant database and collections.

5. **WorldEdit Plugin** (Optional but recommended):
    - To prepare and modify the start world schematic

### 1. SlimeWorldPlugin configuration

- Configure the plugin to use **MongoDB** as the storage source by modifying the configuration files appropriately.

### 2. Create the Start World

- Use the `/swp create` command to create an **empty world** with any name except the name of your desired start world.

- Using plugins like **WorldEdit**, add and configure the desired schematic to this world.

### 3. Configure Start World Properties

- Update the `worlds.yml` file in the SlimeWorldManager plugin. Define the properties for your start world, such as spawn points, environment, and other settings. These properties will automatically propagate to all subsequent player worlds generated from this template.

### 4. Save the Start World to Database

- Clone the prepared world into the database under your chosen start world name by running:

  ```
  /swp clone-world <created-world-name> <start-world-name> mongodb