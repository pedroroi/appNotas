package com.notas.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** Banco SQLite local. As notas ficam salvas apenas no próprio aparelho. */
@Database(entities = {NoteEntity.class}, version = 1, exportSchema = false)
public abstract class NotesDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "notes.db";

    public abstract NoteDao noteDao();

    public static NotesDatabase create(Context context) {
        return Room.databaseBuilder(context.getApplicationContext(), NotesDatabase.class, DATABASE_NAME)
                .build();
    }
}
