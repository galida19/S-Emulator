package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

import java.util.Map;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.validateOrCreateLabel;
import static logic.expansionContext.ExpansionContext.validateOrCreateVariable;

public class DecreaseInstruction extends AbstractInstruction implements BasicInstruction, SimpleInstruction{

    public DecreaseInstruction(Variable variable,long instructionNumber,Instruction parent) {
        super(InstructionData.DECREASE,variable,instructionNumber,0,InstructionType.BASIC,parent);
    }

    public DecreaseInstruction(Variable variable,Label label,long instructionNumber,Instruction parent) {
        super(InstructionData.DECREASE, variable,label,instructionNumber,0,InstructionType.BASIC,parent);
    }

    @Override
    public Instruction copyWithNumber(long newNumber) {
        return new DecreaseInstruction(getVariable(),getLabel(), newNumber,this.getParent());
    }

    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        variableValue = variableValue - 1;
        if(variableValue<0){
            variableValue = 0;
        }
        context.updateVariable(getVariable(),variableValue);
        return FixedLabel.EMPTY;
    }

    @Override
    public String getInstructionDescription(){

        return (getVariable().getRepresentation() + " <- " + getVariable().getRepresentation() + " - 1");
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

        newInstruction = new DecreaseInstruction(newVariableImpl, newLabelImpl, instructionNumber, parent);

        return newInstruction;
    }

    @Override
    public Instruction cloneWithDifferentNumber(long number){
        Instruction newInstruction;
        newInstruction = new DecreaseInstruction(this.getVariable(),this.getLabel(), number, this.getParent());
        return newInstruction;
    }
}
