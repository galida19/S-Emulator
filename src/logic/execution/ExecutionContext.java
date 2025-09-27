package logic.execution;

import logic.variable.Variable;

import java.util.Map;

public interface ExecutionContext {

    long getVariableValue(Variable v);
    void updateVariable(Variable v, long value);
    void setAllVariables(Map<String, Long> snapshot);
}
