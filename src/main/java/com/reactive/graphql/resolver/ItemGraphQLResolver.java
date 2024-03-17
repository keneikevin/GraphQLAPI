package com.reactive.graphql.resolver;


import com.reactive.graphql.model.Item;
import com.reactive.graphql.repository.IItemRepository;
import graphql.kickstart.tools.GraphQLQueryResolver;
import graphql.schema.DataFetcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ItemGraphQLResolver implements GraphQLQueryResolver {
    private final IItemRepository iItemRepository;

    @Autowired
    public ItemGraphQLResolver(IItemRepository iItemRepository) {
        this.iItemRepository = iItemRepository;
    }

    public DataFetcher<List<Item>> getAllItemsDataFetcher() {
        return environment -> {
            System.out.println("ITEM");
            List<Item> itemList = this.iItemRepository.findAll().toStream().collect(Collectors.toList());

            return itemList;
        };
    }
//    public DataFetcher<Mono<Book>> getBookByIdDataFetcher() {
//        return environment -> {
//            String id = environment.getArgument("id");
//            return books
//                    .filter(book -> book.getId().equals(id))
//                    .next();
//        };
//    }
//
//    public DataFetcher<Flux<Book>> getBooksByAuthorDataFetcher() {
//        return environment -> {
//            String author = environment.getArgument("author");
//            return books
//                    .filter(book -> book.getAuthor().equals(author));
//        };
//    }
}

