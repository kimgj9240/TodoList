package com.example.todolist.api;

import com.example.todolist.model.Todo;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface TodoApiService {
    
    // 모든 할일 항목 가져오기
    @GET("api/todos")
    Call<List<Todo>> getAllTodos();
    
    // 새 할일 항목 생성
    @POST("api/todos")
    Call<Todo> createTodo(@Body Todo todo);
    
    // 특정 id 할일 수정
    @PUT("api/todos/{id}")
    Call<Todo> updateTodo(@Path("id") Long id, @Body Todo todo);
    
    // 특정 id 할일 삭제
    @DELETE("api/todos/{id}")
    Call<Void> deleteTodo(@Path("id") Long id);
    
    
}
