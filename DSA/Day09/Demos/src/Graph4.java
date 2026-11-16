
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class Graph {
	
	static class Adjacent{
		private int vertex;
		private int weight;
		
		public Adjacent(int v, int w) {
			vertex = v;
			weight = w;
		}
	}
	
	private int vertexCount;
	private int edgeCount;
	private List<Adjacent> adjList[];
	
	public Graph(int vCount) {
		vertexCount = vCount;
		adjList = new List[vertexCount];
		for(int i = 0 ;  i < vertexCount ; i++)
			adjList[i] = new LinkedList<Adjacent>();
	}
	
	public void accept(Scanner sc) {
		System.out.print("Enter edge Count : ");
		edgeCount = sc.nextInt();
		System.out.println("Enter edges : (src, dest) : ");
		for(int i = 0 ; i < edgeCount ; i++) {
			int src = sc.nextInt();
			int dest = sc.nextInt();
			int wt = sc.nextInt();
			adjList[src].add(new Adjacent(dest, wt));
			adjList[dest].add(new Adjacent(src, wt));		// comment this line for dircted graph
		}
	}
	
	public void print() {
		System.out.println("Graph : ");
		System.out.println("Vertex count : " + vertexCount);
		System.out.println("Edge count : " + edgeCount);
		System.out.println("Adjacency Matrix : ");
		for(int u = 0 ; u < vertexCount ; u++) {
			System.out.print(u + " : ");
			for(Adjacent v : adjList[u])
				System.out.print(" " + v.vertex + "[" + v.weight + "]");
			System.out.println();
		}
	}
}



public class Graph4 {

	public static void main(String[] args) {

		Scanner sc = new Scanner(System.in);

		System.out.print("Enter vertex count : ");
		int count = sc.nextInt();
		Graph g = new Graph(count);
		
		g.accept(sc);
		g.print();
		

		sc.close();
	}

}

/*

6
7
0 1 7
0 2 4
0 3 8
1 2 9
1 4 5
3 4 6
3 5 2



*/



