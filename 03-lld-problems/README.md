# 03 — Major LLD Systems

> **Mode: Interview Style** — Real LLD interview simulation: minimal, subtle hints only while you clarify requirements, model entities/UML, and implement extensible thread-safe Java code.

## 5 Evaluation Pillars
1. **Requirements & Scope** — Clarify FR/NFR, scale, and concurrency hotspots.
2. **Entities & UML** — Clean split of entities, strategies, managers, and states.
3. **Clean Extensible Code** — Interfaces where variation lives, no God classes, SOLID.
4. **Concurrency & Edge Cases** — Fine-grained locking, race conditions, fail-fast checks.
5. **Extensibility Follow-Ups** — Adding a feature requires new classes, not editing core code.

## High-ROI Case Studies
- **Core Modeling & Patterns:** Tic-Tac-Toe, Snake & Ladder, Logging Framework, Parking Lot
- **State Machines & Hierarchies:** Vending Machine, ATM, Elevator System, Amazon Locker, In-Memory File System
- **Data Structures & Concurrency:** LRU/LFU Cache, Rate Limiter, BookMyShow, Splitwise, Pub-Sub Queue (Kafka-Lite)
- **Multi-Entity Workflows:** Ride-Sharing (Uber/Ola), Car Rental, Food Delivery, Chess / Cricbuzz
