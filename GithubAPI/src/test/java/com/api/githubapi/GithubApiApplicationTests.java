package com.api.githubapi;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GithubApiApplicationTests {

    static WireMockServer wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @BeforeAll
    static void setup() {
        wireMockServer.start();
    }

    @AfterAll
    static void teardown() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", wireMockServer::baseUrl);
    }

    @BeforeEach
    void resetWireMock() {
        wireMockServer.resetAll();
        restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void shouldReturnUserNonForkRepositoriesWithBranches() {
        // given
        String username = "testuser";
        
        wireMockServer.stubFor(get(urlPathEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "name": "repo-1",
                                    "owner": { "login": "testuser" },
                                    "fork": false
                                  },
                                  {
                                    "name": "repo-forked",
                                    "owner": { "login": "testuser" },
                                    "fork": true
                                  }
                                ]
                                """)));

        wireMockServer.stubFor(get(urlPathEqualTo("/repos/testuser/repo-1/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "name": "main",
                                    "commit": { "sha": "sha123" }
                                  }
                                ]
                                """)));

        // when
        ResponseEntity<List<RepositoryInfo>> response = restClient.get()
                .uri("/api/github/users/{username}/repositories", username)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<List<RepositoryInfo>>() {});

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<RepositoryInfo> repos = response.getBody();
        assertThat(repos).hasSize(1);
        assertThat(repos.get(0).repositoryName()).isEqualTo("repo-1");
        assertThat(repos.get(0).ownerLogin()).isEqualTo("testuser");
        assertThat(repos.get(0).branches()).hasSize(1);
        assertThat(repos.get(0).branches().get(0).name()).isEqualTo("main");
        assertThat(repos.get(0).branches().get(0).lastCommitSha()).isEqualTo("sha123");
    }

    @Test
    void shouldReturn404WhenUserNotFound() {
        // given
        String username = "notfounduser";
        
        wireMockServer.stubFor(get(urlPathEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "message": "Not Found"
                                }
                                """)));

        // when
        HttpClientErrorException exception = catchThrowableOfType(() -> 
                restClient.get()
                        .uri("/api/github/users/{username}/repositories", username)
                        .retrieve()
                        .toBodilessEntity(), 
                HttpClientErrorException.class);

        // then
        assertThat(exception).isNotNull();
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(exception.getResponseBodyAsString()).contains("User not found on GitHub");
    }
}
