package br.edu.ifsul.d20codex.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.edu.ifsul.d20codex.dto.CharacterExportResponse;
import br.edu.ifsul.d20codex.dto.CharacterRequest;
import br.edu.ifsul.d20codex.dto.CharacterResponse;
import br.edu.ifsul.d20codex.service.CharacterExportService;
import br.edu.ifsul.d20codex.service.CharacterService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/characters")
public class CharacterController {
    private final CharacterService service;
    private final CharacterExportService exportService;

    public CharacterController(CharacterService service, CharacterExportService exportService) {
        this.service = service;
        this.exportService = exportService;
    }

    @PostMapping
    public ResponseEntity<CharacterResponse> createCharacter(@Valid @RequestBody CharacterRequest request) {
        CharacterResponse response = service.createCharacter(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<CharacterResponse> findAllCharacters() {
        return service.findAllCharacters();
    }

    @GetMapping("/{id}")
    public CharacterResponse findCharacterById(@PathVariable Long id) {
        return service.findCharacterById(id);
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<CharacterExportResponse> exportCharacter(@PathVariable Long id) {
        String filename = "character-" + id + ".json";
        String contentDisposition = ContentDisposition.attachment().filename(filename).build().toString();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .body(exportService.exportCharacter(id));
    }

    @PutMapping("/{id}")
    public CharacterResponse updateCharacter(@PathVariable Long id, @Valid @RequestBody CharacterRequest request) {
        return service.updateCharacter(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCharacter(@PathVariable Long id) {
        service.deleteCharacter(id);
        return ResponseEntity.noContent().build();
    }
}
