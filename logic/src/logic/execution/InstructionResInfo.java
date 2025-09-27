package logic.execution;

public class InstructionResInfo {
    private final long input;
    private final int cycles;


public InstructionResInfo(long a, int b)
{
    this.input = a;
    this.cycles = b;
}

public long getInput() {
    return input;
}

public int getCycles() {
    return cycles;
}
}
