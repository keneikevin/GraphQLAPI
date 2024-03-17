package com.reactive.graphql.config;

import com.iclock.attendance.handler.GraphQLHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
@EnableWebFlux
public class RouteConfig {

    @Bean
    RouterFunction<ServerResponse> routes(GraphQLHandler handler) {

        return route(POST("employee").and(accept(MediaType.APPLICATION_JSON)), handler::execute);
//                .andRoute(POST("search").and(accept(MediaType.APPLICATION_JSON)), handler::execute);
//                .andRoute(GET(ApiConstant.FIND_BY_ID).and(accept(MediaType.APPLICATION_JSON)), handler::findById)
//                .andRoute(GET(ApiConstant.SEARCH).and(accept(MediaType.APPLICATION_JSON)), handler::search);
    }
}
