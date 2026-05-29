package com.api.githubapi;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
class GithubService {

    private final GithubClient githubClient;

    GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<RepositoryInfo> getUserNonForkRepositories(String username) {
        List<GithubRepositoryDto> repositories = githubClient.getUserRepositories(username);
        if (repositories == null) {
            return List.of();
        }

        return repositories.stream()
                .filter(repo -> !repo.fork())
                .map(repo -> {
                    List<GithubBranchDto> branchDtos = githubClient.getRepositoryBranches(repo.owner().login(), repo.name());
                    List<BranchInfo> branches = branchDtos == null ? List.of() : branchDtos.stream()
                            .map(branch -> new BranchInfo(branch.name(), branch.commit().sha()))
                            .toList();
                    return new RepositoryInfo(repo.name(), repo.owner().login(), branches);
                })
                .toList();
    }
}
