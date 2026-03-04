package backend.academy.linktracker.bot.handlers;

public enum State {
    WAITING_COMMAND,
    TRACK_WAITING_LINK,
    TRACK_WAITING_TAG,
    UNTRACK_WAITING_LINK
}
