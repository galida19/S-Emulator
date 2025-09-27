package logic.function;

import logic.instruction.Instruction;
import logic.instruction.InstructionLineDto;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.label.LabelImpl;
import logic.program.Program;
import logic.variable.Variable;
import logic.variable.VariableType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FunctionDto implements ProgramFunctionDto{
    private final String functionName;
    private final List<InstructionLineDto> instructions;
    private final List<String> inputVariablesInOrder;
    private final List<String> allVariablesInOrder;
    private final List<String> labelsInOrder;
    private final int functionDegree;
    private final int maxDegree;
    private final String userString;


    public FunctionDto(Program function, Program program) {
        Function functionToDto = (Function) function;

        this.functionName = function.getName();

        this.inputVariablesInOrder = new ArrayList<>();
        this.labelsInOrder = new ArrayList<>();
        this.allVariablesInOrder = new ArrayList<>();

        List<Integer> labelsNumbers = new ArrayList<>();
        List<Integer> inputVariablesNumbers = new ArrayList<>();
        List<Integer> workVariablesNumbers = new ArrayList<>();

        List<Variable> allVars = function.getAllVariables();
        List<Label> labels = function.getAllLabels();

        boolean sawExit = false;
        boolean sawY = false;
        int num;
        for (Label label : labels) {
            if (label instanceof LabelImpl labelImpl) {
                num = (labelImpl.getNumber());
                if (labelsNumbers.contains(num) == false) {
                    labelsNumbers.add(num);
                }
            }

            if (label == FixedLabel.EXIT)
                sawExit = true;
        }

        Collections.sort(labelsNumbers);
        for (Integer number : labelsNumbers) {
            labelsInOrder.add(("L" + number));
        }

        if (sawExit)
            labelsInOrder.add(FixedLabel.EXIT.getLabelName());


       // System.out.println(allVars);
        for (Variable variable : allVars) {
            if (variable != null) {
                if (variable.getVariableType() == VariableType.INPUT) {
                    num = (variable.getNumber());
                    if (inputVariablesNumbers.contains(num) == false) {
                        inputVariablesNumbers.add(num);
                    }
                }
                if (variable.getVariableType() == VariableType.WORK) {
                    num = (variable.getNumber());
                    if (inputVariablesNumbers.contains(num) == false) {
                        workVariablesNumbers.add(num);
                    }
                }
                if (variable == Variable.RESULT) {
                        sawY = true;
                }
            }
        }

            Collections.sort(inputVariablesNumbers);
            Collections.sort(workVariablesNumbers);

            if (sawY) {
                allVariablesInOrder.add("y");
            }

            for (Integer number : inputVariablesNumbers) {
                inputVariablesInOrder.add(("x" + number));
                allVariablesInOrder.add(("x" + number));
            }

            for (Integer number : workVariablesNumbers) {
                allVariablesInOrder.add(("z" + number));
            }

            List<Instruction> functionInstruction = function.getInstructions();
            this.instructions = new ArrayList<>();

            for (Instruction instruction : functionInstruction) {
                this.instructions.add(new InstructionLineDto(instruction, program));
            }
        this.functionDegree = function.getDegree();
        this.userString = functionToDto.getUserString();

        this.maxDegree = function.calculateMaxDegree();
        System.out.println(allVariablesInOrder);
        }


    @Override
    public List<String> getAllTypeVariablesInOrder()
    {
        return allVariablesInOrder;
    }

    @Override
    public  String getProgramName() {
        return functionName;
    }

    @Override
    public List<String> getInputNames() {
        return inputVariablesInOrder;
    }

    @Override
    public List<String> getLabelNames() {
        return labelsInOrder;
    }

    @Override
    public List<InstructionLineDto> getInstructions() {
        return instructions;
    }

    @Override
    public int getDegree() {
        return functionDegree;
    }

    @Override
    public int getMaxDegree() {
        return maxDegree;
    }

}
