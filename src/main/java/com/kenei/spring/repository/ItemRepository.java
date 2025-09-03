package com.kenei.spring.repository;

import com.kenei.spring.model.Item;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ItemRepository implements IItemRepository {
    private final List<Item> items = new ArrayList<>(List.of());

    @Override
    public Flux<Item> findAll() {
        return Flux.fromIterable(items)
                .map(item -> new Item(
                        item.id(),
                        item.title(),
                        item.description()
                ));
    }

    @Override
    public Mono<Item> findById(Long id) {
        return Mono.fromCallable(() ->
                items.stream()
                        .filter(item -> item.id().equals(id))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id))
        );
    }

    @Override
    public Mono<Item> save(Item item) {
        return Mono.fromCallable(() -> items.add(item))
                .flatMap(added -> added
                        ? Mono.just(item)
                        : Mono.error(new IllegalArgumentException("Failed to add item: " + item.id())));
    }

    @Override
    public Mono<Item> update(Item updatedItem) {
        return Mono.defer(() -> {
            Optional<Item> updateItem = items.stream()
                    .filter(item -> item.id().equals(updatedItem.id()))
                    .map(item -> (updatedItem.title() != null && updatedItem.description() != null)
                            ? Optional.of(new Item(updatedItem.id(), updatedItem.title(), updatedItem.description()))
                            : (updatedItem.title() != null && updatedItem.description() == null)
                            ? Optional.of(new Item(updatedItem.id(), updatedItem.title(), item.description()))
                            : Optional.of(new Item(updatedItem.id(), item.title(), updatedItem.description()))
                    )
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Item not found"));

            Item updated = updateItem.orElseThrow(() -> new IllegalArgumentException("Item not found"));
            items.replaceAll(item -> item.id().equals(updated.id()) ? updated : item);
            return Mono.just(updated);
        });
    }

    @Override
    public Mono<Boolean> delete(Long id) {
        return Mono.just(items.removeIf(item -> item.id().equals(id)));
    }
}
