public class BST<K extends Comparable<K>,T> implements IBST<K, T> {
	private BSTNode<K, T> root;     
    private BSTNode<K, T> current;  
    private int size;              

    public BST() {
        root = current = null;
        size = 0;
    }


    public boolean empty() {
        return root == null;
    }

  
    public int size() {
        return size;
    }


    public boolean findKey(K key) {
    	  BSTNode<K, T> p = root, q = root;
    	    if (empty())
    	        return false;
    	    while (p != null) {
    	        q = p;
    	        int cmp = key.compareTo(p.key);
    	        if (cmp == 0) {
    	            current = p;
    	            return true;
    	        }
    	        else if (cmp < 0)
    	            p = p.left;
    	        else
    	            p = p.right;
    	    }
    	    current = q;
    	    return false;
    }


    public T retrieve() {
        return (current == null) ? null : current.data;
    }

    public boolean insert(K key, T data) {
    	 BSTNode<K, T> p, q = current;
    	    if (findKey(key)) {
    	        current = q;       
    	        return false;      
    	    }
    	    p = new BSTNode<K, T>(key, data);
    	    if (empty()) {
    	        root = current = p;
    	    }
    	    else {
    	        if (key.compareTo(current.key) < 0)
    	            current.left = p;
    	        else
    	            current.right = p;
    	        current = p;
    	    }
    	    size++;
    	    return true;
    }


    public boolean removeKey(K k) {
        // Search for k
        BSTNode<K, T> p = root;
        BSTNode<K, T> q = null;      // parent of p
        boolean found = false;
        while ((p != null) && (!found)) {
            int res = k.compareTo(p.key);
            if (res < 0) {
                q = p;
                p = p.left;
            } else if (res > 0) {
                q = p;
                p = p.right;
            } else                   // found the key
                found = true;
        }

        if (found) {
            // Check the three cases
            if ((p.left != null) && (p.right != null)) {   // case 3: two children
                // Search for the min in the right subtree
                BSTNode<K, T> min = p.right;
                q = p;
                while (min.left != null) {
                    q = min;
                    min = min.left;
                }
                p.key = min.key;
                p.data = min.data;
                deleteNode(min, q);
            }
            else                     // cases 1 and 2: zero or one child
                deleteNode(p, q);

            size--;
            current = root;
            return true;
        }
        return false;                // not found
    }

    // Removes node p, which has at most one child, from the tree. q is p's parent (null if p is the root).
    private void deleteNode(BSTNode<K, T> p, BSTNode<K, T> q) {
        BSTNode<K, T> child = (p.left != null) ? p.left : p.right;
        if (q == null)               // p is the root
            root = child;
        else if (q.left == p)
            q.left = child;
        else
            q.right = child;
    }


    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, T> node, LinkedList<T> result) {
        if (node == null)
            return;
        inOrder(node.left, result);
        result.insert(node.data);
        inOrder(node.right, result);
    }

    public int height() {
        return heightRec(root);
    }

    private int heightRec(BSTNode<K, T> node) {
        if (node == null)
            return 0;

        int leftHeight = heightRec(node.left);
        int rightHeight = heightRec(node.right);
        if (leftHeight > rightHeight)
            return 1 + leftHeight;
        else
            return 1+ rightHeight;
    }

    public int nbKeyComp(K key) {
        int count = 0;
        BSTNode<K, T> p = root;

        while (p != null) {
            count++;

            int cmp = key.compareTo(p.key);

            if (cmp == 0)
                return count;
            else if (cmp < 0)
                p = p.left;
            else
                p = p.right;
        }

        return count;
    }


    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<>();

        rangeSearch(root, low, high, result);

        return result;
    }

    private void rangeSearch(BSTNode<K, T> node, K low, K high, LinkedList<T> result) {
        if (node == null)
            return;

        int cmpLow = low.compareTo(node.key);
        int cmpHigh = high.compareTo(node.key);

        if (cmpLow < 0)
            rangeSearch(node.left, low, high, result);

        if (cmpLow <= 0 && cmpHigh >= 0)
            result.insert(node.data);

        if (cmpHigh > 0)
            rangeSearch(node.right, low, high, result);
    }



}
