package logic.program;

import logic.expansionContext.ExpansionContext;
import logic.instruction.*;

import java.util.*;

import logic.label.FixedLabel;
import logic.variable.Variable;
import logic.label.Label;

import static logic.expansionContext.ExpansionContext.copyFunctions;


public class ProgramImpl implements Program {

    private final String name;
    private final List<Instruction> instructions;
    private final List<Label> labels;
    private final List<Variable> variables;
    private final int degree;
    private final List<Program> functions;

    public ProgramImpl(String name, int degree) {
        this.name = name;
        instructions = new ArrayList<>();
        labels = new ArrayList<>();
        variables = new ArrayList<>();
        this.degree = degree;
        functions = new ArrayList<>();

    }

    @Override
    public int getDegree() {
        return degree;
    }

    public void addInstruction(Instruction instruction) {

        instructions.add(instruction);

        List<Label> allLabels;
        allLabels = instruction.getLabels();
        for (Label label : allLabels) {
            labels.add(label);
        }

        List<Variable> allInputs;
        allInputs = instruction.getVariables();
        for (Variable variable : allInputs) {
            variables.add(variable);
        }
    }

    @Override
    public boolean validate() {
        List<Instruction> instructions = getInstructions();
        if (instructions == null) return false;

        Set<String> seen = new HashSet<>();
        for (int i = 0; i < instructions.size(); i++) {
            Label lbl = instructions.get(i).getLabel();
            String name;
            name = lbl.getLabelName();
            if (!name.isEmpty()) {
                seen.add(name);
            }
        }

        for (Instruction instr : instructions) {
            if (instr instanceof JumpInstruction ji) {
                Label targetLbl = ji.getTargetLabel();
                String target = (targetLbl == null) ? "" : targetLbl.getLabelName();
                if (target.isEmpty()) return false;
                if (!seen.contains(target)&& targetLbl != FixedLabel.EXIT) {
                    return false;
                }
            }
        }
        return true;
    }


    public Program expandProgram(Program programToExpand, int degreeToExpand) {

        if (degreeToExpand <= 0) {
            return programToExpand;
        }

        int nextDegree = programToExpand.getDegree() + 1;
        Program next = expandOnce(programToExpand, nextDegree);

        copyFunctions(programToExpand, next);

        return expandProgram(next, degreeToExpand - 1);
    }

    public Program expandOnce(Program programToExpand, int nextDegree) {
        ProgramImpl nextExpandedProgram = new ProgramImpl(programToExpand.getName(), nextDegree);

        Set<Integer> zUsedNumbers     = ExpansionContext.getUsedNumbersZ(programToExpand.getAllVariables());
        Set<Integer> usedLabelsNumbers = ExpansionContext.getUsedNumbersLabels(programToExpand.getAllLabels());

        long instructionNumber = 1;

        for (Instruction instruction : programToExpand.getInstructions()) {

            if (instruction instanceof BasicInstruction basicInstruction) {
                Instruction copyIns = basicInstruction.copyWithNumber(instructionNumber);
                nextExpandedProgram.addInstruction(copyIns);
                instructionNumber++;

            } else if (instruction instanceof SyntheticInstruction synthInstruction) {

                List<Instruction> expanded =
                        synthInstruction.expand(zUsedNumbers, usedLabelsNumbers, instructionNumber);
                for (Instruction inst : expanded) {
                    nextExpandedProgram.addInstruction(inst);
                }
                instructionNumber += expanded.size();

            } else if (instruction instanceof ComplexInstruction complexInstruction) {
                List<Instruction> expanded =
                        complexInstruction.expand(zUsedNumbers, usedLabelsNumbers, instructionNumber, programToExpand);

                for (Instruction inst : expanded) {
                    nextExpandedProgram.addInstruction(inst);
                }
                instructionNumber += expanded.size();
            }
        }

        return nextExpandedProgram;
    }


    @Override
    public String getName() { return name; }

    @Override
    public List<Variable> getAllVariables() { return variables; }

    @Override
    public List<Label> getAllLabels() { return labels; }

    @Override
    public List<Instruction> getInstructions() { return instructions; }


    @Override
    public int calculateMaxDegree() {
        if (instructions == null || instructions.isEmpty()) return 0;
        int max = Integer.MIN_VALUE;
        for (Instruction ins : instructions) {
            int d = ins.getDegreeOfExpansion();
            if (d > max) max = d;
        }
        return max;
    }

    public List<Program> getFunctions(){
        return functions;
    }

    public void addFunction(Program function){
        this.functions.add(function);
    }

    @Override
    public int findMaxDepth(){
        List<Instruction> instructions = this.getInstructions();
        List<Program> functions = this.getFunctions();
        int maxDepth = 0, currentDepth;
        for (Instruction instruction : instructions) {
            if(instruction instanceof ComplexInstruction complexInstruction) {
                currentDepth = complexInstruction.findDepthOfFunction();
                if(currentDepth > maxDepth) {
                    maxDepth = currentDepth;
                }
            }
        }

        for(Program function : functions){
            currentDepth = function.findMaxDepth();
            if(currentDepth > maxDepth) {
                maxDepth = currentDepth;
            }
        }
        return maxDepth;
    }


}
