package com.example.demo;

import com.example.demo.repository.PostRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester;
import org.springframework.graphql.test.tester.GraphQlTester;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GraphQlApiTests {

  private GraphQlTester graphQlTester;

  @Autowired
  private ExecutionGraphQlService executionGraphQlService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void cleanDatabase() {
      graphQlTester = ExecutionGraphQlServiceTester.create(executionGraphQlService);
        postRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateUserAndFetchById() {
        String mutation = """
                mutation($name: String!, $email: String!) {
                  createUser(name: $name, email: $email) {
                    id
                    name
                    email
                  }
                }
                """;

        String createdUserId = graphQlTester.document(mutation)
                .variable("name", "Alice")
                .variable("email", "alice@example.com")
                .execute()
                .path("createUser.id")
                .entity(String.class)
                .get();

        assertNotNull(createdUserId);

        String query = """
                query($id: ID!) {
                  userById(id: $id) {
                    id
                    name
                    email
                  }
                }
                """;

        graphQlTester.document(query)
                .variable("id", createdUserId)
                .execute()
                .path("userById.name")
                .entity(String.class)
                .satisfies(name -> assertEquals("Alice", name));
    }

    @Test
    void shouldCreatePostAndResolveAuthorAndPostsRelation() {
        String createUserMutation = """
                mutation {
                  createUser(name: "Bob", email: "bob@example.com") {
                    id
                  }
                }
                """;

        String userId = graphQlTester.document(createUserMutation)
                .execute()
                .path("createUser.id")
                .entity(String.class)
                .get();

        String createPostMutation = """
                mutation($title: String!, $content: String!, $authorId: ID!) {
                  createPost(title: $title, content: $content, authorId: $authorId) {
                    id
                    title
                    author {
                      id
                      name
                    }
                  }
                }
                """;

        graphQlTester.document(createPostMutation)
                .variable("title", "Mon premier post")
                .variable("content", "Contenu GraphQL")
                .variable("authorId", userId)
                .execute()
                .path("createPost.author.name")
                .entity(String.class)
                .satisfies(authorName -> assertEquals("Bob", authorName));

        String usersQuery = """
                query {
                  users {
                    name
                    posts {
                      title
                      content
                    }
                  }
                }
                """;

        graphQlTester.document(usersQuery)
                .execute()
                .path("users[0].posts[0].title")
                .entity(String.class)
                .satisfies(title -> assertEquals("Mon premier post", title));
    }
}
