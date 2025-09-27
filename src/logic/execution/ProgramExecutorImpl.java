package logic.execution;

import logic.instruction.ComplexInstruction;
import logic.instruction.Instruction;
import logic.instruction.SimpleInstruction;
import logic.label.FixedLabel;
import logic.program.Program;
import logic.variable.Variable;
import logic.label.Label;
import logic.variable.VariableImpl;
import logic.variable.VariableType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgramExecutorImpl implements ProgramExecutor{

    private final Program Rootprogram;
    private final Program currentProgram;


    public ProgramExecutorImpl(Program program, Program currentProgram) {
        this.Rootprogram = program;
        this.currentProgram = currentProgram;
    }

    @Override
    public ExecutionRunDto run(int degreeOfExpansion, long runNumber,Map<String, Long> originalInputs,long... input) {

         int cycles = 0;

        ExecutorImpl context = new ExecutorImpl();

        int i = 0;
        for (Map.Entry<String, Long> e : originalInputs.entrySet()) {
            long val = input[i];
            String key = e.getKey();
            int n = Integer.parseInt(key.substring(1));
            Variable target = new VariableImpl(VariableType.INPUT, n);
            context.updateVariable(target, val);
            i++;
        }

        for (Variable v : currentProgram.getAllVariables()) {
            if (v == null) continue;
            if (v.getVariableType() != VariableType.INPUT) {
                context.updateVariable(v, 0L);
            }
        }

        int inputIdx = 0;
        List<Instruction> instructions = currentProgram.getInstructions();
        Label nextLabel;
        ComplexResultRunExecute complexLabel;

        while (inputIdx >= 0 && inputIdx < instructions.size()) {
            Instruction instruction = instructions.get(inputIdx);

            if(instruction instanceof SimpleInstruction simple)
            {
                nextLabel = simple.execute(context);
            }
            else {//complex
                ComplexInstruction complex =  (ComplexInstruction) instruction;
                //System.out.println("Calling QUOTE with root=" + Rootprogram.getName()+ "and ins" + complex.getInstructionDescription(Rootprogram));
                complexLabel = complex.execute(context,Rootprogram);
                nextLabel = complexLabel.getNextLabel();
                cycles = cycles + complexLabel.getCycles();
            }

            cycles = cycles + instruction.cycles();

            if (nextLabel == FixedLabel.EMPTY) {
                inputIdx++;
            }
            else if (nextLabel != FixedLabel.EXIT) {
                inputIdx = 0;
                for (Instruction instruction2 : instructions) {
                    if (instruction2.getLabel().getLabelName().equals(nextLabel.getLabelName())) {
                        break;
                    } else
                        inputIdx++;
                }
            } else if (nextLabel == FixedLabel.EXIT) {
                break;
            }

        }
        //System.out.println("cycles: " + cycles);
        long y = context.getVariableValue(Variable.RESULT);
        LinkedHashMap<String, Long> variablesValues = context.getAllVariables();

        ExecutionRunDto result = new ExecutionRunDto(runNumber, degreeOfExpansion, y, input, cycles,variablesValues);
        return result;

    }

    private static int getNextLabelIndex(List<Instruction> instructions,String labelName) {
        int i=0;
        for ( i = 0; i < instructions.size(); i++) {
            Instruction instruction = instructions.get(i);
                    String name = instruction.getLabel().getLabelName();
                    if(labelName.equals(name)) {
                        return i;
                    }

        }
        return i;
    }


    @Override
    public Map<Variable, Long> variableState() {
        return Map.of();
    }
}
