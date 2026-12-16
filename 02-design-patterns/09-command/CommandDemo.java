import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

class SmartLight {
    private boolean state;

    SmartLight() {
        this.state = false;
    }

    void turnOn() {
        this.state = true;
    }

    void turnOff() {
        this.state = false;
    }

    boolean isOn() {
        return this.state;
    }
}

class SmartThermostat {
    private static final double MIN_TEMP = 16.0;
    private static final double MAX_TEMP = 30.0;
    private double temperature;

    SmartThermostat() {
        this.temperature = 22.0;
    }

    double getTemperature() {
        return this.temperature;
    }

    void setTemperature(double temperature) {
        if (!Double.isFinite(temperature) || temperature < MIN_TEMP || temperature > MAX_TEMP) {
            throw new IllegalArgumentException("Temperature must be between 16 and 30 C, got: " + temperature);
        }
        this.temperature = temperature;
    }
}

interface Command {
    boolean execute();

    boolean undo();
}

class LightOnCommand implements Command {
    private final SmartLight light;
    private boolean isExecuted;

    LightOnCommand(SmartLight light) {
        if (light == null) {
            throw new IllegalArgumentException("SmartLight must not be null");
        }
        this.light = light;
    }

    @Override
    public boolean execute() {
        if (this.isExecuted || this.light.isOn()) {
            return false;
        }
        this.light.turnOn();
        this.isExecuted = true;
        return true;
    }

    @Override
    public boolean undo() {
        if (!this.isExecuted || !this.light.isOn()) {
            return false;
        }
        this.light.turnOff();
        this.isExecuted = false;
        return true;
    }
}

class LightOffCommand implements Command {
    private final SmartLight light;
    private boolean isExecuted;

    LightOffCommand(SmartLight light) {
        if (light == null) {
            throw new IllegalArgumentException("SmartLight must not be null");
        }
        this.light = light;
    }

    @Override
    public boolean execute() {
        if (this.isExecuted || !this.light.isOn()) {
            return false;
        }
        this.light.turnOff();
        this.isExecuted = true;
        return true;
    }

    @Override
    public boolean undo() {
        if (!this.isExecuted || this.light.isOn()) {
            return false;
        }
        this.light.turnOn();
        this.isExecuted = false;
        return true;
    }
}

class SetTempCommand implements Command {
    private static final double TINY_TEMP_DIFF = 0.01;
    private final SmartThermostat thermostat;
    private final double targetTemp;
    private double prevTemp;
    private boolean isExecuted;

    SetTempCommand(SmartThermostat thermostat, double targetTemp) {
        if (thermostat == null) {
            throw new IllegalArgumentException("SmartThermostat must not be null");
        }
        if (!Double.isFinite(targetTemp) || targetTemp < 16.0 || targetTemp > 30.0) {
            throw new IllegalArgumentException("Target temperature must be between 16 and 30 C");
        }
        this.thermostat = thermostat;
        this.targetTemp = targetTemp;
    }

    @Override
    public boolean execute() {
        if (this.isExecuted || Math.abs(this.thermostat.getTemperature() - this.targetTemp) < TINY_TEMP_DIFF) {
            return false;
        }
        double current = this.thermostat.getTemperature();
        this.thermostat.setTemperature(this.targetTemp);
        this.prevTemp = current;
        this.isExecuted = true;
        return true;
    }

    @Override
    public boolean undo() {
        if (!this.isExecuted || Math.abs(this.thermostat.getTemperature() - this.prevTemp) < TINY_TEMP_DIFF) {
            return false;
        }
        this.thermostat.setTemperature(this.prevTemp);
        this.isExecuted = false;
        return true;
    }
}

class MacroCommand implements Command {
    private final List<Command> commands;
    private final List<Command> executedCommands = new ArrayList<>();

    MacroCommand(List<Command> commands) {
        if (commands == null || commands.isEmpty()) {
            throw new IllegalArgumentException("MacroCommand requires at least one command");
        }
        for (Command cmd : commands) {
            if (cmd == null) {
                throw new IllegalArgumentException("MacroCommand cannot contain null commands");
            }
        }
        this.commands = List.copyOf(commands);
    }

    @Override
    public boolean execute() {
        if (!executedCommands.isEmpty()) {
            return false;
        }
        for (Command cmd : commands) {
            if (cmd.execute()) {
                executedCommands.add(cmd);
            }
        }
        return !executedCommands.isEmpty();
    }

