package com.notas.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabela "notes" do banco local (detalhe da camada de dados, não vaza para o domínio). */
@Entity(tableName = "notes", indices = {@Index("updated_at")})
public class NoteEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "id")
    public String id = "";

    @NonNull
    @ColumnInfo(name = "content")
    public String content = "";

    @NonNull
    @ColumnInfo(name = "plain_text")
    public String plainText = "";

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;
}
