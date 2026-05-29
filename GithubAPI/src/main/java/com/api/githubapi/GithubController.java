package com.api.githubapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/github")
class GithubController {

    private final GithubService githubService;

    GithubController(GithubService githubService) {
        this.githubService = githubService;
    }

    @GetMapping(value = "/users/{username}/repositories", produces = "application/json")
    List<RepositoryInfo> getUserRepositories(@PathVariable String username) {
        return githubService.getUserNonForkRepositories(username);
    }
}
