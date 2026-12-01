package cz.osu.prf.kip.springboot7opr3demo.api.link.create;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LinkCreateRequest(
    @NotBlank @Size(max = 255) String title,

    @NotBlank @Size(max = 2048)
    @Pattern(regexp = "(?i)^https?://\\S+$", message = "must be an http or https URL without spaces")
    String url) {
}
