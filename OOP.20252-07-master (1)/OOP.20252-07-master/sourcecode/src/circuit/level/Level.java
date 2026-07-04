package circuit.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import circuit.objects.components.impedant.Component;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.toolbox.Toolbox;

public class Level {
    private final String name;
    private final String subtitle;
    private final String description;
    private final int order;
    private ArrayList<TerminalTag> preexistingComponents;
    private ArrayList<TerminalTag> userComponents;
    private Toolbox toolbox;
    private Map<TerminalTag, ArrayList<GoalCondition>> goalConditions;

    public Level(String name, String subtitle, String description, int order, ArrayList<TerminalTag> preexistingComponents, Toolbox toolbox) {
        this.name = name;
        this.subtitle = subtitle;
        this.description = description;
        this.order = order;
        this.preexistingComponents = preexistingComponents;
        this.userComponents = new ArrayList<>();
        this.toolbox = toolbox;
        this.goalConditions = new HashMap<>();
    }

    public void addGoalCondition(TerminalTag component, GoalCondition condition) {
        if (!preexistingComponents.contains(component)) {
            throw new IllegalArgumentException("This component " + component.toString()
                    + " is not in the preexisting circuit. Only components in the preexisting circuit can be used as winning condition");
        }
        goalConditions.computeIfAbsent(component, k -> new ArrayList<>()).add(condition);
    }

    public boolean isComplete() {

        for (TerminalTag component : userComponents) {
            if (component instanceof Component && ((Component) component).isBroken()) {
                return false;
            }
        }

        for (TerminalTag component : preexistingComponents) {
            if (component instanceof Component && ((Component) component).isBroken()) {
                return false;
            }
        }

        for (Map.Entry<TerminalTag, ArrayList<GoalCondition>> entry : goalConditions.entrySet()) {
            TerminalTag component = entry.getKey();
            ArrayList<GoalCondition> conditions = entry.getValue();
            for (GoalCondition condition : conditions) {
                if (!condition.isSatisfied(component)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Map<TerminalTag, ArrayList<GoalCondition>> getGoalConditions() {
        return Collections.unmodifiableMap(goalConditions);
    }

    public List<TerminalTag> getUserComponents() {
        return Collections.unmodifiableList(userComponents);
    }

    public List<TerminalTag> getPreexistingComponents() {
        return Collections.unmodifiableList(preexistingComponents);
    }

    public String getName() {
        return name;
    }

    public int getOrder() {
        return order;
    }

    public Map<Class<?>, Integer> getToolbox() {
        return Collections.unmodifiableMap(toolbox.getComponentCounts());
    }

    public TerminalTag peekFromToolbox(Class<?> componentType) {
        return toolbox.peek(componentType);
    }

    public void addUserComponent(TerminalTag component) {
        if (toolbox.remove(component))
            userComponents.add(component);
    }

    public void removeUserComponent(TerminalTag component) {

        if (userComponents.remove(component)) {
            toolbox.add(component);
        }
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getDescription() {
        return description;
    }

    public void reset() {
        // Move all user components back to the toolbox
        List<TerminalTag> compsToRemove = new ArrayList<>(userComponents);
        for (TerminalTag comp : compsToRemove) {
            removeUserComponent(comp);
        }

        // Reset all preexisting components
        for (TerminalTag tag : preexistingComponents) {
            tag.reset();
        }
        
        // Reset all components in toolbox
        for (TerminalTag tag : toolbox.getAllComponents()) {
            tag.reset();
        }
    }
}
