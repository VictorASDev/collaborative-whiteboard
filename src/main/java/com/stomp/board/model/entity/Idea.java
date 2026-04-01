package com.stomp.board.model.entity;

import com.stomp.board.model.dto.response.IdeaDTO;
import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "tb_ideas")
public class Idea {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 500)
    private String content;

    private int likes;

    @Column(nullable = false)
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

    public IdeaDTO toDto() {
        var dto = new IdeaDTO();
        dto.setId(this.getId());
        dto.setContent(this.getContent());
        dto.setLikes(this.getLikes());
        dto.setAuthor(this.getAuthor());

        return dto;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Idea idea)) return false;
        return getLikes() == idea.getLikes() && Objects.equals(getId(), idea.getId()) && Objects.equals(getContent(), idea.getContent()) && Objects.equals(getAuthor(), idea.getAuthor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getContent(), getLikes(), getAuthor());
    }
}
