package mascotasperdidas.controllers.admin;

import jakarta.validation.Valid;
import java.util.List;
import mascotasperdidas.api.dto.TerritoryBranch;
import mascotasperdidas.api.dto.TerritoryRequest;
import mascotasperdidas.api.dto.TerritoryResponse;
import mascotasperdidas.services.TerritoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/territories")
public class AdminTerritoriesController {
    private final TerritoryService service;

    public AdminTerritoriesController(TerritoryService service) { this.service = service; }

    @GetMapping
    public List<TerritoryResponse> list() { return service.list(); }

    @GetMapping("/branch")
    public TerritoryBranch branch(@RequestParam(required = false) String parentId) {
        return service.branch(parentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TerritoryResponse create(@Valid @RequestBody TerritoryRequest request) { return service.save(null, request); }

    @PutMapping("/{id}")
    public TerritoryResponse update(@PathVariable String id, @Valid @RequestBody TerritoryRequest request) {
        return service.save(id, request);
    }
}

