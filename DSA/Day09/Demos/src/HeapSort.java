import java.util.Arrays;

class Heap{
	private int arr[];
	private int SIZE;
	
	public Heap(int arr[]) {
		this.arr = arr; 
		SIZE = arr.length-1;
	}
	
	public void heapify() {
		//1. start from first parent from right side
		for(int i = SIZE / 2 ; i >= 1 ; i--) {
			int pi = i;
			int ci = pi * 2;
			while(ci <= SIZE) {
				//2.1 find index of maximum child
				if((ci + 1) <= SIZE && arr[ci + 1] > arr[ci])
					ci = ci + 1;
				//2.2 if parent is greater than max child
				if(arr[pi] > arr[ci])
					break;
				//2.3 if parent is less than max child
				int temp = arr[ci];
				arr[ci] = arr[pi];
				arr[pi] = temp;
				//2.4 update parent and child index
				pi = ci;
				ci = pi * 2;
			}
		}
	}
	
	public int deleteHeap() {
		// take backup of maximum value
		int max = arr[1];
		
		//1. promote last element of heap to the root plcae
		arr[1] = arr[SIZE];
		
		// decreament size of heap by one
		SIZE--;
		
		//2. adjust position of promoted element
		int pi = 1;
		int ci = pi * 2;
		while(ci <= SIZE) {
			//2.1 find index of maximum child
			if((ci + 1) <= SIZE && arr[ci + 1] > arr[ci])
				ci = ci + 1;
			//2.2 if parent is greater than max child
			if(arr[pi] > arr[ci])
				break;
			//2.3 if parent is less than max child
			int temp = arr[ci];
			arr[ci] = arr[pi];
			arr[pi] = temp;
			//2.4 update parent and child index
			pi = ci;
			ci = pi * 2;
		}
		
		// return maximum/deleted value
		return max;
	}
}

public class HeapSort {
	
	public static void heapSort(int arr[]) {
		//1. create a heap
		Heap h = new Heap(arr);
		h.heapify();
		//2. delete elements from heap and keep them on last vaccant index of the array
		for(int i = arr.length-1 ; i >= 1 ; i--)
			arr[i] = h.deleteHeap();
	}
	
	public static int kthLargestElement(int arr[], int k) {
		// convert array into max heap
		Heap h = new Heap(arr);
		h.heapify();
		// delete k elements from the heap
		int result = 0;
		for(int i = 0 ; i < k ; i++)
			result = h.deleteHeap();
		// return the result
		return result;		
	}

	public static void main(String[] args) {

		int arr[] = {0, 6, 14, 3, 26, 8, 18, 21, 9, 5};
		
		System.out.println("Array before sort : " + Arrays.toString(arr));

		
		heapSort(arr);
		
		
		System.out.println("Array after sort : " + Arrays.toString(arr));
		
		int k = 3;
		int result = kthLargestElement(arr, k);
		System.out.println(k + "th Largest element : " + result );
	}

}











