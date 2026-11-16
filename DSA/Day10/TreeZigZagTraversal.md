1. Leetcode Problem : https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/description/
```java
class Solution {
    public List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        if(root == null)
            return new ArrayList<List<Integer>>();
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);

        List<List<Integer>> res = new ArrayList<List<Integer>>();
        List<Integer> l;
        boolean flag = true;
        while(!q.isEmpty()){
            int size = q.size();
            l = new ArrayList<Integer>();
            if(flag){
                for(int i = 0 ; i < size ; i++){
                    TreeNode temp = q.pollFirst();
                    l.add(temp.val);
                    if(temp.left != null)
                        q.addLast(temp.left);
                    if(temp.right != null)
                        q.addLast(temp.right);
                }
            }else{
                for(int i = 0 ; i < size ; i++){
                    TreeNode temp = q.pollLast();
                    l.add(temp.val);
                    if(temp.right != null)
                        q.addFirst(temp.right);
                    if(temp.left != null)
                        q.addFirst(temp.left);
                }
            }
            flag = !flag;
            res.add(l);
        }
        return res;
    }
}
```

