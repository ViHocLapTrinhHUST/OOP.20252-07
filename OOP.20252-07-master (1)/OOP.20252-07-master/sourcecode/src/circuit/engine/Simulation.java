package circuit.engine;

import circuit.objects.components.interfaces.PowerSource;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Terminal;
import circuit.objects.components.impedant.Component;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.diode.Diode;
import circuit.objects.components.impedant.Capacitor;
import circuit.objects.components.impedant.Inductor;
import circuit.objects.components.interfaces.Composite;
import circuit.objects.components.power_source.IdealAC;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import circuit.objects.components.other.Connection;

public class Simulation {

    private double deltaTime = 0.001f;
    private double simulationTime;
    private ArrayList<TerminalTag> circuit;

    private boolean shortCircuited = false;
    private List<TerminalTag> flatCircuit;

    public Simulation() {
        this.circuit = new ArrayList<>();
        this.simulationTime = 0;

    }

    public void tick() {
        this.flatCircuit = getFlattenedCircuit();

        this.deltaTime = 0.001f;
        for (TerminalTag item : flatCircuit) {
            if (item instanceof PowerSource)
                ((PowerSource) item).updateVoltage(simulationTime);

            if (item instanceof IdealAC && 1 / deltaTime / 10 < ((IdealAC) item).getFrequency())
                deltaTime = 1.0f / (((IdealAC) item).getFrequency() * 10.0f);
        }

        List<Set<Terminal>> nodes = discoverNodes();
        if (!nodes.isEmpty())
            solve(nodes);

        simulationTime += deltaTime;
    }

    public void addItemToCircuit(TerminalTag item) {
        circuit.add(item);
    }

    public void removeItemFromCircuit(TerminalTag item) {
        circuit.remove(item);
    }

    public double getSimulationTime() {
        return simulationTime;
    }

    public boolean hasShortCircuit() {
        return shortCircuited;
    }

    public void resetShortCircuit() {
        shortCircuited = false;
    }

    private void flattenItem(TerminalTag item, List<TerminalTag> flat) {
        if (item instanceof Composite) {
            for (TerminalTag subItem : ((Composite) item).getComponents()) {
                flattenItem(subItem, flat);
            }
        } else {
            flat.add(item);
        }
    }

    private List<TerminalTag> getFlattenedCircuit() {
        List<TerminalTag> flat = new ArrayList<>();
        for (TerminalTag item : circuit) {
            flattenItem(item, flat);
        }
        return flat;
    }

    private void solve(List<Set<Terminal>> nodes) {
        // Find a suitable ground reference (0V) to anchor the MNA (Modified Nodal Analysis) equations
        int groundIndex = findGroundNode(nodes);

        int n = nodes.size() - 1;

        List<PowerSource> voltageSources = new ArrayList<>();
        for (TerminalTag item : flatCircuit) {
            if (item instanceof PowerSource)
                voltageSources.add((PowerSource) item);
        }
        int m = voltageSources.size();

        // Construct the MNA matrix blocks: Top-left is nodal conductance, Bottom-right handles ideal voltage sources
        int size = n + m;
        double[][] A = new double[size][size];
        double[] b = new double[size];

        for (TerminalTag item : flatCircuit) {

            if (item instanceof Component) {
                Component comp = (Component) item;
                double conductance = 0.0f;
                double i_hist = 0.0f;

                if (comp.isBroken()) {
                    if (comp.getFailureMode() == Component.FailureMode.OPEN) {
                        conductance = 1e-9f;
                    } else {
                        conductance = 1e9f;
                    }
                    i_hist = 0.0f;
                } else if (comp instanceof Resistor) {
                    conductance = 1.0f / comp.getResistance();
                } else if (comp instanceof Capacitor) {
                    double c = ((Capacitor) comp).getCapacitance();
                    conductance = c / deltaTime;
                    double v_prev = comp.getTerminalOne().getVoltage() - comp.getTerminalTwo().getVoltage();
                    i_hist = conductance * v_prev;
                } else if (comp instanceof Inductor) {
                    double l = ((Inductor) comp).getInductance();
                    conductance = deltaTime / l;
                    i_hist = -comp.getCurrent();
                } else if (comp instanceof Diode) {
                    if (((Diode) comp).isOn()) {
                        conductance = 1.0f / comp.getResistance();
                        i_hist = conductance * ((Diode) comp).getForwardVoltageMin();
                    } else {
                        conductance = 1e-9f;
                    }
                }

                if (conductance == 0.0f)
                    continue;

                int nodeA = assignNode(nodes, comp.getTerminalOne(), groundIndex);
                int nodeB = assignNode(nodes, comp.getTerminalTwo(), groundIndex);

                if (nodeA >= 0)
                    A[nodeA][nodeA] += conductance;
                if (nodeB >= 0)
                    A[nodeB][nodeB] += conductance;
                if (nodeA >= 0 && nodeB >= 0) {
                    A[nodeA][nodeB] -= conductance;
                    A[nodeB][nodeA] -= conductance;
                }

                if (nodeA >= 0)
                    b[nodeA] += i_hist;
                if (nodeB >= 0)
                    b[nodeB] -= i_hist;
            }
        }

        for (int k = 0; k < m; k++) {
            PowerSource src = voltageSources.get(k);
            int nodeP = assignNode(nodes, src.getPositiveTerminal(), groundIndex);
            int nodeN = assignNode(nodes, src.getNegativeTerminal(), groundIndex);

            if (nodeP >= 0) {
                A[nodeP][n + k] += 1;
                A[n + k][nodeP] += 1;
            }
            if (nodeN >= 0) {
                A[nodeN][n + k] -= 1;
                A[n + k][nodeN] -= 1;
            }

            A[n + k][n + k] = 0.0f;
            b[n + k] = src.getVoltage();
        }

        // Solve the Ax = b matrix system to find node voltages and branch currents
        double[] x = gaussianEliminate(A, b);

        for (int i = 0; i < n; i++) {
            int nodeIndex = assignResult(i, groundIndex);
            for (Terminal t : nodes.get(nodeIndex)) {
                t.setVoltage(x[i]);
            }
        }
        for (Terminal t : nodes.get(groundIndex)) {
            t.setVoltage(0);
        }

        for (int k = 0; k < m; k++) {
            PowerSource src = voltageSources.get(k);
            double current = x[n + k];
            src.setCurrent(current);
        }

        for (TerminalTag item : flatCircuit) {
            if (item instanceof Component) {
                Component comp = (Component) item;
                double v = comp.getTerminalOne().getVoltage() - comp.getTerminalTwo().getVoltage();

                comp.setVoltage(v);
                comp.updateCurrent(deltaTime);

                if (comp.checkShortCircuit() && !comp.isBroken()) {
                    comp.broken();
                    shortCircuited = true;
                }
            }
        }
    }

