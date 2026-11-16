
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;
import java.util.Stack;

class Graph1{
	private int vertexCount;
	private int edgeCount;
	private boolean adjMat[][];
	
	public Graph1(int vCount) {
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
	
	public void DFSTraversal(int start) {
		//0. create a stack to push vertices
		Stack<Integer> st = new Stack<Integer>();
		//0. create array of flags to mark the vertices
		boolean marked[] = new boolean[vertexCount];
		//1. choose a start vertex - start
		//2. push start vertex on stack and mark it 
		st.push(start);
		marked[start] = true;
		System.out.print("DFS Traversal : ");
		while(!st.isEmpty()) {
			//3. pop vertex from the stack
			int u = st.pop();
			//4. visit popped vetex
			System.out.print(" " + u);
			//5. push all non marked vertices on the stack
			for(int v = 0 ; v < vertexCount ; v++) {
				if(!marked[v] && adjMat[u][v]) {
					st.push(v);
					marked[v] = true;
				}
			}
		}	//6. repeat until stack is empty
		System.out.println();
	}
	
	public void BFSTraversal(int start) {
		//0. create a queue to push vertices
		Queue<Integer> q = new LinkedList<Integer>();
		//0. create array of flags to mark the vertices
		boolean marked[] = new boolean[vertexCount];
		//1. choose a start vertex - start
		//2. push start vertex on queue and mark it 
		q.offer(start);
		marked[start] = true;
		System.out.print("BFS Traversal : ");
		while(!q.isEmpty()) {
			//3. pop vertex from the queue
			int u = q.poll();
			//4. visit popped vertex
			System.out.print(" " + u);
			//5. push all non marked vertices on the queue
			for(int v = 0 ; v < vertexCount ; v++) {
				if(!marked[v] && adjMat[u][v]) {
					q.offer(v);
					marked[v] = true;
				}
			}
		}	//6. repeat until stack is empty
		System.out.println();
	}
	
	public void DFSSpanningTree(int start) {
		//0. create a stack to push vertices
		Stack<Integer> st = new Stack<Integer>();
		//0. create array of flags to mark the vertices
		boolean marked[] = new boolean[vertexCount];
		//1. choose a start vertex - start
		//2. push start vertex on stack and mark it 
		st.push(start);
		marked[start] = true;
		System.out.print("DFS Spanning Tree : ");
		while(!st.isEmpty()) {
			//3. pop vertex from the stack
			int u = st.pop();
			//5. push all non marked vertices on the stack
			for(int v = 0 ; v < vertexCount ; v++) {
				if(!marked[v] && adjMat[u][v]) {
					st.push(v);
					marked[v] = true;
					System.out.print("(" + u + "," + v + ")");
				}
			}
		}	//6. repeat until stack is empty
		System.out.println();
	}
	
	public void BFSSpanningTree(int start) {
		//0. create a queue to push vertices
		Queue<Integer> q = new LinkedList<Integer>();
		//0. create array of flags to mark the vertices
		boolean marked[] = new boolean[vertexCount];
		//1. choose a start vertex - start
		//2. push start vertex on queue and mark it 
		q.offer(start);
		marked[start] = true;
		System.out.print("BFS Spanning Tree : ");
		while(!q.isEmpty()) {
			//3. pop vertex from the queue
			int u = q.poll();
			//5. push all non marked vertices on the queue
			for(int v = 0 ; v < vertexCount ; v++) {
				if(!marked[v] && adjMat[u][v]) {
					q.offer(v);
					marked[v] = true;
					System.out.print("(" + u + "," + v + ")");
				}
			}
		}	//6. repeat until stack is empty
		System.out.println();
	}
	
}

public class Graph5_BFS_DFS {

	public static void main(String[] args) {
		
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Enter vertex count : ");
		int count = sc.nextInt();
		
		Graph1 g = new Graph1(count);
		
		g.accept(sc);
		
		g.DFSTraversal(1);
		g.BFSTraversal(1);
		
		g.DFSSpanningTree(0);
		g.BFSSpanningTree(0);
		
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
