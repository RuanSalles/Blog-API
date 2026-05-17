package com.ruansales.Blog.service;

import com.ruansales.Blog.dto.post.CreatePostRequest;
import com.ruansales.Blog.dto.post.PostDTO;
import com.ruansales.Blog.entity.Post;
import com.ruansales.Blog.exception.ResourceNotFoundException;
import com.ruansales.Blog.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<PostDTO> getAllPosts() {
        return postRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PostDTO getPostById(Long id) {
        return postRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
    }

    public PostDTO createPost(CreatePostRequest request) {
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        return toDTO(postRepository.save(post));
    }

    public PostDTO updatePost(Long id, CreatePostRequest request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());

        return toDTO(postRepository.save(post));
    }

    public void deletePost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new ResourceNotFoundException("Post not found with id: " + id);
        }
        postRepository.deleteById(id);
    }

    private PostDTO toDTO(Post post) {
        return new PostDTO(post.getId(), post.getTitle(), post.getContent());
    }
}
