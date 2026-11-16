import java.util.Scanner;

class Graph2{
	private final int INF = 999;
	
	private int vertexCount;
	private int edgeCount;
	private int adjMat[][];
	
	public Graph2(int vCount) {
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
			adjMat[dest][src] = wt;		// comment this line for directed graph
		}
	}
	
	private int pickMinKeyVertex(int key[], boolean mst[]) {
		int minKey = INF, minKeyVertex = -1;
		for(int i = 0 ; i < vertexCount ; i++) {
			if(!mst[i] && key[i] < minKey) {
				minKey = key[i];
				minKeyVertex = i;
			}
		}
		return minKeyVertex;
	}
	
	public void primsMST(int start) {
		//1. create array to keep track of MST
		boolean mst[] = new boolean[vertexCount];
		//2. create array to keep tract of parents
		int parent[] = new int[vertexCount];
		//3. create array to keep track of keys of vertices
		int key[] = new int[vertexCount];
		// initialize all 3 arrays with default
		for(int i = 0 ; i < vertexCount ; i++) {
			mst[i] = false;
			parent[i] = -1;
			key[i] = INF;
		}
		// make key of start vertex to 0
		key[start] = 0;
		//4. repeat untill all vertices are added into MST
		int count = 0;
		while(count < vertexCount) {
			//4.1 pick a minimum key vertex which is not added into MST
			int u = pickMinKeyVertex(key, mst);
			//4.2 include u into MST
			mst[u] = true;
			count++;
			//4.3 update key and parent of adjacents of u which are not added into MST
			for(int v = 0 ; v < vertexCount ; v++) {
				if(!mst[v] && adjMat[u][v] != INF && adjMat[u][v] < key[v]) {
					key[v] = adjMat[u][v];
					parent[v] = u;
				}
			}
		}
		
		//5. print MST and calculate weight of MST
		int wt = 0;
		System.out.print("MST : ");
		for(int i = 0 ; i < vertexCount ; i++) {
			System.out.print("(" + parent[i] + "," + i + ")" );
			wt += key[i];
		}
		System.out.println("\n Weight : " + wt);
	}
	
}

public class Graph6_PrimsMST {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Enter vertex count : ");
		int count = sc.nextInt();
		
		Graph2 g = new Graph2(count);
		
		g.accept(sc);
		
		g.primsMST(5);
		
		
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



