package hs.duongminhthuymien.remotehub.model;

import java.util.List;
import hs.duongminhthuymien.remotehub.RemoteCommand;

public class MacroAction {
    private String name;
    private List<RemoteCommand> commands;

    public MacroAction(String name, List<RemoteCommand> commands) {
        this.name = name;
        this.commands = commands;
    }

    public String getName() {
        return name;
    }

    public List<RemoteCommand> getCommands() {
        return commands;
    }
}