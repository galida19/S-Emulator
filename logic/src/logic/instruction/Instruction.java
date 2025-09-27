package logic.instruction;

import logic.label.Label;
import logic.variable.Variable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Instruction {

    String getName();
    int cycles();
    Label getLabel();
    Variable getVariable();
    List<Variable> getVariables();
    List<Label> getLabels();
    long getInstructionNumber();
    InstructionType getInstructionType();
    int getDegreeOfExpansion();
    Instruction getParent();
    Instruction QuoteFunctionExpandHelper(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Map<String, String> oldAndNew, Instruction parent);
    public Instruction cloneWithDifferentNumber(long instructionNumber);
}
