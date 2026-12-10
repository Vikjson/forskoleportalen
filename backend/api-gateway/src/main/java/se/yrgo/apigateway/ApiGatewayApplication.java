package se.yrgo.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r
                        .path("/api/auth/**", "/api/users/**", "/api/classes/**", "/api/children/**")
                        .uri("lb://user-service"))
                .route("schedule-service", r -> r
                        .path("/api/schedules/**", "/api/attendance/**", "/api/absences/**")
                        .uri("lb://schedule-service"))
                .route("communication-service", r -> r
                        .path("/api/announcements/**", "/api/groups/**", "/api/blog/**", "/api/notifications/**")
                        .uri("lb://communication-service"))
                .build();
    }
}
