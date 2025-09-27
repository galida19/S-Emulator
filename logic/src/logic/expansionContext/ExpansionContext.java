package logic.expansionContext;

import logic.function.Function;
import logic.label.FixedLabel;
import logic.label.LabelImpl;
import logic.program.Program;
import logic.program.ProgramImpl;
import logic.variable.Variable;
import logic.label.Label;
import logic.variable.VariableType;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static logic.mapping.ProgramMapper.toVariable;

public class ExpansionContext {

    public static int findFreeZNumber(Set<Integer> availableNumbers) {

       int zNumber = 1;
       while (availableNumbers.contains(zNumber))
           zNumber++;
       return zNumber;
    }

    public static int findFreeLabelNumber(Set<Integer> availableNumbers) {

        int labelNumber = 1;
        while (availableNumbers.contains(labelNumber))
            labelNumber++;
        return labelNumber;
    }

    public static Set<Integer> getUsedNumbersLabels(List<Label> labels) {

        Set<Integer> usedNumbers = new HashSet<>();
        for (Label label : labels) {
            if(label instanceof LabelImpl labelImpl)
            {
                String labelName = label.getLabelName();
                int usedNumber = Integer.parseInt(labelName.substring(1));
                usedNumbers.add(usedNumber);
            }
        }
        return usedNumbers;
    }

    public static Set<Integer> getUsedNumbersZ(List<Variable> variables) {

        Set<Integer> usedNumbers = new HashSet<>();
        for (Variable variable : variables) {
            if(variable.getVariableType() == VariableType.WORK)
            {
                int usedNumber  = variable.getNumber();
                usedNumbers.add(usedNumber);
            }
        }
        return usedNumbers;
    }

    public static Variable validateOrCreateVariable(Variable original,
                                                    Set<Integer> zUsedNumbers,
                                                    Map<String, String> oldAndNew) {
        if (original == null) return null;

        String key = original.getRepresentation();
        String mapped = oldAndNew.get(key);
        if (mapped != null) {
            return toVariable(mapped);
        }

        Variable result;
        int num = original.getNumber();
        int freeZNumber;

        if (original.getVariableType() != VariableType.WORK) {
            freeZNumber = findFreeZNumber(zUsedNumbers);
            String newZ = "z" + freeZNumber;
            result = toVariable(newZ);
            zUsedNumbers.add(freeZNumber);
        } else {
            if (zUsedNumbers.contains(num)) {
                freeZNumber = findFreeLabelNumber(zUsedNumbers);
                String newZ = "z" + freeZNumber;
                result = toVariable(newZ);
                zUsedNumbers.add(freeZNumber);
            } else {
                result = original;
                zUsedNumbers.add(num);
            }
        }

        oldAndNew.put(key, result.getRepresentation());
        return result;
    }

    public static Label validateOrCreateLabel(Label original,
                                              Set<Integer> usedLabelsNumbers,
                                              Map<String, String> oldAndNew) {
        if (original == null || original == FixedLabel.EMPTY) {
            return FixedLabel.EMPTY;
        }

        String key = original.getLabelName();
        String mapped = oldAndNew.get(key);
        if (mapped != null) {
            int n = Integer.parseInt(mapped.substring(1));
            return new LabelImpl(n);
        }

        Label result;

        if (original == FixedLabel.EXIT) {
            int newNumberLabel = findFreeLabelNumber(usedLabelsNumbers);
            usedLabelsNumbers.add(newNumberLabel);
            result = new LabelImpl(newNumberLabel);
            oldAndNew.put(key, result.getLabelName());
            return result;
        }

        if (original instanceof LabelImpl li) {
            int n = li.getNumber();
            if (usedLabelsNumbers.contains(n)) {
                int newNumberLabel = findFreeLabelNumber(usedLabelsNumbers);
                usedLabelsNumbers.add(newNumberLabel);
                result = new LabelImpl(newNumberLabel);
            } else {
                usedLabelsNumbers.add(n);
                result = original;
            }
            oldAndNew.put(key, result.getLabelName());
            return result;
        }

        return FixedLabel.EMPTY;
    }

    public static Function findFunctionInProgram(List<Program> functions, String functionName) {
        Function functionToRun = null;
        for (Program function : functions) {
            if(function instanceof Function f) {
                if(functionName.equals(f.getName())) {
                    functionToRun = f;
                    break;
                }
            }
        }
        return functionToRun;
    }

    public static void copyFunctions(Program from, Program to) {
        if (from instanceof ProgramImpl f && to instanceof ProgramImpl t) {
            for (Program fn : f.getFunctions()) {
                t.addFunction(fn);
            }
        }
    }


}
