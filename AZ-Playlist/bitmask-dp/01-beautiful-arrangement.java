
// Brute force / slightly better:
// Generate all conditional permutations and return the count.
//
// TC: O(n * n!) 
// SC: O(n * n!) if storing all permutations, O(n) auxiliary otherwise.


// Better: Visited array.
// Since I know numbers have to be from 1 to n and can be used only once,
// I can simply use a recursive solution with a visited array.
//
// TC: O(n!) in the worst case
// SC: O(n) for visited array + recursion stack

class Solution {
    int count = 0;

    private void rec(int i, int n, boolean[] visited) {

        if (i > n) {
            count++;
            return;
        }

        for (int num = 1; num <= n; num++) {
            if (visited[num])
                continue;

            if (num % i == 0 || i % num == 0) {
                visited[num] = true;
                rec(i + 1, n, visited);
                visited[num] = false;
            }
        }
    }

    public int countArrangement(int n) {
        count = 0;
        boolean[] visited = new boolean[n + 1];
        rec(1, n, visited);
        return count;
    }
}


// Optimal: Bitmask DP.
//
// Notice that when I have visited both 1 & 2, I do not care about the order.
// f([1, 2, ...]) and f([2, 1, ...]) both result in the same subproblem.
//
// So, I have overlapping subproblems and can use DP.
//
// We could use a HashMap to store the visited array's state and its corresponding answer.
//
// For n = 5:
// [1, 1, 0, 0, 0] -> 3 (chose 1 and 2)
// [1, 0, 1, 0, 0] -> 2 (chose 1 and 3)
// [0, 0, 1, 1, 0] -> 1 (chose 3 and 4)
//
// Regardless, if the same indices are set, that means the same numbers have been chosen, and I need to choose the remaining numbers.
//
// To make things simpler, we can simply convert visited[] to a bitmask.
//
// TC: O(n * 2^n)
// SC: O(2^n) for DP array + O(n) recursion stack

class Solution {

    int[] dp;

    public int countArrangement(int n) {

        dp = new int[1 << n];
        Arrays.fill(dp, -1);

        return solve(0, n);
    }

    private int solve(int mask, int n) {

        // All numbers have been used: visited[] = [1, 1, 1, ..., 1]
        if (mask == (1 << n) - 1) {
            return 1;
        }

        // Already computed
        if (dp[mask] != -1) {
            return dp[mask];
        }

        // Derive current position.
        // Example for n = 5:
        // visited[] = [1, 1, 0, 0, 1]
        // mask      = 10110 (binary)
        // Three elements have been chosen, so I need to fill the 4th position.
        int pos = Integer.bitCount(mask) + 1;

        int ways = 0;

        for (int num = 1; num <= n; num++) {

            int bit = 1 << (num - 1);

            if ((mask & bit) != 0) {
                continue;
            }

            // Divisibility condition
            if (num % pos == 0 || pos % num == 0) {

                // Mark number as visited
                ways += solve(mask | bit, n);
            }
        }

        return dp[mask] = ways;
    }
}
