package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.validateOrCreateLabel;
import static logic.expansionContext.ExpansionContext.validateOrCreateVariable;

public class ConstantAssignmentInstruction extends AbstractInstruction implements SyntheticInstruction, SimpleInstruction{

    private final long constantValue;

    public ConstantAssignmentInstruction(Variable variable, long instructionNumber,long constantValue,Instruction parent) {
        super(InstructionData.CONSTANT_ASSIGNMENT,variable, instructionNumber,2,InstructionType.SYNTHETIC,parent);
        this.constantValue = constantValue;
    }

    public ConstantAssignmentInstruction(Variable variable,Label label,long instructionNumber,long constantValue,Instruction parent) {
        super(InstructionData.CONSTANT_ASSIGNMENT, variable,label, instructionNumber,2,InstructionType.SYNTHETIC,parent);
        this.constantValue = constantValue;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long instructionNumber) {
        long k = this.constantValue;
        Variable variable = this.getVariable();
        List<Instruction> instructions = new ArrayList<>();
        Instruction expansionInstruction;

        expansionInstruction = new ZeroVariableInstruction(variable,this.getLabel(), instructionNumber,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        for (int i = 0; i < k; i++) {
            expansionInstruction = new IncreaseInstruction(variable, instructionNumber,this);
            instructions.add(expansionInstruction);
            instructionNumber++;
        }

        return instructions;
    }

    @Override
    public Label execute(ExecutionContext context) {
        context.updateVariable(getVariable(), constantValue);
        return FixedLabel.EMPTY;
    }

    @Override
    public String getInstructionDescription(){

        return (getVariable().getRepresentation() + " <- " + constantValue);
    }

    @Override
    public Instruction QuoteFunctionExpandHelper(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Map<String, String> oldAndNew, Instruction parent){
        Instruction newInstruction;
        Variable variable, newVariableImpl;
        Label label, newLabelImpl;

        //check label
        label = this.getLabel();
        newLabelImpl = validateOrCreateLabel(label, usedLabelsNumbers, oldAndNew);

        //check variable
        variable = this.getVariable();
        newVariableImpl = validateOrCreateVariable(variable, zUsedNumbers, oldAndNew);

        newInstruction = new ConstantAssignmentInstruction(newVariableImpl, newLabelImpl, this.constantValue, instructionNumber, parent);

        return newInstruction;
    }

    @Override
    public Instruction cloneWithDifferentNumber(long number){
        Instruction newInstruction;
        newInstruction = new ConstantAssignmentInstruction(this.getVariable(),this.getLabel(), this.constantValue, number, this.getParent());
        return newInstruction;
    }
}
