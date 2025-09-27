package logic.debug;


import logic.execution.ComplexResultRunExecute;
import logic.execution.ExecutorImpl;
import logic.instruction.ComplexInstruction;
import logic.instruction.Instruction;
import logic.instruction.SimpleInstruction;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.program.Program;
import logic.variable.Variable;
import logic.variable.VariableImpl;
import logic.variable.VariableType;

import java.util.*;

public class DebugSession {

    private final Program rootProgram;
    private final Program currentProgram;
     private final List<Instruction> instructions;
    private  final long[] originalInputs;
    private List<List<String>> allChanged = new ArrayList<>();

    private final ExecutorImpl context = new ExecutorImpl();
    private int ip = 0;                // instruction pointer (index)
    private int cycles = 0;
    private boolean finished = false;

    private final Deque<Snapshot> history = new ArrayDeque<>();

    static public class Snapshot {
        final int ip;
        final int cycles;
        final LinkedHashMap<String, Long> vars;
        final long[] originalInputs;

        public Snapshot(int ip, int cycles, LinkedHashMap<String, Long> vars, long[] inputs) {
            this.ip = ip;
            this.cycles = cycles;
            this.vars = new LinkedHashMap<>(vars);
            this.originalInputs= new long[inputs.length];
            for (int i = 0; i < inputs.length; i++) {
                this.originalInputs[i] = inputs[i];
            }

        }
    }

    public DebugSession(Program rootProgram, Program currentProgram,long[] inputs, Map<String, Long> originalInputs) {
        this.rootProgram = rootProgram;
        this.currentProgram = currentProgram;
        this.instructions = currentProgram.getInstructions();
        this.originalInputs= new long[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            this.originalInputs[i] = inputs[i];
        }

        int i = 0;
        for (Map.Entry<String, Long> e : originalInputs.entrySet()) {
            long val = inputs[i];
            String key = e.getKey();
            int n = Integer.parseInt(key.substring(1));
            Variable target = new VariableImpl(VariableType.INPUT, n);
            context.updateVariable(target, val);
            i++;
        }

        currentProgram.getAllVariables().forEach(v -> {
            if (v != null) {
                if (v.getVariableType() != VariableType.INPUT) {
                    context.updateVariable(v, 0L);
                }
            }
        });
    }

    /** מבצע צעד אחד (Step Over) ומחזיר קונטקסט לציור ב־UI */
     public DebugContextDto step() {
        if (finished || ip < 0 || ip >= instructions.size()) {
            finished = true;
            return buildDto(Map.of(), context.getAllVariables(), 0,0,ip+1,originalInputs);
        }

         LinkedHashMap<String, Long> before = new LinkedHashMap<>(context.getAllVariables());

        history.push(new Snapshot(ip, cycles, before,originalInputs));

         long prevLine = ip + 1;
        Instruction ins = instructions.get(ip);

        int prevCycels;
        Label nextLabel;
        int extraCyclesFromComplex = 0;

        if (ins instanceof SimpleInstruction simple) {
            nextLabel = simple.execute(context);
        } else {
            ComplexInstruction complex = (ComplexInstruction) ins;
            ComplexResultRunExecute r = complex.execute(context, rootProgram);
            nextLabel = r.getNextLabel();
            extraCyclesFromComplex += r.getCycles();
        }

        prevCycels = cycles;
        cycles += ins.cycles() + extraCyclesFromComplex;

        if (nextLabel == FixedLabel.EMPTY) {
            ip++;
        } else if (nextLabel == FixedLabel.EXIT) {
            finished = true;
        } else {
            ip = indexOfLabel(nextLabel.getLabelName());
            if (ip >= instructions.size()) finished = true;
        }

         LinkedHashMap<String, Long> after = new LinkedHashMap<>(context.getAllVariables());
        Map<String, Long> changed = diff(before, after);
        List<String> varChanged =  new ArrayList<>();
        for (Map.Entry<String, Long> entry : changed.entrySet()) {
            varChanged.add(entry.getKey());
        }
        allChanged.add(varChanged);
        long nextNumber = finished ? 0 : (ip + 1);

        return buildDto(changed, after, nextNumber,prevCycels,prevLine,originalInputs);
    }

