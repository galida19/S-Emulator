package logic.program;

import logic.instruction.Instruction;
import logic.variable.Variable;
import  java.util.List;
import logic.label.Label;


public interface Program {

    String getName();
    List<Variable> getAllVariables();
    List<Label> getAllLabels();
    List<Instruction> getInstructions();
    void addInstruction(Instruction instruction);
    int calculateMaxDegree();
    boolean validate();
    int getDegree();
    int findMaxDepth();

}
