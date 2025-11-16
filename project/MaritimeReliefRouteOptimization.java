import java.util.*;

public class MaritimeReliefRouteOptimization {

    // Distance Matrix (Adjacency Matrix)
    static int[][] distanceMatrix = {
        {0, 15, 25, 35},
        {15, 0, 30, 28},
        {25, 30, 0, 20},
        {35, 28, 20, 0}
    };

    // Location names
    static String[] locations = {"Port A", "Port B", "Relief Center C", "Relief Center D"};

    // Greedy TSP (nearest neighbour from start 0)
    public static String greedyTSP(int[][] dist) {
        int n = dist.length;
        boolean[] visited = new boolean[n];
        int current = 0;
        visited[current] = true;
        StringBuilder path = new StringBuilder(locations[current]);
        int total = 0;

        for (int step = 1; step < n; step++) {
            int next = -1;
            int best = Integer.MAX_VALUE;
            for (int j = 0; j < n; j++) {
                if (!visited[j] && dist[current][j] < best) {
                    best = dist[current][j];
                    next = j;
                }
            }
            if (next == -1) break;
            visited[next] = true;
            path.append(" -> ").append(locations[next]);
            total += best;
            current = next;
        }
        // return to start
        total += dist[current][0];
        path.append(" -> ").append(locations[0]);

        return String.format("Greedy TSP Route: %s | Total Distance: %d nm", path.toString(), total);
    }

    // Dynamic Programming TSP (Held-Karp)
    public static String dynamicProgrammingTSP(int[][] dist) {
        int n = dist.length;
        int VISITED_ALL = (1 << n) - 1;
        int[][] memo = new int[n][1 << n];
        String[][] paths = new String[n][1 << n];
        for (int i = 0; i < n; i++) Arrays.fill(memo[i], -1);

        int best = dynamicProgrammingTSPHelper(0, 1, dist, memo, VISITED_ALL, paths);
        String route = paths[0][1];
        return String.format("Dynamic Programming TSP Route: %s | Total Distance: %d nm", route, best);
    }

    private static int dynamicProgrammingTSPHelper(int pos, int mask, int[][] dist, int[][] memo, int VISITED_ALL, String[][] paths) {
        int n = dist.length;
        if (mask == VISITED_ALL) {
            paths[pos][mask] = locations[pos] + " -> " + locations[0];
            return dist[pos][0];
        }
        if (memo[pos][mask] != -1) return memo[pos][mask];

        int ans = Integer.MAX_VALUE;
        String bestPath = null;
        for (int city = 0; city < n; city++) {
            if ((mask & (1 << city)) == 0) {
                int newMask = mask | (1 << city);
                int candidate = dist[pos][city] + dynamicProgrammingTSPHelper(city, newMask, dist, memo, VISITED_ALL, paths);
                if (candidate < ans) {
                    ans = candidate;
                    bestPath = locations[pos] + " -> " + paths[city][newMask];
                }
            }
        }
        memo[pos][mask] = ans;
        paths[pos][mask] = bestPath;
        return ans;
    }

    // Backtracking (brute-force) TSP
    public static String backtrackingTSP(int[][] dist) {
        int n = dist.length;
        boolean[] visited = new boolean[n];
        visited[0] = true;
        StringBuilder path = new StringBuilder(locations[0]);
        Result res = new Result();
        tspBacktracking(0, dist, visited, n, 1, 0, path, res);
        return String.format("Backtracking TSP Route: %s | Total Distance: %d nm", res.bestPath.toString(), res.bestCost);
    }

    private static int tspBacktracking(int pos, int[][] dist, boolean[] visited, int n, int count, int cost, StringBuilder path, Result res) {
        if (count == n) {
            int total = cost + dist[pos][0];
            StringBuilder finalPath = new StringBuilder(path.toString());
            finalPath.append(" -> ").append(locations[0]);
            if (total < res.bestCost) {
                res.bestCost = total;
                res.bestPath = finalPath;
            }
            return total;
        }

        for (int city = 0; city < n; city++) {
            if (!visited[city]) {
                visited[city] = true;
                int lenBefore = path.length();
                path.append(" -> ").append(locations[city]);
                tspBacktracking(city, dist, visited, n, count + 1, cost + dist[pos][city], path, res);
                path.setLength(lenBefore);
                visited[city] = false;
            }
        }
        return res.bestCost;
    }

    // Helper container for backtracking results
    static class Result {
        int bestCost = Integer.MAX_VALUE;
        StringBuilder bestPath = new StringBuilder();
    }

    // Divide and Conquer TSP (conceptual — we reuse recursion to explore halves but still find optimal)
    public static String divideAndConquerTSP(int[][] dist) {
        // For small n this will behave like exhaustive recursion; for larger n a more
        // sophisticated partitioning is required. Here we provide a clear recursive implementation
        // that mirrors a divide-and-conquer exploration and returns the optimal route.
        int n = dist.length;
        boolean[] visited = new boolean[n];
        visited[0] = true;
        Result res = new Result();
        StringBuilder path = new StringBuilder(locations[0]);
        divideAndConquerHelper(0, visited, 0, dist, n, path, res);
        return String.format("Divide & Conquer TSP Route: %s | Total Distance: %d nm", res.bestPath.toString(), res.bestCost);
    }

