package roomescape.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// TODO 3: dto 만들기
//{"time":"10:00"}
public record CreateTimeRequest(
    @NotBlank @Size(max=255) String time
) {
}
