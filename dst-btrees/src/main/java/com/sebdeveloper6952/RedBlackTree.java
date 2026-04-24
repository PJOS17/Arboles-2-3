package com.sebdeveloper6952;

import java.util.Comparator;
import java.util.Objects;

/**
 * Left-Leaning Red-Black Tree implementation.
 * Stretch Goal 5: Convert to a left-leaning red-black tree.
 */
public class RedBlackTree<K, V> implements Map<K, V> {

    private static final boolean RED   = true;
    private static final boolean BLACK = false;

    private Node root;
    private int size;
    private final Comparator<? super K> comparator;

    public RedBlackTree() {
        this(null);
    }

    public RedBlackTree(Comparator<? super K> comparator) {
        this.comparator = comparator;
    }

    private class Node {
        K key;
        V value;
        Node left, right;
        boolean color;

        Node(K key, V value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private boolean isRed(Node x) {
        if (x == null) return false;
        return x.color == RED;
    }

    @SuppressWarnings("unchecked")
    private int compare(K a, K b) {
        if (comparator != null) return comparator.compare(a, b);
        return ((Comparable<? super K>) a).compareTo(b);
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    @Override
    public V get(K key) {
        Node x = root;
        while (x != null) {
            int cmp = compare(key, x.key);
            if      (cmp < 0) x = x.left;
            else if (cmp > 0) x = x.right;
            else              return x.value;
        }
        return null;
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(key);
        // Find if exists to avoid incrementing size and to return old value
        Node x = root;
        while (x != null) {
            int cmp = compare(key, x.key);
            if (cmp < 0) x = x.left;
            else if (cmp > 0) x = x.right;
            else {
                V old = x.value;
                x.value = value;
                return old;
            }
        }

        root = put(root, key, value);
        root.color = BLACK;
        size++;
        return null;
    }

    private Node put(Node h, K key, V value) {
        if (h == null) return new Node(key, value, RED);

        int cmp = compare(key, h.key);
        if      (cmp < 0) h.left  = put(h.left,  key, value);
        else if (cmp > 0) h.right = put(h.right, key, value);
        else              h.value = value;

        if (isRed(h.right) && !isRed(h.left))      h = rotateLeft(h);
        if (isRed(h.left)  &&  isRed(h.left.left)) h = rotateRight(h);
        if (isRed(h.left)  &&  isRed(h.right))     flipColors(h);

        return h;
    }

    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException("Deletion not fully implemented in LLRB stretch goal");
    }

    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.color = x.right.color;
        x.right.color = RED;
        return x;
    }

    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.color = x.left.color;
        x.left.color = RED;
        return x;
    }

    private void flipColors(Node h) {
        h.color = !h.color;
        h.left.color = !h.left.color;
        h.right.color = !h.right.color;
    }
}