    /** נסיגה צעד אחד אחורה (Undo של ה-Step האחרון) */
    public DebugContextDto stepBack() {
        if (history.isEmpty()) {
            return buildDto(
                    Map.of(),
                    new LinkedHashMap<>(context.getAllVariables()),
                    currentNextNumber(),
                    cycles,
                    0L,
                    originalInputs
            );
        }

        LinkedHashMap<String, Long> stateWeUndo =
                new LinkedHashMap<>(context.getAllVariables());

        Snapshot s = history.pop();

        ip     = s.ip;
        cycles = s.cycles;
        context.setAllVariables(new LinkedHashMap<>(s.vars));

        LinkedHashMap<String, Long> restored =
                new LinkedHashMap<>(context.getAllVariables());

        List<String> names;
        if(ip==0){
            names = new ArrayList<>();
        }
        else
            names = allChanged.get(ip-1);

        Map<String, Long> changed = new LinkedHashMap<>();
        Long idx = 0L;
        if(ip!= 0)
        {
            for (String name : names) {
                changed.put(name, idx);
                idx = idx + 1;
            }
        }



        // 6) previousInstructionNumber: השורה שבוטלה (הצעד שביטלנו היה ב-ip של הסנאפּשוט)
        long prevLineUndone = s.ip+1;

        // 7) השורה הבאה לביצוע כעת
        long nextNumber = currentNextNumber();

        // 8) בניית ה-DTO
        return buildDto(
                changed,              // שמות/ערכים שהשתנו בעקבות ה-undo (לסימון ב-UI)
                restored,             // מצב נוכחי אחרי השחזור
                nextNumber,           // השורה הבאה לביצוע (1-based) או 0 אם הסתיים
                cycles,               // cycles נוכחי (אחרי undo)
                prevLineUndone,       // השורה שבוטלה (להדגשה "הקודמת")
                originalInputs
        );
    }


    public DebugContextDto snapshotOnly(long[] originalVars) {
        return buildDto(Map.of(), context.getAllVariables(), currentNextNumber(),0,0L,originalVars);
    }

    public boolean isFinished() { return finished; }

    private int indexOfLabel(String labelName) {
        for (int i = 0; i < instructions.size(); i++) {
            if (instructions.get(i).getLabel().getLabelName().equals(labelName)) return i;
        }
        return instructions.size(); // not found
    }

    private static Map<String, Long> diff(Map<String, Long> before, Map<String, Long> after) {
        Map<String, Long> out = new LinkedHashMap<>();
        System.out.println(before);
        System.out.println(after);
        for (Map.Entry<String, Long> e : after.entrySet()) {
            String k = e.getKey();
            Long a = e.getValue();
            Long b = before.get(k);
            if (!Objects.equals(a, b)) {
                out.put(k, a); // הערך הנוכחי
            }
        }
        return out;
    }


    private long currentNextNumber() {
        if (finished || ip < 0 || ip >= instructions.size()) return 0;
        return ip + 1;
    }

    private DebugContextDto buildDto(Map<String, Long> changedNow,
                                                       LinkedHashMap<String, Long> currentVars,
                                                       long nextInstructionNumber,int prevCycels,long prevLine,long[] originalVars) {
        DebugContextDto dto = new DebugContextDto();
        dto.setPreviousVariablesValues(history.isEmpty() ? Map.of() : history.peek().vars);
        dto.setCurrentVariablesValues(currentVars);
        dto.setChangedVariableNames(new ArrayList<>(changedNow.keySet()));
        dto.setCycles(cycles);
        dto.setNextInstructionNumber(nextInstructionNumber);
        dto.setFinished(finished);
        dto.setPrevCycels(prevCycels);
        dto.setPreviousInstructionNumber(prevLine);
        dto.setOriginalVars(originalVars);
        return dto;
    }
}
