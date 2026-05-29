package com.api.githubapi;

record GithubRepositoryDto(String name, OwnerDto owner, boolean fork) {}
record OwnerDto(String login) {}
record GithubBranchDto(String name, CommitDto commit) {}
record CommitDto(String sha) {}
