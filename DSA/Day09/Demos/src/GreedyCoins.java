
public class GreedyCoins {
	
	public static int coinChange(int coins[], int amount) {
		int count = 0;
		// traverse array from last index
		for(int i = coins.length-1 ; i >= 0 ; i--) {
			if(amount == 0)
				break;
			if(coins[i] <= amount) {
				count++;
				amount -= coins[i];			// reducing the amount
				i++;				// to reconsider the coin
			}
		}
		return count;
	}

	public static void main(String[] args) {
		
		int coins[] = {1, 2, 5, 10, 20, 50};
		int amount = 30;
		
		int count = coinChange(coins, amount);
		
		System.out.println("Count = " + count);
	}

}
