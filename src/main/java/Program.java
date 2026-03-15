import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;

public class Program {
    public static void main(String[] args) throws Exception {
        FastScanner scanner = new FastScanner(System.in);
        int stationCount = scanner.nextInt();
        if (stationCount == FastScanner.END_OF_INPUT) {
            return;
        }

        int trackCount = scanner.nextInt();

        int[] stationIds = new int[stationCount];
        int[] unloadRaw = new int[stationCount];
        int[] loadRaw = new int[stationCount];
        Map<Integer, Integer> stationIndexById = new HashMap<>(stationCount * 2);

        int[] cargoValuesRaw = new int[stationCount * 2];
        for (int i = 0; i < stationCount; i++) {
            int stationId = scanner.nextInt();
            int unloadCargo = scanner.nextInt();
            int loadCargo = scanner.nextInt();

            stationIds[i] = stationId;
            unloadRaw[i] = unloadCargo;
            loadRaw[i] = loadCargo;
            stationIndexById.put(stationId, i);
            cargoValuesRaw[i * 2] = unloadCargo;
            cargoValuesRaw[i * 2 + 1] = loadCargo;
        }

        int[] fromRaw = new int[trackCount];
        int[] toRaw = new int[trackCount];
        int[] outDegree = new int[stationCount];
        for (int i = 0; i < trackCount; i++) {
            int fromId = scanner.nextInt();
            int toId = scanner.nextInt();
            fromRaw[i] = fromId;
            toRaw[i] = toId;

            Integer fromIndex = stationIndexById.get(fromId);
            Integer toIndex = stationIndexById.get(toId);
            if (fromIndex == null || toIndex == null) {
                throw new IllegalArgumentException("Track references an unknown station.");
            }
            outDegree[fromIndex]++;
        }

        int startStationId = scanner.nextInt();
        Integer startIndex = stationIndexById.get(startStationId);
        if (startIndex == null) {
            throw new IllegalArgumentException("Unknown start station.");
        }

        int[] cargoValues = uniqueSorted(cargoValuesRaw);
        Map<Integer, Integer> cargoIndexByValue = new HashMap<>(cargoValues.length * 2);
        for (int i = 0; i < cargoValues.length; i++) {
            cargoIndexByValue.put(cargoValues[i], i);
        }

        int[] unload = new int[stationCount];
        int[] load = new int[stationCount];
        for (int i = 0; i < stationCount; i++) {
            unload[i] = cargoIndexByValue.get(unloadRaw[i]);
            load[i] = cargoIndexByValue.get(loadRaw[i]);
        }

        int[][] graph = new int[stationCount][];
        for (int i = 0; i < stationCount; i++) {
            graph[i] = new int[outDegree[i]];
        }

        int[] fill = new int[stationCount];
        for (int i = 0; i < trackCount; i++) {
            int fromIndex = stationIndexById.get(fromRaw[i]);
            int toIndex = stationIndexById.get(toRaw[i]);
            graph[fromIndex][fill[fromIndex]++] = toIndex;
        }

        BitSet[] arrive = new BitSet[stationCount];
        BitSet[] depart = new BitSet[stationCount];
        for (int i = 0; i < stationCount; i++) {
            arrive[i] = new BitSet(cargoValues.length);
            depart[i] = new BitSet(cargoValues.length);
        }

        propagate(graph, unload, load, startIndex, arrive, depart);

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < stationCount; i++) {
            output.append(stationIds[i]);
            output.append(' ');
            output.append(arrive[i].cardinality());

            for (int bit = arrive[i].nextSetBit(0); bit >= 0; bit = arrive[i].nextSetBit(bit + 1)) {
                output.append(' ');
                output.append(cargoValues[bit]);
            }
            output.append('\n');
        }

        System.out.print(output);
    }

    private static void propagate(int[][] graph, int[] unload, int[] load, int startIndex, BitSet[] arrive, BitSet[] depart) {
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        boolean[] inQueue = new boolean[graph.length];
        queue.add(startIndex);
        inQueue[startIndex] = true;

        while (!queue.isEmpty()) {
            int station = queue.poll();
            inQueue[station] = false;

            BitSet nextDeparture = (BitSet) arrive[station].clone();
            nextDeparture.clear(unload[station]);
            nextDeparture.set(load[station]);

            BitSet departureDelta = (BitSet) nextDeparture.clone();
            departureDelta.andNot(depart[station]);
            if (departureDelta.isEmpty()) {
                continue;
            }
            depart[station].or(departureDelta);

            for (int neighbor : graph[station]) {
                BitSet arrivalDelta = (BitSet) departureDelta.clone();
                arrivalDelta.andNot(arrive[neighbor]);
                if (arrivalDelta.isEmpty()) {
                    continue;
                }

                arrive[neighbor].or(arrivalDelta);
                if (!inQueue[neighbor]) {
                    queue.add(neighbor);
                    inQueue[neighbor] = true;
                }
            }
        }
    }

    private static int[] uniqueSorted(int[] values) {
        int[] sorted = values.clone();
        Arrays.sort(sorted);

        int uniqueCount = 0;
        for (int value : sorted) {
            if (uniqueCount == 0 || value != sorted[uniqueCount - 1]) {
                sorted[uniqueCount++] = value;
            }
        }
        return Arrays.copyOf(sorted, uniqueCount);
    }

    private static final class FastScanner {
        private static final int END_OF_INPUT = Integer.MIN_VALUE;

        private final InputStream input;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr;
        private int len;

        private FastScanner(InputStream input) {
            this.input = input;
        }

        private int nextInt() throws IOException {
            int c = read();
            while (c <= ' ' && c != -1) {
                c = read();
            }
            if (c == -1) {
                return END_OF_INPUT;
            }

            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = read();
            }

            int value = 0;
            while (c > ' ') {
                value = value * 10 + (c - '0');
                c = read();
            }
            return value * sign;
        }

        private int read() throws IOException {
            if (ptr >= len) {
                len = input.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }
    }
}
