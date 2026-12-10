package io.github.eupedroosouza.musik.util;

import java.util.LinkedList;
import java.util.Queue;

public class TernarySearchTrie<T> {

    private Node root = null;

    public void put(String key, T value) {
        root = put(root, key, value, 0);
    }

    private Node put(Node node, String key, T value, int at) {
        char c = key.charAt(at);
        if (node == null) {
            node = new Node();
            node.c = c;
        }

        if (c < node.c) {
            node.left = put(node.left, key, value, at);
        } else if (c > node.c) {
            node.right = put(node.right, key, value, at);
        } else if (at < (key.length() - 1)) {
            node.mid = put(node.mid, key, value, at + 1);
        } else {
            node.value = value;
        }

        return node;
    }

    public T get(String key) {
        Node node = get(root, key, 0);
        if (node == null) {
            return null;
        }
        return node.value;
    }

    public Node get(Node node, String key, int at) {
        if (node == null) {
            return null;
        }
        char c = key.charAt(at);
        if (c < node.c) {
            return get(node.left, key, at);
        } else if (c > node.c) {
            return get(node.right, key, at);
        } else if (at < (key.length() - 1)) {
            return get(node.mid, key, at + 1);
        }

        return node;
    }

    public Queue<String> keysWithPrefix(String prefix) {
        Queue<String> queue = new LinkedList<>();
        if (prefix == null || prefix.isEmpty()) {
            collect(root, "", queue);
            return queue;
        }

        Node x = get(root, prefix, 0);
        if (x == null) {
            return queue;
        }
        if (x.value != null) {
            queue.add(prefix);
        }
        collect(x.mid, prefix, queue);
        return queue;
    }

    private void collect(Node x, String prefix, Queue<String> queue) {
        if (x == null) {
            return;
        }
        collect(x.left, prefix, queue);
        if (x.value != null) {
            queue.add(prefix + x.c);
        }
        collect(x.mid, prefix + x.c, queue);
        collect(x.right, prefix, queue);
    }

    public final class Node {
        private T value;
        private char c;
        private Node left, mid, right;
    }


}
