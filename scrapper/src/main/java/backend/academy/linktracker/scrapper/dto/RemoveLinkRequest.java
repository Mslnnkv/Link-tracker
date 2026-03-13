package backend.academy.linktracker.scrapper.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RemoveLinkRequest {

    private String link;
}
