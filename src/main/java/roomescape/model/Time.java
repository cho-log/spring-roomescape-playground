package roomescape.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Time {
    // TODO 2: Time class추가
    private final Long id; //등록된 시간별로 구분
    private final String time; //사용자가 보는 시각
}


