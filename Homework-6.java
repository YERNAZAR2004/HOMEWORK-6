import java.util.*;

interface ICommand {
    void execute();
    void undo();
}

class Light {
    private String name;
    private boolean on = false;
    public Light(String name) { this.name = name; }
    public void on() { on = true; System.out.println(name + " light ON"); }
    public void off() { on = false; System.out.println(name + " light OFF"); }
    public boolean isOn() { return on; }
}

class Television {
    private String name;
    private boolean on = false;
    public Television(String name) { this.name = name; }
    public void on() { on = true; System.out.println(name + " TV ON"); }
    public void off() { on = false; System.out.println(name + " TV OFF"); }
    public boolean isOn() { return on; }
}

class AirConditioner {
    private String name;
    private boolean on = false;
    private int temperature = 24;
    private String mode = "auto";
    public AirConditioner(String name) { this.name = name; }
    public void on() { on = true; System.out.println(name + " AC ON"); }
    public void off() { on = false; System.out.println(name + " AC OFF"); }
    public void setTemperature(int t) { temperature = t; System.out.println(name + " AC temperature set to " + temperature); }
    public void setMode(String m) { mode = m; System.out.println(name + " AC mode set to " + mode); }
    public int getTemperature() { return temperature; }
    public String getMode() { return mode; }
    public boolean isOn() { return on; }
}

