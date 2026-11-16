import java.util.Arrays;

public class DPCoins {
	
	public static int coinChange(int[] coins, int amount) {
        int dp[] = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for(int i = 1 ; i <= amount ; i++){
            for(int coin : coins){
                if(i - coin >= 0)
                    dp[i] = Math.min(dp[i], 1 + dp[i-coin]);
            }
        }
        return dp[amount] > amount ? -1 : dp[amount];
    }

	public static void main(String[] args) {

		int coins[] = {1, 2, 5, 10, 20, 50};
		int amount = 10;
		
		int count = coinChange(coins, amount);
		
		System.out.println("Count = " + count);

	}

}