    @Override
    public boolean undo() {
        if (executedCommands.isEmpty()) {
            return false;
        }
        // Revert in reverse (LIFO) order so dependent steps unwind cleanly.
        for (int i = executedCommands.size() - 1; i >= 0; i--) {
            executedCommands.get(i).undo();
        }
        executedCommands.clear();
        return true;
    }
}

class RemoteControl {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void execute(Command cmd) {
        if (cmd == null) {
            throw new IllegalArgumentException("Command must not be null");
        }
        if (cmd.execute()) {
            undoStack.push(cmd);
            redoStack.clear();
        }
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            Command cmd = undoStack.pop();
            cmd.undo();
            redoStack.push(cmd);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            Command cmd = redoStack.pop();
            if (cmd.execute()) {
                undoStack.push(cmd);
            }
        }
    }

    int undoSize() {
        return undoStack.size();
    }

    int redoSize() {
        return redoStack.size();
    }
}

public class CommandDemo {
    public static void main(String[] args) {
        SmartLight light = new SmartLight();
        SmartThermostat thermostat = new SmartThermostat();
        RemoteControl remote = new RemoteControl();

        // 1. Empty-stack undo/redo are safe no-ops
        remote.undo();
        remote.redo();
        assert !light.isOn();
        assert thermostat.getTemperature() == 22.0;

        // 2. Light ON + no-op skip when already ON
        remote.execute(new LightOnCommand(light));
        assert light.isOn();
        assert remote.undoSize() == 1;

        remote.execute(new LightOnCommand(light)); // no-op: should not push to undoStack
        assert remote.undoSize() == 1;

        // 3. Multi-level thermostat transitions (22 -> 26 -> 20) + double undo + redo
        remote.execute(new SetTempCommand(thermostat, 26.0));
        remote.execute(new SetTempCommand(thermostat, 20.0));
        assert thermostat.getTemperature() == 20.0;
        assert remote.undoSize() == 3;

        remote.undo(); // 20 -> 26
        assert thermostat.getTemperature() == 26.0;
        remote.undo(); // 26 -> 22
        assert thermostat.getTemperature() == 22.0;
        assert remote.redoSize() == 2;

        remote.redo(); // 22 -> 26
        assert thermostat.getTemperature() == 26.0;
        assert remote.redoSize() == 1;

        // 4. Executing a new command clears redoStack
        remote.execute(new LightOffCommand(light));
        assert !light.isOn();
        assert remote.redoSize() == 0;

        // 5. MacroCommand: forward execute + reverse (LIFO) undo + partial no-op handling
        List<String> orderLog = new ArrayList<>();
        Command step1 = new Command() {
            public boolean execute() { orderLog.add("exec-1"); return true; }
            public boolean undo() { orderLog.add("undo-1"); return true; }
        };
        Command step2 = new Command() {
            public boolean execute() { orderLog.add("exec-2"); return true; }
            public boolean undo() { orderLog.add("undo-2"); return true; }
        };
        MacroCommand movieMode = new MacroCommand(List.of(
                step1,
                new LightOffCommand(light), // already OFF -> returns false, skipped on undo
                new SetTempCommand(thermostat, 19.0),
                step2));
        remote.execute(movieMode);
        assert !light.isOn();
        assert thermostat.getTemperature() == 19.0;
        assert orderLog.equals(List.of("exec-1", "exec-2"));

        remote.undo(); // reverts step2 -> thermostat(26) -> step1 (does NOT turn light back on!)
        assert !light.isOn();
        assert thermostat.getTemperature() == 26.0;
        assert orderLog.equals(List.of("exec-1", "exec-2", "undo-2", "undo-1"));

        // 6. Calling undo() before execute() is a safe no-op
        Command unrun = new SetTempCommand(thermostat, 24.0);
        assert !unrun.undo();
        assert thermostat.getTemperature() == 26.0;

        // 7. Invalid-input guards
        assertThrowsIAE(() -> new LightOnCommand(null));
        assertThrowsIAE(() -> new LightOffCommand(null));
        assertThrowsIAE(() -> new SetTempCommand(null, 22.0));
        assertThrowsIAE(() -> new SetTempCommand(thermostat, 15.0));
        assertThrowsIAE(() -> new SetTempCommand(thermostat, 31.0));
        assertThrowsIAE(() -> new MacroCommand(null));
        assertThrowsIAE(() -> new MacroCommand(List.of()));
        assertThrowsIAE(() -> remote.execute(null));

        System.out.println("CommandDemo: all assertions passed!");
    }

    private static void assertThrowsIAE(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
