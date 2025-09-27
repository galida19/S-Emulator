package logic.execution;

import java.util.LinkedHashMap;
import java.util.Map;
import logic.variable.Variable;
import logic.variable.VariableType;

public class ExecutorImpl implements ExecutionContext{

    private final LinkedHashMap<String, Long> variableValues = new  LinkedHashMap<>();

    @Override
    public long getVariableValue(Variable v) {
        return variableValues.getOrDefault(v.getRepresentation(), 0L);
    }

    @Override
    public void updateVariable(Variable v, long value) {
        variableValues.put(v.getRepresentation(), value);
    }

    public  LinkedHashMap<String, Long> getAllVariables() {
        return variableValues;
    }

    @Override
    public void setAllVariables(Map<String, Long> snapshot) {
        variableValues.clear();
        if (snapshot == null) return;

        // אם זה LinkedHashMap נשמר סדר; אם לא — נשמר סדר האיטרציה של המפה שהגיעה
        if (snapshot instanceof LinkedHashMap<String, Long> lhm) {
            variableValues.putAll(lhm);
        } else {
            snapshot.forEach(variableValues::put);
        }
    }

    // ---------- עזר פנימי למפתחי משתנים ----------
    private static String toKey(Variable v) {
        if (v == Variable.RESULT) return "y";
        VariableType t = v.getVariableType();
        int n = v.getNumber();
        return switch (t) {
            case INPUT -> "x" + n;
            case WORK  -> "z" + n;
            default    -> "v" + n; // fallback
        };
    }
}
