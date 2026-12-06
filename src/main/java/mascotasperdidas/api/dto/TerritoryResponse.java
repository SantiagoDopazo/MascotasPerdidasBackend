package mascotasperdidas.api.dto;

import mascotasperdidas.publication.*;

public record TerritoryResponse(String id, TerritoryKind kind, String name, String parentId, String legacyJurisdiction) {
    public static TerritoryResponse from(Territory place) {
        return new TerritoryResponse(place.getId(), place.getKind(), place.getName(),
                place.getParent() == null ? null : place.getParent().getId(), null);
    }

    public static TerritoryResponse from(Zone zone) {
        return new TerritoryResponse(zone.getId(), TerritoryKind.LOCALITY, zone.getName(), zone.getTerritoryId(),
                zone.getTerritoryId() == null ? zone.getJurisdiction() : null);
    }
}

