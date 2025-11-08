package org.opendigitalacademy.todoapi;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.lang.reflect.Type;
import java.util.List;

@Service
public class TraditionalDotoService {
    private final RestClient restClient;
    public TraditionalDotoService(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://jsonplaceholder.typicode.com").build();
    }

    public List<Todo> getAllTodos(){
        return this.restClient
                .get()
                .uri("/todos")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Todo>>(){});
    }

    public Todo getOneTodo(Long id){
        return this.restClient
                .get()
                .uri("/todos/{id}",id)
                .retrieve()
                .body(Todo.class);
    }

    public List<Todo> getTodosByUserId(Long userId){
        return this.restClient
                .get()
                .uri("/todos?userId={userId}", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Todo>>() {});
    }

    public Todo createTodo(Todo todo){
        return this.restClient
                .post()
                .uri("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .body(todo)
                .retrieve()
                .body(Todo.class);
    }

    public Todo updateTodo(Long id, Todo todo){
        return this.restClient
                .put()
                .uri("/todos/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(todo)
                .retrieve()
                .body(Todo.class);
    }

    public void deleteTodo(Long id){
        this.restClient
                .delete()
                .uri("/todos/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
