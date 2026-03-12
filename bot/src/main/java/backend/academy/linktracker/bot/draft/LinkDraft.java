package backend.academy.linktracker.bot.draft;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// только в боте временно для track
@NoArgsConstructor
@Getter
@Setter
public final class LinkDraft {
    private String link;
    private List<String> tags = new ArrayList<>();
}
