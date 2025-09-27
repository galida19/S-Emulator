package logic.instruction;

import logic.execution.*;
import logic.function.Function;
import logic.function.FunctionUtils;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.program.Program;
import logic.program.ProgramImpl;
import logic.variable.Variable;

import java.util.*;

import static logic.expansionContext.ExpansionContext.validateOrCreateLabel;
import static logic.expansionContext.ExpansionContext.validateOrCreateVariable;
import static logic.function.FunctionUtils.*;
import static logic.mapping.ProgramMapper.toLabel;
import static logic.mapping.ProgramMapper.toVariable;

public class QuoteInstruction extends AbstractInstruction implements ComplexInstruction {
    private final String functionName;
    private final String functionArguments;

    public QuoteInstruction(Variable variable, String functionName, String functionArguments, long instructionNumber, Instruction parent) {
        super(InstructionData.QUOTE, variable, instructionNumber, 0, InstructionType.SYNTHETIC, parent);
        this.functionName = functionName;
        this.functionArguments = functionArguments;

    }

    public QuoteInstruction(Variable variable, String functionName, String functionArguments, Label label, long instructionNumber, Instruction parent) {
        super(InstructionData.QUOTE, variable, label, instructionNumber, 0, InstructionType.SYNTHETIC, parent);
        this.functionName = functionName;
        this.functionArguments = functionArguments;
    }

    @Override
    public ComplexResultRunExecute execute(ExecutionContext context, Program rootProgram) {
        int runCycles = 0;
        ProgramImpl programImpl = (ProgramImpl) rootProgram;
        List<Program> functions = programImpl.getFunctions();
        Function functionToRun = null;
        long assignedValue = 0L;

        for (Program function : functions) {
            if(function instanceof Function f) {
                if(functionName.equals(f.getName())) {
                    functionToRun = f;
                    break;
                }
            }
        }


        if(functionToRun != null) {
            ProgramExecutor programExecutor = new ProgramExecutorImpl(rootProgram,functionToRun);

            List<String> arguments = splitFunctionArguments(functionArguments);

            long [] inputs = new long[arguments.size()];

            InstructionResInfo res;
            for(int i = 0; i < arguments.size(); i++) {
                res = findInputValue(rootProgram,arguments.get(i), context);
                inputs[i] = res.getInput();
                runCycles += res.getCycles();
            }

            ExecutionRunDto runDetails = programExecutor.run(0, 0, null,inputs);

            if(runDetails!=null) {
                assignedValue = runDetails.getResult();
                context.updateVariable(this.getVariable(), assignedValue);
                runCycles = runDetails.getCycles();
            }
        }

        return new ComplexResultRunExecute(FixedLabel.EMPTY, runCycles);
    }

    public static InstructionResInfo findInputValue(Program program, String argument, ExecutionContext context) {
        long result = 0L;
        int cycles = 0;

        if(!FunctionUtils.isVariableIsAFunction(argument)) {
            result = context.getVariableValue(toVariable(argument));
        }
        else {

            String funcName = FunctionUtils.getFunctionName(argument);
            String funcArgs = FunctionUtils.getFunctionarguments(argument);

            ProgramImpl programImpl = (ProgramImpl) program;
            Program targetFunction = FunctionUtils.findFunction(funcName, programImpl.getFunctions());

            if(targetFunction != null) {
                List<String> innerArgs = FunctionUtils.splitFunctionArguments(funcArgs);
                long[] inputs = new long[innerArgs.size()];
                for(int i = 0; i < innerArgs.size(); i++) {
                    InstructionResInfo res = findInputValue(program, innerArgs.get(i), context);
                    inputs[i] = res.getInput();
                    cycles = cycles + res.getCycles();
                }

                ProgramExecutor executor = new ProgramExecutorImpl(program, targetFunction);
                ExecutionRunDto runDetails = executor.run(0, 0, null,inputs);
                if(runDetails != null) {
                    result = runDetails.getResult();
                    cycles = cycles + runDetails.getCycles();
                }
            }
        }

        return new InstructionResInfo(result,cycles);
    }



