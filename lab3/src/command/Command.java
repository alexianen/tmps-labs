package command;

/**
 * Command pattern: the "command" interface.
 * A command is a user action turned into an object, so it can be stored, described and undone.
 */
public interface Command {
    void execute();

    void undo();

    String describe();
}
