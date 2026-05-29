# GithubAPI Proxy

This is a Spring Boot application acting as a proxy for the GitHub API. It allows consumers to retrieve a list of a user's repositories (excluding forks) along with their respective branches and last commit SHAs.

## Tech Stack
- Java 25
- Spring Boot 4.0.6
- Gradle - Kotlin DSL

## Endpoints

### 1. Get User Repositories
Returns all non-forked repositories for a specific GitHub user.

**Request:**
`GET /api/github/users/{username}/repositories`

**Successful Response (200 OK):**
```json
[
  {
    "repositoryName": "repo-name",
    "ownerLogin": "username",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "d7a8fbb307d7809469ca9abcb0082e4f8d56af"
      }
    ]
  }
]
```

**Error Response (404 Not Found) - User does not exist:**
```json
{
    "status": 404,
    "message": "User not found on GitHub"
}
```

## How to Run

1. Make sure you have Java 25 installed.
2. Navigate to the `GithubAPI` project directory.
3. Run the application using the Gradle Wrapper:
   ```bash
   ./gradlew bootRun
   ```
The application will start on port `8080`.

## How to Test

Integration tests use `WireMock` to stub the external GitHub API. To run the tests, execute:

```bash
./gradlew test
```
