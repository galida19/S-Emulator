package logic.execution;

import logic.label.Label;

public class ComplexResultRunExecute {
    private final Label nextLabel;
    private final int cycles;


    public ComplexResultRunExecute(Label nextLabel, int runCycles) {
        this.nextLabel = nextLabel;
        this.cycles = runCycles;
    }

    public Label getNextLabel() {
        return nextLabel;
    }

    public int getCycles() {
        return cycles;
    }
}
