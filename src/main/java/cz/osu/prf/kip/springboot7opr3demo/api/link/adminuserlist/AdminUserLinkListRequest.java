package cz.osu.prf.kip.springboot7opr3demo.api.link.adminuserlist;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Query parameters of GET /api/admin/users/{userId}/links. */
public record AdminUserLinkListRequest(
    @Schema(description = "Zero-based page index", defaultValue = "0")
    @Min(0) Integer page,

    @Schema(description = "Page size (1-100)", defaultValue = "20")
    @Min(1) @Max(100) Integer size,

    @Schema(description = "Sort as field[,asc|desc]; fields: id, title, url, clickCount, createdAt",
        defaultValue = "createdAt,desc")
    @Pattern(regexp = "(?i)^(id|title|url|clickCount|createdAt)(,(asc|desc))?$",
        message = "must be one of id, title, url, clickCount, createdAt optionally followed by ,asc or ,desc")
    String sort,

    @Schema(description = "Case-insensitive 'contains' search in the title OR the URL")
    @Size(max = 255) String query) {

  public int pageOrDefault() {
    return page == null ? 0 : page;
  }

  public int sizeOrDefault() {
    return size == null ? 20 : size;
  }
}
