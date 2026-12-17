package com.notas.app.domain.model;

import java.util.Objects;

/**
 * Entidade de domínio imutável que representa uma nota.
 *
 * <p>{@code content} guarda o texto rico serializado (texto + formatação) e
 * {@code plainText} guarda apenas o texto, usado para busca, título e prévia.</p>
 */
public final class Note {

    private final String id;
    private final String content;
    private final String plainText;
    private final long createdAt;
    private final long updatedAt;

    public Note(String id, String content, String plainText, long createdAt, long updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.content = content == null ? "" : content;
        this.plainText = plainText == null ? "" : plainText;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public String getPlainText() {
        return plainText;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    /** Primeira linha não vazia da nota (como no Notes da Apple). */
    public String getTitle() {
        for (String line : plainText.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return "";
    }

    /** Segunda linha não vazia da nota, usada como prévia na lista. */
    public String getPreview() {
        boolean titleFound = false;
        for (String line : plainText.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (!titleFound) {
                titleFound = true;
                continue;
            }
            return trimmed;
        }
        return "";
    }

    public boolean isBlank() {
        return plainText.trim().isEmpty();
    }

    /** Retorna uma cópia com novo conteúdo, preservando id e data de criação. */
    public Note withContent(String newContent, String newPlainText, long updatedAt) {
        return new Note(id, newContent, newPlainText, createdAt, updatedAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Note)) return false;
        Note other = (Note) o;
        return createdAt == other.createdAt
                && updatedAt == other.updatedAt
                && id.equals(other.id)
                && content.equals(other.content)
                && plainText.equals(other.plainText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, content, plainText, createdAt, updatedAt);
    }
}
