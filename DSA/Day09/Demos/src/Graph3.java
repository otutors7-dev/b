
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class Graph {
	private int vertexCount;
	private int edgeCount;
	private List<Integer> adjList[];
	
	public Graph(int vCount) {
		vertexCount = vCount;
		adjList = new List[vertexCount];
		for(int i = 0 ;  i < vertexCount ; i++)
			adjList[i] = new LinkedList<Integer>();
	}
	
	public void accept(Scanner sc) {
		System.out.print("Enter edge Count : ");
		edgeCount = sc.nextInt();
		System.out.println("Enter edges : (src, dest) : ");
		for(int i = 0 ; i < edgeCount ; i++) {
			int src = sc.nextInt();
			int dest = sc.nextInt();
			adjList[src].add(dest);
			adjList[dest].add(src);		// comment this line for dircted graph
		}
	}
	
	public void print() {
		System.out.println("Graph : ");
		System.out.println("Vertex count : " + vertexCount);
		System.out.println("Edge count : " + edgeCount);
		System.out.println("Adjacency Matrix : ");
		for(int u = 0 ; u < vertexCount ; u++) {
			System.out.print(u + " : ");
			for(Integer v : adjList[u])
				System.out.print(" " + v);
			System.out.println();
		}
	}
}



public class Graph3 {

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
0 1
0 2
0 3
1 2
1 4
3 4
3 5


*/
