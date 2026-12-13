
package com.premkumar.studentmanagement;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteConstraintException;
import android.content.ContentValues;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    EditText nameInput, rollInput, emailInput, searchInput;
    LinearLayout recordsLayout;
    StudentDatabase database;

    int navy = Color.rgb(23, 43, 77);
    int blue = Color.rgb(45, 105, 210);
    int background = Color.rgb(243, 246, 251);
    int dark = Color.rgb(35, 48, 65);
    int grey = Color.rgb(110, 125, 145);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        database = new StudentDatabase();

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(18), dp(18), dp(18), dp(25));
        main.setBackgroundColor(background);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(main);

        TextView title = text("Student Management", 25, navy);
        title.setTypeface(null, Typeface.BOLD);
        main.addView(title);

        TextView subtitle = text(
                "Manage your student records easily", 14, grey);
        main.addView(subtitle, margin(0, 4, 0, 20));

        LinearLayout form = card();
        main.addView(form, margin(0, 0, 0, 18));

        TextView formTitle = text("Add New Student", 19, navy);
        formTitle.setTypeface(null, Typeface.BOLD);
        form.addView(formTitle, margin(0, 0, 0, 12));

        nameInput = input("Student full name");
        form.addView(nameInput, margin(0, 5, 0, 8));

        rollInput = input("Roll number");
        form.addView(rollInput, margin(0, 5, 0, 8));

        emailInput = input("Email address");
        form.addView(emailInput, margin(0, 5, 0, 12));

        Button addButton = button(" +  ADD STUDENT", blue);
        form.addView(addButton, margin(0, 5, 0, 0));

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addStudent();
            }
        });

        TextView recordsTitle = text("Student Records", 20, navy);
        recordsTitle.setTypeface(null, Typeface.BOLD);
        main.addView(recordsTitle, margin(0, 0, 0, 10));

        searchInput = input("Search by name, roll number or email");
        main.addView(searchInput, margin(0, 0, 0, 12));

        recordsLayout = new LinearLayout(this);
        recordsLayout.setOrientation(LinearLayout.VERTICAL);
        main.addView(recordsLayout);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                showStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable e) {
            }
        });

        setContentView(scroll);
        showStudents("");
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private LinearLayout.LayoutParams margin(
            int left, int top, int right, int bottom) {

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                        -1, -2);

        p.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return p;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.setBackground(shape(Color.WHITE, 16));
        return box;
    }

    private EditText input(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(dark);
        e.setHintTextColor(grey);
        e.setHint(hint);
        e.setPadding(dp(12), dp(12), dp(12), dp(12));
        e.setBackground(shape(background, 10));
        return e;
    }

    private Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(shape(color, 10));
        return b;
    }

    private void addStudent() {

        String name = nameInput.getText().toString().trim();
        String roll = rollInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();

        if (name.isEmpty() || roll.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            if (database.insertStudent(name, roll, email)) {
                Toast.makeText(this, "Student added successfully",
                        Toast.LENGTH_SHORT).show();

                nameInput.setText("");
                rollInput.setText("");
                emailInput.setText("");

                showStudents("");
            }
        } catch (SQLiteConstraintException ex) {
            Toast.makeText(this, "Roll number already exists",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showStudents(String query) {

        recordsLayout.removeAllViews();

        Cursor cursor = database.searchStudents(query);
        int count = cursor.getCount();

        TextView countText = text(
                "Total students: " + count, 14, grey);
        recordsLayout.addView(countText, margin(2, 0, 0, 10));

        if (count == 0) {
            TextView empty = text(
                    "No student records found.", 15, grey);
            recordsLayout.addView(empty, margin(2, 10, 0, 10));
        }

        while (cursor.moveToNext()) {

            final int id = cursor.getInt(0);
            final String name = cursor.getString(1);
            final String roll = cursor.getString(2);
            final String email = cursor.getString(3);

            LinearLayout record = card();
            recordsLayout.addView(record, margin(0, 0, 0, 12));

            TextView studentName = text(name, 18, navy);
            studentName.setTypeface(null, Typeface.BOLD);
            record.addView(studentName);

            TextView details = text(
                    "Roll Number: " + roll +
                    "\nEmail: " + email, 14, grey);

            record.addView(details, margin(0, 7, 0, 12));

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);

            Button edit = button("EDIT", blue);
            Button delete = button("DELETE",
                    Color.rgb(205, 65, 65));

            LinearLayout.LayoutParams actionParams =
                    new LinearLayout.LayoutParams(0, dp(46), 1);

            actions.addView(edit, actionParams);

            LinearLayout.LayoutParams secondParams =
                    new LinearLayout.LayoutParams(0, dp(46), 1);
            secondParams.setMargins(dp(8), 0, 0, 0);

            actions.addView(delete, secondParams);
            record.addView(actions);

            edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    editStudent(id, name, roll, email);
                }
            });

            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteStudent(id, name);
                }
            });
        }

        cursor.close();
    }

    private void editStudent(
            final int id,
            String oldName,
            String oldRoll,
            String oldEmail) {

        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(dp(20), dp(10), dp(20), dp(5));
        layout.setOrientation(LinearLayout.VERTICAL);

        final EditText name = input("Student name");
        name.setText(oldName);
        layout.addView(name, margin(0, 5, 0, 10));

        final EditText roll = input("Roll number");
        roll.setText(oldRoll);
        layout.addView(roll, margin(0, 5, 0, 10));

        final EditText email = input("Email address");
        email.setText(oldEmail);
        layout.addView(email, margin(0, 5, 0, 5));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Student")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", null)
                .create();

        dialog.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        String n = name.getText().toString().trim();
                        String r = roll.getText().toString().trim();
                        String e = email.getText().toString().trim();

                        if (n.isEmpty() || r.isEmpty() || e.isEmpty()) {
                            Toast.makeText(MainActivity.this,
                                    "Fill all fields", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!android.util.Patterns.EMAIL_ADDRESS
                                .matcher(e).matches()) {
                            Toast.makeText(MainActivity.this,
                                    "Enter valid email", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        try {
                            if (database.updateStudent(id, n, r, e)) {
                                Toast.makeText(MainActivity.this,
                                        "Student updated", Toast.LENGTH_SHORT).show();
                                showStudents(searchInput.getText().toString());
                                dialog.dismiss();
                            } else {
                                Toast.makeText(MainActivity.this,
                                        "Update failed", Toast.LENGTH_SHORT).show();
                            }
                        } catch (SQLiteConstraintException ex) {
                            Toast.makeText(MainActivity.this,
                                    "Roll number already exists",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

        dialog.show();
    }

    private void deleteStudent(final int id, String name) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + name + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete",
                        new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(
                            android.content.DialogInterface dialog, int which) {

                        database.deleteStudent(id);
                        showStudents(searchInput.getText().toString());

                        Toast.makeText(MainActivity.this,
                                "Student deleted", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    class StudentDatabase extends SQLiteOpenHelper {

        StudentDatabase() {
            super(MainActivity.this, "StudentDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT," +
                    "roll TEXT UNIQUE," +
                    "email TEXT)");
        }

        @Override
        public void onUpgrade(
                SQLiteDatabase db, int oldVersion, int newVersion) {
        }

        boolean insertStudent(String name, String roll, String email) {

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("roll", roll);
            values.put("email", email);

            return getWritableDatabase().insert(
                    "students", null, values) != -1;
        }

        Cursor searchStudents(String query) {

            return getReadableDatabase().rawQuery(
                    "SELECT * FROM students WHERE name LIKE ? " +
                    "OR roll LIKE ? OR email LIKE ? ORDER BY id DESC",
                    new String[]{"%" + query + "%",
                            "%" + query + "%", "%" + query + "%"});
        }

        boolean updateStudent(
                int id, String name, String roll, String email) {

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("roll", roll);
            values.put("email", email);

            return getWritableDatabase().update(
                    "students", values, "id=?",
                    new String[]{String.valueOf(id)}) > 0;
        }

        void deleteStudent(int id) {

            getWritableDatabase().delete(
                    "students", "id=?",
                    new String[]{String.valueOf(id)});
        }
    }
  }
