package com.example.todolist.adapter;

import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.model.Todo;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public class TodoListAdapter extends RecyclerView.Adapter<TodoListAdapter.TodoViewHolder> {
    private List<Todo> todoList;
    private OnItemClickListener listener;

    public interface OnItemClickListener{
        void onItemClick(Todo todo);
    }

    public void setOnItemClickListener(OnItemClickListener listener){
        this.listener = listener;
    }

    public TodoListAdapter(List<Todo> todoList){
        this.todoList = todoList;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        Todo currentTodo = todoList.get(position);

        holder.textViewTitle.setText(currentTodo.getTitle());
        holder.textViewDescription.setText(currentTodo.getDescription());

        // 할일 상태에 따른 텍스트 변경
        if(currentTodo.isCompleted()){
            holder.textViewStatus.setText("상태 : 완료");
            holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            holder.textViewStatus.setText("상태 : 미완료");
            holder.textViewStatus.setTextColor(Color.parseColor("#FFC107"));
        }

        // 날짜 형식 변환 ex)25.11.26 15:39
        String strOriginDateTime = currentTodo.getCreatedAt();
        String formattedDate;

        try{
            LocalDateTime dateTime = LocalDateTime.parse(strOriginDateTime);

            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yy.MM.dd HH:mm");
            formattedDate = dateTime.format(outputFormatter);

            holder.textViewCreatedAt.setText(formattedDate);
        } catch (DateTimeParseException e){
            holder.textViewCreatedAt.setText(strOriginDateTime);
        }

        // 아이템 클릭 이벤트
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentTodo);
            }
        });
    }

    @Override
    public int getItemCount() {
        return todoList != null ? todoList.size() : 0;
    }

    //데이터 업데이트 메소드
    public void setTodos(List<Todo> newTodos){
        this.todoList = newTodos;
        if (this.todoList != null){
            notifyDataSetChanged();
        }
    }

    static class TodoViewHolder extends RecyclerView.ViewHolder{
        TextView textViewTitle;
        TextView textViewDescription;
        TextView textViewStatus;
        TextView textViewCreatedAt;

        public TodoViewHolder(@NonNull View itemView){
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewDescription = itemView.findViewById(R.id.textViewDescription);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            textViewCreatedAt = itemView.findViewById(R.id.textViewCreatedAt);
        }
    }
}
