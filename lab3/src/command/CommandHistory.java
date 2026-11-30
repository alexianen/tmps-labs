package command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Command pattern: the "invoker".
 * Runs commands and remembers the ones that succeeded, so the latest can be undone.
 * Because it is a stack, undo always goes in reverse order (last done, first undone).
 */
public class CommandHistory {
    private final Deque<Command> executed = new ArrayDeque<>();

    /** Runs the command. If it throws, it is not recorded. */
    public void execute(Command command) {
        command.execute();
        executed.push(command);
    }

    /** Undoes the most recent command, or returns empty if there is nothing to undo. */
    public Optional<Command> undoLast() {
        if (executed.isEmpty()) {
            return Optional.empty();
        }
        Command command = executed.pop();
        command.undo();
        return Optional.of(command);
    }
}
