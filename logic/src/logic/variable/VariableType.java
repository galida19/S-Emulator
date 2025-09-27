package logic.variable;

import java.io.Serializable;

public enum VariableType {
    RESULT {
        @Override
        public String getVariable(int number) {
            return "y";
        }
    },
    INPUT {
        @Override
        public String getVariable(int number) {
            return "x" + number;
        }
    },
    WORK {
        @Override
        public String getVariable(int number) {
            return "z" + number;}
    },
    FUNCTION {
        @Override
        public String getVariable(int number) {
            return "f" + number;}
    };

    public abstract String getVariable(int number);
}