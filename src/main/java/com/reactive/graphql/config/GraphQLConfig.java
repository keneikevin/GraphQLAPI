package com.reactive.graphql.config;

import com.reactive.graphql.model.Item;
import com.reactive.graphql.resolver.GraphQLResolver;
import com.reactive.graphql.resolver.MutationResolver;
import graphql.GraphQL;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import reactor.core.publisher.Flux;

import java.io.File;
import java.io.IOException;

@Configuration
public class GraphQLConfig {
    private final GraphQLResolver itemResolver;
    private final MutationResolver mutationResolver;

    @Autowired
    public GraphQLConfig(GraphQLResolver itemResolver,
                         MutationResolver mutationResolver) {
        this.itemResolver = itemResolver;
        this.mutationResolver = mutationResolver;
    }

    @Bean(name = "graphQLBean")
    public GraphQL graphQL(@Qualifier("runtimeWiring") RuntimeWiring runtimeWiring) throws IOException {
        SchemaParser schemaParser = new SchemaParser();
        TypeDefinitionRegistry typeDefinitionRegistry = new TypeDefinitionRegistry();

        // Load the GraphQL schema from the schema.graphqls file
        String schemaFile = new ClassPathResource("graphql/schema.graphqls").getFile().getAbsolutePath();
        typeDefinitionRegistry.merge(schemaParser.parse(new File(schemaFile)));

        SchemaGenerator schemaGenerator = new SchemaGenerator();
        GraphQLSchema graphQLSchema = schemaGenerator.makeExecutableSchema(
                typeDefinitionRegistry, runtimeWiring
        );

        return GraphQL.newGraphQL(graphQLSchema).build();
    }

    @Bean(name = "runtimeWiring")
    RuntimeWiring runtimeWiring() {
        return RuntimeWiring.newRuntimeWiring()
                .type("Query", builder -> builder
                                .dataFetcher("findAll", this.itemResolver.getAllItemsDataFetcher())
                                .dataFetcher("findById", this.itemResolver.getItemByIdDataFetcher())
                        // Add more mutation resolvers as needed
                )
                .type("Mutation", builder -> builder
                                .dataFetcher("create", this.mutationResolver.createDataFetcher())
                                .dataFetcher("update", this.mutationResolver.updateDataFetcher())
                                .dataFetcher("delete", this.mutationResolver.deleteDataFetcher())
                        // Add more mutation resolvers as needed
                )
                .build();
    }
}
