package logic.instruction;

import logic.execution.ComplexResultRunExecute;
import logic.execution.ExecutionContext;
import logic.program.Program;

import java.util.List;
import java.util.Set;

public interface ComplexInstruction {
    List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Program program);
    String getInstructionDescription(Program program);
    void updateDegreeOfExpansion(Program program);
    int findDepthOfFunction();
    public ComplexResultRunExecute execute(ExecutionContext context, Program program);
}
