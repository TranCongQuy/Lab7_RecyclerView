package com.example.lab7_recyclerview;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button fabAdd;
    DatabaseHandler db;
    List<Student> studentList;
    StudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        db = new DatabaseHandler(this);
        studentList = new ArrayList<>();

        // Yêu cầu: Sử dụng RecyclerView với LinearLayoutManager
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StudentAdapter(studentList, new StudentAdapter.OnItemClickListener() {
            @Override
            public void onEdit(Student student) {
                showStudentDialog(student); // Mở form Sửa
            }

            @Override
            public void onDelete(Student student) {
                // Hiển thị cảnh báo Xóa
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Xóa sinh viên")
                        .setMessage("Bạn chắc chắn muốn xóa: " + student.getName() + "?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            db.deleteStudent(student.getId());
                            Toast.makeText(MainActivity.this, "Đã xóa", Toast.LENGTH_SHORT).show();
                            loadData();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        recyclerView.setAdapter(adapter);

        // Tải 10 sinh viên có sẵn lên màn hình
        loadData();

        // Bấm nút nổi để Thêm mới
        fabAdd.setOnClickListener(v -> showStudentDialog(null));
    }

    private void loadData() {
        studentList.clear();
        studentList.addAll(db.getAllStudents());
        adapter.notifyDataSetChanged();
    }

    private void showStudentDialog(Student student) {
        Dialog dialog = new Dialog(this);
        // Lưu ý: Dùng lại layout_dialog_student.xml (gồm edtName, edtEmail, btnCancel, btnSave)
        View view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_student, null);
        dialog.setContentView(view);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        EditText edtName = view.findViewById(R.id.edtDialogName);
        EditText edtEmail = view.findViewById(R.id.edtDialogAddress);
        edtEmail.setHint("Email sinh viên");

        Button btnCancel = view.findViewById(R.id.btnDialogCancel);
        Button btnSave = view.findViewById(R.id.btnDialogSave);

        // Nếu là cập nhật -> đổ dữ liệu lên form
        if (student != null) {
            edtName.setText(student.getName());
            edtEmail.setText(student.getEmail());
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (student == null) {
                db.addStudent(new Student(name, email));
                Toast.makeText(this, "Đã thêm thành công", Toast.LENGTH_SHORT).show();
            } else {
                student.setName(name); // Chỉ cập nhật dữ liệu vào object hiện tại
                db.updateStudent(new Student(student.getId(), name, email));
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
            }
            loadData();
            dialog.dismiss();
        });
        dialog.show();
    }
}