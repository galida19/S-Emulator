package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.Label;
import logic.variable.Variable;
import logic.variable.VariableImpl;
import logic.variable.VariableType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.findFreeZNumber;
import static logic.expansionContext.ExpansionContext.validateOrCreateLabel;

public class GotoLabelInstruction extends AbstractInstruction implements SyntheticInstruction, SimpleInstruction{

    private final Label gotoLabel;

    public  GotoLabelInstruction(Variable variable,long instructionNumber,Label gotoLabel,Instruction parent) {
        super(InstructionData.GOTO_LABEL, variable,instructionNumber,1,InstructionType.SYNTHETIC,parent);
        this.gotoLabel = gotoLabel;
    }

    public GotoLabelInstruction(Variable variable,Label label,long instructionNumber,Label gotoLabel,Instruction parent) {
        super(InstructionData.GOTO_LABEL, variable,label, instructionNumber,1,InstructionType.SYNTHETIC,parent);
        this.gotoLabel = gotoLabel;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long instructionNumber) {
        Variable variable = this.getVariable();
        List<Instruction> instructions = new ArrayList<>();
        Instruction expansionInstruction;
        Variable newVariableZ;
        int freeZNumber;

        freeZNumber = findFreeZNumber(zUsedNumbers);
        newVariableZ = new VariableImpl(VariableType.WORK, freeZNumber);//z1
        zUsedNumbers.add(freeZNumber);


        expansionInstruction = new IncreaseInstruction(newVariableZ,this.getLabel(),instructionNumber,this);//z1<-z1+1
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new JumpNotZeroInstruction(newVariableZ,instructionNumber,gotoLabel,this);//IF z1!=0 GOTO L
        instructions.add(expansionInstruction);
        instructionNumber++;

        return instructions;
    }

    @Override
    public Label execute(ExecutionContext context) {
        return  gotoLabel;
    }

    @Override
    public List<Label> getLabels()
    {
        List<Label> labels = new ArrayList<>();
        labels.add(getLabel());
        labels.add(gotoLabel);
        return labels;
    }

    @Override
    public String getInstructionDescription(){

        return ("GOTO " + gotoLabel.getLabelName());
    }

    @Override
    public Instruction QuoteFunctionExpandHelper(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Map<String, String> oldAndNew, Instruction parent){
        Instruction newInstruction;
        Label label, newLabelImpl, gotoLabel, newGotoLabelImpl;

        //check label
        label = this.getLabel();
        newLabelImpl = validateOrCreateLabel(label, usedLabelsNumbers, oldAndNew);

        //check goto label
        gotoLabel = this.gotoLabel;
        newGotoLabelImpl = validateOrCreateLabel(gotoLabel, usedLabelsNumbers, oldAndNew);

        newInstruction = new GotoLabelInstruction(null, newLabelImpl,instructionNumber, newGotoLabelImpl, parent);

        return newInstruction;
    }

    @Override
    public Instruction cloneWithDifferentNumber(long number){
        Instruction newInstruction;
        newInstruction = new GotoLabelInstruction(this.getVariable(),this.getLabel(), number,this.gotoLabel, this.getParent());
        return newInstruction;
    }
}
