# 2D Mass–Spring Collision Simulation

This project implements a **2D mass–spring system** in Java using **Swing**, simulating two deformable bodies composed of point masses connected by springs. The system supports **elastic collisions, damping, spring breakage**, and boundary interactions.

## Features
- Grid-based mass–spring model (horizontal, vertical, and diagonal springs)
- Real-time simulation using explicit time stepping
- Inter-body collision detection and response
- Spring breakage when stretched beyond a threshold
- Wall collisions with restitution
- Visual rendering with anti-aliasing

## Demo
[▶️ Watch the simulation demo](ParnaMehri_Assignment12.mp4)

## Structure
- `MassSpring.java` — Main simulation loop, rendering, and collision handling
- `Point.java` — Point-mass dynamics and force accumulation
- `Spring.java` — Hookean spring model with breaking logic

## How to Run
Compile and run the main class:

```bash
javac massspring/*.java
java massspring.MassSpring
