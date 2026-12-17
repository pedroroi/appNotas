package com.notas.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NoteDao {

    @Query("SELECT * FROM notes ORDER BY updated_at DESC")
    LiveData<List<NoteEntity>> observeAll();

    @Query("SELECT * FROM notes WHERE plain_text LIKE '%' || :query || '%' ESCAPE '\\' "
            + "ORDER BY updated_at DESC")
    LiveData<List<NoteEntity>> search(String query);

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    NoteEntity findById(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(NoteEntity note);

    @Query("DELETE FROM notes WHERE id = :id")
    void deleteById(String id);
}
