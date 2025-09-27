package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

import java.util.Map;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.validateOrCreateLabel;
import static logic.expansionContext.ExpansionContext.validateOrCreateVariable;

public class NeutralInstruction extends AbstractInstruction implements BasicInstruction, SimpleInstruction{

    public NeutralInstruction(Variable variable,long instructionNumber,Instruction parent) {
        super(InstructionData.NEUTRAL,variable,instructionNumber,0,InstructionType.BASIC,parent);
    }

    public NeutralInstruction(Variable variable, Label label,long instructionNumber,Instruction parent) {
        super(InstructionData.NEUTRAL, variable,label,instructionNumber,0,InstructionType.BASIC,parent);
    }

    @Override
    public Instruction copyWithNumber(long newNumber) {
        return new NeutralInstruction(getVariable(),getLabel(), newNumber,this.getParent());
    }

    @Override
    public Label execute(ExecutionContext context) {
         return FixedLabel.EMPTY;
    }

    @Override
    public String getInstructionDescription(){
        return (getVariable().getRepresentation() + " <- " + getVariable().getRepresentation());
    }

    @Override
    public Instruction QuoteFunctionExpandHelper(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Map<String, String> oldAndNew, Instruction parent){
        Instruction newInstruction;
        Label label, newLabelImpl;
        Variable variable, newVariableImpl;

        //check label
        label = this.getLabel();
        newLabelImpl = validateOrCreateLabel(label, usedLabelsNumbers, oldAndNew);

        //check variable
        variable = this.getVariable();
        newVariableImpl = validateOrCreateVariable(variable, zUsedNumbers, oldAndNew);

        newInstruction = new NeutralInstruction(newVariableImpl, newLabelImpl, instructionNumber, parent);

        return newInstruction;
    }

    @Override
    public Instruction cloneWithDifferentNumber(long number){
        Instruction newInstruction;
        newInstruction = new NeutralInstruction(this.getVariable(),this.getLabel(), number, this.getParent());
        return newInstruction;
    }
}
