package br.edu.ifsul.d20codex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifsul.d20codex.dto.DndClassDetail;
import br.edu.ifsul.d20codex.dto.EquipmentDetail;
import br.edu.ifsul.d20codex.dto.RaceDetail;
import br.edu.ifsul.d20codex.dto.DndCatalogEntry;
import br.edu.ifsul.d20codex.service.DndCatalogService;

@RestController
@RequestMapping("/api/dnd")
public class DndCatalogController {
    private final DndCatalogService dndCatalogService;

    public DndCatalogController(DndCatalogService dndCatalogService) {
        this.dndCatalogService = dndCatalogService;
    }

    @GetMapping("/races")
    public List<DndCatalogEntry> findAllRaces() {
        return dndCatalogService.findAllRaces();
    }

    @GetMapping("/races/{index}")
    public RaceDetail findRace(@PathVariable String index) {
        return dndCatalogService.findRace(index);
    }

    @GetMapping("/classes")
    public List<DndCatalogEntry> findAllClasses() {
        return dndCatalogService.findAllClasses();
    }

    @GetMapping("/classes/{index}")
    public DndClassDetail findClass(@PathVariable String index) {
        return dndCatalogService.findClass(index);
    }

    @GetMapping("/equipment")
    public List<DndCatalogEntry> findEquipment(@RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {
        return dndCatalogService.findEquipment(name, category);
    }

    @GetMapping("/equipment/{index}")
    public EquipmentDetail findEquipmentByIndex(@PathVariable String index) {
        return dndCatalogService.findEquipmentByIndex(index);
    }
}
