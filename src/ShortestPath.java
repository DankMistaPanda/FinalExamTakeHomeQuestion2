import java.util.*;
//Time Complexity is O(R * C log(R * C))
//Space Complexity is O(R * C)
public class ShortestPath {
    //Time Complexity is O(1) and Space Complexity is O(1)
    //b/c it checks a constant number of terrain types and returns a cost.
    static int weights(char t){//Sets the weights for each tile
        if(t == 'H' || t == 'G' || t == 'P') return 2;//Movement cost of Home, Goal, or Plains
        if(t == 'F') return 3;//Movement cost of Forest is 3
        if(t == 'S') return 5;//Movement cost of Swamp is 5
        if(t == 'M') return Integer.MAX_VALUE;//Movement cost of Mountain is near infinite. Constant space and time
        return 2;
    }//end weights
    //Heuristic method that estimates how car a current cell is from the goal
    // r = current row, c = current column, gr = goal row, gc = goal column
    //Time Complexity is O(1) and Space Complexity is O(1)
    //B/c it performs a few arithmetic operations to calculate Manhattan distance.
    static int heuristic(int r, int c, int gr, int gc){
        return (Math.abs(r-gr) + Math.abs(c-gc)) * 2;
        //Manhattan distance Heuristic * 2
        //Vertical distance + horizontal distance * 2 b/c 2 is cheapest possible movement cost.
    }//end heuristic
    //Time Complexity is O(R * C log(R * C)) and Space Complexity is O(R * C)
    //Where R = number of rows, C = number of columns, and R*C is total number of cells
    //B/c it creates the grid and calls findShortestPath, so its complexity is dominated by that method.
    static void findShortestPath(char[][] grid) {//Runs A* Algorithm

        long startTime = System.currentTimeMillis();//Records starting time before algorithm

        int rows = grid.length;//Stores number of rows
        int cols = grid[0].length;//Stores number of columns

        int[] start = {0, 0};//Default starting value for start
        int[] goal = {0, 0};//Default starting value for goal

        for (int r = 0; r < rows; r++) {//Loop through every row
            for (int c = 0; c < cols; c++) {//Loop through every column in selected row
                if (grid[r][c] == 'H') start = new int[]{r, c};//Stores H as starting location if current cell is H
                if (grid[r][c] == 'G') goal = new int[]{r, c};//Stores G as goal location if current cell is G
            }
        }//Time Complexity is O(r * c)
        int[][] g = new int[rows][cols];//2D array to store lowest cost from home to every tile
        //int[][] g stores best known cost for every cell so it uses O(r * c)

        for (int[] row : g) {//Fills every cell in g with "infinity"
            Arrays.fill(row, Integer.MAX_VALUE);//Time Complexity is O(1) Space is O(1)
        }//Time Complexity is O(r * c)

        final int[] GOAL = goal;//Create final copy of goal for later.
        g[start[0]][start[1]] = 0;//Sets starting tile cost to 0

        //Create Priority Queue
        PriorityQueue<int[]> pq = new PriorityQueue<>(//Can contain many grid cells, so space can be O(r * C)
                (a,b) -> a[2] - b[2]//Min-Heap, smallest number is removed first. Sort by weight + h(n)
        );
        pq.add(new int[]{start[0], start[1], heuristic(start[0], start[1], goal[0], goal[1])});// Adds starting tile to priority Queue

        Map<Integer, Integer> parent = new HashMap<>();//Stores where each tile comes from. Used to rebuild final path
        int key = start[0] * cols + start[1];//Converts start coordinate into a single number. key = row * numberOfColumns + column
        parent.put(key, -1);//Starting Node has no parent. -1 is stopping point for path rebuild
        //parent map can store a parent for every reachable cell so it uses O(r * c) space

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};//Stores 4 possible movement directions
        //{-1, 0}=up, {1, 0}=down, {0, -1}=left, {0, 1}=right
        int explored = 1;//Counts number of nodes explored. starts at 1 since home node is already added to pq

        //There are r * c cells in the grid. Cell addition or removal costs O(log(r * c)) b/c it's heap based pq.
        //Thus A* method costs O(r * c log(r * c)
        while (!pq.isEmpty()) {//Runs as long as there are still nodes to explore
            int[] cur = pq.poll();//removes and returns the tile with smallest weight+h(n)
            //cur[0] = row, cur[1] = column, cur[2] = weight + h(n)
            int r = cur[0];//store row of current tile
            int c = cur[1];//Store column of current tile

            if (r == GOAL[0] && c == GOAL[1]) {//Checks whether current tile is the goal. If yes, shortest path is found
                explored++;//Increments explored count when goal tile is reached.
                List<int[]> path = new ArrayList<>(); // Creates a list to store the final path
                //path can contain every cell making space O(r * c)
                int k = r * cols + c; //Converts goal coordinate into a single key
                while (k != -1) {//Follows parent array until reaching the start (-1)
                    path.add(0, new int[]{k / cols, k % cols});//Converts key back into row and column. and insert at front of the list.
                    //row = key / cols and col = key % cols
                    k = parent.get(k);//Moves from current node to its parent.
                }

                long endTime = System.currentTimeMillis();//Records current time after path is found.

                System.out.println("Nodes explored: " + explored);
                System.out.println("Path length: " + path.size());
                System.out.print("Path: ");
                for (int[] p : path) System.out.print(grid[p[0]][p[1]] + " ");//Prints each tile character in path
                System.out.println("\nTotal cost: " + g[r][c]);
                System.out.println("Execution time: " +
                        (endTime - startTime) + "ms");
                return;//Stops method because shortest path has been found.
            }

            //If current tile is not the goal, check its neighbors
            for (int[] d : dirs) {//Loops through the four directions
                int nr = r + d[0], nc = c + d[1];//Calculates neighbor's row and column
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;//Skips neighbors outside of grid
                if (grid[nr][nc] == 'M') continue;//Skips mountains since they're blocked

                int ng = g[r][c] + weights(grid[nr][nc]);//Calculates new possible cost to reach the neighbor
                //ng = new g cost
                if (ng < g[nr][nc]) {//Checks if new path to neighbor is better than previously known path
                    g[nr][nc] = ng;//Stores lower cost
                    parent.put(nr * cols + nc, r * cols + c);//Stores current cell as parent of neighbor
                    pq.add(new int[]{nr, nc, ng + heuristic(nr, nc, GOAL[0], GOAL[1])});//Adds neighbor to pq
                    //ng + heuristic -> = actual cost so far + estimated remaining cost
                    explored++;//Counts neighbor as discovered.
                }
            }
        }
    }//End findShortestPath
    public static void main(String[] args){
        char[][] grid = {
                {'H', 'P', 'P', 'F', 'G'},//Row 0: H P P F G
                {'F', 'M', 'F', 'F', 'F'},//Row 1: F M F F F
                {'P', 'P', 'S', 'P', 'P'} //Row 2: P P S P P
        };

        findShortestPath(grid);
    }//End Main
}//End ShortestPath
//Time Complexity is O(rows * cols * log(rows * cols)) because the priority queue operations cost logarithmic time.
//Space Complexity is O(rows * cols) because g array, priority queue, parent map, and path list are stored grow with input grid.
//Oficial Asymptotic Complexity:
//Let r = number of rows, c = number of columns, and n = r * c = total number of grid cells.
//Overall time complexity is O(r * c log(r * c)) or O(n log n)
//Overall Space Complexity is O(r * c) or O(n)
