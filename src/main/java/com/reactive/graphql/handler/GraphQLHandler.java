package com.reactive.graphql.handler;

import com.reactive.graphql.model.Item;
import graphql.ExecutionInput;
import graphql.GraphQL;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
@Log4j2
public class GraphQLHandler {
    private final GraphQL graphQL;

    @Autowired
    public GraphQLHandler(@Qualifier(value = "graphQLBean") GraphQL graphQL) {
        this.graphQL = graphQL;
    }

    public Mono<ServerResponse> execute(ServerRequest request) {
        return request.bodyToMono(Map.class)
                .flatMap(body -> {
                    String query = (String) body.get("query");
                    return this.executeGraphQL(query)
                            .flatMap(response -> ServerResponse.ok()
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .body(response, Object.class));
                })
                .onErrorResume(IOException.class, e ->
                        Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error occurred: " + e.getMessage())))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    private Mono<Object> executeGraphQL(String query) {
        System.out.println("GRAPHQL QUERY: " + query);
//        return Mono.fromCompletionStage(this.graphQL.executeAsync(ExecutionInput.newExecutionInput()
//                        .query(query)
//                        .build()))
//                .map(executionResult -> Mono.just(executionResult.toSpecification().get("data")));
        return Mono.fromCallable(() -> this.graphQL.execute(ExecutionInput.newExecutionInput()
                        .query(query)
                        .build()))
                .map(executionResult -> Mono.justOrEmpty(executionResult.toSpecification().get("data")));
    }
}
