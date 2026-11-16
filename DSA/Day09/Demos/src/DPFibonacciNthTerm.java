
public class DPFibonacciNthTerm {
	public static int count;
	
	public static int recFibboNthTerm(int n) {
		count++;
		if(n == 0 || n == 1)
			return 1;
		return recFibboNthTerm(n-1) + recFibboNthTerm(n-2);
	}
	
	public static int memFibboNthTerm(int n, int dp[]) {
		count++;
		if(n == 0 || n == 1)
			return dp[n] = 1;
		
		if(dp[n] != -1)
			return dp[n];
		
		return dp[n] = memFibboNthTerm(n-1, dp) + memFibboNthTerm(n-2, dp);
	}
	
	public static int memFibboNthTerm(int n) {
		// create array of size n + 1 to remember the results
		int dp[] = new int[n + 1];
		for(int i = 0 ; i < dp.length ; i++)
			dp[i] = -1;
		return memFibboNthTerm(n, dp);
	}
	
	public static int dpFibboNthTerm(int n) {
		count++;
		// create array of size n + 1 to remember the results
		int dp[] = new int[n + 1];
		
		dp[0] = 1;
		dp[1] = 1;
		
		for(int i = 2 ; i <= n ; i++)
			dp[i] = dp[i-1] + dp[i-2];
		
		return dp[n];
	}
	
	public static int dpFibboNthTermSpaceOptimization(int n) {
		count++;
		
		int prev1 = 1;
		int prev2 = 1;
		
		for(int i = 2 ; i <= n ; i++) {
			int cur = prev1 + prev2;
			prev1 = prev2;
			prev2 = cur;
		}
		
		return prev2;
	}

	public static void main(String[] args) {
		
		int n = 30;
		count = 0;
		int result = recFibboNthTerm(n);
		System.out.println(n + "th term : " + result + " No of recursive calls : " + count);
	
	
		count = 0;
		result = memFibboNthTerm(n);
		System.out.println(n + "th term : " + result + " No of recursive calls : " + count);
	
		
		count = 0;
		result = dpFibboNthTerm(n);
		System.out.println(n + "th term : " + result + " No of function calls : " + count);
	
		
		count = 0;
		result = dpFibboNthTermSpaceOptimization(n);
		System.out.println(n + "th term : " + result + " No of function calls : " + count);
	
	}

}









