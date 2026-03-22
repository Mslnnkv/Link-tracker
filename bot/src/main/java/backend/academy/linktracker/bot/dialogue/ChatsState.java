package backend.academy.linktracker.bot.dialogue;

import static backend.academy.linktracker.bot.dialogue.State.WAITING_COMMAND;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ChatsState {
    private final Map<Long, State> stateMap = new HashMap<>();

    public void setState(Long chatId, State state) {
        stateMap.put(chatId, state);
    }

    public State getState(Long chatId) {
        return stateMap.getOrDefault(chatId, WAITING_COMMAND);
    }
}