    @Override
    public String getInstructionDescription(Program program) {
        String functionUserName = "";

        if(program instanceof ProgramImpl programImpl) {
            List<Program> functions = programImpl.getFunctions();
            for (Program function : functions) {
                if(function instanceof Function f) {
                    if(functionName.equalsIgnoreCase(f.getName())) {
                        functionUserName = f.getUserString();
                        break;
                    }
                }
            }

            if (functionArguments.equals(""))
                return (getVariable().getRepresentation() + " <- " + "(" + functionUserName +  ")");
            else{
                String useStringFunctionArguments = FunctionUtils.generateUserStringFunctionArguments(this.functionArguments, functions);
                return (getVariable().getRepresentation() + " <- " + "(" + functionUserName + "," + useStringFunctionArguments + ")");
            }
        }

        return "";
    }



    public String getFunctionName() {
        return functionName;
    }

    public String getFunctionArguments() {
        return functionArguments;
    }

    @Override
    public List<Variable> getVariables(){
        Set <String> allVariables = new HashSet<>();
        allVariables.add(this.getVariable().getRepresentation());
        boolean isFunction = false, isFunctionName = false, isArg = true;
        String currFunctionArgument="";
        List<Variable> variablesResult = new ArrayList<>();

        if(this.functionArguments.isEmpty()||this.functionArguments.equals("")){
            variablesResult.add(this.getVariable());
            return variablesResult;
        }

        for (int i = 0; i < this.functionArguments.length(); i++) {
            char c = this.functionArguments.charAt(i);
            if(c=='('){
                isFunction = true;
                isFunctionName = true;
                isArg = false;
            }
            else if(c==','){
                if(isFunction){
                    if(isFunctionName){
                        isFunctionName = false;
                        isArg = true;
                    }
                    else {
                        allVariables.add(currFunctionArgument);
                        currFunctionArgument ="";
                    }
                }
                else {
                    allVariables.add(currFunctionArgument);
                    currFunctionArgument = "";
                }
            }
            else if(c==')'){
                isFunction = false;
                isFunctionName = false;
                isArg = true;
            }
            else if(isArg)
                currFunctionArgument = currFunctionArgument + c;
        }

        if(!currFunctionArgument.equals(""))
            allVariables.add(currFunctionArgument);

        for(String variable : allVariables){
            if(!variable.equals(""))
                variablesResult.add(toVariable(variable));
        }

        return variablesResult;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Program program) {
        List<Instruction> out = new ArrayList<>();
        ProgramImpl programImpl = (ProgramImpl) program;

        List<Program> functions = programImpl.getFunctions();
        Function fn = null;

        fn = findFunctionInProgram(functions, functionName);

        if (getLabel() != FixedLabel.EMPTY) {
            out.add(new NeutralInstruction(Variable.RESULT, getLabel(), instructionNumber, this));
            instructionNumber++;
        }

        Map<String, String> oldToNew = new HashMap<>();
        List<Instruction> qTag = createQTag(fn, zUsedNumbers, usedLabelsNumbers, oldToNew);

        List<String> actualArgs = splitFunctionArguments(this.functionArguments);

        for (int i = 0; i < actualArgs.size(); i++) {
            String actual = actualArgs.get(i).trim();
            String formalKey = "x" + (i + 1);

            if (!oldToNew.containsKey(formalKey)) continue;

            Variable formalPrime = toVariable(oldToNew.get(formalKey));
            Instruction prep;

            if (isVariableIsAFunction(actual)) {
                String innerFn = FunctionUtils.getFunctionName(actual);
                String innerArgs = FunctionUtils.getFunctionarguments(actual);
                prep = new QuoteInstruction(formalPrime, innerFn, innerArgs, instructionNumber, this);
            } else {

                Variable actualVar = toVariable(actual);
                prep = new AssignmentInstruction(formalPrime, instructionNumber, actualVar, this);
            }

            out.add(prep);
            instructionNumber++;
        }

        for (Instruction inst : qTag) {
                out.add(inst.cloneWithDifferentNumber(instructionNumber));
                instructionNumber++;
        }

        out.add(generateLastAssignment(oldToNew, instructionNumber));

        return out;
    }

    private List<Instruction> createQTag(Function fn,
                                             Set<Integer> zUsedNumbers,
                                             Set<Integer> usedLabelsNumbers,
                                             Map<String, String> oldToNew) {

        List<Instruction> q  = fn.getInstructions();
        List<Instruction> qTag = new ArrayList<>();

        int idx = 0;
        for (Instruction ins : q) {
                Instruction mapped =
                        ins.QuoteFunctionExpandHelper(zUsedNumbers, usedLabelsNumbers, idx, oldToNew, this);
                qTag.add(mapped);
                idx++;
            }
        return qTag;
    }

