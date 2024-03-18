package com.reactive.graphql.resolver;

import com.reactive.graphql.model.Item;
import com.reactive.graphql.repository.IItemRepository;
import graphql.kickstart.tools.GraphQLQueryResolver;
import graphql.schema.DataFetcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GraphQLResolver implements GraphQLQueryResolver {
    private final IItemRepository iItemRepository;

    @Autowired
    public GraphQLResolver(IItemRepository iItemRepository) {
        this.iItemRepository = iItemRepository;
    }

    public DataFetcher<List<Item>> getAllItemsDataFetcher() {
        return environment -> {
            System.out.println("ITEMS");
            List<Item> items = new ArrayList<>();
            this.iItemRepository.findAll()
                    .collectList()
                    .doOnSuccess(items::addAll)  // Add emitted list of items to the 'items' list
                    .subscribe();

            return items;
        };
    }

    public DataFetcher<Item> getItemByIdDataFetcher() {
        return environment -> {
            String id = environment.getArgument("id");
            System.out.println("ITEM: " + id);
            return this.iItemRepository.findById(Long.valueOf(id)).toFuture().join();
        };
    }
}

