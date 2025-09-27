package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.Label;

public interface SimpleInstruction {
    Label execute(ExecutionContext context);
    String getInstructionDescription();
}
