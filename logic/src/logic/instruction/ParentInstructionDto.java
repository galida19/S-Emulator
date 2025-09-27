package logic.instruction;

import logic.program.Program;

public class ParentInstructionDto {
    private final String label;
    private final String description;
    private final char type;
    private final long instructionNumber;
    private final int cycles;

    public ParentInstructionDto(Instruction instruction, Program program) {
        this.label = instruction.getLabel().getLabelName();
        if(instruction instanceof SimpleInstruction simpleInstruction)
            this.description = simpleInstruction.getInstructionDescription();
        else {
            if(instruction instanceof ComplexInstruction complexInstruction)
                this.description = complexInstruction.getInstructionDescription(program);
            else
                this.description = "";
        }
        this.type = instruction.getInstructionType().getType();
        this.instructionNumber = instruction.getInstructionNumber();
        this.cycles = instruction.cycles();
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
    public char getType() { return type; }
    public long getInstructionNumber() { return instructionNumber; }
    public int getCycles() { return cycles; }

}
