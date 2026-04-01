package com.stomp.board.controller;

import com.stomp.board.model.dto.request.CreateIdeaRequest;
import com.stomp.board.model.dto.request.UpdateIdeaRequest;
import com.stomp.board.model.dto.response.IdeaDTO;
import com.stomp.board.model.dto.response.IdeaEventResponse;
import com.stomp.board.service.IdeaService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/ideas")
public class IdeaController {

    private final IdeaService service;
    private final SimpMessagingTemplate messagingTemplate;

    public IdeaController(IdeaService service, SimpMessagingTemplate messagingTemplate) {
        this.service = service;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping
    public ResponseEntity<IdeaDTO> create(@RequestBody CreateIdeaRequest request) {
        IdeaDTO created = service.create(request);

        messagingTemplate.convertAndSend(
                "/topic/ideas",
                new IdeaEventResponse("CREATED", created.getId(), created)
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<IdeaDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IdeaDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IdeaDTO> update(@PathVariable UUID id, @RequestBody UpdateIdeaRequest request) {
        IdeaDTO updated = service.update(id, request);

        messagingTemplate.convertAndSend(
                "/topic/ideas",
                new IdeaEventResponse("UPDATED", updated.getId(), updated)
        );
        return ResponseEntity.ok(updated);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        messagingTemplate.convertAndSend(
                "/topic/ideas",
                new IdeaEventResponse("DELETED", id, null)
        );
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/like")
    public ResponseEntity<Void> updateLikes(@PathVariable("id") UUID id) {
        service.updateLikes(id);
        messagingTemplate.convertAndSend(
                "/topic/ideas",
                new IdeaEventResponse("LIKED", id, service.findById(id))
        );
        return ResponseEntity.ok().build();
    }
}

