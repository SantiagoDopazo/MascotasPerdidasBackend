package mascotasperdidas.api.dto;

import mascotasperdidas.publication.Zone;

public record ZoneResponse(String id, String name, String jurisdiction) {
    public static ZoneResponse from(Zone zone) {
        return new ZoneResponse(zone.getId(), zone.getName(), zone.getJurisdiction());
    }
}

