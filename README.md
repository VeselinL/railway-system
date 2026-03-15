# Railway System

This project solves a graph propagation problem on a directed railway network. Each station removes one cargo type when a train arrives and adds one cargo type before the train departs, and the goal is to determine which cargo types may be present when a train reaches each station.

The solution models the problem as forward dataflow. For every station, the program keeps two states: `arrive[station]`, the set of cargo types that may be on the train on arrival, and `depart[station]`, the set after that station unloads and loads its cargo. Starting from the initial station with an empty cargo set, the algorithm repeatedly propagates newly discovered departure cargo types along outgoing tracks until no station gains any new arrival cargo.

For tracking cargo, the solution uses `BitSet`. Cargo IDs are first coordinate-compressed into dense indices, then each reachable cargo set is stored as a bitset, which makes union, add, and remove operations fast and compact. That fits this problem well because the algorithm keeps combining and updating cargo sets as trains move through branching routes and cycles, without needing to track full train histories or enumerate every possible path.

The propagation itself uses a work queue. When a station is processed, its current arrival set is copied, the unloaded cargo type is cleared, the loaded cargo type is set, and only the newly added departure bits are forwarded to neighbors. A neighbor is pushed back into the queue only if its arrival set changed, so the process converges to a fixpoint instead of looping forever on cycles.

The input supports arbitrary station IDs and arbitrary cargo IDs. Internally, station IDs are mapped to array indices for efficient adjacency storage, while the original station IDs and original cargo IDs are preserved for output. The program prints one line per station in input order as `stationId count cargo1 cargo2 ...`, where the listed cargo IDs are the possible cargo types on arrival, sorted in ascending order.

## Run

Compile and run from the project root:

```bash
javac src/main/java/Program.java
java -cp src/main/java Program < input.txt
```

Example input:

```text
3 3
1 10 20
2 30 40
3 20 50
1 2
2 3
3 1
1
```

Example output:

```text
1 2 40 50
2 3 20 40 50
3 3 20 40 50
```
