package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.label.LabelImpl;
import logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.*;

public class JumpZeroInstruction extends AbstractInstruction implements SyntheticInstruction,JumpInstruction, SimpleInstruction{

    private final Label jzLabel;

    public JumpZeroInstruction(Variable variable,long instructionNumber,Label jnzLabel,Instruction parent) {
        super(InstructionData.JUMP_ZERO, variable,instructionNumber,2,InstructionType.SYNTHETIC,parent);
        this.jzLabel = jnzLabel;
    }

    public JumpZeroInstruction(Variable variable,Label label,long instructionNumber,Label jnzLabel,Instruction parent) {
        super(InstructionData.JUMP_ZERO, variable,label, instructionNumber,2,InstructionType.SYNTHETIC,parent);
        this.jzLabel = jnzLabel;
    }

    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        if(variableValue == 0)
            return jzLabel;
        else return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long instructionNumber) {
        Variable variable = this.getVariable();
        List<Instruction> instructions = new ArrayList<>();
        Instruction expansionInstruction;
        Label newFreeLabel;
        int freeLabelNumber;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newFreeLabel = new LabelImpl(freeLabelNumber);//L1
        usedLabelsNumbers.add(freeLabelNumber);

        expansionInstruction = new JumpNotZeroInstruction(variable,instructionNumber,newFreeLabel,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new GotoLabelInstruction(null,instructionNumber,jzLabel,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new NeutralInstruction(Variable.RESULT, newFreeLabel, instructionNumber,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        return instructions;
    }

    @Override
    public List<Label> getLabels()
    {
        List<Label> labels = new ArrayList<>();
        labels.add(getLabel());
        labels.add(jzLabel);
        return labels;
    }

    @Override
    public String getInstructionDescription(){
        return ("IF " + getVariable().getRepresentation() + " = 0 " + "GOTO " + jzLabel.getLabelName());
    }

    @Override
    public Label getTargetLabel(){
        return jzLabel;
    }

    @Override
    public Instruction QuoteFunctionExpandHelper(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Map<String, String> oldAndNew, Instruction parent){
        Instruction newInstruction;
        Label label, newLabelImpl, newJZLabel;
        Variable variable, newVariableImpl;

        //check label
        label = this.getLabel();
        newLabelImpl = validateOrCreateLabel(label, usedLabelsNumbers, oldAndNew);

        //check variable
        variable = this.getVariable();
        newVariableImpl = validateOrCreateVariable(variable, zUsedNumbers, oldAndNew);

        //check JZ label
        newJZLabel = validateOrCreateLabel(this.jzLabel, usedLabelsNumbers, oldAndNew);

        newInstruction = new JumpZeroInstruction(newVariableImpl, newJZLabel, instructionNumber,newLabelImpl, parent);

        return newInstruction;
    }

    @Override
    public Instruction cloneWithDifferentNumber(long number){
        Instruction newInstruction;
        newInstruction = new JumpZeroInstruction(this.getVariable(),this.jzLabel,number, this.getLabel(), this.getParent());
        return newInstruction;
    }
}
