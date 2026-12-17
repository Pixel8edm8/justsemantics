package com.theethancorporation.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Objects;


public class EthansGraphNode<E> implements Collection<E> {
    
    private E value;
    private final LinkedList<EthansGraphNode<E>> childNodes;

    public EthansGraphNode(E value) {
        this.value = value;
        this.childNodes = new LinkedList<>();
    }

    public void addChild(EthansGraphNode<E> childNode) {
        this.childNodes.add(childNode);
    }

    @Override
    public int size() {
        // If the current node has no children, add one and pass up.
        // Else, ask for the size of the children nodes.
        if (this.isEmpty()) {
            return 0;
        }
        int totalSize = 1;
        for (EthansGraphNode<E> child : childNodes) {
            totalSize += child.size();
        }
        return totalSize;
    }

    @Override
    public boolean isEmpty() {
        return (value == null && childNodes.isEmpty());
    }

    @Override
    public boolean contains(Object o) {
        if (Objects.equals(value, o)) {
            return true;
        }
        if (childNodes == null) {
            return false;
        } 
        for (EthansGraphNode<E> child : childNodes) {
            if (child.contains(o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Iterator iterator() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'iterator'");
    }

    @Override
    public Object[] toArray() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toArray'");
    }

    @Override
    public Object[] toArray(Object[] a) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toArray'");
    }

    @Override
    public boolean add(Object e) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'add'");
    }

    @Override
    public boolean remove(Object o) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'remove'");
    }

    @Override
    public boolean containsAll(Collection c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'containsAll'");
    }

    @Override
    public boolean addAll(Collection c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addAll'");
    }

    @Override
    public boolean removeAll(Collection c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removeAll'");
    }

    @Override
    public boolean retainAll(Collection c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'retainAll'");
    }

    @Override
    public void clear() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'clear'");
    }

    public E getValue() {
        return value;
    }
    
}
