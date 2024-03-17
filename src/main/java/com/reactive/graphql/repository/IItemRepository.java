package com.reactive.graphql.repository;

import com.reactive.graphql.model.Item;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IItemRepository {
    Flux<Item> findAll();
    Mono<Item> findById(Long id);
    Mono<Item> save(Item item);
    Mono<Item> update(Item item);
    Mono<Boolean> delete(Long id);
}
