package dev.anurag.TripTogether.DSA;

import java.util.HashMap;

public class LRUCache {
     class Node{
         int key;
         int value;

        Node prev;
        Node next;

        Node(int key, int value){
            this.key = key;
            this.value = value;
        }
    }
    private Node head;
    private Node tail;
    private int capacity;
    private HashMap<Integer, Node> map;

    public LRUCache(int capacity){
        this.capacity = capacity;
        map = new HashMap<Integer, Node>();
        head = new Node(0,0);
        tail = new Node(0,0);
        head.next = tail;
        tail.prev = head;
    }

    public void put(int k, int v){
        if(map.containsKey(k)){
            remove(map.get(k));
        }
        if(map.size() == capacity){
            remove(tail.prev);
        }
        Node node = new Node(k,v);
        insertToFront(node);
        map.put(k, node);

    }

    public int get(int k){
        if(!map.containsKey(k)){
            return -1;
        }
        Node node = map.get(k);
        remove(node);
        insertToFront(node);
        return node.value;
    }
    private void remove(Node node) {
        map.remove(node.key);
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void insertToFront(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

}
