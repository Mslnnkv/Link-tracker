package backend.academy.linktracker.bot.draft;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

//только в боте временно для track
@NoArgsConstructor
@Getter
@Setter
public final class LinkDraft {
    private String link;
    private List<String> tags = new ArrayList<>();
}
