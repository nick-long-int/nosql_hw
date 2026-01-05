package org.nosql.hw.dto;

public class BookDto {
    private long id;
    private String title;
    private long authorId;

    public BookDto(long id, String title, long authorId) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
    }

    public BookDto() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(long authorId) {
        this.authorId = authorId;
    }
}
