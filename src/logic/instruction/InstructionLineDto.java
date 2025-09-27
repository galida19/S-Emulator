package logic.instruction;

import logic.label.Label;
import logic.program.Program;
import logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;

public class InstructionLineDto {

    private final long lineNumber;
    private final char type;
    private final String label;
    private final int cycles;
    private final String instructionDescription;
    private final List<ParentInstructionDto> parentInstruction;
    private final List<String> allVariables;
    private final List<String> allLabels;

    public InstructionLineDto(Instruction ins, Program program) {
        lineNumber = ins.getInstructionNumber();
        type = ins.getInstructionType().getType();
        cycles = ins.cycles();
        label = ins.getLabel().getLabelName();
        parentInstruction = buildLineage(ins, program);

        if(ins instanceof SimpleInstruction simpleInstruction)
            this.instructionDescription = simpleInstruction.getInstructionDescription();
        else {
            if(ins instanceof ComplexInstruction complexInstruction){
                this.instructionDescription = complexInstruction.getInstructionDescription(program);
            }
            else
                this.instructionDescription = "";
        }

        allVariables = new ArrayList<>();
        List<Variable> variables = ins.getVariables();

        for (Variable variable : variables) {
            if(variable!=null)
            {
                allVariables.add(variable.getRepresentation());
            }
        }

        allLabels = new ArrayList<>();
        List<Label> labels = ins.getLabels();

        for (Label label : labels) {
            if(label!=null)
            allLabels.add(label.getLabelName());
        }
    }

    private static List<ParentInstructionDto> buildLineage(Instruction ins,Program program) {
        List<ParentInstructionDto> list = new ArrayList<>();
        Instruction p = ins.getParent();
        while (p != null) {
            list.add(new ParentInstructionDto(p, program));
            p = p.getParent();
        }
        return list;
    }

    public  List<String> getAllVariables() {
        return allVariables;
    }

    public List<String> getAllLabels() {
        return allLabels;
    }

    public String getInstructionDescription() { return instructionDescription; }
    public long getLineNumber() { return lineNumber; }
    public char getType() { return type; }
    public int getCycles() { return cycles; }
    public String getLabel() { return label; }
    public List<ParentInstructionDto> getParentListInstruction() { return parentInstruction; }
}

