package backend.academy.linktracker.bot.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AddLinkRequest {

    private String link;
    private List<String> tags;
    private List<String> filters;
}