    @Override
    public Instruction QuoteFunctionExpandHelper(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber, Map <String, String> oldAndNew, Instruction parent) {
        Instruction newInstruction;
        Label label, newLabelImpl;
        Variable variable, newVariableImpl;

        //check label
        label = this.getLabel();
        newLabelImpl = validateOrCreateLabel(label, usedLabelsNumbers, oldAndNew);

        //check variable
        variable = this.getVariable();
        newVariableImpl = validateOrCreateVariable(variable, zUsedNumbers, oldAndNew);

        String newFunctionArguments = FunctionUtils.generateNewFunctionArguments(this.functionArguments, zUsedNumbers, usedLabelsNumbers, oldAndNew);

        newInstruction = new QuoteInstruction(newVariableImpl, this.functionName, newFunctionArguments, newLabelImpl, instructionNumber, parent);

        return newInstruction;
    }

    private Instruction generateLastAssignment(Map<String, String> oldToNew,
                                               long instructionNumber) {
        Instruction newInstruction;
        Variable newQResult;
        Label lastInstructionNewLabel;
        String lastInstructionNewLabelStr, newQResultStr;

        if(oldToNew.containsKey(FixedLabel.EXIT.getLabelName())) {
            lastInstructionNewLabelStr = oldToNew.get(FixedLabel.EXIT.getLabelName());
            lastInstructionNewLabel = toLabel(lastInstructionNewLabelStr);
        }
        else
            lastInstructionNewLabel = FixedLabel.EMPTY;

        newQResultStr = oldToNew.get(Variable.RESULT.getRepresentation());
        newQResult =  toVariable(newQResultStr);

        newInstruction = new AssignmentInstruction(this.getVariable(), lastInstructionNewLabel, instructionNumber, newQResult, this);

        return newInstruction;
    }

    @Override
    public Instruction cloneWithDifferentNumber(long instructionNumber){
        Instruction newInstruction;
        newInstruction = new QuoteInstruction(this.getVariable(), this.functionName, this.functionArguments, this.getLabel(), instructionNumber, this.getParent());
        return newInstruction;
    }

    @Override
    public void updateDegreeOfExpansion(Program program) {
        ProgramImpl programImpl = (ProgramImpl) program;
        List<String> functionArguments = FunctionUtils.splitFunctionArguments(this.functionArguments);
        List<Program> functions = programImpl.getFunctions();
        Program currentFunction = FunctionUtils.findFunction(this.functionName, functions);

        int depth = 1;
        int maxDegreeOfExpansion = Math.max(currentFunction.calculateMaxDegree() + depth, 3);
        int currentMaxDegree;
        boolean isFunctionName = false;

        String currentFunctionName = "";

        if(functionArguments.size()!=0) {
            for(int i=0; i<this.functionArguments.length(); i++){
                char c = this.functionArguments.charAt(i);
                if(c=='('){
                    depth++;
                    isFunctionName = true;
                }
                else if(c==')'){
                    if(isFunctionName){
                        isFunctionName = false;
                        Program currFunction = FunctionUtils.findFunction(currentFunctionName, functions);
                        currentMaxDegree = currFunction.calculateMaxDegree() + depth;
                        maxDegreeOfExpansion = Math.max(currentMaxDegree, maxDegreeOfExpansion);
                        maxDegreeOfExpansion = Math.max(2 + depth, maxDegreeOfExpansion);
                        currentFunctionName = "";
                    }
                    depth--;
                }
                else if(c==','){
                    if(isFunctionName){
                        isFunctionName = false;
                        Program currFunction = FunctionUtils.findFunction(currentFunctionName, functions);
                        currentMaxDegree = currFunction.calculateMaxDegree() + depth;
                        maxDegreeOfExpansion = Math.max(currentMaxDegree, maxDegreeOfExpansion);
                        maxDegreeOfExpansion = Math.max(2 + depth, maxDegreeOfExpansion);
                        currentFunctionName = "";
                    }
                }
                else{
                    if(isFunctionName)
                        currentFunctionName = currentFunctionName+c;
                }
            }
        }
        super.setMaxDegreeOfExpansion(maxDegreeOfExpansion);
    }


    @Override
    public int findDepthOfFunction(){
        return FunctionUtils.findDepthOfFunction(this.functionArguments);
    }


}
