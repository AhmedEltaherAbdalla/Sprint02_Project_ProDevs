package com.shahn.orders;

import java.util.*;

public class Repository<ID,T>{
    private final Map<ID,T> map=new LinkedHashMap<>();
    public void save(ID key,T value){
        map.put(key,value);
    }
    public Optional<T> findById(ID key){
        return Optional.ofNullable(map.get(key));
    }

    public List<T> findAll(){
        List<T>mapValues=new ArrayList<>(map.values());
        return Collections.unmodifiableList(mapValues);
    }
}