    private static void divideAndConquerHelper(int pos, boolean[] visited, int currentCost, int[][] dist, int n, StringBuilder path, Result res) {
        if (allVisited(visited)) {
            int total = currentCost + dist[pos][0];
            StringBuilder finalPath = new StringBuilder(path.toString());
            finalPath.append(" -> ").append(locations[0]);
            if (total < res.bestCost) {
                res.bestCost = total;
                res.bestPath = finalPath;
            }
            return;
        }

        // naive divide: try every city (this is effectively recursion over choices)
        for (int city = 0; city < n; city++) {
            if (!visited[city]) {
                visited[city] = true;
                int lenBefore = path.length();
                path.append(" -> ").append(locations[city]);
                divideAndConquerHelper(city, visited, currentCost + dist[pos][city], dist, n, path, res);
                path.setLength(lenBefore);
                visited[city] = false;
            }
        }
    }

    private static boolean allVisited(boolean[] visited) {
        for (boolean b : visited) if (!b) return false;
        return true;
    }

    // Insertion Sort
    public static String insertionSort(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
        return Arrays.toString(arr);
    }

    // Binary Search (returns index or -1)
    public static String binarySearch(int[] arr, int target) {
        int l = 0, r = arr.length - 1;
        while (l <= r) {
            int m = l + (r - l) / 2;
            if (arr[m] == target) return String.valueOf(m);
            if (arr[m] < target) l = m + 1;
            else r = m - 1;
        }
        return String.valueOf(-1);
    }

    // Min-Heap (simple implementation)
    static class MinHeap {
        private ArrayList<Integer> heap = new ArrayList<>();

        public void insert(int x) {
            heap.add(x);
            int i = heap.size() - 1;
            while (i > 0) {
                int parent = (i - 1) / 2;
                if (heap.get(parent) <= heap.get(i)) break;
                Collections.swap(heap, parent, i);
                i = parent;
            }
        }

        public int extractMin() {
            if (heap.isEmpty()) throw new NoSuchElementException();
            int min = heap.get(0);
            int last = heap.remove(heap.size() - 1);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                heapify(0);
            }
            return min;
        }

        private void heapify(int i) {
            int n = heap.size();
            int smallest = i;
            int l = 2 * i + 1;
            int r = 2 * i + 2;
            if (l < n && heap.get(l) < heap.get(smallest)) smallest = l;
            if (r < n && heap.get(r) < heap.get(smallest)) smallest = r;
            if (smallest != i) {
                Collections.swap(heap, i, smallest);
                heapify(smallest);
            }
        }
    }

    // Splay Tree (basic) with insert and search (splaying on access)
    static class SplayTree {
        class Node {
            int key;
            Node left, right;
            Node(int k) { key = k; }
        }

        private Node root;

        private Node rightRotate(Node x) {
            Node y = x.left;
            x.left = y.right;
            y.right = x;
            return y;
        }

        private Node leftRotate(Node x) {
            Node y = x.right;
            x.right = y.left;
            y.left = x;
            return y;
        }

        private Node splay(Node root, int key) {
            if (root == null || root.key == key) return root;
            // key in left subtree
            if (key < root.key) {
                if (root.left == null) return root;
                if (key < root.left.key) {
                    root.left.left = splay(root.left.left, key);
                    root = rightRotate(root);
                } else if (key > root.left.key) {
                    root.left.right = splay(root.left.right, key);
                    if (root.left.right != null) root.left = leftRotate(root.left);
                }
                return (root.left == null) ? root : rightRotate(root);
            } else {
                if (root.right == null) return root;
                if (key < root.right.key) {
                    root.right.left = splay(root.right.left, key);
                    if (root.right.left != null) root.right = rightRotate(root.right);
                } else if (key > root.right.key) {
                    root.right.right = splay(root.right.right, key);
                    root = leftRotate(root);
                }
                return (root.right == null) ? root : leftRotate(root);
            }
        }

        public void insert(int key) {
            if (root == null) {
                root = new Node(key);
                return;
            }
            root = splay(root, key);
            if (root.key == key) return; // already present
            Node newNode = new Node(key);
            if (key < root.key) {
                newNode.right = root;
                newNode.left = root.left;
                root.left = null;
            } else {
                newNode.left = root;
                newNode.right = root.right;
                root.right = null;
            }
            root = newNode;
        }

        public boolean search(int key) {
            root = splay(root, key);
            return root != null && root.key == key;
        }
    }

    // Driver method
    public static void main(String[] args) {
        System.out.println(greedyTSP(distanceMatrix));
        System.out.println(dynamicProgrammingTSP(distanceMatrix));
        System.out.println(backtrackingTSP(distanceMatrix));
        System.out.println(divideAndConquerTSP(distanceMatrix));

        // Sorting and Searching
        int[] arr = {8, 3, 5, 1, 9, 2};
        insertionSort(arr);
        System.out.println("Sorted Array: " + Arrays.toString(arr));
        System.out.println("Binary Search (5 found at index): " + binarySearch(arr, 5));

        // Min-Heap Test
        MinHeap heap = new MinHeap();
        heap.insert(10);
        heap.insert(3);
        heap.insert(15);
        System.out.println("Min-Heap Extract Min: " + heap.extractMin());

        // Splay Tree Test
        SplayTree tree = new SplayTree();
        tree.insert(20);
        tree.insert(10);
        tree.insert(30);
        System.out.println("Splay Tree Search (10 found): " + tree.search(10));
    }
}
