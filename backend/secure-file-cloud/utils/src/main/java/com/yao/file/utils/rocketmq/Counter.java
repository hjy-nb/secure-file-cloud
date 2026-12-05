package com.yao.file.utils.rocketmq;

import com.yao.file.utils.logger.GetLogger;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;

/**
 * 计数器模板
 */
public class Counter<K,V> {
    private static final Logger ERR_LOGGER= GetLogger.getErrorLogger();

    private final Map<K, V> map=new ConcurrentHashMap<>();
    private final Consumer<Map<K, V>> consumer;
    private final BinaryOperator<V> operator;          //处理同key时合并
    private final BinaryOperator<V> reconciler; // 用于处理同key时value变化处理
    private final Integer batchSize;

    public Counter(Consumer<Map<K, V>> consumer, BinaryOperator<V> operator, BinaryOperator<V> reconciler,Integer batchSize) {
        this.consumer = consumer;
        this.operator = operator;
        this.reconciler = reconciler;
        this.batchSize = batchSize;
    }

    //添加
    public void add(K key, V value) {
        map.merge(key, value, operator);
    }

    //批量执行
    public void flush(){
        if(map.isEmpty()) return;

        Map<K,V> temp=new HashMap<>(map);
//        map.keySet().removeAll(temp.keySet());   //对于v是累加或覆盖时，会丢失数据

        for(Map.Entry<K,V> entry:temp.entrySet()) {
            K key=entry.getKey();
            V value=entry.getValue();

            //key存在时更新value,返回null会删除这个key
            map.computeIfPresent(key, (k,v)->{
                if(Objects.equals(v, value)) return null;  // 没被修改直接删除

                return reconciler.apply(v, value);
            });
        }

        List<Map<K,V>> list=split(temp);

        for(Map<K,V> map:list) {
            try{
                consumer.accept(map);
            } catch(Exception e){        //防止一个失败影响其他
                int retry=0;           //重试三次,对于可重试异常，3次重试失败大概率不是连接问题，是数据库挂了或map字段不符合数据库要求

                while(retry<3){
                    try{
                        consumer.accept(map);
                        break;
                    } catch(Exception ex){
                        retry++;

                        ERR_LOGGER.error("计数器第{}次执行失败",retry,ex);

                        if(retry<3) try { Thread.sleep(100L *retry); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    }
                }
            }
        }
    }

    //按批划分map,防止sql过大
    private List<Map<K,V>> split(Map<K,V> map){
        int size=map.size();

        // List.of(map) list里面Map是传入map的引用如果map被修改，list里面的也会被修改
        if(size <= batchSize) return List.of(new HashMap<>(map));  //返回拷贝

        int capacity=(size+batchSize-1)/batchSize;

        //即使定义了容量，但里面还是空的，初始容量是为了避免以后频繁触发扩容
        List<Map<K,V>> list=new ArrayList<>(capacity);

        for(int i=0;i<capacity;i++) {
            int mapSize=i==capacity-1?size-i*batchSize:batchSize;

            list.add(new HashMap<>(mapSize));
        }

        int i=0;
        for(Map.Entry<K,V> entry:map.entrySet()){
            int index=i/batchSize;

            list.get(index).put(entry.getKey(),entry.getValue());

            i++;
        }

        return list;
    }
}
