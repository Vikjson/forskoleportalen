package se.yrgo.communicationservice.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.communicationservice.dto.ChildDto;
import se.yrgo.communicationservice.security.CurrentUser;

import java.util.List;


@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(RestClient.Builder loadBalancedBuilder) {
        this.restClient = loadBalancedBuilder.baseUrl("http://user-service").build();
    }

    /** Alla barn till den inloggade användaren. */
    public List<ChildDto> getMyChildren() {
        try {
            return restClient.get()
                    .uri("/api/children")
                    .header(HttpHeaders.COOKIE, CurrentUser.cookieHeader())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service svarar inte");
        }
    }

    /**
     * Hämtar ett barn. user-service kontrollerar att den inloggade får se barnet
     * och svarar 403 om inte, eller 404 om barnet inte finns.
     */
    public ChildDto getChild(Long childId) {
        try {
            return restClient.get()
                    .uri("/api/children/{id}", childId)
                    .header(HttpHeaders.COOKIE, CurrentUser.cookieHeader())
                    .retrieve()
                    .body(ChildDto.class);
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), "Du har inte behörighet att se information om det här barnet.");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service svarar inte");
        }
    }

    @Configuration
    static class Config {
        @Bean
        @LoadBalanced
        RestClient.Builder loadBalancedRestClientBuilder() {
            return RestClient.builder();
        }
    }
}