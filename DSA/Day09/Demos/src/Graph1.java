import java.util.Scanner;

class Graph{
	private int vertexCount;
	private int edgeCount;
	private boolean adjMat[][];
	
	public Graph(int vCount) {
		vertexCount = vCount;
		adjMat = new boolean[vertexCount][vertexCount];
	}
	
	public void accept(Scanner sc) {
		System.out.print("Enter edge count : ");
		edgeCount = sc.nextInt();
		System.out.println("Enter edges (src, dest) : ");
		for(int i = 0 ; i < edgeCount ; i++) {
			int src = sc.nextInt();
			int dest = sc.nextInt();
			adjMat[src][dest] = true;
			adjMat[dest][src] = true;		// comment this line for directed graph
		}
	}
	
	public void print() {
		System.out.println("Gragh : ");
		System.out.println("VertexCount : " + vertexCount);
		System.out.println("EdgeCount : " + edgeCount);
		System.out.println("AdjMat : ");
		for(int i = 0 ; i < vertexCount ; i++) {
			for(int j = 0 ; j < vertexCount ; j++) {
				System.out.print(" " + (adjMat[i][j] ? "1" : "0"));
			}
			System.out.println();
		}
	}
}



public class Graph1 {

	public static void main(String[] args) {
		
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Enter vertex count : ");
		int count = sc.nextInt();
		
		Graph4 g = new Graph4(count);
		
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








