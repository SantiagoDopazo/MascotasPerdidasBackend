package mascotasperdidas.api.dto;

import java.util.List;

public record TerritoryBranch(List<TerritoryResponse> path, List<TerritoryResponse> children) {}
