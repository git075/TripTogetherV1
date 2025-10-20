package dev.anurag.TripTogether.DSA;


import java.security.Key;
import java.util.BitSet;

public class BloomFilter {
    private final BitSet bitSet;
    private final int size;

    public BloomFilter(int size){
        this.size = size;
        this.bitSet = new BitSet(size);
    }

    public int hash1(String key){
        return Math.abs(key.hashCode()%size);
    }

    public int hash2(String key){
        return Math.abs(key.hashCode()*17 % size);
    }

    public int hash3(String key){
        return Math.abs(key.hashCode()+18 * 17 % size);
    }

    public void add(String key){
        bitSet.set(hash1(key));
        bitSet.set(hash2(key));
        bitSet.set(hash3(key));
    }

    public boolean mightContains(String key){
        return bitSet.get(hash1(key)) &&
                bitSet.get(hash2(key)) &&
                bitSet.get(hash3(key));
    }

}
