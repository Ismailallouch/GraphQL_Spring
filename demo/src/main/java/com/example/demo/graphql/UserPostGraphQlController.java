package com.example.demo.graphql;

import com.example.demo.model.Post;
import com.example.demo.model.User;
import com.example.demo.repository.PostRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
public class UserPostGraphQlController {

    private final UserRepository userRepository;
    private final PostRepository postRepository;

    public UserPostGraphQlController(UserRepository userRepository, PostRepository postRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    @QueryMapping
    public List<User> users() {
        return userRepository.findAll();
    }

    @QueryMapping
    public User userById(@Argument Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Post> posts() {
        return postRepository.findAll();
    }

    @QueryMapping
    public Post postById(@Argument Long id) {
        return postRepository.findById(id).orElse(null);
    }

    @MutationMapping
    public User createUser(@Argument String name, @Argument String email) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        return userRepository.save(user);
    }

    @MutationMapping
    public Post createPost(@Argument String title, @Argument String content, @Argument Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable: " + authorId));

        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author);
        return postRepository.save(post);
    }

    @MutationMapping
    @Transactional
    public boolean deleteUser(@Argument Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }

    @MutationMapping
    public boolean deletePost(@Argument Long id) {
        if (!postRepository.existsById(id)) {
            return false;
        }
        postRepository.deleteById(id);
        return true;
    }

    @SchemaMapping(typeName = "User", field = "posts")
    public List<Post> posts(User user) {
        return postRepository.findByAuthorId(user.getId());
    }

    @SchemaMapping(typeName = "Post", field = "author")
    public User author(Post post) {
        return userRepository.findById(post.getAuthor().getId()).orElse(null);
    }
}
