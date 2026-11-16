import java.util.Scanner;

class Graph{
	private final int INF = 999;
	
	private int vertexCount;
	private int edgeCount;
	private int adjMat[][];
	
	public Graph(int vCount) {
		vertexCount = vCount;
		adjMat = new int[vertexCount][vertexCount];
		for(int i = 0 ; i < vertexCount ; i++)
			for(int j = 0 ; j < vertexCount ; j++)
				adjMat[i][j] = INF;
	}
	
	public void accept(Scanner sc) {
		System.out.print("Enter edge count : ");
		edgeCount = sc.nextInt();
		System.out.println("Enter edges (src, dest, wt) : ");
		for(int i = 0 ; i < edgeCount ; i++) {
			int src = sc.nextInt();
			int dest = sc.nextInt();
			int wt = sc.nextInt();
			adjMat[src][dest] = wt;
			//adjMat[dest][src] = wt;		// comment this line for directed graph
		}
	}
	
	private int pickMinDistVertex(int dist[], boolean spt[]) {
		int minDist = INF, minDistVertex = -1;
		for(int i = 0 ; i < vertexCount ; i++) {
			if(!spt[i] && dist[i] < minDist) {
				minDist = dist[i];
				minDistVertex = i;
			}
		}
		return minDistVertex;
	}
	
	public void dijkstraSPT(int start) {
		//1. create array to keep track of SPT
		boolean spt[] = new boolean[vertexCount];
		//2. create array to keep tract of parents
		int parent[] = new int[vertexCount];
		//3. create array to keep track of distances of vertices
		int dist[] = new int[vertexCount];
		// initialize all 3 arrays with default
		for(int i = 0 ; i < vertexCount ; i++) {
			spt[i] = false;
			parent[i] = -1;
			dist[i] = INF;
		}
		// make dist of start vertex to 0
		dist[start] = 0;
		//4. repeat untill all vertices are added into SPT
		int count = 0;
		while(count < vertexCount) {
			//4.1 pick a minimum dist vertex which is not added into SPT
			int u = pickMinDistVertex(dist, spt);
			//4.2 include u into SPT
			spt[u] = true;
			count++;
			//4.3 update dist and parent of adjacents of u which are not added into SPT
			for(int v = 0 ; v < vertexCount ; v++) {
				if(!spt[v] && adjMat[u][v] != INF && dist[u] + adjMat[u][v] < dist[v]) {
					dist[v] = dist[u] + adjMat[u][v];
					parent[v] = u;
				}
			}
		}
		
		//5. shorted distances of vertices from start vertex
		for(int i = 0 ; i < vertexCount ; i++)
			System.out.println(start + "->" + i + " = " + dist[i]);
	}
	
}

public class Graph7_DijkstrasSPT {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Enter vertex count : ");
		int count = sc.nextInt();
		
		Graph g = new Graph(count);
		
		g.accept(sc);
		
		g.dijkstraSPT(2);;
		
		
		sc.close();

	}

}

/*

7
12
0 1 2
1 4 10
4 6 6
6 5 1
2 5 5
2 0 4
3 2 2
0 3 1
1 3 3
3 4 7
3 6 4
3 5 8



*/