    private int findGroundNode(List<Set<Terminal>> nodes) {
        for (TerminalTag item : flatCircuit) {
            if (item instanceof PowerSource) {
                Terminal neg = ((PowerSource) item).getNegativeTerminal();
                for (int i = 0; i < nodes.size(); i++) {
                    if (nodes.get(i).contains(neg))
                        return i;
                }
            }
        }
        return 0;
    }

    private int assignNode(List<Set<Terminal>> nodes, Terminal t, int groundIndex) {
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).contains(t)) {
                if (i == groundIndex)
                    return -1;
                return i < groundIndex ? i : i - 1;
            }
        }
        return -1;
    }

    private int assignResult(int matrixIndex, int groundIndex) {
        return matrixIndex < groundIndex ? matrixIndex : matrixIndex + 1;
    }

    // Standard Gaussian Elimination with partial pivoting to solve linear systems
    private double[] gaussianEliminate(double[][] A, double[] b) {
        int n = b.length;
        for (int col = 0; col < n; col++) {
            int maxRow = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(A[row][col]) > Math.abs(A[maxRow][col]))
                    maxRow = row;
            }
            double[] tempRow = A[col];
            A[col] = A[maxRow];
            A[maxRow] = tempRow;
            double tempB = b[col];
            b[col] = b[maxRow];
            b[maxRow] = tempB;

            if (Math.abs(A[col][col]) < 1e-9f)
                continue;

            for (int row = col + 1; row < n; row++) {
                double factor = A[row][col] / A[col][col];
                for (int j = col; j < n; j++) {
                    A[row][j] -= factor * A[col][j];
                }
                b[row] -= factor * b[col];
            }
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = b[i];
            for (int j = i + 1; j < n; j++) {
                x[i] -= A[i][j] * x[j];
            }
            if (Math.abs(A[i][i]) > 1e-9f - 1e-10f)
                x[i] /= A[i][i];
            else
                x[i] = 0f;
        }
        return x;
    }

    private List<Set<Terminal>> discoverNodes() {
        Map<Terminal, Set<Terminal>> nodeMap = new HashMap<>();

        for (TerminalTag item : flatCircuit) {
            for (Terminal t : item.getTerminals()) {
                if (!nodeMap.containsKey(t)) {
                    Set<Terminal> group = new HashSet<>();
                    group.add(t);
                    nodeMap.put(t, group);
                }
            }
        }

        for (TerminalTag item : flatCircuit) {
            for (Terminal t : item.getTerminals()) {
                for (Connection wire : t.getWires()) {
                    Terminal other = (wire.getTerminal1() == t) ? wire.getTerminal2() : wire.getTerminal1();

                    Set<Terminal> groupA = nodeMap.get(t);
                    Set<Terminal> groupB = nodeMap.get(other);

                    if (groupB == null)
                        continue;

                    if (groupA != groupB) {
                        groupA.addAll(groupB);
                        for (Terminal m : groupB) {
                            nodeMap.put(m, groupA);
                        }
                    }
                }
            }
        }

        LinkedHashSet<Set<Terminal>> uniqueGroups = new LinkedHashSet<>(nodeMap.values());
        return new ArrayList<>(uniqueGroups);
    }
}