class LightOnCommand implements ICommand {
    private Light light;
    public LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class LightOffCommand implements ICommand {
    private Light light;
    public LightOffCommand(Light light) { this.light = light; }
    public void execute() { light.off(); }
    public void undo() { light.on(); }
}

class TVOnCommand implements ICommand {
    private Television tv;
    public TVOnCommand(Television tv) { this.tv = tv; }
    public void execute() { tv.on(); }
    public void undo() { tv.off(); }
}

class TVOffCommand implements ICommand {
    private Television tv;
    public TVOffCommand(Television tv) { this.tv = tv; }
    public void execute() { tv.off(); }
    public void undo() { tv.on(); }
}

class ACOnCommand implements ICommand {
    private AirConditioner ac;
    public ACOnCommand(AirConditioner ac) { this.ac = ac; }
    public void execute() { ac.on(); }
    public void undo() { ac.off(); }
}

class ACOffCommand implements ICommand {
    private AirConditioner ac;
    public ACOffCommand(AirConditioner ac) { this.ac = ac; }
    public void execute() { ac.off(); }
    public void undo() { ac.on(); }
}

class ACSetTempCommand implements ICommand {
    private AirConditioner ac;
    private int newTemp;
    private int prevTemp;
    public ACSetTempCommand(AirConditioner ac, int temp) { this.ac = ac; this.newTemp = temp; }
    public void execute() { prevTemp = ac.getTemperature(); ac.setTemperature(newTemp); }
    public void undo() { ac.setTemperature(prevTemp); }
}

class MacroCommand implements ICommand {
    private List<ICommand> commands;
    public MacroCommand(List<ICommand> commands) { this.commands = commands; }
    public void execute() { for (ICommand c : commands) c.execute(); }
    public void undo() { ListIterator<ICommand> it = commands.listIterator(commands.size()); while (it.hasPrevious()) it.previous().undo(); }
}

class RemoteControl {
    private Map<Integer, ICommand> onCommands = new HashMap<>();
    private Map<Integer, ICommand> offCommands = new HashMap<>();
    private Deque<ICommand> history = new ArrayDeque<>();
    public void setCommand(int slot, ICommand onCommand, ICommand offCommand) {
        if (onCommand != null) onCommands.put(slot, onCommand);
        if (offCommand != null) offCommands.put(slot, offCommand);
    }
    public void pressOn(int slot) {
        ICommand cmd = onCommands.get(slot);
        if (cmd == null) { System.out.println("No ON command assigned to slot " + slot); return; }
        cmd.execute();
        history.push(cmd);
    }
    public void pressOff(int slot) {
        ICommand cmd = offCommands.get(slot);
        if (cmd == null) { System.out.println("No OFF command assigned to slot " + slot); return; }
        cmd.execute();
        history.push(cmd);
    }
    public void pressUndo() {
        if (history.isEmpty()) { System.out.println("Nothing to undo"); return; }
        ICommand cmd = history.pop();
        cmd.undo();
    }
    public void pressUndoAll() {
        while (!history.isEmpty()) history.pop().undo();
    }
}

abstract class Beverage {
    public final void prepareRecipe() {
        boilWater();
        brew();
        pourInCup();
        if (customerWantsCondiments()) addCondiments();
    }
    private void boilWater() { System.out.println("Boiling water"); }
    protected abstract void brew();
    private void pourInCup() { System.out.println("Pouring into cup"); }
    protected abstract void addCondiments();
    protected boolean customerWantsCondiments() { return true; }
}

class Tea extends Beverage {
    protected void brew() { System.out.println("Steeping the tea"); }
    protected void addCondiments() { System.out.println("Adding lemon"); }
}

class Coffee extends Beverage {
    private boolean wantsCondiments;
    public Coffee(boolean wantsCondiments) { this.wantsCondiments = wantsCondiments; }
    protected void brew() { System.out.println("Dripping coffee through filter"); }
    protected void addCondiments() { System.out.println("Adding sugar and milk"); }
    protected boolean customerWantsCondiments() { return wantsCondiments; }
}

class HotChocolate extends Beverage {
    protected void brew() { System.out.println("Mixing cocoa and hot milk"); }
    protected void addCondiments() { System.out.println("Adding marshmallows"); }
}

interface IMediator {
    void sendMessage(String from, String message);
    void sendPrivate(String from, String to, String message);
    void register(User user);
    void unregister(User user);
}

class ChatMediator implements IMediator {
    private Map<String, User> users = new HashMap<>();
    private List<String> log = new ArrayList<>();
    public void sendMessage(String from, String message) {
        log.add(from + " -> ALL: " + message);
        for (User u : users.values()) if (!u.getName().equals(from)) u.receive(from, message);
    }
    public void sendPrivate(String from, String to, String message) {
        log.add(from + " -> " + to + ": " + message);
        User u = users.get(to);
        if (u != null && !u.getName().equals(from)) u.receivePrivate(from, message);
    }
    public void register(User user) {
        users.put(user.getName(), user);
        broadcastSystem(user.getName() + " joined");
    }
    public void unregister(User user) {
        users.remove(user.getName());
        broadcastSystem(user.getName() + " left");
    }
    private void broadcastSystem(String msg) {
        log.add("SYSTEM: " + msg);
        for (User u : users.values()) u.receive("System", msg);
    }
    public List<String> getLog() { return new ArrayList<>(log); }
}

abstract class User {
    protected IMediator mediator;
    protected String name;
    public User(IMediator mediator, String name) { this.mediator = mediator; this.name = name; }
    public String getName() { return name; }
    public void send(String message) { mediator.sendMessage(name, message); }
    public void sendPrivate(String to, String message) { mediator.sendPrivate(name, to, message); }
    public void join() { mediator.register(this); }
    public void leave() { mediator.unregister(this); }
    public abstract void receive(String from, String message);
    public abstract void receivePrivate(String from, String message);
}

class SimpleUser extends User {
    public SimpleUser(IMediator mediator, String name) { super(mediator, name); }
    public void receive(String from, String message) { System.out.println("[" + name + "] " + from + ": " + message); }
    public void receivePrivate(String from, String message) { System.out.println("[" + name + "] (private) " + from + ": " + message); }
}

public class Main {
    public static void main(String[] args) {
        RemoteControl remote = new RemoteControl();
        Light living = new Light("LivingRoom");
        Light kitchen = new Light("Kitchen");
        Television tv = new Television("Lounge");
        AirConditioner ac = new AirConditioner("Bedroom");
        ICommand livingOn = new LightOnCommand(living);
        ICommand livingOff = new LightOffCommand(living);
        ICommand kitchenOn = new LightOnCommand(kitchen);
        ICommand kitchenOff = new LightOffCommand(kitchen);
        ICommand tvOn = new TVOnCommand(tv);
        ICommand tvOff = new TVOffCommand(tv);
        ICommand acOn = new ACOnCommand(ac);
        ICommand acOff = new ACOffCommand(ac);
        ICommand acSet22 = new ACSetTempCommand(ac, 22);
        remote.setCommand(1, livingOn, livingOff);
        remote.setCommand(2, kitchenOn, kitchenOff);
        remote.setCommand(3, tvOn, tvOff);
        remote.setCommand(4, acOn, acOff);
        remote.pressOn(1);
        remote.pressOff(1);
        remote.pressUndo();
        remote.pressOn(3);
        remote.pressOn(2);
        List<ICommand> morning = Arrays.asList(livingOn, kitchenOn, acOn, acSet22);
        MacroCommand morningMacro = new MacroCommand(morning);
        remote.setCommand(0, morningMacro, null);
        remote.pressOn(0);
        remote.pressUndo();
        remote.pressUndoAll();
        System.out.println("---- Template Method Demo ----");
        Beverage tea = new Tea();
        tea.prepareRecipe();
        Beverage coffee = new Coffee(true);
        coffee.prepareRecipe();
        Beverage choc = new HotChocolate();
        choc.prepareRecipe();
        System.out.println("---- Mediator Demo ----");
        ChatMediator mediator = new ChatMediator();
        User alice = new SimpleUser(mediator, "Alice");
        User bob = new SimpleUser(mediator, "Bob");
        User carol = new SimpleUser(mediator, "Carol");
        alice.join();
        bob.join();
        carol.join();
        alice.send("Hello everyone");
        bob.send("Hi Alice");
        carol.sendPrivate("Alice", "Private hello");
        bob.leave();
        alice.send("Is Bob gone?");
    }
}