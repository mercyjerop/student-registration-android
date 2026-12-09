
package com.example.studentregistrationform;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {Student.class},
        version = 1,
        exportSchema = false
)
public abstract class StudentDatabase extends RoomDatabase {

    private static volatile StudentDatabase INSTANCE;

    public abstract StudentDao studentDao();

    public static StudentDatabase getDatabase(Context context) {

        if (INSTANCE == null) {

            synchronized (StudentDatabase.class) {

                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            StudentDatabase.class,
                            "student_registration_database"
                    ).build();

                }
            }
        }

        return INSTANCE;
    }
}
