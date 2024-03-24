package com.reactive.graphql.repository;

import com.reactive.graphql.model.Item;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class ItemRepository implements IItemRepository {
    private final List<Item> items = new ArrayList<>(Arrays.asList(
            new Item(1L, "Item 1", "Description 1"),
            new Item(2L, "Item 2", "Description 2"),
            new Item(3L, "Item 3", "Description 3"),
            new Item(4L, "Item 4", "Description 4"),
            new Item(5L, "Item 5", "Description 5"),
            new Item(6L, "Item 6", "Description 6"),
            new Item(7L, "Item 7", "Description 7"),
            new Item(8L, "Item 8", "Description 8"),
            new Item(9L, "Item 9", "Description 9"),
            new Item(10L, "Item 10", "Description 10")
    ));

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
