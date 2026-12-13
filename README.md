# Boids

Two flocking simulations I wrote in Java with Swing, a year and a half apart. Both are based on Craig Reynolds' boids, where each boid steers using simple rules about its neighbours and flocking emerges from them.

| Folder | Year | What it is |
|---|---|---|
| [`boids-2023`](boids-2023) | 2023 | My first attempt, which grew into an evolution simulation where creatures have neural-network brains |
| [`boids-2024`](boids-2024) | 2024 | A cleaner rewrite of classic boids, with sliders to tune the flocking rules live |

They were separate repositories (`Boids` and `new_boid`) until I combined them here. Each folder keeps its own commit history.

## boids-2023

This folder has a few separate programs, each with its own `main`:

- **`Animal`**: the main simulation. Animals have a field of view and a small neural network (`NeuralNetBrain`) that decides how they move. They eat food and reproduce, and each generation is ranked by how long its animals survive (`AnimalComparator`). The best animal's network is drawn next to the simulation (`NetPane`).
- **`Boids`** and **`NewBoid`**: my early versions of classic boids flocking. `NewBoid` also adds a predator (`Pred`) that roams the screen.
- **`NeuralNetBrain`**: shows a randomly generated network on its own.

```
cd boids-2023
javac *.java
java Animal
```

## boids-2024

Classic boids with separation, alignment and cohesion. Sliders let you change how far boids can see and how strongly they avoid each other, align and move towards the centre of the flock, while the simulation runs.

```
cd boids-2024
javac *.java
java Driver
```

Both need a JDK (8 or newer) and open a window.
