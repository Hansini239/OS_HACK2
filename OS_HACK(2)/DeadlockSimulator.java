import java.util.*;
import java.io.*;

public class DeadlockSimulator {

    static int n, m; // n = processes, m = resources
    static int[][] allocation;
    static int[][] max;
    static int[][] need;
    static int[] available;

    // Calculate Need matrix
    static void calculateNeed() {
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                need[i][j] = max[i][j] - allocation[i][j];
    }

    // Build Wait-For Graph
    static boolean[][] buildWFG() {
        boolean[][] graph = new boolean[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    for (int k = 0; k < m; k++) {
                        if (need[i][k] > 0 && allocation[j][k] > 0)
                            graph[i][j] = true;
                    }
                }
            }
        return graph;
    }

    // Literal Cycle Detection
    static void printCyclesInWFG() {
        boolean[][] graph = buildWFG();
        boolean[] visited = new boolean[n];
        boolean[] recStack = new boolean[n];
        List<Integer> path = new ArrayList<>();
        boolean hasCycle = false;

        for (int i = 0; i < n; i++)
            if (findCycles(i, graph, visited, recStack, path)) hasCycle = true;

        if (!hasCycle)
            System.out.println("\n✅ No cycles detected in Wait-For Graph");
    }

    static boolean findCycles(int node, boolean[][] graph, boolean[] visited, boolean[] recStack, List<Integer> path) {
        if (recStack[node]) {
            int index = path.indexOf(node);
            System.out.print("\n❌ Cycle detected: ");
            for (int i = index; i < path.size(); i++)
                System.out.print("P" + path.get(i) + " -> ");
            System.out.println("P" + node);
            return true;
        }

        if (visited[node]) return false;

        visited[node] = true;
        recStack[node] = true;
        path.add(node);
        boolean found = false;

        for (int i = 0; i < n; i++)
            if (graph[node][i])
                if (findCycles(i, graph, visited, recStack, path)) found = true;

        recStack[node] = false;
        path.remove(path.size() - 1);
        return found;
    }

    // Resource Request Simulation
    static void requestResources(int process, int[] request) {
        for (int i = 0; i < m; i++) {
            if (request[i] > need[process][i]) {
                System.out.println("❌ Error: Request exceeds need.");
                return;
            }
            if (request[i] > available[i]) {
                System.out.println("⏳ Resources not available. Process must wait.");
                return;
            }
        }
        for (int i = 0; i < m; i++) {
            available[i] -= request[i];
            allocation[process][i] += request[i];
            need[process][i] -= request[i];
        }
        System.out.println("✔ Request granted.");
    }

    // Show current allocation state
    static void showCurrentState() {
        System.out.println("\nAllocation Matrix:");
        for(int i=0;i<n;i++){
            for(int j=0;j<m;j++) System.out.print(allocation[i][j]+" ");
            System.out.println();
        }
        System.out.println("Need Matrix:");
        for(int i=0;i<n;i++){
            for(int j=0;j<m;j++) System.out.print(need[i][j]+" ");
            System.out.println();
        }
        System.out.println("Available Resources:");
        for(int i=0;i<m;i++) System.out.print(available[i]+" ");
        System.out.println();
    }

    // Resource Allocation Simulator
    static void resourceAllocationSimulator(Scanner sc) {
        while (true) {
            System.out.println("\n--- Resource Allocation Simulator ---");
            System.out.println("1. Allocate resources to a process");
            System.out.println("2. Release resources from a process");
            System.out.println("3. Show Allocation / Need / Available");
            System.out.println("4. Show literal deadlock cycles");
            System.out.println("5. Exit Simulator");

            int choice = sc.nextInt();
            switch(choice) {
                case 1 -> {
                    System.out.print("Enter process number: ");
                    int p = sc.nextInt();
                    int[] req = new int[m];
                    System.out.println("Enter request vector:");
                    for(int i=0; i<m; i++) req[i] = sc.nextInt();
                    requestResources(p, req);
                }
                case 2 -> {
                    System.out.print("Enter process number to release resources: ");
                    int p = sc.nextInt();
                    System.out.println("Enter release vector:");
                    int[] rel = new int[m];
                    for(int i=0;i<m;i++){
                        rel[i] = sc.nextInt();
                        allocation[p][i] -= rel[i];
                        available[i] += rel[i];
                        need[p][i] += rel[i];
                    }
                    System.out.println("✔ Resources released.");
                }
                case 3 -> showCurrentState();
                case 4 -> printCyclesInWFG();
                case 5 -> { return; }
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        n = sc.nextInt();
        System.out.print("Enter number of resources: ");
        m = sc.nextInt();

        allocation = new int[n][m];
        max = new int[n][m];
        need = new int[n][m];
        available = new int[m];

        System.out.println("\nEnter Allocation Matrix:");
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                allocation[i][j] = sc.nextInt();

        System.out.println("\nEnter Max Matrix:");
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                max[i][j] = sc.nextInt();

        System.out.println("\nEnter Available Resources:");
        for (int i = 0; i < m; i++)
            available[i] = sc.nextInt();

        calculateNeed();

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Deadlock Detection (Wait-For Graph + cycles)");
            System.out.println("2. Resource Allocation Simulator");
            System.out.println("3. Exit");

            int choice = sc.nextInt();

            switch(choice) {
                case 1 -> printCyclesInWFG();
                case 2 -> resourceAllocationSimulator(sc);
                case 3 -> System.exit(0);
            }
        }
    }
}