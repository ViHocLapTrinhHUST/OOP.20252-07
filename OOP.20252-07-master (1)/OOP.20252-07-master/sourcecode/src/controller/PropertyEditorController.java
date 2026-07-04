package controller;

import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.impedant.Capacitor;
import circuit.objects.components.impedant.Inductor;
import circuit.objects.components.impedant.Component;
import circuit.objects.components.diode.Diode;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.meter.AmpereMeter;
import circuit.objects.components.meter.VoltageMeter;
import circuit.objects.components.meter.Oscilloscope;
import circuit.objects.components.interfaces.Switch;
import circuit.objects.components.power_source.DC;
import circuit.objects.components.power_source.AC;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import view.VisualComponent;

public class PropertyEditorController {

    private final VBox propertyEditorContainer;

    public PropertyEditorController(VBox propertyEditorContainer) {
        this.propertyEditorContainer = propertyEditorContainer;
    }

    public void showPropertyEditor(VisualComponent visual) {
        TerminalTag backend = visual.getBackendComponent();

        // Clear previous properties
        propertyEditorContainer.getChildren().clear();

        // Set Header
        Label title = new Label("Edit " + backend.getClass().getSimpleName());
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        propertyEditorContainer.getChildren().add(title);

        if (!"SANDBOX".equals(GameState.selectedLevelKey)) {
            Label noEdit = new Label("Attributes can only be edited in Sandbox Mode.");
            noEdit.setStyle("-fx-text-fill: #888; -fx-wrap-text: true;");
            propertyEditorContainer.getChildren().add(noEdit);
            return;
        }

        if (backend instanceof AmpereMeter || backend instanceof VoltageMeter || backend instanceof Oscilloscope || backend instanceof Switch) {
            Label noProps = new Label("This component cannot be edited.");
            noProps.setStyle("-fx-text-fill: #888;");
            propertyEditorContainer.getChildren().add(noProps);
            return;
        }

        // Dynamically generate inputs based on component type
        if (backend instanceof DC) {
            DC dc = (DC) backend;

            Label voltLabel = new Label("Voltage (V):");
            TextField voltField = new TextField(String.valueOf(dc.getVoltage()));

            Button saveBtn = new Button("Apply");
            saveBtn.setOnAction(e -> {
                try {
                    double newVoltage = Double.parseDouble(voltField.getText());
                    dc.setVoltage(newVoltage);
                    System.out.println("DC Voltage updated to: " + newVoltage);
                } catch (NumberFormatException ex) {
                    voltField.setText(String.valueOf(dc.getVoltage())); // Revert on invalid input
                }
            });

            propertyEditorContainer.getChildren().addAll(voltLabel, voltField, saveBtn);

        } else if (backend instanceof AC) {
            AC ac = (AC) backend;

            Label voltLabel = new Label("Max Voltage (V):");
            TextField voltField = new TextField(String.valueOf(ac.getMaxVoltage()));

            Label freqLabel = new Label("Frequency (Hz):");
            TextField freqField = new TextField(String.valueOf(ac.getFrequency()));

            Label phaseLabel = new Label("Phase (rad):");
            TextField phaseField = new TextField(String.valueOf(ac.getPhase()));

            Button saveBtn = new Button("Apply");
            saveBtn.setOnAction(e -> {
                try {
                    double newVoltage = Double.parseDouble(voltField.getText());
                    ac.setMaxVoltage(newVoltage);
                    double newFreq = Double.parseDouble(freqField.getText());
                    ac.setFrequency(newFreq);
                    double newPhase = Double.parseDouble(phaseField.getText());
                    ac.setPhase(newPhase);
                } catch (NumberFormatException ex) {
                    voltField.setText(String.valueOf(ac.getMaxVoltage()));
                    freqField.setText(String.valueOf(ac.getFrequency()));
                    phaseField.setText(String.valueOf(ac.getPhase()));
                }
            });

            propertyEditorContainer.getChildren().addAll(voltLabel, voltField, freqLabel, freqField, phaseLabel, phaseField, saveBtn);

        } else if (backend instanceof Resistor) {
            Resistor resistor = (Resistor) backend;

            Label resLabel = new Label("Resistance (\u03A9):");
            TextField resField = new TextField(String.valueOf(resistor.getResistance()));

            Button saveBtn = new Button("Apply");
            saveBtn.setOnAction(e -> {
                try {
                    double newRes = Double.parseDouble(resField.getText());
                    resistor.setResistance(newRes);
                    System.out.println("Resistance updated to: " + newRes);
                } catch (NumberFormatException ex) {
                    resField.setText(String.valueOf(resistor.getResistance()));
                }
            });

            propertyEditorContainer.getChildren().addAll(resLabel, resField, saveBtn);

        } else if (backend instanceof Capacitor) {
            Capacitor capacitor = (Capacitor) backend;

            Label capLabel = new Label("Capacitance (F):");
            TextField capField = new TextField(String.valueOf(capacitor.getCapacitance()));

            Button saveBtn = new Button("Apply");
            saveBtn.setOnAction(e -> {
                try {
                    double newCap = Double.parseDouble(capField.getText());
                    capacitor.setCapacitance(newCap);
                    System.out.println("Capacitance updated to: " + newCap);
                } catch (NumberFormatException ex) {
                    capField.setText(String.valueOf(capacitor.getCapacitance()));
                }
            });

            propertyEditorContainer.getChildren().addAll(capLabel, capField, saveBtn);

        } else if (backend instanceof Inductor) {
            Inductor inductor = (Inductor) backend;

            Label indLabel = new Label("Inductance (H):");
            TextField indField = new TextField(String.valueOf(inductor.getInductance()));

            Button saveBtn = new Button("Apply");
            saveBtn.setOnAction(e -> {
                try {
                    double newInd = Double.parseDouble(indField.getText());
                    inductor.setInductance(newInd);
                    System.out.println("Inductance updated to: " + newInd);
                } catch (NumberFormatException ex) {
                    indField.setText(String.valueOf(inductor.getInductance()));
                }
            });

            propertyEditorContainer.getChildren().addAll(indLabel, indField, saveBtn);

        } else if (backend instanceof Diode) {
            Diode diode = (Diode) backend;

            Label fwdLabel = new Label("Fwd Voltage Min (V):");
            TextField fwdField = new TextField(String.valueOf(diode.getForwardVoltageMin()));

            Label bwdLabel = new Label("Bwd Voltage Max (V):");
            TextField bwdField = new TextField(String.valueOf(diode.getBackwardVoltageMax()));

            Button saveBtn = new Button("Apply");
            saveBtn.setOnAction(e -> {
                try {
                    double fwd = Double.parseDouble(fwdField.getText());
                    diode.setForwardVoltageMin(fwd);
                    double bwd = Double.parseDouble(bwdField.getText());
                    diode.setBackwardVoltageMax(bwd);
                } catch (NumberFormatException ex) {
                    fwdField.setText(String.valueOf(diode.getForwardVoltageMin()));
                    bwdField.setText(String.valueOf(diode.getBackwardVoltageMax()));
                }
            });

            propertyEditorContainer.getChildren().addAll(fwdLabel, fwdField, bwdLabel, bwdField, saveBtn);

        } else {
            Label noProps = new Label("No editable properties.");
            noProps.setStyle("-fx-text-fill: #888;");
            propertyEditorContainer.getChildren().add(noProps);
        }

        // Add Current Limit editor for any Component or PowerSource (DC/AC)
        double currentLimitVal = -1;
        if (backend instanceof Component) {
            currentLimitVal = ((Component) backend).getCurrentLimit();
        } else if (backend instanceof DC) {
            currentLimitVal = ((DC) backend).getCurrentLimit();
        } else if (backend instanceof AC) {
            currentLimitVal = ((AC) backend).getCurrentLimit();
        }

        if (currentLimitVal != -1) {
            Label currLabel = new Label("Current Limit (A):");
            TextField currField = new TextField(String.valueOf(currentLimitVal));

            Button currSaveBtn = new Button("Apply Current Limit");
            currSaveBtn.setOnAction(e -> {
                try {
                    double lim = Double.parseDouble(currField.getText());
                    if (backend instanceof Component) {
                        ((Component) backend).setCurrentLimit(lim);
                    } else if (backend instanceof DC) {
                        ((DC) backend).setCurrentLimit(lim);
                    } else if (backend instanceof AC) {
                        ((AC) backend).setCurrentLimit(lim);
                    }
                } catch (NumberFormatException ex) {
                    currField.setText(String.valueOf(
                        backend instanceof Component ? ((Component)backend).getCurrentLimit() :
                        backend instanceof DC ? ((DC)backend).getCurrentLimit() :
                        ((AC)backend).getCurrentLimit()
                    ));
                }
            });

            propertyEditorContainer.getChildren().addAll(currLabel, currField, currSaveBtn);
        }
    }
}
