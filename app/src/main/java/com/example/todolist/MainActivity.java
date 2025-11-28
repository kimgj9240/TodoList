package com.example.todolist;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.adapter.TodoListAdapter;
import com.example.todolist.api.RetrofitClient;
import com.example.todolist.api.TodoApiService;
import com.example.todolist.model.Todo;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TodoListAdapter adapter;
    private List<Todo> todoList = new ArrayList<>();
    private TodoApiService todoApiService;
    private FloatingActionButton fabAddTodo;
    private SwitchCompat switchShowIncompleted;

    private static final String TAG = "MainActivity"; // 로그 태그

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EdgeToEdge.enable(this);
        setTitle("일정 관리");

        recyclerView = findViewById(R.id.recyclerViewTodos);
        fabAddTodo = findViewById(R.id.fabAddTodo);
        switchShowIncompleted = findViewById(R.id.switchShowIncompleted);
        todoApiService = RetrofitClient.getApiService(); // Retrofit 서비스 초기화
        adapter = new TodoListAdapter(new ArrayList<>());

        setupRecyclerView(); // RecyclerView 설정
        fetchTodos(); // 할일 목록 가져오기

        fabAddTodo.setOnClickListener(v -> showAddTodoDialog()); // 추가 버튼 클릭 이벤트


        switchShowIncompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            filterAndDisplayTodos(isChecked);
        });
    }

    private void setupRecyclerView() {
        adapter = new TodoListAdapter(todoList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // 아이템 클릭 시 다이얼로그 띄우기
        adapter.setOnItemClickListener(todo -> showEditDeleteTodoDialog(todo));
    }


    // 모든 할일 가져오기
    private void fetchTodos() {
        todoApiService.getAllTodos().enqueue(new Callback<List<Todo>>() {
            @Override
            public void onResponse(Call<List<Todo>> call, Response<List<Todo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    todoList = response.body(); // 새로운 목록으로 업데이트
                    adapter.setTodos(todoList); // 어댑터에 데이터 설정 및 새로고침
                    Log.d(TAG, "Todos fetched: " + todoList.size());
                } else {
                    Log.e(TAG, "Failed to fetch todos: " + response.code());
                    Toast.makeText(MainActivity.this, "할 일 목록을 가져오지 못했습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Todo>> call, Throwable t) {
                Log.e(TAG, "API call failed: " + t.getMessage(), t);
                Toast.makeText(MainActivity.this, "네트워크 오류: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 새로운 할일 추가 다이얼로그 표시
    private void showAddTodoDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("새로운 할 일 추가");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText inputTitle = new EditText(this);
        inputTitle.setHint("제목");
        layout.addView(inputTitle);

        final EditText inputDescription = new EditText(this);
        inputDescription.setHint("설명 (선택 사항)");
        layout.addView(inputDescription);

        builder.setView(layout);

        builder.setPositiveButton("추가", (dialog, which) -> {
            String title = inputTitle.getText().toString().trim();
            String description = inputDescription.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(MainActivity.this, "제목은 필수입니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 새 할일은 미완료 상태로 시작
            Todo newTodo = new Todo(title, description, false);
            createTodo(newTodo);
        });
        builder.setNegativeButton("취소", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void filterAndDisplayTodos(boolean switchShowIncomplete){
        List<Todo> filteredList;
        if(switchShowIncomplete){
            filteredList = todoList.stream()
                    .filter(todo -> !todo.isCompleted())
                    .collect(Collectors.toList());
        } else {
            filteredList = new ArrayList<>(todoList);
        }
        adapter.setTodos(filteredList);
    }

    // 할일 생성 API 호출
    private void createTodo(Todo todo) {
        todoApiService.createTodo(todo).enqueue(new Callback<Todo>() {

            @Override
            public void onResponse(Call<Todo> call, Response<Todo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(MainActivity.this, "할 일이 추가되었습니다.", Toast.LENGTH_SHORT).show();
                    fetchTodos(); // 목록 새로고침
                } else {
                    Log.e(TAG, "Failed to create Todo : " + response.code());
                    Toast.makeText(MainActivity.this, "할 일 추가에 실패했습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Todo> call, Throwable t) {
                Log.e(TAG, "Create todo API call failed: " + t.getMessage(), t);
                Toast.makeText(MainActivity.this, "네트워크 오류: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditDeleteTodoDialog(Todo todo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("할 일 편집/삭제");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText inputTitle = new EditText(this);
        inputTitle.setHint("제목");
        inputTitle.setText(todo.getTitle());
        layout.addView(inputTitle);

        final EditText inputDescription = new EditText(this);
        inputDescription.setHint("설명(선택 사항)");
        inputDescription.setText(todo.getDescription());
        layout.addView(inputDescription);

        builder.setView(layout);

        builder.setPositiveButton("수정", (dialog, which) -> {
            String newTitle = inputTitle.getText().toString().trim();
            String newDescription = inputDescription.getText().toString().trim();

            if (newTitle.isEmpty()) {
                Toast.makeText(MainActivity.this, "제목은 필수입니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 기존 객체 업데이트
            todo.setTitle(newTitle);
            todo.setDescription(newDescription);
            updateTodo(todo);
        });
        builder.setNeutralButton("진행 상태 변경", (dialog, which) -> {
            todo.setCompleted(!todo.isCompleted()); //완료 상태 토글
            updateTodo(todo);
        });
        builder.setNegativeButton("삭제", (dialog, which) -> confirmDeleteTodo(todo));
        builder.show();
    }

    private void updateTodo(Todo todo) {
        todoApiService.updateTodo(todo.getId(), todo).enqueue(new Callback<Todo>() {
            @Override
            public void onResponse(Call<Todo> call, Response<Todo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(MainActivity.this, "할 일이 업데이트되었습니다.", Toast.LENGTH_SHORT).show();
                    fetchTodos(); // 목록 새로고침
                } else {
                    Log.e(TAG, "Failed to update todo: " + response.code());
                    Toast.makeText(MainActivity.this, "할 일 업데이트에 실패했습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Todo> call, Throwable t) {
                Log.e(TAG, "Update todo API call failed: " + t.getMessage(), t);
                Toast.makeText(MainActivity.this, "네트워크 오류: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 항목 삭제 확인 다이얼로그
    private void confirmDeleteTodo(Todo todo) {
        new AlertDialog.Builder(this)
                .setTitle("할 일 삭제")
                .setMessage("정말 '" + todo.getTitle() + "' 항목을 삭제하시겠습니까?")
                .setPositiveButton("삭제", (dialog, which) -> deleteTodo(todo.getId()))
                .setNegativeButton("취소", null)
                .show();
    }


    private void deleteTodo(Long id){
        todoApiService.deleteTodo(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()){
                    Toast.makeText(MainActivity.this, "할 일이 삭제되었습니다.", Toast.LENGTH_SHORT).show();
                    fetchTodos();
                } else {
                    Log.e(TAG,"Failed to delete todo: " + response.code());
                    Toast.makeText(MainActivity.this, "할 일 삭제에 실패했습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG,"Delete todo API call failed: " + t.getMessage(), t);
                Toast.makeText(MainActivity.this, "네트워크 오류: " +  t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}