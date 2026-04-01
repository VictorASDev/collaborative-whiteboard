package com.stomp.board.service;

import com.stomp.board.model.dto.request.CreateIdeaRequest;
import com.stomp.board.model.dto.request.UpdateIdeaRequest;
import com.stomp.board.model.dto.response.IdeaDTO;
import com.stomp.board.model.entity.Idea;
import com.stomp.board.repository.IdeaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class IdeaService {

    private final IdeaRepository repository;

    public IdeaService(IdeaRepository repository) {
        this.repository = repository;
    }

    public IdeaDTO create(CreateIdeaRequest request) {

        Idea newIdea = new Idea();
        newIdea.setContent(request.content());
        newIdea.setAuthor(request.author());
        newIdea.setLikes(0);

        repository.save(newIdea);

        return newIdea.toDto();
    }

    public List<IdeaDTO> findAll() {
        return repository.findAll().stream().map(Idea::toDto).toList();
    }

    public IdeaDTO findById(UUID id) {
        return repository.findById(id).map(Idea::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Idea not found: " + id));
    }

    public IdeaDTO update(UUID id, UpdateIdeaRequest request) {
        Idea idea = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Idea not found: " + id));

        idea.setContent(request.content());
        idea.setAuthor(request.author());

        repository.save(idea);
        return idea.toDto();
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Idea not found: " + id);
        }
        repository.deleteById(id);
    }

    public void updateLikes(UUID id) {
        Idea idea = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Idea not found: " + id));

        int likes = idea.getLikes();
        idea.setLikes(likes + 1);

        repository.save(idea);
    }
}
