package com.kenei.spring.repository;

import com.kenei.spring.model.Item;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IItemRepository {
    Flux<Item> findAll();
    Mono<Item> findById(Long id);
    Mono<Item> save(Item item);
    Mono<Item> update(Item item);
    Mono<Boolean> delete(Long id);
}
