package org.example.Service;

import jakarta.annotation.PostConstruct;
import org.example.DTO.SearchResult;
import org.example.Entity.BstNode;
import org.example.Repository.BstNodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class BtsService {

    @Autowired
    BstNodeRepository bstNodeRepository;

    private BstNode root;

    private final ReentrantReadWriteLock lock=new ReentrantReadWriteLock();

    private final Lock readLock = lock.readLock();
    private  final Lock writeLock = lock.writeLock();

    @Autowired
    CacheManager cacheManager;

    @PostConstruct
    public void reloadData()
    {
        List<BstNode> allData = bstNodeRepository.findAll();
        HashSet<Long> childDataId= new HashSet<>();

        if(allData.isEmpty()){
            root =null;
            return;
        }

        for( BstNode bs : allData){
            if(bs.getLeft_value() != null){
                childDataId.add(bs.getLeft_value().getId());
            }
            if(bs.getRight_value() != null){
                childDataId.add(bs.getRight_value().getId());
            }

        }

        for(BstNode bs : allData){
            if(!childDataId.contains(bs.getId())){
                root=bs;
                return;
            }
        }

    }

    public boolean insert(int value) {

        writeLock.lock();

        try {

            boolean inserted =
                    insertInternal(value);

            if (inserted) {
                removeFromCache(value);
            }

            return inserted;

        } finally {

            writeLock.unlock();
        }
    }


    public boolean insertInternal(int value) {

                    if (root == null) {
                        root = new BstNode();
                        root.setValue(value);
                        bstNodeRepository.save(root);
                        return true;
                    }

                    BstNode current = root;

                    while (true) {

                        if (value == current.getValue()) {
                            return false;
                        }

                        if (value < current.getValue()) {

                            if (current.getLeft_value() == null) {

                                BstNode newNode = new BstNode();
                                newNode.setValue(value);
                                BstNode save = bstNodeRepository.save(newNode);
                                current.setLeft_value(save);
                                bstNodeRepository.save(current);
                                return true;

                            }
                            current = current.getLeft_value();

                        } else {

                            if (current.getRight_value() == null) {

                                BstNode newNode = new BstNode();
                                newNode.setValue(value);
                                BstNode save = bstNodeRepository.save(newNode);
                                current.setRight_value(save);
                                bstNodeRepository.save(current);
                                return true;
                            }
                            current = current.getRight_value();
                        }
                    }
    }

    private void removeFromCache(int value) {

        Cache cache =
                cacheManager.getCache("search");

        if (cache != null) {
            cache.evict(value);
        }
    }

    public SearchResult serachNode(int value){
        readLock.lock();
        try {
            BstNode bstNode = root;
            int depth = 0;
            int comparisons = 0;

            Cache cache = cacheManager.getCache("search");

            // Step 1: check cache
            if (cache != null) {

                SearchResult cached =
                        cache.get(value, SearchResult.class);

                if (cached != null) {

                    return new SearchResult(
                            cached.found(),
                            cached.depth(),
                            0
                    );
                }
            }

            while (bstNode != null) {

                comparisons++;
                if (value == bstNode.getValue()) {
                    return new SearchResult(true, depth, comparisons);
                }

                if (value < bstNode.getValue()) {
                    bstNode = bstNode.getLeft_value();
                } else {
                    bstNode = bstNode.getRight_value();
                }
                depth++;

                // Step 3: save result in cache
                if (cache != null) {
                    cache.put(value, bstNode);
                }
            }

            return new SearchResult(false, -1, comparisons);
        }finally {
            readLock.unlock();
        }


    }

    public boolean delete(int value) {

        writeLock.lock();

        try {

            boolean deleted =
                    deleteInternal(value);

            if (deleted) {
                removeFromCache(value);
            }

            return deleted;

        } finally {

            writeLock.unlock();
        }
    }

    public  boolean deleteInternal(int value){
        Optional<BstNode> byValue = bstNodeRepository.findByValue(value);

        if(byValue.isEmpty()){
            return false;
        }

        BstNode bstNode=byValue.get();


        BstNode parentNode = bstNodeRepository.findParent(bstNode.getId()).orElse(null);
        if(bstNode.getRight_value() == null && bstNode.getLeft_value() == null){
            removeFromParent(parentNode,bstNode);
            bstNodeRepository.delete(bstNode);
            return true;
        }

        if(bstNode.getLeft_value() == null || bstNode.getRight_value() == null){

            BstNode childNode = bstNode.getLeft_value()!=null ? bstNode.getLeft_value() :
                    bstNode.getRight_value();

            replaceChild(parentNode,bstNode,childNode);

            bstNodeRepository.delete(bstNode);

            return true;

        }

        BstNode smallestSuccessor = findSmallestSuccessor(bstNode.getRight_value());
        int value1 = smallestSuccessor.getValue();

        bstNode.setValue(value1);
        bstNodeRepository.save(bstNode);

        deleteSuccessor(smallestSuccessor);
        return true;

    }

    private void deleteSuccessor(BstNode successor) {

        Optional<BstNode> parent = bstNodeRepository.findParent(successor.getId());

        BstNode child = successor.getRight_value();

        if (parent != null) {

            if (parent.get().getLeft_value() != null &&
                    parent.get().getLeft_value().getId().equals(successor.getId())) {

                parent.get().setLeft_value(child);

            } else {

                parent.get().setRight_value(child);
            }

            bstNodeRepository.save(parent.get());
        }

        bstNodeRepository.delete(successor);
    }

    private void removeFromParent(
            BstNode parent,
            BstNode node) {

        if (parent == null) {
            return;
        }

        if (parent.getLeft_value() != null
                && parent.getLeft_value().getId()
                .equals(node.getId())) {

            parent.setLeft_value(null);

        } else {

            parent.setRight_value(null);
        }

        bstNodeRepository.save(parent);
    }

    private void replaceChild(
            BstNode parent,
            BstNode oldNode,
            BstNode newNode) {

        if (parent.getLeft_value() != null
                && parent.getLeft_value().getId()
                .equals(oldNode.getId())) {

            parent.setLeft_value(newNode);

        } else {

            parent.setRight_value(newNode);
        }

        bstNodeRepository.save(parent);
    }

    private BstNode findSmallestSuccessor(
            BstNode node) {

        BstNode current = node;

        while (current.getLeft_value() != null) {
            current = current.getLeft_value();
        }

        return current;
    }


}
