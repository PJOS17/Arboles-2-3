package com.sebdeveloper6952;

import java.util.Comparator;
import java.util.Objects;

/**
 * A generic B-Tree of order m.
 * Stretch Goal 4: Generalize to a B-tree of order m.
 */
public class BTree<K, V> implements Map<K, V> {
    private final int m;
    private final Comparator<? super K> comparator;
    private Node<K, V> root;
    private int size;

    public BTree(int m) {
        this(m, null);
    }

    public BTree(int m, Comparator<? super K> comparator) {
        if (m < 3) throw new IllegalArgumentException("B-Tree order must be at least 3");
        this.m = m;
        this.comparator = comparator;
    }

    // A B-Tree node
    private static class Node<K, V> {
        final Entry<K, V>[] entries;
        final Node<K, V>[] children;
        int numKeys;
        boolean leaf;

        @SuppressWarnings("unchecked")
        Node(int m, boolean leaf) {
            this.entries = (Entry<K, V>[]) new Entry[m - 1];
            this.children = (Node<K, V>[]) new Node[m];
            this.leaf = leaf;
        }
    }

    private static class Entry<K, V> {
        final K key;
        V value;
        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @SuppressWarnings("unchecked")
    private int compare(K a, K b) {
        if (comparator != null) return comparator.compare(a, b);
        return ((Comparable<? super K>) a).compareTo(b);
    }

    @Override
    public V get(K key) {
        Entry<K, V> e = search(root, key);
        return e == null ? null : e.value;
    }

    @Override
    public boolean containsKey(K key) {
        return search(root, key) != null;
    }

    private Entry<K, V> search(Node<K, V> x, K key) {
        if (x == null) return null;
        int i = 0;
        while (i < x.numKeys && compare(key, x.entries[i].key) > 0) {
            i++;
        }
        if (i < x.numKeys && compare(key, x.entries[i].key) == 0) {
            return x.entries[i];
        }
        if (x.leaf) {
            return null;
        }
        return search(x.children[i], key);
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(key, "key");
        Entry<K, V> existing = search(root, key);
        if (existing != null) {
            V old = existing.value;
            existing.value = value;
            return old;
        }

        if (root == null) {
            root = new Node<>(m, true);
            root.entries[0] = new Entry<>(key, value);
            root.numKeys = 1;
            size++;
            return null;
        }

        if (root.numKeys == m - 1) {
            Node<K, V> s = new Node<>(m, false);
            s.children[0] = root;
            splitChild(s, 0, root);
            int i = 0;
            if (compare(s.entries[0].key, key) < 0) {
                i++;
            }
            insertNonFull(s.children[i], key, value);
            root = s;
        } else {
            insertNonFull(root, key, value);
        }
        size++;
        return null;
    }

    private void splitChild(Node<K, V> x, int i, Node<K, V> y) {
        int t = (m + 1) / 2; // minimum degree-like split
        Node<K, V> z = new Node<>(m, y.leaf);
        z.numKeys = m - 1 - t; // right side keys

        for (int j = 0; j < z.numKeys; j++) {
            z.entries[j] = y.entries[j + t];
            y.entries[j + t] = null;
        }

        if (!y.leaf) {
            for (int j = 0; j < z.numKeys + 1; j++) {
                z.children[j] = y.children[j + t];
                y.children[j + t] = null;
            }
        }

        y.numKeys = t - 1;

        for (int j = x.numKeys; j >= i + 1; j--) {
            x.children[j + 1] = x.children[j];
        }
        x.children[i + 1] = z;

        for (int j = x.numKeys - 1; j >= i; j--) {
            x.entries[j + 1] = x.entries[j];
        }
        x.entries[i] = y.entries[t - 1];
        y.entries[t - 1] = null;
        x.numKeys++;
    }

    private void insertNonFull(Node<K, V> x, K key, V value) {
        int i = x.numKeys - 1;
        if (x.leaf) {
            while (i >= 0 && compare(key, x.entries[i].key) < 0) {
                x.entries[i + 1] = x.entries[i];
                i--;
            }
            x.entries[i + 1] = new Entry<>(key, value);
            x.numKeys++;
        } else {
            while (i >= 0 && compare(key, x.entries[i].key) < 0) {
                i--;
            }
            i++;
            if (x.children[i].numKeys == m - 1) {
                splitChild(x, i, x.children[i]);
                if (compare(key, x.entries[i].key) > 0) {
                    i++;
                }
            }
            insertNonFull(x.children[i], key, value);
        }
    }

    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException("Deletion not fully implemented in generic BTree stretch goal");
    }
}
