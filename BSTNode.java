package info;

public class BSTNode<K extends Comparable<K>,T> {
    public K key;
    public T data;
    BSTNode<K,T> left;
    BSTNode<K,T> right;
	public BSTNode(K key, T data) {
		super();
		this.key = key;
		this.data = data;
		this.left = null;
		this.right = null;
	}
	
    
}
