package com.roadmap.m19;

import java.util.*;

/** C216-C218 algorithm examples with clear complexity characteristics. */
final class AlgorithmsDemo {
    private static final java.util.logging.Logger LOG = com.roadmap.common.DemoLog.get(AlgorithmsDemo.class);
    private AlgorithmsDemo() {}
    /** C216 merge sort O(n log n), stable; allocates temporary arrays. */
    static int[] mergeSort(int[] input){int[] a=input.clone();mergeSort(a,new int[a.length],0,a.length);return a;}
    private static void mergeSort(int[] a,int[] tmp,int lo,int hi){if(hi-lo<2)return;int mid=lo+(hi-lo)/2;mergeSort(a,tmp,lo,mid);mergeSort(a,tmp,mid,hi);
        int i=lo,j=mid,k=lo;while(i<mid||j<hi)tmp[k++]=(j==hi||(i<mid&&a[i]<=a[j]))?a[i++]:a[j++];System.arraycopy(tmp,lo,a,lo,hi-lo);}
    /** C216 quicksort average O(n log n), worst O(n^2); last-element pivot shown for simplicity. */
    static void quickSort(int[] a){quickSort(a,0,a.length-1);}
    private static void quickSort(int[]a,int lo,int hi){if(lo>=hi)return;int p=a[hi],i=lo;for(int j=lo;j<hi;j++)if(a[j]<=p){int t=a[i];a[i++]=a[j];a[j]=t;}int t=a[i];a[i]=a[hi];a[hi]=t;quickSort(a,lo,i-1);quickSort(a,i+1,hi);}
    /** C216 binary search requires sorted input; overflow-safe midpoint avoids (low+high) overflow. */
    static int binarySearch(int[] a,int target){int lo=0,hi=a.length-1;while(lo<=hi){int mid=lo+(hi-lo)/2;if(a[mid]==target)return mid;if(a[mid]<target)lo=mid+1;else hi=mid-1;}return -1;}

    /** C217 backtracking: count N-Queens solutions using column/diagonal occupancy. */
    static int nQueens(int n){return queens(0,n,new boolean[n],new boolean[2*n],new boolean[2*n]);}
    private static int queens(int row,int n,boolean[] cols,boolean[] d1,boolean[] d2){if(row==n)return 1;int count=0;for(int c=0;c<n;c++){int x=row-c+n,y=row+c;if(cols[c]||d1[x]||d2[y])continue;cols[c]=d1[x]=d2[y]=true;count+=queens(row+1,n,cols,d1,d2);cols[c]=d1[x]=d2[y]=false;}return count;}
    /** C217 generate permutations with swap-and-restore backtracking. */
    static List<String> permutations(String text){List<String> out=new ArrayList<>();permute(text.toCharArray(),0,out);return out;}
    private static void permute(char[] a,int at,List<String> out){if(at==a.length){out.add(new String(a));return;}for(int i=at;i<a.length;i++){char t=a[at];a[at]=a[i];a[i]=t;permute(a,at+1,out);t=a[at];a[at]=a[i];a[i]=t;}}
    /** C217 subset-sum search explores include/exclude choices; exponential in item count. */
    static boolean subsetSum(int[] a,int target){return subset(a,0,target);}
    private static boolean subset(int[]a,int i,int left){if(left==0)return true;if(i==a.length)return false;return subset(a,i+1,left-a[i])||subset(a,i+1,left);}

    /** C218 unweighted shortest path uses BFS; absent path returns an empty list. */
    static List<String> shortestPath(DataStructuresDemo.Graph graph,String start,String goal){
        Queue<String> q=new ArrayDeque<>();Map<String,String> prev=new HashMap<>();q.add(start);prev.put(start,null);
        while(!q.isEmpty()){String n=q.remove();if(n.equals(goal))break;for(String next:graph.neighbors(n))if(!prev.containsKey(next)){prev.put(next,n);q.add(next);}}
        if(!prev.containsKey(goal))return List.of();List<String> path=new ArrayList<>();for(String n=goal;n!=null;n=prev.get(n))path.add(n);Collections.reverse(path);return path;
    }
    /** C218 DFS preorder traversal. */
    static List<String> depthFirst(DataStructuresDemo.Graph graph,String start){List<String> out=new ArrayList<>();Set<String> seen=new HashSet<>();dfs(graph,start,seen,out);return out;}
    private static void dfs(DataStructuresDemo.Graph g,String n,Set<String>s,List<String>o){if(!s.add(n))return;o.add(n);for(String v:g.neighbors(n))dfs(g,v,s,o);}
    /** C218 0/1 knapsack O(items*capacity) time and space. */
    static int knapsack(int[] weights,int[] values,int capacity){int[] dp=new int[capacity+1];for(int i=0;i<weights.length;i++)for(int c=capacity;c>=weights[i];c--)dp[c]=Math.max(dp[c],dp[c-weights[i]]+values[i]);return dp[capacity];}
    /** C218 longest common subsequence uses a two-dimensional DP table. */
    static int lcs(String a,String b){int[][] d=new int[a.length()+1][b.length()+1];for(int i=1;i<=a.length();i++)for(int j=1;j<=b.length();j++)d[i][j]=a.charAt(i-1)==b.charAt(j-1)?d[i-1][j-1]+1:Math.max(d[i-1][j],d[i][j-1]);return d[a.length()][b.length()];}
    /** C218 memoized Fibonacci reduces exponential recursion to O(n). */
    static long fibonacci(int n){if(n<0)throw new IllegalArgumentException();long[] memo=new long[n+1];Arrays.fill(memo,-1);return fib(n,memo);}
    private static long fib(int n,long[]m){if(n<2)return n;if(m[n]>=0)return m[n];return m[n]=fib(n-1,m)+fib(n-2,m);}
    static void run(){int[] values={5,1,4,2};DataStructuresDemo.Graph graph=new DataStructuresDemo.Graph();graph.addEdge("A","B");graph.addEdge("B","C");
        LOG.info("C216 sorted="+Arrays.toString(mergeSort(values))+", search="+binarySearch(mergeSort(values),4)
        +"; C217 queens4="+nQueens(4)+", perms="+permutations("ab").size()+", subset="+subsetSum(new int[]{2,3,7},10)
        +"; C218 BFS="+shortestPath(graph,"A","C")+", DFS="+depthFirst(graph,"A")+", knapsack="+knapsack(new int[]{2,3},new int[]{4,5},3)+", LCS="+lcs("abc","ac")+", fib="+fibonacci(10));}
}
