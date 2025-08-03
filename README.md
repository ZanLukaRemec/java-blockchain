# Pure Java Proof-of-Work Blockchain

This repository contains the source code for a fully functional, decentralized blockchain network built from scratch in pure Java. The project was developed as a didactic exercise to explore the core architectural principles of distributed ledger technology without relying on external dependencies for core functionality.

The system features a UTXO-based transaction model, a Proof-of-Work consensus mechanism, and a gossip-based protocol for peer discovery and information propagation. The entire multi-node test network is containerized using Docker and Docker Compose, allowing for simple and reproducible deployment.

## Features

- **Pure Java:** Built with no external libraries for core blockchain logic.
- **Proof-of-Work Consensus:** A simple but functional PoW mining algorithm secures the network.
- **UTXO Transaction Model:** Manages state and prevents double-spending using an Unspent Transaction Output set, similar to Bitcoin.
- **Decentralized P2P Network:** Nodes form a mesh network using a gossip protocol for peer discovery and information relaying. No central server is required after the initial bootstrap.
- **Fault-Tolerant:** The network can continue to operate even if the bootstrap node or other peers go offline.
- **Interactive CLI:** Each node can be controlled via a simple command-line interface.
- **Dockerized:** The entire multi-node network can be built and run with just two Docker Compose commands.

## Project Architecture

The project follows a modular, object-oriented design that emphasizes a clear separation of concerns. The `Node` object acts as the central orchestrator, managing the interactions between the user, the network, and the core blockchain data structures (`Blockchain`, `UTXOSet`, `TransactionPool`).

<!-- ![System Architecture](img/architecture.png) -->

## Prerequisites

- [JDK 11](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html) or later (for compiling locally)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (for running the containerized network)

## How to Run the Network with Docker (Recommended)

This is the easiest and most reliable way to run a multi-node test network.

### 1. Build the Docker Image

Navigate to the project's root directory in your terminal and run:

```
docker-compose build
```

### 2. Run the Network

You can start a network of any size using the `--scale` flag. To start a 3-node network (1 bootstrap + 2 peers), run:

```bash
docker-compose up --scale peer-node=2
```

To run in the background (detached mode), add the `-d` flag:

```bash
docker-compose up -d --scale peer-node=2
```

### 3. Interact with a Node

While the network is running, open a **new terminal** and use the `docker attach` command to connect to a node's CLI.

**To attach to the bootstrap node:**

```bash
docker attach bootstrap-node
```

**To attach to a peer node:**
First, find the container's name with `docker ps`, then attach to it (e.g., `prog3_blockchain-peer-node-`).

```bash
docker attach prog3_blockchain-peer-node-1
```

You will see a `>` prompt. You can now use commands like `help`, `balance`, `mine`, `send`, etc.

**Important:** To detach from the container's CLI without stopping it, use the escape sequence: **`Ctrl+P` then `Ctrl+Q`**.

### 4. Stop the Network

To stop and remove all containers, run:

```bash
docker-compose down
```

## Running Locally (Without Docker)

You can also compile and run the nodes directly on your machine.

### 1. Compile

From the project root directory:```bash

#### On macOS/Linux

javac -d . -sourcepath src src/blockchain/BlockchainNode.java

#### On Windows

javac -d . -sourcepath src src\blockchain\BlockchainNode.java

### 2. Run

Open a separate terminal for each node.

**Bootstrap Node (Terminal 1):**

```bash
java blockchain.BlockchainNode 8001
```

**Peer Node (Terminal 2):**

```bash
java blockchain.BlockchainNode 8002 127.0.0.1:8001```
```
