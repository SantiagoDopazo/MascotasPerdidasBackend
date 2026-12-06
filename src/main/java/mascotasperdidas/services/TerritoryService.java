package mascotasperdidas.services;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import mascotasperdidas.api.dto.*;
import mascotasperdidas.publication.*;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TerritoryService {
    private final TerritoryRepository territories;
    private final ZoneRepository zones;

    public TerritoryService(TerritoryRepository territories, ZoneRepository zones) {
        this.territories = territories;
        this.zones = zones;
    }

    @Transactional(readOnly = true)
    public List<TerritoryResponse> list() {
        List<TerritoryResponse> result = new ArrayList<>();
        territories.findAll().forEach(place -> result.add(TerritoryResponse.from(place)));
        zones.findAll().forEach(zone -> result.add(TerritoryResponse.from(zone)));
        return result;
    }

    @Transactional(readOnly = true)
    public TerritoryBranch branch(String parentId) {
        if (parentId == null) {
            return new TerritoryBranch(List.of(), territories.findByParentIsNull().stream()
                    .map(TerritoryResponse::from).toList());
        }
        Territory parent = territories.findById(parentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var path = new java.util.ArrayDeque<TerritoryResponse>();
        for (Territory current = parent; current != null; current = current.getParent()) {
            path.addFirst(TerritoryResponse.from(current));
        }
        List<TerritoryResponse> children = new ArrayList<>();
        if (parent.getKind() != TerritoryKind.MUNICIPALITY) {
            territories.findByParent_Id(parentId).forEach(item -> children.add(TerritoryResponse.from(item)));
        }
        if (TerritoryKind.LOCALITY.accepts(parent.getKind())) {
            zones.findByTerritory_Id(parentId).forEach(zone -> children.add(
                    new TerritoryResponse(zone.getId(), TerritoryKind.LOCALITY, zone.getName(), parentId, null)));
        }
        return new TerritoryBranch(List.copyOf(path), children);
    }

    public TerritoryResponse save(String id, TerritoryRequest request) {
        Territory parent = request.parentId() == null ? null : territories.findById(request.parentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elegí un lugar existente"));
        if (!request.kind().accepts(parent == null ? null : parent.getKind())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel superior incompatible");
        }
        try {
            if (request.kind() == TerritoryKind.LOCALITY) {
                Zone zone = id == null ? new Zone(UUID.randomUUID().toString(), request.name(), null)
                        : zones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
                zone.locate(request.name(), parent);
                return TerritoryResponse.from(zones.saveAndFlush(zone));
            }
            Territory place = id == null ? new Territory(UUID.randomUUID().toString(), request.kind(), request.name(), parent)
                    : territories.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (place.getKind() != request.kind()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nivel de un lugar es estable");
            }
            if (id != null) place.update(request.name(), parent);
            return TerritoryResponse.from(territories.saveAndFlush(place));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe en ese lugar", ex);
        }
    }
}

