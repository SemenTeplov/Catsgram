package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.Post;
import ru.yandex.practicum.catsgram.util.SortOrder;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService {
    private final Map<Long, Post> posts;
    private final UserService userService;

    public PostService(UserService userService) {
        this.posts = new HashMap<>();
        this.userService = userService;
    }

    public Collection<Post> findAll(Integer from, Integer size, String order) {
        List<Post> tmpCollection = new ArrayList<>(posts.values());

        if (Objects.equals(SortOrder.from(order), SortOrder.ASCENDING)) {
            tmpCollection.sort((a, b) -> a.getPostDate().compareTo(b.getPostDate()));
        } else if (Objects.equals(SortOrder.from(order), SortOrder.DESCENDING)) {
            tmpCollection.sort((a, b) -> b.getPostDate().compareTo(a.getPostDate()));
        }

        return tmpCollection.stream().skip(from).limit(size).collect(Collectors.toSet());
    }

    public Optional<Post> findById(long postId) {
        return Optional.of(posts.get(postId));
    }

    public Post create(@RequestBody Post post) {
        if (post.getDescription() == null || post.getDescription().isBlank()) {
            throw new ConditionsNotMetException("Описание не может быть пустым");
        }

        if (userService.findUserById(post.getAuthorId()).isEmpty()) {
            throw new ConditionsNotMetException("«Автор с id = " + post.getAuthorId() + " не найден»");
        }

        post.setId(getNextId());
        post.setPostDate(Instant.now());
        posts.put(post.getId(), post);

        return post;
    }

    public Post update(@RequestBody Post newPost) {
        if (newPost.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }

        if (posts.containsKey(newPost.getId()))  {
            Post oldPost = posts.get(newPost.getId());

            if (newPost.getDescription() == null || newPost.getDescription().isBlank()) {
                throw new ConditionsNotMetException("Описание не может быть пустым");
            }

            oldPost.setDescription(newPost.getDescription());

            return oldPost;
        }

        throw new NotFoundException("Пост с id = " + newPost.getId() + " не найден");
    }

    private long getNextId() {

        return posts.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
    }
}
