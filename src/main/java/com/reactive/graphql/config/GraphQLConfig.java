package com.reactive.graphql.config;

import com.iclock.attendance.resolver.BookGraphQLResolver;
import com.iclock.attendance.resolver.EmployeeMutationResolver;
import com.iclock.attendance.resolver.EmployeeQueryResolver;
import com.reactive.graphql.resolver.ItemGraphQLResolver;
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

import java.io.File;
import java.io.IOException;

@Configuration
public class GraphQLConfig {
    private final ItemGraphQLResolver itemResolver;

    @Autowired
    public GraphQLConfig(ItemGraphQLResolver itemResolver) {
        this.itemResolver = itemResolver;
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
                        .dataFetcher("books", this.itemResolver.getAllItemsDataFetcher())
                )
                .type("Mutation", builder -> builder
                                .dataFetcher("createEmployee", this.employeeMutationResolver.createEmployeeDataFetcher())
                                .dataFetcher("updateEmployee", this.employeeMutationResolver.updateEmployeeDataFetcher())
                                .dataFetcher("deleteEmployee", this.employeeMutationResolver.deleteEmployeeDataFetcher())
                        // Add more mutation resolvers as needed
                )
                .build();
    }
}
