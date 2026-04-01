package com.stomp.board.model.dto.response;

import com.stomp.board.model.entity.Idea;

import java.util.Objects;
import java.util.UUID;

public class IdeaDTO {

    private UUID id;
    private String content;
    private int likes;
    private String author;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Idea toEntity() {
        var idea = new Idea();
        idea.setId(this.getId());
        idea.setContent(this.getContent());
        idea.setLikes(this.getLikes());
        idea.setAuthor(this.getAuthor());

        return idea;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof IdeaDTO ideaDTO)) return false;
        return getLikes() == ideaDTO.getLikes() && Objects.equals(getId(), ideaDTO.getId()) && Objects.equals(getContent(), ideaDTO.getContent()) && Objects.equals(getAuthor(), ideaDTO.getAuthor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getContent(), getLikes(), getAuthor());
    }
}
