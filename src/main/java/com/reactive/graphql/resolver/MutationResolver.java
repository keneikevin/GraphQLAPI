package com.reactive.graphql.resolver;

import com.reactive.graphql.model.Item;
import com.reactive.graphql.repository.IItemRepository;
import graphql.kickstart.tools.GraphQLMutationResolver;
import graphql.schema.DataFetcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class MutationResolver implements GraphQLMutationResolver {
    private final IItemRepository iItemRepository;

    @Autowired
    public MutationResolver(IItemRepository iItemRepository) {
        this.iItemRepository = iItemRepository;
    }

    public DataFetcher<UUID> createDataFetcher() {
        return environment -> {
            System.out.println("SAVE");
            Map<String, Object> arguments = environment.getArguments();
            Item newItem = this.mapToData(arguments);
            Map<String, Object> itemData = (Map<String, Object>) arguments.get("item");
            System.out.println(itemData);

            this.iItemRepository.save(newItem)
                    .onErrorResume(error -> Mono.empty())
                    .subscribe(item -> System.out.println("Received item: " + item),
                            error -> System.err.println("An error occurred: " + error.getMessage()),
                            () -> System.out.println("Subscription completed successfully"));
            return UUID.randomUUID();
        };
    }

    public DataFetcher<Boolean> updateDataFetcher() {
        return environment -> {
            System.out.println("UPDATE");
            Map<String, Object> arguments = environment.getArguments();
            Item updateItem = this.mapToData(arguments);

            this.iItemRepository.update(updateItem)
                    .onErrorResume(error -> Mono.empty())
                    .subscribe(item -> System.out.println("Received item: " + item),
                            error -> System.err.println("An error occurred: " + error.getMessage()),
                            () -> System.out.println("Subscription completed successfully"));;
            return true;
        };
    }

    public DataFetcher<Boolean> deleteDataFetcher() {
        return environment -> {
            System.out.println("DELETE");
            Long id = this.getLong(environment.getArgument("id").toString());

            this.iItemRepository.delete(id)
                    .onErrorResume(error -> Mono.empty())
                    .subscribe();
            return true;
        };
    }

    private Item mapToData(Map<String, Object> arguments) {
        Map<String, Object> data = (Map<String, Object>) arguments.get("item");

        Optional<Long> idOptional = Optional.ofNullable(this.getLong(data, "id"));
        Optional<String> titleOptional = Optional.ofNullable(this.getString(data, "title"));
        Optional<String> descriptionOptional = Optional.ofNullable(this.getString(data, "description"));

        return new Item(
                idOptional.orElse(null),
                titleOptional.orElse(null),
                descriptionOptional.orElse(null)
        );
    }

    private String getString(Map<String, Object> map, String key) {
        return (String) map.get(key);
    }

    private LocalDate parseDate(String date) {
        return Optional.ofNullable(date)
                .filter(s -> !s.isEmpty())  // Filter out empty strings
                .map(LocalDate::parse)      // Map valid non-empty strings to LocalDate
                .orElse(null);
    }

    private Long getLong(Map<String, Object> map, String key) {
        return Optional.ofNullable(map.get(key))
                .filter(value -> value instanceof String)  // Check if the value is a String
                .map(Object::toString)                    // Convert the value to String
                .filter(s -> !s.isEmpty())                // Filter out empty strings
                .map(Long::parseLong)                     // Map valid non-empty strings to Long
                .orElse(null);
    }

    private Long getLong(String value) {
        return Optional.ofNullable(value)
                .filter(s -> !s.isEmpty())  // Filter out empty strings
                .map(Long::parseLong)       // Map valid non-empty strings to Long
                .orElse(null);               // Return null if the string is null or empty
    }
}
