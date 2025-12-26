package org.example;

public class Item {

    String name;
    int isFragile;
    int count;

    public Item(){
    }

    @Override
    public String toString(){
        return "Name: " + name + " isFragile: " + isFragile + " count: " + count;
    }

}
